package com.example.data.remote

import com.example.domain.BrokerPartnerConfig
import com.example.domain.BrokerPartnerDefaults
import com.example.domain.BrokerReferralValidator
import com.example.domain.DeterministicSmcEngine
import com.example.domain.FirestoreBrokerConfigDoc
import com.example.domain.IbCommissionModel
import com.example.domain.MetaTraderAccountMode
import com.example.domain.MetaTraderConnectionDoc
import com.example.domain.MetaTraderPlatform
import com.example.domain.PartnerLifecycleState
import com.example.domain.ReferralValidationResult
import com.example.domain.SuperAdminRegistry
import com.example.domain.TradeDirection
import com.example.domain.TradeJournalEntryDoc
import com.example.domain.TradeOutcome
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class TradingEcosystemRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Google authentication required to access trading records.")
    }

    private fun isVerifiedAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return user.isEmailVerified && SuperAdminRegistry.isDesignatedEmail(user.email)
    }

    fun currentUtcDateString(nowMillis: Long = System.currentTimeMillis()): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return formatter.format(Date(nowMillis))
    }

    // --- 1. CLOUD-SYNCED BROKER IB CONFIGS (FOR FLOATING PARTNER WIDGET & DIRECTORY) ---

    fun observePublishedBrokerConfigs(): Flow<List<BrokerPartnerConfig>> = flow {
        requireUserId()
        emitAll(
            db.collection("broker_configs")
                .snapshots()
                .map { snapshot ->
                    val docs = snapshot.toObjects(
                        FirestoreBrokerConfigDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                    docs.mapNotNull { doc -> mapCloudBrokerDoc(doc) }
                }
        )
    }

    private fun mapCloudBrokerDoc(doc: FirestoreBrokerConfigDoc): BrokerPartnerConfig? {
        val id = doc.id.trim()
        val name = doc.brokerName.trim()
        if (id.isBlank() || name.isBlank()) return null

        val defaults = BrokerPartnerDefaults.defaultCatalog().firstOrNull { it.brokerId == id }
        val allowedHosts = doc.allowedHostsCsv.split(",")
            .map { it.trim() }.filter { it.isNotBlank() }
            .ifEmpty { defaults?.allowedHosts ?: emptyList() }
        val platforms = doc.platformsCsv.split(",")
            .map { it.trim() }.filter { it.isNotBlank() }
            .ifEmpty { defaults?.platforms ?: listOf("MetaTrader 4", "MetaTrader 5") }
        val markets = doc.marketsCsv.split(",")
            .map { it.trim() }.filter { it.isNotBlank() }
            .ifEmpty { defaults?.supportedMarkets ?: listOf("Forex", "Metals", "Indices") }

        val validUrl = if (doc.referralUrl.isNotBlank() && allowedHosts.isNotEmpty()) {
            when (val res = BrokerReferralValidator.validateBrokerReferralLink(doc.referralUrl, allowedHosts, name)) {
                is ReferralValidationResult.Valid -> res
                is ReferralValidationResult.Invalid -> null
            }
        } else {
            null
        }

        val lifecycle = PartnerLifecycleState.entries.firstOrNull { it.name == doc.lifecycleState }
            ?: PartnerLifecycleState.DRAFT
        val commission = IbCommissionModel.entries.firstOrNull { it.name == doc.commissionModel }
            ?: (defaults?.commissionModel ?: IbCommissionModel.REVENUE_SHARE)

        return BrokerPartnerConfig(
            brokerId = id,
            brokerName = name,
            legalEntity = doc.legalEntity.ifBlank { defaults?.legalEntity ?: "$name Entity" },
            officialWebsite = doc.officialWebsite.ifBlank { defaults?.officialWebsite ?: "https://deriv.com" },
            legalDisclosure = doc.legalDisclosure.ifBlank { defaults?.legalDisclosure.orEmpty() },
            platforms = platforms,
            supportedMarkets = markets,
            supportedJurisdictions = defaults?.supportedJurisdictions ?: listOf("Entity-Dependent"),
            accountTypes = defaults?.accountTypes ?: listOf("Standard", "Raw"),
            allowedHosts = allowedHosts,
            minPlatformEquityUsd = DeterministicSmcEngine.MIN_ACCOUNT_EQUITY_USD,
            commissionModel = commission,
            ibPartnerId = doc.ibPartnerId,
            verificationEvidence = defaults?.verificationEvidence ?: "Cloud verified partner config",
            lifecycleState = lifecycle,
            isPublishedInDirectory = doc.publishedInDirectory,
            referralUrl = validUrl?.normalizedUrl ?: doc.referralUrl.takeIf { it.startsWith("https://") }.orEmpty(),
            extractedIbCode = validUrl?.extractedIbCode ?: doc.extractedIbCode.takeIf { it.isNotBlank() },
            lastUpdatedMillis = doc.updatedAt?.toDate()?.time,
            isServerVerified = true,
            isCustomBroker = doc.customBroker
        )
    }

    suspend fun publishBrokerConfigAsAdmin(config: BrokerPartnerConfig): Result<Unit> {
        if (!isVerifiedAdmin()) {
            return Result.failure(SecurityException("Only designated verified Super Admins can publish broker configs to Firestore."))
        }
        val adminUid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Missing Admin UID"))
        val docPath = "broker_configs/${config.brokerId}"
        return try {
            val payload = mapOf(
                "brokerName" to config.brokerName.trim().take(80),
                "legalEntity" to config.legalEntity.trim().take(140),
                "officialWebsite" to config.officialWebsite.trim().take(240),
                "referralUrl" to config.referralUrl.trim().take(512),
                "ibPartnerId" to config.ibPartnerId.trim().take(80),
                "commissionModel" to config.commissionModel.name,
                "lifecycleState" to config.lifecycleState.name,
                "publishedInDirectory" to config.isPublishedInDirectory,
                "legalDisclosure" to config.legalDisclosure.trim().take(600),
                "platformsCsv" to config.platforms.joinToString(", ").take(300),
                "marketsCsv" to config.supportedMarkets.joinToString(", ").take(400),
                "allowedHostsCsv" to config.allowedHosts.joinToString(", ").take(400),
                "extractedIbCode" to config.extractedIbCode.orEmpty().take(80),
                "customBroker" to config.isCustomBroker,
                "updatedByUid" to adminUid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("broker_configs").document(config.brokerId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    // --- 2. METATRADER 4 & 5 CONNECTIONS ---

    fun observeMtConnections(userId: String): Flow<List<MetaTraderConnectionDoc>> = flow {
        val activeUid = requireUserId()
        check(activeUid == userId) { "Refusing cross-user MetaTrader stream." }
        emitAll(
            db.collection("users")
                .document(userId)
                .collection("mt_connections")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .limit(20)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        MetaTraderConnectionDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
        )
    }

    suspend fun saveMtConnection(
        userId: String,
        platform: MetaTraderPlatform,
        brokerId: String,
        brokerName: String,
        serverName: String,
        accountLogin: String,
        accountMode: MetaTraderAccountMode,
        equityUsd: Double
    ): Result<String> {
        val cleanLogin = accountLogin.trim()
        if (!cleanLogin.matches(Regex("^[a-zA-Z0-9_\\-]{3,32}$"))) {
            return Result.failure(IllegalArgumentException("Enter a valid MT4/MT5 Account Login ID (3–32 alphanumeric characters)."))
        }
        val cleanServer = serverName.trim()
        if (cleanServer.length !in 2..100) {
            return Result.failure(IllegalArgumentException("Enter a valid Broker Server Name (e.g., Deriv-Demo or Exness-MT5Real)."))
        }
        if (equityUsd < DeterministicSmcEngine.MIN_ACCOUNT_EQUITY_USD) {
            return Result.failure(IllegalArgumentException("Minimum Account Equity for MetaTrader onboarding is $20.00."))
        }
        val cleanBrokerId = brokerId.trim().ifBlank { "deriv" }.take(64)
        val cleanBrokerName = brokerName.trim().ifBlank { "Deriv" }.take(80)

        return try {
            val activeUid = requireUserId()
            check(activeUid == userId) { "User mismatch on MetaTrader connection save." }

            val colRef = db.collection("users").document(userId).collection("mt_connections")
            // Deactivate any previously active connection gracefully while preserving createdAt
            val existingSnap = colRef.whereEqualTo("activeConnection", true).get().await()
            existingSnap.documents.forEach { oldDoc ->
                oldDoc.reference.update(
                    mapOf(
                        "activeConnection" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val docRef = colRef.document()
            docRef.set(
                mapOf(
                    "userId" to userId,
                    "platform" to platform.code,
                    "brokerId" to cleanBrokerId,
                    "brokerName" to cleanBrokerName,
                    "serverName" to cleanServer,
                    "accountLogin" to cleanLogin,
                    "accountMode" to accountMode.code,
                    "equityUsd" to equityUsd,
                    "activeConnection" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$userId/mt_connections")
            Result.failure(e)
        }
    }

    suspend fun setActiveMtConnection(userId: String, connectionId: String): Result<Unit> {
        return try {
            val activeUid = requireUserId()
            check(activeUid == userId) { "User mismatch on MetaTrader switch." }
            val colRef = db.collection("users").document(userId).collection("mt_connections")
            val allDocs = colRef.get().await()
            allDocs.documents.forEach { doc ->
                val shouldBeActive = doc.id == connectionId
                val currentActive = doc.getBoolean("activeConnection") ?: false
                if (currentActive != shouldBeActive) {
                    doc.reference.update(
                        mapOf(
                            "activeConnection" to shouldBeActive,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$userId/mt_connections/$connectionId")
            Result.failure(e)
        }
    }

    suspend fun deleteMtConnection(userId: String, connectionId: String): Result<Unit> {
        return try {
            val activeUid = requireUserId()
            check(activeUid == userId) { "User mismatch on MetaTrader delete." }
            db.collection("users").document(userId)
                .collection("mt_connections").document(connectionId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/$userId/mt_connections/$connectionId")
            Result.failure(e)
        }
    }

    // --- 3. TRADE JOURNAL & WIN/LOSS CALENDAR RECORDS ---

    fun observeTradeJournal(userId: String): Flow<List<TradeJournalEntryDoc>> = flow {
        val activeUid = requireUserId()
        check(activeUid == userId) { "Refusing cross-user trade journal stream." }
        emitAll(
            db.collection("users")
                .document(userId)
                .collection("trade_journal")
                .orderBy("tradeDateUtc", Query.Direction.DESCENDING)
                .limit(200)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        TradeJournalEntryDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(
                        compareByDescending<TradeJournalEntryDoc> { it.tradeDateUtc }
                            .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                    )
                }
        )
    }

    suspend fun createTradeJournalEntry(
        userId: String,
        pair: String,
        direction: TradeDirection,
        platformType: String,
        brokerId: String,
        outcome: TradeOutcome,
        entryPrice: Double,
        stopLoss: Double,
        takeProfit: Double,
        lotSize: Double,
        pnlUsd: Double,
        realizedR: Double,
        tradeDateUtc: String,
        notes: String
    ): Result<String> {
        val cleanPair = pair.trim().uppercase(Locale.US).take(24)
        if (cleanPair.length < 2) {
            return Result.failure(IllegalArgumentException("Enter a valid instrument/pair symbol."))
        }
        if (entryPrice <= 0.0) {
            return Result.failure(IllegalArgumentException("Entry price must be greater than zero."))
        }
        val cleanDate = tradeDateUtc.trim().ifBlank { currentUtcDateString() }
        if (!cleanDate.matches(Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$"))) {
            return Result.failure(IllegalArgumentException("Date must follow YYYY-MM-DD format."))
        }
        val safePlatform = when (platformType.trim().uppercase(Locale.US)) {
            "MT4" -> "MT4"
            "MT5" -> "MT5"
            else -> "OTHER"
        }

        return try {
            val activeUid = requireUserId()
            check(activeUid == userId) { "User mismatch creating trade journal entry." }

            val docRef = db.collection("users").document(userId).collection("trade_journal").document()
            docRef.set(
                mapOf(
                    "userId" to userId,
                    "pair" to cleanPair,
                    "direction" to direction.code,
                    "platformType" to safePlatform,
                    "brokerId" to brokerId.trim().ifBlank { "deriv" }.take(64),
                    "outcome" to outcome.code,
                    "entryPrice" to entryPrice,
                    "stopLoss" to stopLoss.coerceAtLeast(0.0),
                    "takeProfit" to takeProfit.coerceAtLeast(0.0),
                    "lotSize" to lotSize.coerceIn(0.0, 10000.0),
                    "pnlUsd" to pnlUsd.coerceIn(-10000000.0, 10000000.0),
                    "realizedR" to realizedR.coerceIn(-100.0, 1000.0),
                    "tradeDateUtc" to cleanDate,
                    "notes" to notes.trim().take(500),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "users/$userId/trade_journal")
            Result.failure(e)
        }
    }

    suspend fun updateTradeJournalOutcome(
        userId: String,
        entryId: String,
        outcome: TradeOutcome,
        pnlUsd: Double,
        realizedR: Double,
        notes: String? = null
    ): Result<Unit> {
        val docPath = "users/$userId/trade_journal/$entryId"
        return try {
            val activeUid = requireUserId()
            check(activeUid == userId) { "User mismatch updating trade journal entry." }
            val updateMap = mutableMapOf<String, Any>(
                "outcome" to outcome.code,
                "pnlUsd" to pnlUsd.coerceIn(-10000000.0, 10000000.0),
                "realizedR" to realizedR.coerceIn(-100.0, 1000.0),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (notes != null) {
                updateMap["notes"] = notes.trim().take(500)
            }
            db.collection("users").document(userId)
                .collection("trade_journal").document(entryId)
                .update(updateMap)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteTradeJournalEntry(userId: String, entryId: String): Result<Unit> {
        val docPath = "users/$userId/trade_journal/$entryId"
        return try {
            val activeUid = requireUserId()
            check(activeUid == userId) { "User mismatch deleting trade journal entry." }
            db.collection("users").document(userId)
                .collection("trade_journal").document(entryId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
