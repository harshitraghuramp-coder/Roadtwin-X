package com.example

import com.example.data.local.AnimalCrossingReportEntity
import com.example.data.model.ComplianceClassification
import com.example.data.model.ProjectStatus
import com.example.data.model.SocioeconomicInputs
import com.example.data.model.UserRole
import com.example.data.synthetic.HyderabadDatasetGenerator
import com.example.domain.auth.LocalAuthManager
import com.example.domain.engine.DocumentAuditEngine
import com.example.domain.engine.EcosystemSeedEngine
import com.example.domain.engine.GoldenHourEngine
import com.example.domain.engine.RestFacilitiesEngine
import com.example.domain.engine.SchoolZoneEngine
import com.example.domain.engine.SocioeconomicEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RoadTwinEcosystemTest {

    @Test
    fun localAuth_hashesPassword_andBlocksPrivilegedSelfRegistration() {
        val salt = LocalAuthManager.generateSalt()
        val hash = LocalAuthManager.hashPassword("SafeRoads123!", salt)
        assertNotEquals("SafeRoads123!", hash)
        assertTrue(LocalAuthManager.verifyPassword("SafeRoads123!", salt, hash))
        assertFalse(LocalAuthManager.verifyPassword("WrongPass999", salt, hash))

        val adminAttempt = LocalAuthManager.createRegisteredUser("Eve", "eve@example.com", "StrongPass123", UserRole.ADMIN)
        assertTrue(adminAttempt.isFailure)

        val govAttempt = LocalAuthManager.createRegisteredUser("Mallory", "m@example.com", "StrongPass123", UserRole.GOV_AUTHORITY)
        assertTrue(govAttempt.isFailure)

        val citizenOk = LocalAuthManager.createRegisteredUser("Asha", "asha@example.com", "StrongPass123", UserRole.CITIZEN)
        assertTrue(citizenOk.isSuccess)
        assertEquals(UserRole.CITIZEN.name, citizenOk.getOrThrow().roleName)
    }

    @Test
    fun goldenHour_schoolZones_andRestFacilities_produceValidCoverage() {
        val nodes = HyderabadDatasetGenerator.intersections()
        val gh = GoldenHourEngine.analyze("NH-44 Rural Stretch", nodes, null)
        assertTrue(gh.facilities.isNotEmpty())
        assertEquals(nodes.size, gh.segmentGaps.size)
        assertTrue(gh.avgEstimatedMinutes in 5.0..95.0)
        assertTrue(gh.disclaimer.contains("Not actual ambulance", ignoreCase = true))

        val schools = SchoolZoneEngine.assess(nodes)
        assertTrue(schools.isNotEmpty())
        assertTrue(schools.all { it.compositeScore in 0..100 })
        assertTrue(schools.all { it.privacyNote.contains("zero student", ignoreCase = true) })

        val rest = RestFacilitiesEngine.analyze(18.6, nodes)
        assertTrue(rest.facilities.isNotEmpty())
        assertTrue(rest.maxGapKm > 0.0)
    }

    @Test
    fun socioeconomicEngine_computesNpvBcrAndSensitivity() {
        val result = SocioeconomicEngine.calculate(
            SocioeconomicInputs(
                capitalCostLakhs = 10.0,
                annualMaintenanceLakhs = 1.0,
                horizonYears = 10,
                discountRatePct = 7.0,
                annualSafetyValueProxyLakhs = 4.0,
                annualAccessMedicalBenefitLakhs = 1.5,
                annualTravelTimeChangeLakhs = -0.2
            )
        )
        assertTrue(result.pvBenefitsLakhs > result.pvCostsLakhs)
        assertTrue(result.npvLakhs > 0.0)
        assertTrue(result.benefitCostRatio > 1.0)
        assertEquals(4, result.sensitivityScenarios.size)
        assertEquals(11, result.annualNetCashFlows.size)
    }

    @Test
    fun documentAudit_classifiesFourComplianceCategories_andWorkflowHasEightSteps() {
        val sample = DocumentAuditEngine.sampleAuditDocument()
        val res = DocumentAuditEngine.auditText("audit.txt", sample.length.toLong(), sample)
        assertTrue(res.safetyConcerns.any { it.complianceStatus == ComplianceClassification.POTENTIAL_ISSUE })

        val empty = DocumentAuditEngine.auditText("blank.pdf", 12L, "too short")
        assertTrue(empty.safetyConcerns.all { it.complianceStatus == ComplianceClassification.INSUFFICIENT_EVIDENCE })

        assertEquals(8, ProjectStatus.entries.size)
        assertEquals("Proposed", ProjectStatus.PROPOSED.label)
        assertEquals("Post-intervention evaluation", ProjectStatus.POST_EVALUATION.label)
    }

    @Test
    fun animalClustering_groupsNearbySightings() {
        val reports = listOf(
            AnimalCrossingReportEntity("W1", "Cattle / Livestock", "High", true, "Dusk", 17.10, 78.20, "obs1", null),
            AnimalCrossingReportEntity("W2", "Cattle / Livestock", "Moderate", false, "Dusk", 17.102, 78.201, "obs2", null),
            AnimalCrossingReportEntity("W3", "Nilgai / Deer", "High", false, "Night", 16.95, 78.10, "obs3", null)
        )
        val clusters = EcosystemSeedEngine.clusterAnimalReports(reports)
        assertEquals(2, clusters.size)
        assertEquals(2, clusters.first().reportCount)
        assertEquals(1, clusters.first().verifiedCount)
    }
}
