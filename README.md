# RoadTwin-X

**A Self-Evolving Causal & Counterfactual Multi-Agent Digital Twin for Context-Aware Speed Governance on Indian Rural Roads and Highways**

Aligned with the theme: **“Safer Speeds on Rural Roads and Highways.”**

> **Advisory Notice**: RoadTwin-X is a research and decision-support platform. It does **not** control live vehicles, traffic signals, or highway advisory boards. Posted legal speed limits differ from context-dependent safety considerations. All simulated, synthetic, and illustrative estimates are explicitly labeled.

---

## Visual Design System

RoadTwin-X features an enterprise geospatial intelligence interface built with **JetBrains Mono**, **Inter**, and **Space Grotesk**, persisted across sessions:

- **Midnight Intelligence (Dark — Default)**: Background `#080F1C`, Sidebar `#0B1424`, Cards `#111D2E`, Elevated `#172437`, Border `#263449`, Primary Cyan `#22D3EE`, Secondary Blue `#3B82F6`, Success `#34D399`, Warning `#FBBF24`, Critical `#EF4444`, AI Accent `#A78BFA`.
- **Clean Infrastructure (Light)**: Background `#F8FAFC`, Cards `#FFFFFF`, Primary Text `#0F172A`, Secondary Text `#64748B`, Primary Accent `#0891B2`, Border `#E2E8F0`.
- Risk and status indicators always combine **icon + label + color** (never color alone).

---

## Integrated User Portals & Roles

1. **Government & Authority Portal** — Command centre, GIS corridor mapping, Digital Twin studio, Causal AI, Autonomous Discovery, Budget Optimization, Infrastructure Health Passports, Golden Hour healthcare coverage, School Zone scorecards, Smart Advisory Boards, Action Tracking Kanban board, and Compliance Auditor.
2. **Driver Portal (`Driver Safety Companion`)** — Simplified, mobile-first pre-trip & passenger-safe summary with multilingual selector (EN/HI/TE/OR), weather advisories, active virtual board notices, wayside rest stops, medical facilities, and locally saved trip briefs.
3. **Citizen Portal** — Accessible multilingual hazard reporting (EN/HI/TE/OR), zero-permission photo picker (`PickVisualMedia`), geospatial clustering, duplicate detection, and report status tracking.

**Authentication & Role Transparency**: Demo accounts are provided for instant evaluation with zero registration friction. Public registration uses salted **PBKDF2-HMAC-SHA256** locally on-device and strictly blocks self-assignment of privileged roles (`Administrator`, `Government Authority`, `Transportation Engineer`, `Infrastructure Inspector`). Production deployments require server-side identity and RBAC (e.g., Firebase Auth + Firestore Security Rules).

---

## Key Modules & Architecture

| Category | Modules |
|---|---|
| **Command Centre** | Highway Command Center, Portals & Access, Driver Safety Companion |
| **Geospatial Intelligence** | MapLibre GL JS GIS Map (8 modes incl. 3D Terrain, 13 clustered safety layers, OSRM alternative routes, distance measure, optional foreground GPS), Weather Intelligence (Open-Meteo live + 24h forecast), Satellite Observatory (RGB/ExG image proxy), Speed Transition Intelligence |
| **Digital Twin Laboratory** | Corridor-Linked 3D Rural Digital Twin Studio (7 mixed rural agent classes, Top-Down/Isometric/Ground-Level cameras, scenery & live weather import), Virtual V2X Lab, AR/3D Infrastructure Preview, Digital Twin Time Machine |
| **AI Safety Intelligence** | Causal Discovery Lab, Near-Miss Intel, Multi-Agent Intelligence (9 agents), Corridor Risk Graph, Evidence Explorer, Federated Learning Lab (in-process FedAvg), Post-Intervention Learning, Uncertainty Observatory, AI Research Assistant (Firebase AI Logic) |
| **Infrastructure Management** | Road Infrastructure Health Passport (with offline deterministic QR matrix), AI Compliance Auditor (4-class findings), School Zone Safety, Rest & Fatigue Planning, Golden Hour Accessibility |
| **Intervention Planning** | Autonomous Discovery Engine (Genetic Algorithm + Pareto frontier), Counterfactual Simulator (paired-seed CI), Budget Optimization (0/1 Knapsack DP), Speed Policy Analyzer, Socioeconomic CBA/NPV Calculator |
| **Government Operations** | Government Action Tracker (8-stage Kanban workflow), Smart Highway Advisory Boards (virtual only) |
| **Citizen Intelligence** | Citizen Intelligence (EN/HI/TE/OR), Animal Crossing Safety Intel, Road User Equity (7 groups) |
| **Reports and Analytics** | PDF/CSV Report Generator, Dataset Management |
| **Settings** | Persistent Light/Dark Theme, Seed & Replication Controls, Local Audit Logs |

---

## Map Providers, Tile Licensing & External APIs (Zero Paid Keys Required)

RoadTwin-X uses **MapLibre GL JS v4.7.1** (WebGL) with a unified style switching 8 modes instantly while preserving camera center, zoom, bearing, and pitch. No unauthorized scraping or Google Maps tiles are used.

| Mode / Service | Provider | License / Attribution | Credentials |
|---|---|---|---|
| Standard Street | OpenStreetMap | © OpenStreetMap contributors (ODbL) | None |
| Satellite Imagery | Esri World Imagery | Imagery © Esri, Maxar, Earthstar Geographics | None |
| Hybrid | Esri World Imagery + CARTO Labels | © Esri, Maxar / © CARTO & OSM | None |
| Terrain | OpenTopoMap | © OpenStreetMap, SRTM \| © OpenTopoMap (CC-BY-SA) | None |
| Dark Intelligence / Risk Map | CARTO Dark Matter | © OpenStreetMap contributors \| © CARTO | None |
| Light Map | CARTO Positron | © OpenStreetMap contributors \| © CARTO | None |
| 3D Terrain Elevation | AWS Terrarium DEM (`raster-dem`) | Public Terrain Tiles (AWS Open Data) | None |
| Search & Geocoding | OSM Nominatim | OpenStreetMap Nominatim usage policy | None |
| Routing & Alternatives | OSRM Public API (`alternatives=true`) | OpenStreetMap data / Project OSRM | None |
| Infrastructure & Rest Stops | Overpass API (+ `kumi.systems` mirror) | © OpenStreetMap contributors (ODbL) | None |
| Current Weather & Forecast | Open-Meteo API | CC-BY 4.0 / Open-Meteo | None |
| AI Research & Audit | Firebase AI Logic (Gemini) | App Check (offline fallback built in) | Provisioned |

> **Optional Google Maps APIs**: Official Google Maps SDK integration is **not** bundled by default so the platform runs fully without paid billing keys. If an agency supplies valid Google Maps credentials, integrate them via AI Studio Secrets / `BuildConfig` in compliance with Google Maps Platform terms.
>
> **Storage Note**: This Android build persists data locally via Room (`version = 3`). Server-side PostgreSQL/PostGIS synchronization requires a separate backend deployment.

---

## Local Persistence (Room Database)

`RoadTwinDatabase` stores: `simulation_runs`, `saved_policies`, `generated_reports`, `imported_datasets`, `audit_logs`, `twin_snapshots`, `citizen_reports`, `post_intervention_records`, `user_accounts`, `advisory_boards`, `animal_crossing_reports`, `infra_passports`, `gov_projects`, `saved_trips`, and `app_notifications`.

---

## Build & Verification

- Open in Android Studio or build via `./gradlew :app:assembleDebug`.
- Run JVM unit tests via `./gradlew :app:testDebugUnitTest`.
- Note: Core demo works immediately offline/online with zero registration or paid API keys.

---

## 2-Minute Interactive Demo Script (14 Steps)

1. Open **Portals & Access** — inspect Government, Driver & Citizen portals and demo role switching.
2. Open **Live GIS Map** — pick a real Indian highway corridor (NH-44 / NH-65 / NH-48 / NH-16 / NH-27 / SH-10).
3. Review **Weather Intelligence** — inspect live Open-Meteo conditions & 24h risk forecast.
4. Launch **Digital Twin Studio** — observe 7 mixed rural agent classes (cars, motorcycles, trucks, buses, tractors, cyclists, pedestrians).
5. Open **Speed Transition Intelligence** — examine highway-to-village/school speed step-down risk.
6. Check **Golden Hour Access** — review estimated hospital/trauma travel-time gaps.
7. Check **School Zone Safety** — inspect facility-level scorecards (zero student data).
8. Run **Autonomous Discovery** — view GA evolutionary search & Pareto frontier.
9. Run **Counterfactual Simulator** — inspect paired-seed before vs after uncertainty intervals.
10. Open **Budget Optimization** & **Socioeconomic CBA** — inspect INR portfolio & NPV/BCR sensitivity.
11. Open **Evidence Explorer** — trace recommendations back to source data & assumptions.
12. Open **Gov Action Tracker** — advance an item through the 8-stage Kanban workflow.
13. Open **Citizen Intelligence** — submit a multilingual report & inspect spatial clustering.
14. Export **PDF/CSV Reports** — generate downloadable audit dossier.

---

## Pitch Deck Outline

1. **Problem**: Reactive, crash-only rural road safety misses nonlinear speed, geometry, weather & mixed-traffic hazards.
2. **Vision**: RoadTwin-X — from historical dashboards to proactive, causal, multi-agent digital twins.
3. **Architecture**: Real OSM/OSRM/Overpass/Open-Meteo GIS + Digital Twin + Causal DAG + GA Discovery + 3 Role Portals.
4. **Safety & Transparency**: Explicit provenance badges, advisory-only safeguards, privacy-by-design school & citizen modules.
5. **Governance Workflow**: End-to-end pipeline from field report → simulation → CBA → Kanban approval → post-intervention recalibration.
6. **Roadmap & Research**: Field validation against verified state MoRTH/iRAD crash records, live municipal deployment with server-side RBAC, calibrated V2X roadside pilot.

---

## Limitations & Future Research

- **Synthetic Traffic & Cost Proxies**: Simulated traffic flows, surrogate conflicts, Golden Hour transit speeds (38 km/h rural heuristic), and INR costs are illustrative planning figures and **not** live telemetry or certified engineering estimates.
- **No Real-World Crash Reduction Claims**: Counterfactual deltas reflect modeled relative risk indicators only.
- **Local Auth Scope**: Current authentication runs locally in Room for hackathon evaluation; production deployment requires server-side Auth, Firestore/SQL RBAC, and TLS-backed auditing.
- **Human Engineering Sign-Off**: All speed governance, compliance, and infrastructure proposals require review by qualified transportation engineers and relevant authorities.
