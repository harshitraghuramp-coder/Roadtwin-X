package com.example.domain.engine

import com.example.data.model.AuditDocumentResult
import com.example.data.model.AuditEvidenceItem
import com.example.data.model.ComplianceClassification
import com.example.data.model.RiskSeverity

/**
 * Performs grounded keyword-and-evidence extraction over uploaded infrastructure
 * reports, DPRs, and inspection notes, classifying each safety domain into one of
 * four explicit compliance review categories without fabricating regulations.
 */
object DocumentAuditEngine {

    private data class Rule(
        val topic: String,
        val keywords: List<String>,
        val positiveWords: List<String>,
        val issueWords: List<String>,
        val severity: RiskSeverity,
        val findingTemplate: String,
        val followUp: String
    )

    private val rules = listOf(
        Rule(
            topic = "Pedestrian Crossings & Accessibility",
            keywords = listOf("crossing", "zebra", "footpath", "pedestrian", "tactile", "ramp"),
            positiveWords = listOf("installed", "compliant", "adequate", "clear", "intact", "present"),
            issueWords = listOf("missing", "faded", "no tactile", "blocked", "damaged", "absent", "forces"),
            severity = RiskSeverity.HIGH,
            findingTemplate = "Document references pedestrian facility conditions requiring clearance & tactile review.",
            followUp = "Conduct physical pedestrian ramp, zebra visibility & sightline inspection."
        ),
        Rule(
            topic = "Street Lighting & Visibility",
            keywords = listOf("lighting", "lux", "luminaire", "dark", "visibility", "fog", "glare"),
            positiveWords = listOf("adequate", "working", "operational", "compliant", "verified"),
            issueWords = listOf("absent", "dark", "missing", "insufficient", "outage", "low", "glare"),
            severity = RiskSeverity.HIGH,
            findingTemplate = "Visibility or illumination details noted in corridor documentation.",
            followUp = "Run nighttime lux meter sweep across merge tapers and crossing aprons."
        ),
        Rule(
            topic = "Drainage & Wet Surface",
            keywords = listOf("drain", "drainage", "monsoon", "water", "pond", "skid", "flood"),
            positiveWords = listOf("clear", "cleared", "functional", "adequate", "good"),
            issueWords = listOf("blocked", "ponding", "flood", "skid", "silted", "broken", "overflow"),
            severity = RiskSeverity.CRITICAL,
            findingTemplate = "Stormwater drainage or hydroplaning exposure cited.",
            followUp = "Inspect grating capacity and carriageway cross-slope prior to monsoon."
        ),
        Rule(
            topic = "Junction & Signal Geometry",
            keywords = listOf("signal", "junction", "cycle", "phase", "flyover", "geometry", "turn", "merge"),
            positiveWords = listOf("recessed", "channelized", "compliant", "signalized", "standard"),
            issueWords = listOf("unrecessed", "blind", "sharp", "conflict", "missing", "unsafe"),
            severity = RiskSeverity.MODERATE,
            findingTemplate = "Signal phasing or junction geometry parameters identified.",
            followUp = "Import junction geometry into Digital Twin Studio for counterfactual review."
        ),
        Rule(
            topic = "Road Surface & Maintenance",
            keywords = listOf("asphalt", "pothole", "surface", "resurface", "crack", "maintenance", "marking"),
            positiveWords = listOf("resurfaced", "repaired", "smooth", "intact", "maintained"),
            issueWords = listOf("pothole", "potholed", "crack", "missing", "faded", "unpaved", "wear"),
            severity = RiskSeverity.MODERATE,
            findingTemplate = "Pavement surface condition or maintenance item cited.",
            followUp = "Schedule skid-resistance friction testing on high-deceleration approaches."
        ),
        Rule(
            topic = "Traffic Volume & Transit",
            keywords = listOf("volume", "traffic", "bus", "metro", "congestion", "queue", "pcu", "tractor"),
            positiveWords = listOf("separated", "dedicated", "recessed", "bay present"),
            issueWords = listOf("unrecessed", "live fast", "overtaking", "slow", "conflict"),
            severity = RiskSeverity.LOW,
            findingTemplate = "Operational demand and mixed rural/transit interchange details found.",
            followUp = "Verify vehicle composition counts during peak village & market hours."
        )
    )

    fun auditText(fileName: String, fileSizeBytes: Long, rawText: String): AuditDocumentResult {
        val cleaned = rawText.trim()
        if (cleaned.length < 30) {
            return AuditDocumentResult(
                fileName = fileName,
                fileSizeBytes = fileSizeBytes,
                summary = "Insufficient readable text extracted from '$fileName' (${fileSizeBytes} bytes). Upload searchable text or run Gemini AI review.",
                safetyConcerns = rules.map { r ->
                    AuditEvidenceItem(
                        topic = r.topic,
                        severity = RiskSeverity.MODERATE,
                        finding = "No readable evidence supplied for compliance check.",
                        pageRef = "N/A",
                        complianceStatus = ComplianceClassification.INSUFFICIENT_EVIDENCE
                    )
                },
                missingInformation = rules.map { "${it.topic} (insufficient readable content)" },
                followUpActions = listOf("Upload a text-searchable DPR, PDF, TXT, CSV, or JSON audit document."),
                extractedSectionsCount = 0,
                usedGeminiAi = false,
                evidenceWarning = "Not enough readable evidence in the file to support automated compliance conclusions."
            )
        }

        val lines = cleaned.lines().filter { it.isNotBlank() }
        val lowerLines = lines.map { it.lowercase() }
        val findings = mutableListOf<AuditEvidenceItem>()
        val missing = mutableListOf<String>()
        val actions = mutableListOf<String>()

        for (rule in rules) {
            val matchIdx = lowerLines.indexOfFirst { line -> rule.keywords.any { kw -> kw in line } }
            if (matchIdx >= 0) {
                val approxPage = (matchIdx / 28) + 1
                val lineLower = lowerLines[matchIdx]
                val snippet = lines[matchIdx].take(140)
                val classification = when {
                    rule.issueWords.any { it in lineLower } -> ComplianceClassification.POTENTIAL_ISSUE
                    rule.positiveWords.any { it in lineLower } -> ComplianceClassification.SUPPORTS_COMPLIANCE
                    else -> ComplianceClassification.INSUFFICIENT_EVIDENCE
                }
                findings.add(
                    AuditEvidenceItem(
                        topic = rule.topic,
                        severity = if (classification == ComplianceClassification.SUPPORTS_COMPLIANCE) RiskSeverity.LOW else rule.severity,
                        finding = "${rule.findingTemplate} Evidence: \"$snippet\"",
                        pageRef = "Approx. p.$approxPage / Line ${matchIdx + 1}",
                        complianceStatus = classification
                    )
                )
                if (classification != ComplianceClassification.SUPPORTS_COMPLIANCE) {
                    actions.add(rule.followUp)
                }
            } else {
                missing.add("${rule.topic} (no matching evidence found)")
                findings.add(
                    AuditEvidenceItem(
                        topic = rule.topic,
                        severity = RiskSeverity.LOW,
                        finding = "Topic not referenced in uploaded document; mark N/A or attach inspection record.",
                        pageRef = "Not found",
                        complianceStatus = ComplianceClassification.INSUFFICIENT_EVIDENCE
                    )
                )
            }
        }

        val issueCount = findings.count { it.complianceStatus == ComplianceClassification.POTENTIAL_ISSUE }
        val compliantCount = findings.count { it.complianceStatus == ComplianceClassification.SUPPORTS_COMPLIANCE }
        val insuffCount = findings.count { it.complianceStatus == ComplianceClassification.INSUFFICIENT_EVIDENCE }

        val summary = "Grounded compliance scan of '$fileName' (${lines.size} lines): $compliantCount supported, $issueCount potential issue(s) requiring review, $insuffCount insufficient evidence. Does not invent IRC/MoRTH legal citations."

        return AuditDocumentResult(
            fileName = fileName,
            fileSizeBytes = fileSizeBytes,
            summary = summary,
            safetyConcerns = findings,
            missingInformation = missing,
            followUpActions = actions.ifEmpty { listOf("Proceed to qualified engineer field verification.") },
            extractedSectionsCount = issueCount + compliantCount,
            usedGeminiAi = false,
            evidenceWarning = if (missing.size >= 4) "Several core safety domains were absent from this document; conclusions remain partial." else null
        )
    }

    fun sampleAuditDocument(): String = """
        NH-44 Rural Highway Stretch Field Inspection Note (Synthetic Demo Audit)
        Section 1 - Kothur Village Approach (RH-01):
        Missing village gateway speed transition markings dropping traffic from 80 km/h to 50 km/h.
        School-zone pedestrian crossing zebra stripes are faded with no tactile ramp or amber warning beacons.

        Section 2 - Shadnagar Highway Bus Stop (RH-03):
        Unrecessed bus bay forces commuters onto live fast lanes next to overtaking trucks.
        Blocked stormwater drainage inlet along east shoulder causes monsoon ponding and wet-skid hazard.

        Section 3 - Balanagar Agri Access (RH-04):
        Nighttime solar street lighting lux is absent where slow tractors and cyclists merge onto the highway.
        Potholed unpaved shoulder forces cyclists into main carriageway; rumble strips missing.
    """.trimIndent()
}
