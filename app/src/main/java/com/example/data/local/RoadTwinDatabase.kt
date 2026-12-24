package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "simulation_runs")
data class SimulationRunEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val scenarioName: String,
    val seed: Long,
    val weather: String,
    val appliedInterventionsCsv: String,
    val baselineRisk: Double,
    val counterfactualRisk: Double,
    val delaySec: Double,
    val conflicts: Int,
    val timestampMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_policies")
data class SavedPolicyEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val scope: String,
    val budgetLakhs: Double,
    val durationWeeks: Int,
    val safetyScore: Double,
    val efficiencyScore: Double,
    val pedestrianScore: Double,
    val environmentScore: Double,
    val economicScore: Double,
    val complexityScore: Double,
    val equityScore: Double,
    val notes: String,
    val timestampMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "generated_reports")
data class GeneratedReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val format: String,
    val filePath: String,
    val sizeBytes: Long,
    val summary: String,
    val timestampMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "imported_datasets")
data class ImportedDatasetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val format: String,
    val recordCount: Int,
    val validRows: Int,
    val missingValuesCount: Int,
    val provenance: String,
    val timestampMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val action: String,
    val details: String,
    val timestampMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "twin_snapshots")
data class TwinSnapshotEntity(
    @PrimaryKey val id: String,
    val name: String,
    val bookmarkLabel: String,
    val corridorLabel: String,
    val seed: Long,
    val weatherName: String,
    val appliedInterventionsCsv: String,
    val relativeRisk: Double,
    val speedRiskIndex: Double,
    val simulatedConflicts: Int,
    val equityIndex: Double,
    val avgDelaySec: Double,
    val notes: String,
    val timestampMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "citizen_reports")
data class CitizenReportEntity(
    @PrimaryKey val id: String,
    val languageCode: String,
    val category: String,
    val originalText: String,
    val translatedEnglish: String,
    val lat: Double,
    val lon: Double,
    val photoUri: String?,
    val hasVoiceNote: Boolean,
    val status: String,
    val clusterId: String,
    val isDuplicate: Boolean,
    val timestampMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "post_intervention_records")
data class PostInterventionRecordEntity(
    @PrimaryKey val id: String,
    val interventionTitle: String,
    val corridorName: String,
    val preRisk: Double,
    val postRisk: Double,
    val predictedReductionPct: Double,
    val observedReductionPct: Double,
    val sampleDays: Int,
    val dataQualityLabel: String,
    val modelVersion: String,
    val approvedForRecalibration: Boolean,
    val timestampMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_accounts")
data class UserAccountEntity(
    @PrimaryKey val userId: String,
    val email: String,
    val displayName: String,
    val roleName: String,
    val passwordSalt: String,
    val passwordHash: String,
    val isDemoAccount: Boolean,
    val createdAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "advisory_boards")
data class AdvisoryBoardEntity(
    @PrimaryKey val id: String,
    val name: String,
    val corridorSegment: String,
    val lat: Double,
    val lon: Double,
    val boardType: String,
    val languageCode: String,
    val message: String,
    val scheduleLabel: String,
    val status: String,
    val updatedAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "animal_crossing_reports")
data class AnimalCrossingReportEntity(
    @PrimaryKey val id: String,
    val species: String,
    val severity: String,
    val verified: Boolean,
    val seasonNote: String,
    val lat: Double,
    val lon: Double,
    val description: String,
    val photoUri: String?,
    val timestampMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "infra_passports")
data class InfraPassportEntity(
    @PrimaryKey val segmentId: String,
    val name: String,
    val roadClass: String,
    val coordsText: String,
    val conditionScore: Double,
    val lastInspectionDate: String,
    val defectsCsv: String,
    val interventionsCsv: String,
    val notes: String,
    val updatedAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "gov_projects")
data class GovernmentProjectEntity(
    @PrimaryKey val id: String,
    val title: String,
    val department: String,
    val priority: String,
    val statusName: String,
    val budgetLakhs: Double,
    val targetDate: String,
    val inspectionEvidence: String,
    val approvedBy: String?,
    val linkedInterventionId: String?,
    val updatedAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_trips")
data class SavedTripEntity(
    @PrimaryKey val id: String,
    val origin: String,
    val destination: String,
    val corridorName: String,
    val distanceKm: Double,
    val advisorySummary: String,
    val savedAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_notifications")
data class AppNotificationEntity(
    @PrimaryKey val id: String,
    val title: String,
    val message: String,
    val category: String,
    val isRead: Boolean,
    val timestampMs: Long = System.currentTimeMillis()
)

@Dao
interface RoadTwinDao {
    @Query("SELECT * FROM simulation_runs ORDER BY timestampMs DESC LIMIT 30")
    fun observeSimulationRuns(): Flow<List<SimulationRunEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSimulationRun(run: SimulationRunEntity)

    @Query("SELECT * FROM saved_policies ORDER BY timestampMs DESC")
    fun observePolicies(): Flow<List<SavedPolicyEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPolicy(policy: SavedPolicyEntity)

    @Query("DELETE FROM saved_policies WHERE id = :id")
    suspend fun deletePolicy(id: String)

    @Query("SELECT * FROM generated_reports ORDER BY timestampMs DESC LIMIT 30")
    fun observeReports(): Flow<List<GeneratedReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: GeneratedReportEntity)

    @Query("SELECT * FROM imported_datasets ORDER BY timestampMs DESC")
    fun observeDatasets(): Flow<List<ImportedDatasetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDataset(dataset: ImportedDatasetEntity)

    @Query("SELECT * FROM audit_logs ORDER BY timestampMs DESC LIMIT 50")
    fun observeAuditLogs(): Flow<List<AuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: AuditLogEntity)

    @Query("DELETE FROM simulation_runs")
    suspend fun clearRuns()

    @Query("DELETE FROM audit_logs")
    suspend fun clearLogs()

    @Query("SELECT * FROM twin_snapshots ORDER BY timestampMs DESC LIMIT 40")
    fun observeTwinSnapshots(): Flow<List<TwinSnapshotEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTwinSnapshot(snap: TwinSnapshotEntity)

    @Query("DELETE FROM twin_snapshots WHERE id = :id")
    suspend fun deleteTwinSnapshot(id: String)

    @Query("SELECT * FROM citizen_reports ORDER BY timestampMs DESC LIMIT 60")
    fun observeCitizenReports(): Flow<List<CitizenReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCitizenReport(report: CitizenReportEntity)

    @Query("UPDATE citizen_reports SET status = :status WHERE id = :id")
    suspend fun updateCitizenReportStatus(id: String, status: String)

    @Query("SELECT * FROM post_intervention_records ORDER BY timestampMs DESC LIMIT 40")
    fun observePostInterventions(): Flow<List<PostInterventionRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPostIntervention(record: PostInterventionRecordEntity)

    @Query("UPDATE post_intervention_records SET approvedForRecalibration = :approved WHERE id = :id")
    suspend fun approvePostIntervention(id: String, approved: Boolean)

    // Ecosystem v3 entities
    @Query("SELECT * FROM user_accounts ORDER BY createdAtMs ASC")
    fun observeUserAccounts(): Flow<List<UserAccountEntity>>

    @Query("SELECT * FROM user_accounts WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun findUserByEmail(email: String): UserAccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserAccount(account: UserAccountEntity)

    @Query("SELECT * FROM advisory_boards ORDER BY updatedAtMs DESC")
    fun observeAdvisoryBoards(): Flow<List<AdvisoryBoardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdvisoryBoard(board: AdvisoryBoardEntity)

    @Query("UPDATE advisory_boards SET status = :status, updatedAtMs = :now WHERE id = :id")
    suspend fun updateAdvisoryBoardStatus(id: String, status: String, now: Long)

    @Query("SELECT * FROM animal_crossing_reports ORDER BY timestampMs DESC LIMIT 60")
    fun observeAnimalReports(): Flow<List<AnimalCrossingReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnimalReport(report: AnimalCrossingReportEntity)

    @Query("UPDATE animal_crossing_reports SET verified = :verified WHERE id = :id")
    suspend fun setAnimalReportVerified(id: String, verified: Boolean)

    @Query("SELECT * FROM infra_passports ORDER BY segmentId ASC")
    fun observeInfraPassports(): Flow<List<InfraPassportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInfraPassport(passport: InfraPassportEntity)

    @Query("SELECT * FROM gov_projects ORDER BY updatedAtMs DESC")
    fun observeGovProjects(): Flow<List<GovernmentProjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGovProject(project: GovernmentProjectEntity)

    @Query("UPDATE gov_projects SET statusName = :statusName, approvedBy = COALESCE(:approvedBy, approvedBy), updatedAtMs = :now WHERE id = :id")
    suspend fun updateGovProjectStatus(id: String, statusName: String, approvedBy: String?, now: Long)

    @Query("SELECT * FROM saved_trips ORDER BY savedAtMs DESC LIMIT 30")
    fun observeSavedTrips(): Flow<List<SavedTripEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedTrip(trip: SavedTripEntity)

    @Query("DELETE FROM saved_trips WHERE id = :id")
    suspend fun deleteSavedTrip(id: String)

    @Query("SELECT * FROM app_notifications ORDER BY timestampMs DESC LIMIT 40")
    fun observeNotifications(): Flow<List<AppNotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: AppNotificationEntity)

    @Query("UPDATE app_notifications SET isRead = 1")
    suspend fun markAllNotificationsRead()
}

@Database(
    entities = [
        SimulationRunEntity::class,
        SavedPolicyEntity::class,
        GeneratedReportEntity::class,
        ImportedDatasetEntity::class,
        AuditLogEntity::class,
        TwinSnapshotEntity::class,
        CitizenReportEntity::class,
        PostInterventionRecordEntity::class,
        UserAccountEntity::class,
        AdvisoryBoardEntity::class,
        AnimalCrossingReportEntity::class,
        InfraPassportEntity::class,
        GovernmentProjectEntity::class,
        SavedTripEntity::class,
        AppNotificationEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class RoadTwinDatabase : RoomDatabase() {
    abstract fun dao(): RoadTwinDao

    companion object {
        @Volatile
        private var INSTANCE: RoadTwinDatabase? = null

        fun getInstance(context: Context): RoadTwinDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RoadTwinDatabase::class.java,
                    "roadtwin_x_local.db"
                ).fallbackToDestructiveMigration(true).build().also { INSTANCE = it }
            }
        }
    }
}

class RoadTwinRepository(private val dao: RoadTwinDao) {
    val simulationRuns: Flow<List<SimulationRunEntity>> = dao.observeSimulationRuns()
    val savedPolicies: Flow<List<SavedPolicyEntity>> = dao.observePolicies()
    val generatedReports: Flow<List<GeneratedReportEntity>> = dao.observeReports()
    val importedDatasets: Flow<List<ImportedDatasetEntity>> = dao.observeDatasets()
    val auditLogs: Flow<List<AuditLogEntity>> = dao.observeAuditLogs()
    val twinSnapshots: Flow<List<TwinSnapshotEntity>> = dao.observeTwinSnapshots()
    val citizenReports: Flow<List<CitizenReportEntity>> = dao.observeCitizenReports()
    val postInterventions: Flow<List<PostInterventionRecordEntity>> = dao.observePostInterventions()

    val userAccounts: Flow<List<UserAccountEntity>> = dao.observeUserAccounts()
    val advisoryBoards: Flow<List<AdvisoryBoardEntity>> = dao.observeAdvisoryBoards()
    val animalReports: Flow<List<AnimalCrossingReportEntity>> = dao.observeAnimalReports()
    val infraPassports: Flow<List<InfraPassportEntity>> = dao.observeInfraPassports()
    val govProjects: Flow<List<GovernmentProjectEntity>> = dao.observeGovProjects()
    val savedTrips: Flow<List<SavedTripEntity>> = dao.observeSavedTrips()
    val notifications: Flow<List<AppNotificationEntity>> = dao.observeNotifications()

    suspend fun findUserByEmail(email: String): UserAccountEntity? = dao.findUserByEmail(email)
    suspend fun insertUserAccount(account: UserAccountEntity) = dao.insertUserAccount(account)

    suspend fun recordSimulation(run: SimulationRunEntity) {
        dao.insertSimulationRun(run)
        dao.insertAuditLog(AuditLogEntity(action = "SIMULATION_RUN", details = "${run.scenarioName} (seed=${run.seed}, risk=${"%.1f".format(run.counterfactualRisk)})"))
    }

    suspend fun savePolicy(policy: SavedPolicyEntity) {
        dao.insertPolicy(policy)
        dao.insertAuditLog(AuditLogEntity(action = "POLICY_SAVED", details = "${policy.name} (₹${"%.1f".format(policy.budgetLakhs)}L)"))
    }

    suspend fun deletePolicy(id: String) = dao.deletePolicy(id)

    suspend fun recordReport(report: GeneratedReportEntity) {
        dao.insertReport(report)
        dao.insertAuditLog(AuditLogEntity(action = "REPORT_EXPORTED", details = "${report.format}: ${report.title}"))
    }

    suspend fun recordDatasetImport(dataset: ImportedDatasetEntity) {
        dao.insertDataset(dataset)
        dao.insertAuditLog(AuditLogEntity(action = "DATASET_IMPORTED", details = "${dataset.name} (${dataset.validRows}/${dataset.recordCount} valid)"))
    }

    suspend fun saveTwinSnapshot(snap: TwinSnapshotEntity) {
        dao.insertTwinSnapshot(snap)
        dao.insertAuditLog(AuditLogEntity(action = "SNAPSHOT_SAVED", details = "${snap.name} (seed=${snap.seed})"))
    }

    suspend fun deleteTwinSnapshot(id: String) = dao.deleteTwinSnapshot(id)

    suspend fun submitCitizenReport(report: CitizenReportEntity) {
        dao.insertCitizenReport(report)
        dao.insertAuditLog(AuditLogEntity(action = "CITIZEN_REPORT", details = "${report.languageCode.uppercase()} ${report.category} (${report.clusterId})"))
    }

    suspend fun updateCitizenReportStatus(id: String, status: String) {
        dao.updateCitizenReportStatus(id, status)
        dao.insertAuditLog(AuditLogEntity(action = "REPORT_STATUS", details = "$id → $status"))
    }

    suspend fun savePostIntervention(record: PostInterventionRecordEntity) {
        dao.insertPostIntervention(record)
        dao.insertAuditLog(AuditLogEntity(action = "POST_EVAL_SAVED", details = "${record.interventionTitle} (obs=${"%.1f".format(record.observedReductionPct)}%)"))
    }

    suspend fun approvePostIntervention(id: String, approved: Boolean) {
        dao.approvePostIntervention(id, approved)
        dao.insertAuditLog(AuditLogEntity(action = "RECALIBRATION_GATE", details = "$id approved=$approved"))
    }

    suspend fun upsertAdvisoryBoard(board: AdvisoryBoardEntity) {
        dao.insertAdvisoryBoard(board)
        dao.insertAuditLog(AuditLogEntity(action = "ADVISORY_BOARD", details = "${board.name} [${board.status}]"))
    }

    suspend fun updateAdvisoryBoardStatus(id: String, status: String) {
        dao.updateAdvisoryBoardStatus(id, status, System.currentTimeMillis())
        dao.insertAuditLog(AuditLogEntity(action = "BOARD_STATUS", details = "$id → $status"))
    }

    suspend fun submitAnimalReport(report: AnimalCrossingReportEntity) {
        dao.insertAnimalReport(report)
        dao.insertAuditLog(AuditLogEntity(action = "WILDLIFE_REPORT", details = "${report.species} (verified=${report.verified})"))
    }

    suspend fun setAnimalReportVerified(id: String, verified: Boolean) {
        dao.setAnimalReportVerified(id, verified)
        dao.insertAuditLog(AuditLogEntity(action = "WILDLIFE_VERIFY", details = "$id verified=$verified"))
    }

    suspend fun upsertInfraPassport(passport: InfraPassportEntity) {
        dao.insertInfraPassport(passport)
        dao.insertAuditLog(AuditLogEntity(action = "PASSPORT_UPDATED", details = "${passport.segmentId} (${passport.name})"))
    }

    suspend fun upsertGovProject(project: GovernmentProjectEntity) {
        dao.insertGovProject(project)
        dao.insertAuditLog(AuditLogEntity(action = "GOV_PROJECT", details = "${project.title} [${project.statusName}]"))
    }

    suspend fun updateGovProjectStatus(id: String, statusName: String, approvedBy: String?) {
        dao.updateGovProjectStatus(id, statusName, approvedBy, System.currentTimeMillis())
        dao.insertAuditLog(AuditLogEntity(action = "PROJECT_STAGE", details = "$id → $statusName"))
    }

    suspend fun saveTrip(trip: SavedTripEntity) = dao.insertSavedTrip(trip)
    suspend fun deleteTrip(id: String) = dao.deleteSavedTrip(id)

    suspend fun postNotification(n: AppNotificationEntity) = dao.insertNotification(n)
    suspend fun markAllNotificationsRead() = dao.markAllNotificationsRead()

    suspend fun logAction(action: String, details: String) {
        dao.insertAuditLog(AuditLogEntity(action = action, details = details))
    }

    suspend fun clearHistory() {
        dao.clearRuns()
        dao.clearLogs()
    }
}
