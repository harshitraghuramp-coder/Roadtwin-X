package com.example.data.remote

import com.example.data.model.DataProvenance
import com.example.data.model.GeoCoord
import com.example.data.model.GisInfraFeature
import com.example.data.model.GisInfraKind
import com.example.data.model.GisSearchResult
import com.example.data.model.GisWeatherObservation
import com.example.data.model.WeatherCondition
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import kotlin.math.max
import kotlin.math.min

data class OsrmRouteResult(
    val polyline: List<GeoCoord>,
    val distanceMeters: Double,
    val durationSeconds: Double,
    val stepRoadNames: List<String>,
    val source: String
)

/**
 * Real external GIS data client respecting usage policies, User-Agent attribution,
 * caching, and safe timeouts:
 * - Nominatim (OpenStreetMap geocoding & Indian highway search)
 * - OSRM (real road geometry, distance & duration)
 * - Overpass API (real OSM schools, hospitals, crossings, bus stops, bridges, villages)
 * - Open-Meteo (real current weather observations, no API key required)
 */
class GisApiClient {

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(18, TimeUnit.SECONDS)
        .writeTimeout(12, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val userAgent = "RoadTwinX (RoadSafety-Android; educational prototype)"

    private val searchCache = ConcurrentHashMap<String, List<GisSearchResult>>()
    private val routeAlternativesCache = ConcurrentHashMap<String, List<OsrmRouteResult>>()
    private val infraCache = ConcurrentHashMap<String, List<GisInfraFeature>>()
    private val weatherCache = ConcurrentHashMap<String, Pair<Long, GisWeatherObservation>>()

    suspend fun searchLocations(rawQuery: String): Result<List<GisSearchResult>> =
        withContext(Dispatchers.IO) {
            val query = rawQuery.trim()
            if (query.length < 2) return@withContext Result.success(emptyList())

            com.example.data.model.CoordinateParser.parseLatLon(query)?.let { coord ->
                val label = "${"%.5f".format(coord.lat)}, ${"%.5f".format(coord.lon)}"
                return@withContext Result.success(
                    listOf(
                        GisSearchResult(
                            displayName = "Coordinates: $label",
                            shortName = label,
                            lat = coord.lat,
                            lon = coord.lon,
                            type = "coordinates",
                            osmClass = "coordinate"
                        )
                    )
                )
            }

            val cacheKey = query.lowercase()
            searchCache[cacheKey]?.let { return@withContext Result.success(it) }

            runCatching {
                val encoded = URLEncoder.encode(query, Charsets.UTF_8.name())
                val url = "https://nominatim.openstreetmap.org/search?q=$encoded&countrycodes=in&format=jsonv2&addressdetails=1&limit=8"
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", userAgent)
                    .header("Accept", "application/json")
                    .build()

                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        throw IllegalStateException("Nominatim HTTP ${response.code}")
                    }
                    val body = response.body?.string().orEmpty()
                    val arr = JSONArray(body)
                    val results = mutableListOf<GisSearchResult>()
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        val lat = obj.optString("lat").toDoubleOrNull() ?: continue
                        val lon = obj.optString("lon").toDoubleOrNull() ?: continue
                        val display = obj.optString("display_name", query)
                        val shortName = obj.optString("name").ifBlank {
                            display.split(",").take(2).joinToString(",").trim()
                        }
                        results.add(
                            GisSearchResult(
                                displayName = display,
                                shortName = shortName,
                                lat = lat,
                                lon = lon,
                                type = obj.optString("type", "place"),
                                osmClass = obj.optString("class", "highway")
                            )
                        )
                    }
                    searchCache[cacheKey] = results
                    results
                }
            }
        }

    suspend fun fetchRoute(start: GeoCoord, end: GeoCoord): Result<OsrmRouteResult> =
        fetchRouteAlternatives(start, end).mapCatching { list ->
            list.firstOrNull() ?: throw IllegalStateException("No driving route returned for selected points.")
        }

    suspend fun fetchRouteAlternatives(start: GeoCoord, end: GeoCoord): Result<List<OsrmRouteResult>> =
        withContext(Dispatchers.IO) {
            val key = "${"%.4f".format(start.lat)},${"%.4f".format(start.lon)}->${"%.4f".format(end.lat)},${"%.4f".format(end.lon)}"
            routeAlternativesCache[key]?.let { return@withContext Result.success(it) }

            runCatching {
                val url = "https://router.project-osrm.org/route/v1/driving/" +
                    "${start.lon},${start.lat};${end.lon},${end.lat}" +
                    "?overview=full&geometries=geojson&steps=true&alternatives=true"
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", userAgent)
                    .header("Accept", "application/json")
                    .build()

                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        throw IllegalStateException("OSRM HTTP ${response.code}")
                    }
                    val root = JSONObject(response.body?.string().orEmpty())
                    if (root.optString("code") != "Ok") {
                        throw IllegalStateException("OSRM status: ${root.optString("code")}")
                    }
                    val routes = root.getJSONArray("routes")
                    if (routes.length() == 0) {
                        throw IllegalStateException("No driving route returned for selected points.")
                    }
                    val out = mutableListOf<OsrmRouteResult>()
                    for (ri in 0 until min(routes.length(), 3)) {
                        val route = routes.getJSONObject(ri)
                        val distM = route.optDouble("distance", 0.0)
                        val durS = route.optDouble("duration", 0.0)
                        val coordsJson = route.getJSONObject("geometry").getJSONArray("coordinates")
                        val polyline = mutableListOf<GeoCoord>()
                        for (i in 0 until coordsJson.length()) {
                            val pt = coordsJson.getJSONArray(i)
                            polyline.add(GeoCoord(lat = pt.getDouble(1), lon = pt.getDouble(0)))
                        }
                        val roadNames = mutableListOf<String>()
                        val legs = route.optJSONArray("legs")
                        if (legs != null) {
                            for (li in 0 until legs.length()) {
                                val steps = legs.getJSONObject(li).optJSONArray("steps") ?: continue
                                for (si in 0 until steps.length()) {
                                    val step = steps.getJSONObject(si)
                                    val ref = step.optString("ref").trim()
                                    val name = step.optString("name").trim()
                                    val combined = when {
                                        ref.isNotBlank() && name.isNotBlank() -> "$ref ($name)"
                                        ref.isNotBlank() -> ref
                                        name.isNotBlank() -> name
                                        else -> ""
                                    }
                                    if (combined.isNotBlank() && roadNames.lastOrNull() != combined) {
                                        roadNames.add(combined)
                                    }
                                }
                            }
                        }
                        out.add(
                            OsrmRouteResult(
                                polyline = polyline,
                                distanceMeters = distM,
                                durationSeconds = durS,
                                stepRoadNames = roadNames,
                                source = "OSRM Public Routing API (OpenStreetMap data)"
                            )
                        )
                    }
                    routeAlternativesCache[key] = out
                    out
                }
            }
        }

    suspend fun fetchInfrastructure(
        polyline: List<GeoCoord>
    ): Result<List<GisInfraFeature>> = withContext(Dispatchers.IO) {
        if (polyline.isEmpty()) return@withContext Result.success(emptyList())

        var minLat = Double.MAX_VALUE
        var maxLat = -Double.MAX_VALUE
        var minLon = Double.MAX_VALUE
        var maxLon = -Double.MAX_VALUE
        polyline.forEach {
            minLat = min(minLat, it.lat)
            maxLat = max(maxLat, it.lat)
            minLon = min(minLon, it.lon)
            maxLon = max(maxLon, it.lon)
        }
        // Small safety pad (~1.8 km) capped so Overpass stays fast & polite
        val padLat = 0.016
        val padLon = 0.016
        val s = minLat - padLat
        val n = min(maxLat + padLat, s + 0.90)
        val w = minLon - padLon
        val e = min(maxLon + padLon, w + 0.90)
        val bboxKey = "${"%.2f".format(s)},${"%.2f".format(w)},${"%.2f".format(n)},${"%.2f".format(e)}"
        infraCache[bboxKey]?.let { return@withContext Result.success(it) }

        val query = """
            [out:json][timeout:14];
            (
              node["amenity"="school"]($s,$w,$n,$e);
              node["amenity"~"hospital|clinic"]($s,$w,$n,$e);
              node["amenity"~"fuel|parking|toilets|restaurant"]($s,$w,$n,$e);
              node["highway"~"crossing|bus_stop|traffic_signals"]($s,$w,$n,$e);
              node["place"~"village|town"]($s,$w,$n,$e);
              node["maxspeed"]($s,$w,$n,$e);
              way["bridge"="yes"]["highway"]($s,$w,$n,$e);
            );
            out center 220;
        """.trimIndent()

        val endpoints = listOf(
            "https://overpass-api.de/api/interpreter",
            "https://overpass.kumi.systems/api/interpreter"
        )
        val mediaType = "application/x-www-form-urlencoded".toMediaType()
        val encodedBody = "data=" + URLEncoder.encode(query, Charsets.UTF_8.name())

        var lastError: Exception? = null
        for (endpoint in endpoints) {
            try {
                val request = Request.Builder()
                    .url(endpoint)
                    .post(encodedBody.toRequestBody(mediaType))
                    .header("User-Agent", userAgent)
                    .header("Accept", "application/json")
                    .build()

                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        throw IllegalStateException("Overpass HTTP ${response.code} from $endpoint")
                    }
                    val root = JSONObject(response.body?.string().orEmpty())
                    val elements = root.optJSONArray("elements") ?: JSONArray()
                    val features = mutableListOf<GisInfraFeature>()
                    for (i in 0 until elements.length()) {
                        val el = elements.getJSONObject(i)
                        val tags = el.optJSONObject("tags") ?: continue
                        val lat = when {
                            el.has("lat") -> el.optDouble("lat")
                            el.has("center") -> el.getJSONObject("center").optDouble("lat")
                            else -> continue
                        }
                        val lon = when {
                            el.has("lon") -> el.optDouble("lon")
                            el.has("center") -> el.getJSONObject("center").optDouble("lon")
                            else -> continue
                        }
                        val kind = classifyInfra(tags) ?: continue
                        val name = tags.optString("name").ifBlank {
                            tags.optString("maxspeed").takeIf { it.isNotBlank() }?.let { "Maxspeed $it km/h" }
                                ?: kind.label
                        }
                        val summaryParts = listOfNotNull(
                            tags.optString("highway").takeIf { it.isNotBlank() }?.let { "hw=$it" },
                            tags.optString("surface").takeIf { it.isNotBlank() }?.let { "surface=$it" },
                            tags.optString("maxspeed").takeIf { it.isNotBlank() }?.let { "limit=$it" },
                            tags.optString("bridge").takeIf { it == "yes" }?.let { "bridge" },
                            tags.optString("crossing").takeIf { it.isNotBlank() }?.let { "crossing=$it" }
                        ).joinToString(" • ").ifBlank { kind.label }

                        features.add(
                            GisInfraFeature(
                                id = "${el.optString("type")}-${el.optLong("id")}",
                                kind = kind,
                                name = name,
                                lat = lat,
                                lon = lon,
                                tagsSummary = summaryParts,
                                provenance = DataProvenance.REAL_OSM_INFRA
                            )
                        )
                    }
                    infraCache[bboxKey] = features
                    return@withContext Result.success(features)
                }
            } catch (ex: Exception) {
                lastError = ex
            }
        }
        Result.failure(lastError ?: IllegalStateException("Overpass API unreachable"))
    }

    suspend fun fetchCurrentWeather(coord: GeoCoord): Result<GisWeatherObservation> =
        withContext(Dispatchers.IO) {
            val key = "${"%.2f".format(coord.lat)},${"%.2f".format(coord.lon)}"
            val now = System.currentTimeMillis()
            weatherCache[key]?.let { (ts, obs) ->
                if (now - ts < 10 * 60 * 1000L) return@withContext Result.success(obs)
            }

            runCatching {
                val url = "https://api.open-meteo.com/v1/forecast" +
                    "?latitude=${coord.lat}&longitude=${coord.lon}" +
                    "&current=temperature_2m,relative_humidity_2m,precipitation,rain,weather_code,wind_speed_10m,visibility" +
                    "&timezone=auto"
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", userAgent)
                    .header("Accept", "application/json")
                    .build()

                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        throw IllegalStateException("Open-Meteo HTTP ${response.code}")
                    }
                    val root = JSONObject(response.body?.string().orEmpty())
                    val cur = root.getJSONObject("current")
                    val temp = cur.optDouble("temperature_2m", 28.0)
                    val hum = cur.optInt("relative_humidity_2m", 55)
                    val precip = cur.optDouble("precipitation", 0.0)
                    val wind = cur.optDouble("wind_speed_10m", 8.0)
                    val wmo = cur.optInt("weather_code", 0)
                    val visMeters = if (cur.has("visibility") && !cur.isNull("visibility")) {
                        cur.optDouble("visibility")
                    } else null
                    val iso = cur.optString("time", "")
                    val (label, mapped) = mapWmoWeather(wmo, precip, visMeters)

                    val obs = GisWeatherObservation(
                        temperatureC = temp,
                        humidityPct = hum,
                        windSpeedKmh = wind,
                        precipitationMm = precip,
                        weatherCode = wmo,
                        conditionLabel = label,
                        visibilityKm = visMeters?.let { it / 1000.0 },
                        mappedWeather = mapped,
                        observedAtIso = iso,
                        source = "Open-Meteo Current API",
                        isLive = true
                    )
                    weatherCache[key] = now to obs
                    obs
                }
            }
        }

    private fun classifyInfra(tags: JSONObject): GisInfraKind? {
        return when {
            tags.optString("amenity") == "school" -> GisInfraKind.SCHOOL
            tags.optString("amenity") in setOf("hospital", "clinic") -> GisInfraKind.HOSPITAL
            tags.optString("amenity") in setOf("fuel", "parking", "toilets", "restaurant") -> GisInfraKind.REST_STOP
            tags.optString("highway") == "crossing" -> GisInfraKind.CROSSING
            tags.optString("highway") == "bus_stop" -> GisInfraKind.BUS_STOP
            tags.optString("highway") == "traffic_signals" -> GisInfraKind.JUNCTION
            tags.optString("bridge") == "yes" -> GisInfraKind.BRIDGE
            tags.optString("place") in setOf("village", "town") -> GisInfraKind.VILLAGE
            tags.has("maxspeed") -> GisInfraKind.SPEED_SIGN
            else -> null
        }
    }

    private fun mapWmoWeather(
        code: Int,
        precipMm: Double,
        visibilityM: Double?
    ): Pair<String, WeatherCondition> {
        if (visibilityM != null && visibilityM < 1200.0) return "Low Visibility / Fog" to WeatherCondition.FOG
        return when {
            code in setOf(45, 48) -> "Fog / Mist" to WeatherCondition.FOG
            code in setOf(65, 67, 82, 95, 96, 99) || precipMm >= 6.0 -> "Heavy Rain / Storm" to WeatherCondition.HEAVY_RAIN
            code in setOf(51, 53, 55, 56, 57, 61, 63, 66, 80, 81) || precipMm > 0.2 -> "Light Rain / Drizzle" to WeatherCondition.RAIN
            code in setOf(2, 3) -> "Overcast / Cloudy" to WeatherCondition.OVERCAST
            code == 1 -> "Partly Clear" to WeatherCondition.CLEAR
            else -> "Clear Sky" to WeatherCondition.CLEAR
        }
    }

    suspend fun fetchHourlyForecast(
        coord: GeoCoord,
        baseSpeedRisk: Double = 58.0
    ): Result<List<com.example.data.model.WeatherForecastPoint>> = withContext(Dispatchers.IO) {
        runCatching {
            val url = "https://api.open-meteo.com/v1/forecast" +
                "?latitude=${coord.lat}&longitude=${coord.lon}" +
                "&hourly=temperature_2m,precipitation_probability,precipitation,weather_code,wind_speed_10m,visibility" +
                "&forecast_days=1&timezone=auto"
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", userAgent)
                .header("Accept", "application/json")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException("Open-Meteo Forecast HTTP ${response.code}")
                }
                val hourly = JSONObject(response.body?.string().orEmpty()).getJSONObject("hourly")
                val times = hourly.getJSONArray("time")
                val temps = hourly.getJSONArray("temperature_2m")
                val probs = hourly.optJSONArray("precipitation_probability")
                val precs = hourly.getJSONArray("precipitation")
                val winds = hourly.getJSONArray("wind_speed_10m")
                val codes = hourly.getJSONArray("weather_code")
                val visArr = hourly.optJSONArray("visibility")

                val out = mutableListOf<com.example.data.model.WeatherForecastPoint>()
                var i = 0
                while (i < times.length()) {
                    val label = times.getString(i).takeLast(5)
                    val temp = temps.optDouble(i, 28.0)
                    val precip = precs.optDouble(i, 0.0)
                    val prob = probs?.optInt(i, 0) ?: 0
                    val wind = winds.optDouble(i, 8.0)
                    val code = codes.optInt(i, 0)
                    val visKm = if (visArr != null && !visArr.isNull(i)) visArr.optDouble(i) / 1000.0 else null
                    val (_, mapped) = mapWmoWeather(code, precip, visKm?.times(1000.0))
                    val risk = (baseSpeedRisk * (0.88 + (mapped.conflictMultiplier - 1.0) * 0.42) +
                        (if (label.startsWith("05") || label.startsWith("06") || label.startsWith("20") || label.startsWith("21") || label.startsWith("22")) 6.5 else 0.0) +
                        (wind / 35.0) * 4.5).coerceIn(20.0, 96.0)
                    out.add(
                        com.example.data.model.WeatherForecastPoint(
                            hourLabel = label,
                            temperatureC = temp,
                            precipitationMm = precip,
                            precipProbPct = prob,
                            windKmh = wind,
                            visibilityKm = visKm,
                            weatherCode = code,
                            relativeRiskIndex = risk,
                            isForecast = true
                        )
                    )
                    i += 2
                }
                out
            }
        }
    }
}
