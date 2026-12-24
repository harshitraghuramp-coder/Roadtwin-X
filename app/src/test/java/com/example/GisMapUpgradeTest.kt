package com.example

import com.example.data.model.CoordinateParser
import com.example.data.model.GeoCoord
import com.example.data.model.GisAlternativeRoute
import com.example.data.model.GisLayerMode
import com.example.data.model.GisOverlayKey
import com.example.domain.engine.GisCorridorAnalyzer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GisMapUpgradeTest {

    @Test
    fun gisLayerModes_containsAllEightModesWithAttribution() {
        assertEquals(8, GisLayerMode.entries.size)
        val ids = GisLayerMode.entries.map { it.id }.toSet()
        assertTrue(ids.containsAll(listOf("street", "satellite", "hybrid", "terrain", "dark", "light", "terrain3d", "risk")))
        GisLayerMode.entries.forEach { mode ->
            assertTrue("Attribution missing for ${mode.id}", mode.attribution.isNotBlank())
        }
    }

    @Test
    fun gisOverlayKeys_containsAllThirteenSafetyLayers() {
        assertEquals(13, GisOverlayKey.entries.size)
        val names = GisOverlayKey.entries.map { it.name }.toSet()
        assertTrue(names.contains("RISK_SEGMENTS"))
        assertTrue(names.contains("SIMULATED_NEAR_MISS"))
        assertTrue(names.contains("ANIMAL_CROSSINGS"))
        assertTrue(names.contains("REST_FACILITIES"))
        assertTrue(names.contains("COMPLETED_IMPROVEMENTS"))
        assertTrue(names.contains("CITIZEN_REPORTS"))
    }

    @Test
    fun coordinateParser_parsesValidAndRejectsInvalidCoords() {
        val valid = CoordinateParser.parseLatLon("17.1527, 78.2886")
        assertNotNull(valid)
        assertEquals(17.1527, valid!!.lat, 0.0001)
        assertEquals(78.2886, valid.lon, 0.0001)

        val spaceValid = CoordinateParser.parseLatLon("16.7664 78.1407")
        assertNotNull(spaceValid)

        assertNull(CoordinateParser.parseLatLon("95.0, 78.0"))
        assertNull(CoordinateParser.parseLatLon("NH-44 Telangana"))
    }

    @Test
    fun corridorAnalysis_preservesNullDocumentedSpeedLimitAndAlternatives() {
        val start = GeoCoord(17.15, 78.28)
        val end = GeoCoord(16.95, 78.20)
        val poly = GisCorridorAnalyzer.buildGeodesicFallback(start, end, 12)
        val alt = GisAlternativeRoute(
            id = "ALT-1",
            label = "Fastest",
            polyline = poly,
            distanceMeters = 24000.0,
            durationSeconds = 1800.0,
            roadNames = listOf("NH-44"),
            source = "OSRM"
        )
        val corridor = GisCorridorAnalyzer.buildCorridorAnalysis(
            highwayCode = "NH-44",
            startName = "Kothur",
            endName = "Shadnagar",
            start = start,
            end = end,
            polyline = poly,
            totalDistanceMeters = 24000.0,
            durationSeconds = 1800.0,
            stepRoadNames = listOf("NH-44"),
            infraFeatures = emptyList(),
            weather = null,
            routeSource = "OSRM",
            infraSource = "Overpass",
            isFallbackGeometry = false,
            isFallbackInfra = false,
            alternativeRoutes = listOf(alt),
            selectedRouteIndex = 0
        )
        assertEquals(1, corridor.alternativeRoutes.size)
        assertTrue(corridor.segments.all { it.documentedSpeedLimitKmh == null })
    }
}
