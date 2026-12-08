package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.remote.TradingEcosystemRepository
import com.example.domain.BrokerPartnerConfig
import com.example.domain.BrokerPartnerDefaults
import com.example.domain.DayJournalSummary
import com.example.domain.JournalScoreboardStats
import com.example.domain.MetaTraderAccountMode
import com.example.domain.MetaTraderConnectionDoc
import com.example.domain.MetaTraderPlatform
import com.example.domain.PartnerLifecycleState
import com.example.domain.TradeDirection
import com.example.domain.TradeJournalEntryDoc
import com.example.domain.TradeOutcome
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EcosystemActionFeedback(
    val busy: Boolean = false,
    val statusMessage: String? = null,
    val errorMessage: String? = null
)

class TradingEcosystemViewModel(
    private val repository: TradingEcosystemRepository,
    private val currentUserId: String
) : ViewModel() {

    private companion object {
        const val TAG = "TradingEcoViewModel"
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }

    private val _feedback = MutableStateFlow(EcosystemActionFeedback())
    val feedback: StateFlow<EcosystemActionFeedback> = _feedback.asStateFlow()

    val cloudBrokers: StateFlow<List<BrokerPartnerConfig>> = repository.observePublishedBrokerConfigs()
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing cloud broker_configs", firestoreError ?: error)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val mtConnections: StateFlow<List<MetaTraderConnectionDoc>> = repository.observeMtConnections(currentUserId)
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing mt_connections", firestoreError ?: error)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val activeMtConnection: StateFlow<MetaTraderConnectionDoc?> = mtConnections
        .map { list -> list.firstOrNull { it.activeConnection } ?: list.firstOrNull() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = null
        )

    val journalEntries: StateFlow<List<TradeJournalEntryDoc>> = repository.observeTradeJournal(currentUserId)
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing trade_journal", firestoreError ?: error)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val scoreboard: StateFlow<JournalScoreboardStats> = journalEntries
        .map { JournalScoreboardStats.fromEntries(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = JournalScoreboardStats()
        )

    val calendarSummaryByDate: StateFlow<Map<String, DayJournalSummary>> = journalEntries
        .map { JournalScoreboardStats.aggregateByDate(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyMap()
        )

    fun currentUtcDate(): String = repository.currentUtcDateString()

    fun mergeCatalogBrokers(
        localBrokers: List<BrokerPartnerConfig>,
        cloudBrokers: List<BrokerPartnerConfig>
    ): List<BrokerPartnerConfig> {
        val baseCatalog = BrokerPartnerDefaults.defaultCatalog()
        val baseIds = baseCatalog.map { it.brokerId }.toSet()
        val localById = localBrokers.associateBy { it.brokerId }
        val cloudById = cloudBrokers.associateBy { it.brokerId }

        val coreMerged = baseCatalog.map { core ->
            cloudById[core.brokerId] ?: localById[core.brokerId] ?: core
        }
        val extraLocal = localBrokers.filter { it.brokerId !in baseIds }.map { local ->
            cloudById[local.brokerId] ?: local
        }
        val extraCloud = cloudBrokers.filter { cloud ->
            cloud.brokerId !in baseIds && localBrokers.none { it.brokerId == cloud.brokerId }
        }
        return coreMerged + extraLocal + extraCloud
    }

    fun filterConfiguredAdvertisingBrokers(allBrokers: List<BrokerPartnerConfig>): List<BrokerPartnerConfig> {
        return allBrokers.filter { broker ->
            broker.isPublishedInDirectory &&
                broker.referralUrl.startsWith("https://") &&
                broker.lifecycleState != PartnerLifecycleState.SUSPENDED &&
                broker.lifecycleState != PartnerLifecycleState.EXPIRED &&
                broker.lifecycleState != PartnerLifecycleState.ARCHIVED
        }
    }

    fun filterMetaTraderOnboardingBrokers(allBrokers: List<BrokerPartnerConfig>): List<BrokerPartnerConfig> {
        val defaults = BrokerPartnerDefaults.defaultCatalog()
        val byId = allBrokers.associateBy { it.brokerId }
        val coreWithDerivFirst = defaults.map { fallback ->
            byId[fallback.brokerId] ?: fallback
        }
        val customActive = allBrokers.filter { broker ->
            defaults.none { it.brokerId == broker.brokerId } &&
                broker.lifecycleState != PartnerLifecycleState.ARCHIVED
        }
        return coreWithDerivFirst + customActive
    }

    fun publishBrokerConfigAsAdmin(config: BrokerPartnerConfig) {
        viewModelScope.launch {
            repository.publishBrokerConfigAsAdmin(config)
                .onFailure { err ->
                    Log.w(TAG, "Cloud broker publish skipped/failed: ${err.message}")
                }
        }
    }

    fun saveMtConnection(
        platform: MetaTraderPlatform,
        brokerId: String,
        brokerName: String,
        serverName: String,
        accountLogin: String,
        accountMode: MetaTraderAccountMode,
        equityUsd: Double,
        onSaved: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _feedback.update { it.copy(busy = true, errorMessage = null, statusMessage = null) }
            repository.saveMtConnection(
                userId = currentUserId,
                platform = platform,
                brokerId = brokerId,
                brokerName = brokerName,
                serverName = serverName,
                accountLogin = accountLogin,
                accountMode = accountMode,
                equityUsd = equityUsd
            ).fold(
                onSuccess = {
                    _feedback.update {
                        it.copy(
                            busy = false,
                            statusMessage = "${platform.code} account ($accountLogin on $serverName) connected & saved."
                        )
                    }
                    onSaved()
                },
                onFailure = { err ->
                    _feedback.update {
                        it.copy(busy = false, errorMessage = err.localizedMessage ?: "Failed to link MetaTrader account.")
                    }
                }
            )
        }
    }

    fun setActiveMtConnection(connectionId: String) {
        viewModelScope.launch {
            _feedback.update { it.copy(busy = true, errorMessage = null, statusMessage = null) }
            repository.setActiveMtConnection(currentUserId, connectionId).fold(
                onSuccess = {
                    _feedback.update { it.copy(busy = false, statusMessage = "Active MetaTrader terminal switched.") }
                },
                onFailure = { err ->
                    _feedback.update {
                        it.copy(busy = false, errorMessage = err.localizedMessage ?: "Failed to switch active terminal.")
                    }
                }
            )
        }
    }

    fun deleteMtConnection(connectionId: String) {
        viewModelScope.launch {
            _feedback.update { it.copy(busy = true, errorMessage = null, statusMessage = null) }
            repository.deleteMtConnection(currentUserId, connectionId).fold(
                onSuccess = {
                    _feedback.update { it.copy(busy = false, statusMessage = "Removed MetaTrader profile.") }
                },
                onFailure = { err ->
                    _feedback.update {
                        it.copy(busy = false, errorMessage = err.localizedMessage ?: "Failed to remove MetaTrader profile.")
                    }
                }
            )
        }
    }

    fun logTradeJournalEntry(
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
        notes: String,
        onSaved: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _feedback.update { it.copy(busy = true, errorMessage = null, statusMessage = null) }
            repository.createTradeJournalEntry(
                userId = currentUserId,
                pair = pair,
                direction = direction,
                platformType = platformType,
                brokerId = brokerId,
                outcome = outcome,
                entryPrice = entryPrice,
                stopLoss = stopLoss,
                takeProfit = takeProfit,
                lotSize = lotSize,
                pnlUsd = pnlUsd,
                realizedR = realizedR,
                tradeDateUtc = tradeDateUtc,
                notes = notes
            ).fold(
                onSuccess = {
                    _feedback.update {
                        it.copy(
                            busy = false,
                            statusMessage = "Logged $pair ${direction.code} (${outcome.label}) to Trade Journal ($tradeDateUtc)."
                        )
                    }
                    onSaved()
                },
                onFailure = { err ->
                    _feedback.update {
                        it.copy(busy = false, errorMessage = err.localizedMessage ?: "Failed to log journal trade.")
                    }
                }
            )
        }
    }

    fun updateTradeOutcome(
        entryId: String,
        outcome: TradeOutcome,
        pnlUsd: Double,
        realizedR: Double,
        notes: String? = null
    ) {
        viewModelScope.launch {
            _feedback.update { it.copy(busy = true, errorMessage = null, statusMessage = null) }
            repository.updateTradeJournalOutcome(
                userId = currentUserId,
                entryId = entryId,
                outcome = outcome,
                pnlUsd = pnlUsd,
                realizedR = realizedR,
                notes = notes
            ).fold(
                onSuccess = {
                    _feedback.update {
                        it.copy(busy = false, statusMessage = "Trade outcome updated to ${outcome.label}.")
                    }
                },
                onFailure = { err ->
                    _feedback.update {
                        it.copy(busy = false, errorMessage = err.localizedMessage ?: "Failed to update trade outcome.")
                    }
                }
            )
        }
    }

    fun deleteTradeJournalEntry(entryId: String) {
        viewModelScope.launch {
            _feedback.update { it.copy(busy = true, errorMessage = null, statusMessage = null) }
            repository.deleteTradeJournalEntry(currentUserId, entryId).fold(
                onSuccess = {
                    _feedback.update { it.copy(busy = false, statusMessage = "Journal record deleted.") }
                },
                onFailure = { err ->
                    _feedback.update {
                        it.copy(busy = false, errorMessage = err.localizedMessage ?: "Failed to delete journal record.")
                    }
                }
            )
        }
    }

    fun clearFeedback() {
        _feedback.update { EcosystemActionFeedback() }
    }
}
