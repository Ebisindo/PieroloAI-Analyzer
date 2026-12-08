package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiRepository
import com.example.data.ai.SampleAiRepository
import com.example.data.local.AnalysisEntity
import com.example.data.local.AnalysisHistoryRepository
import com.example.data.local.AppDatabase
import com.example.data.local.BrokerConfigRepository
import com.example.domain.AccountOperatingMode
import com.example.domain.AnalysisReport
import com.example.domain.BrokerPartnerConfig
import com.example.domain.ChartImageValidator
import com.example.domain.ChartInput
import com.example.domain.DealingRangeMetrics
import com.example.domain.DeterministicSmcEngine
import com.example.domain.IbCommissionModel
import com.example.domain.InstrumentCatalog
import com.example.domain.InstrumentCategory
import com.example.domain.InstrumentSpec
import com.example.domain.PartnerLifecycleState
import com.example.domain.RiskManagerPolicy
import com.example.domain.RiskRewardMetrics
import com.example.domain.SuperAdminAuditEntry
import com.example.domain.SuperAdminAuthState
import com.example.domain.Timeframe
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface AnalysisUiState {
    data object Idle : AnalysisUiState
    data object Analyzing : AnalysisUiState
    data class Ready(val report: AnalysisReport) : AnalysisUiState
    data class Error(val message: String) : AnalysisUiState
}

enum class InstrumentFilterTab(val label: String) {
    DERIV_SYNTHETICS("Deriv Synthetics"),
    FOREX_METALS("Forex & Metals")
}

data class DeskFormState(
    val pair: String = "V75",
    val instrumentFilter: InstrumentFilterTab = InstrumentFilterTab.DERIV_SYNTHETICS,
    val activeInstrumentSpec: InstrumentSpec? = InstrumentCatalog.resolve("V75"),
    val includeM5Refinement: Boolean = false,
    val charts: Map<Timeframe, ChartInput> = Timeframe.entries.associateWith { ChartInput(timeframe = it) },
    val rangeHighText: String = "",
    val rangeLowText: String = "",
    val currentPriceText: String = "",
    val stopLossText: String = "",
    val takeProfitText: String = "",
    val accountBalanceText: String = "10000",
    val riskPercentText: String = "1.0",
    val maxRiskLimitText: String = "2.0",
    val maxDailyLossText: String = "4.0",
    val equilibriumToleranceText: String = "2.0",
    val riskPolicy: RiskManagerPolicy = RiskManagerPolicy(),
    val liveDealingRange: DealingRangeMetrics? = null,
    val liveRiskReward: RiskRewardMetrics? = null,
    val rangeError: String? = null,
    val equityError: String? = null,
    val riskError: String? = null
) {
    val activeTimeframes: List<Timeframe>
        get() = if (includeM5Refinement) {
            listOf(Timeframe.D1, Timeframe.H4, Timeframe.H1, Timeframe.M15, Timeframe.M5)
        } else {
            listOf(Timeframe.D1, Timeframe.H4, Timeframe.H1, Timeframe.M15)
        }
}

data class BrokerEditorDraft(
    val legalEntityInput: String = "",
    val officialWebsiteInput: String = "",
    val legalDisclosureInput: String = "",
    val platformsCsvInput: String = "",
    val marketsCsvInput: String = "",
    val jurisdictionsCsvInput: String = "",
    val accountTypesCsvInput: String = "",
    val allowedHostsCsvInput: String = "",
    val commissionModel: IbCommissionModel = IbCommissionModel.REVENUE_SHARE,
    val ibPartnerIdInput: String = "",
    val verificationEvidenceInput: String = "",
    val referralUrlInput: String = "",
    val isPublishedInDirectory: Boolean = true
) {
    companion object {
        fun fromConfig(config: BrokerPartnerConfig): BrokerEditorDraft = BrokerEditorDraft(
            legalEntityInput = config.legalEntity,
            officialWebsiteInput = config.officialWebsite,
            legalDisclosureInput = config.legalDisclosure,
            platformsCsvInput = config.platforms.joinToString(", "),
            marketsCsvInput = config.supportedMarkets.joinToString(", "),
            jurisdictionsCsvInput = config.supportedJurisdictions.joinToString(", "),
            accountTypesCsvInput = config.accountTypes.joinToString(", "),
            allowedHostsCsvInput = config.allowedHosts.joinToString(", "),
            commissionModel = config.commissionModel,
            ibPartnerIdInput = config.ibPartnerId,
            verificationEvidenceInput = config.verificationEvidence,
            referralUrlInput = config.referralUrl,
            isPublishedInDirectory = config.isPublishedInDirectory
        )
    }
}

data class AddSpecialBrokerDraft(
    val brokerName: String = "",
    val legalEntity: String = "",
    val officialWebsite: String = "",
    val allowedHostsCsv: String = "",
    val platformsCsv: String = "MT4, MT5",
    val marketsCsv: String = "Forex, Metals, Indices",
    val commissionModel: IbCommissionModel = IbCommissionModel.LOT_REBATE,
    val legalDisclosure: String = ""
)

data class BrokerGovernanceUiState(
    val authState: SuperAdminAuthState = SuperAdminAuthState(),
    val sandboxConfirmationChecked: Boolean = false,
    val brokers: List<BrokerPartnerConfig> = emptyList(),
    val selectedBrokerId: String = "deriv",
    val editor: BrokerEditorDraft = BrokerEditorDraft(),
    val showAddBrokerForm: Boolean = false,
    val addBrokerDraft: AddSpecialBrokerDraft = AddSpecialBrokerDraft(),
    val auditTrail: List<SuperAdminAuditEntry> = emptyList(),
    val validationError: String? = null,
    val statusMessage: String? = null
) {
    val selectedBroker: BrokerPartnerConfig?
        get() = brokers.firstOrNull { it.brokerId == selectedBrokerId } ?: brokers.firstOrNull()

    val directoryBrokers: List<BrokerPartnerConfig>
        get() = brokers.filter { it.isPublishedInDirectory && it.lifecycleState != PartnerLifecycleState.SUSPENDED && it.lifecycleState != PartnerLifecycleState.ARCHIVED }
}

class AnalyzerViewModel @JvmOverloads constructor(
    application: Application,
    private val aiRepository: AiRepository = SampleAiRepository(),
    private val historyRepository: AnalysisHistoryRepository = AnalysisHistoryRepository(
        AppDatabase.getInstance(application).analysisDao()
    ),
    private val brokerConfigRepository: BrokerConfigRepository = BrokerConfigRepository(application)
) : AndroidViewModel(application) {

    private val _formState = MutableStateFlow(DeskFormState())
    val formState: StateFlow<DeskFormState> = _formState.asStateFlow()

    private val _analysisState = MutableStateFlow<AnalysisUiState>(AnalysisUiState.Idle)
    val analysisState: StateFlow<AnalysisUiState> = _analysisState.asStateFlow()

    private val _brokerState = MutableStateFlow(loadInitialBrokerState())
    val brokerState: StateFlow<BrokerGovernanceUiState> = _brokerState.asStateFlow()

    private fun loadInitialBrokerState(): BrokerGovernanceUiState {
        val brokers = brokerConfigRepository.loadBrokerRegistry()
        val first = brokers.firstOrNull { it.brokerId == "deriv" } ?: brokers.firstOrNull()
        val audits = brokerConfigRepository.loadAuditTrail()
        return BrokerGovernanceUiState(
            brokers = brokers,
            selectedBrokerId = first?.brokerId ?: "deriv",
            editor = first?.let { BrokerEditorDraft.fromConfig(it) } ?: BrokerEditorDraft(),
            auditTrail = audits
        )
    }

    val savedHistory: StateFlow<List<AnalysisEntity>> = historyRepository.history
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    val isSampleAiMode: Boolean
        get() = aiRepository.isSampleMode

    fun updateInstrumentFilter(tab: InstrumentFilterTab) {
        _formState.update { it.copy(instrumentFilter = tab) }
    }

    fun updatePair(pair: String) {
        val cleaned = pair.uppercase().filter {
            it.isLetterOrDigit() || it == '/' || it == '(' || it == ')' || it == '_'
        }.take(16)
        val spec = InstrumentCatalog.resolve(cleaned)
        val newTab = when (spec?.category) {
            InstrumentCategory.DERIV_SYNTHETICS -> InstrumentFilterTab.DERIV_SYNTHETICS
            InstrumentCategory.FOREX, InstrumentCategory.METALS -> InstrumentFilterTab.FOREX_METALS
            null -> _formState.value.instrumentFilter
        }
        _formState.update { state ->
            recomputeMetrics(
                state.copy(
                    pair = cleaned,
                    instrumentFilter = newTab,
                    activeInstrumentSpec = spec
                )
            )
        }
    }

    fun toggleM5Refinement(enabled: Boolean) {
        _formState.update { it.copy(includeM5Refinement = enabled) }
    }

    fun updateRangeHigh(value: String) {
        _formState.update { recomputeMetrics(it.copy(rangeHighText = filterDecimal(value))) }
    }

    fun updateRangeLow(value: String) {
        _formState.update { recomputeMetrics(it.copy(rangeLowText = filterDecimal(value))) }
    }

    fun updateCurrentPrice(value: String) {
        _formState.update { recomputeMetrics(it.copy(currentPriceText = filterDecimal(value))) }
    }

    fun updateStopLoss(value: String) {
        _formState.update { recomputeMetrics(it.copy(stopLossText = filterDecimal(value))) }
    }

    fun updateTakeProfit(value: String) {
        _formState.update { recomputeMetrics(it.copy(takeProfitText = filterDecimal(value))) }
    }

    fun updateAccountBalance(value: String) {
        _formState.update { recomputeMetrics(it.copy(accountBalanceText = filterDecimal(value))) }
    }

    fun updateRiskPercent(value: String) {
        _formState.update { recomputeMetrics(it.copy(riskPercentText = filterDecimal(value))) }
    }

    fun updateMaxRiskLimit(value: String) {
        _formState.update { recomputeMetrics(it.copy(maxRiskLimitText = filterDecimal(value))) }
    }

    fun updateMaxDailyLoss(value: String) {
        _formState.update { recomputeMetrics(it.copy(maxDailyLossText = filterDecimal(value))) }
    }

    fun updateEquilibriumTolerance(value: String) {
        _formState.update { recomputeMetrics(it.copy(equilibriumToleranceText = filterDecimal(value))) }
    }

    fun loadEducationalExampleLevels() {
        _formState.update { state ->
            val spec = InstrumentCatalog.resolve(state.pair)
            val updated = if (spec != null) {
                state.copy(
                    rangeHighText = spec.sampleHigh,
                    rangeLowText = spec.sampleLow,
                    currentPriceText = spec.sampleEntry,
                    stopLossText = spec.sampleSl,
                    takeProfitText = spec.sampleTp
                )
            } else if ("JPY" in state.pair) {
                state.copy(
                    rangeHighText = "155.800",
                    rangeLowText = "151.200",
                    currentPriceText = "152.350",
                    stopLossText = "151.650",
                    takeProfitText = "154.900"
                )
            } else {
                state.copy(
                    rangeHighText = "1.09800",
                    rangeLowText = "1.07200",
                    currentPriceText = "1.07850",
                    stopLossText = "1.07450",
                    takeProfitText = "1.09250"
                )
            }
            recomputeMetrics(updated)
        }
    }

    fun onChartSelected(timeframe: Timeframe, uri: Uri) {
        viewModelScope.launch {
            val validated = withContext(Dispatchers.IO) {
                ChartImageValidator.validate(getApplication(), timeframe, uri)
            }
            _formState.update { state ->
                val updatedMap = state.charts.toMutableMap().apply {
                    put(timeframe, validated)
                }
                state.copy(charts = updatedMap)
            }
        }
    }

    fun removeChart(timeframe: Timeframe) {
        _formState.update { state ->
            val updatedMap = state.charts.toMutableMap().apply {
                put(timeframe, ChartInput(timeframe = timeframe))
            }
            state.copy(charts = updatedMap)
        }
    }

    fun resetDesk() {
        _formState.value = DeskFormState()
        _analysisState.value = AnalysisUiState.Idle
    }

    fun runAnalysis(
        consumeSaaSCredit: (suspend () -> Result<Unit>)? = null,
        onReportCompleted: ((AnalysisReport, Double) -> Unit)? = null
    ) {
        val snapshot = _formState.value
        viewModelScope.launch {
            _analysisState.value = AnalysisUiState.Analyzing
            try {
                if (consumeSaaSCredit != null) {
                    val creditResult = consumeSaaSCredit()
                    if (creditResult.isFailure) {
                        val err = creditResult.exceptionOrNull()
                        _analysisState.value = AnalysisUiState.Error(
                            err?.localizedMessage ?: "Daily SaaS audit quota reached. Upgrade plan to continue."
                        )
                        return@launch
                    }
                }

                val orderedCharts = snapshot.activeTimeframes.map { tf ->
                    snapshot.charts[tf] ?: ChartInput(timeframe = tf)
                }
                val dealingRange = snapshot.liveDealingRange
                val riskReward = snapshot.liveRiskReward
                val policy = snapshot.riskPolicy

                val aiResult = aiRepository.interpretCharts(
                    pair = snapshot.pair.ifBlank { "UNSPECIFIED" },
                    charts = orderedCharts,
                    dealingRange = dealingRange
                )

                val (decision, audits) = DeterministicSmcEngine.evaluateExecutionRules(
                    charts = orderedCharts,
                    interpretations = aiResult.interpretations,
                    dealingRange = dealingRange,
                    riskReward = riskReward,
                    includeM5Refinement = snapshot.includeM5Refinement,
                    policy = policy,
                    accountEquityUsd = snapshot.accountBalanceText.toDoubleOrNull()
                )

                val report = AnalysisReport(
                    pair = snapshot.pair.ifBlank { "UNSPECIFIED" },
                    timestampMillis = System.currentTimeMillis(),
                    decision = decision,
                    operatingMode = AccountOperatingMode.ANALYSIS_ONLY,
                    includeM5Refinement = snapshot.includeM5Refinement,
                    isSampleAi = aiResult.isSampleAi,
                    aiNotice = aiResult.noticeText,
                    executiveSummary = aiResult.executiveSummary,
                    timeframeInterpretations = aiResult.interpretations,
                    dealingRange = dealingRange,
                    riskReward = riskReward,
                    ruleAudits = audits
                )

                val savedId = withContext(Dispatchers.IO) {
                    historyRepository.saveReport(report)
                }
                val finalReport = report.copy(id = savedId)
                _analysisState.value = AnalysisUiState.Ready(finalReport)

                val equityForSync = (snapshot.accountBalanceText.toDoubleOrNull()
                    ?: DeterministicSmcEngine.MIN_ACCOUNT_EQUITY_USD)
                    .coerceAtLeast(DeterministicSmcEngine.MIN_ACCOUNT_EQUITY_USD)
                onReportCompleted?.invoke(finalReport, equityForSync)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _analysisState.value = AnalysisUiState.Error(
                    e.localizedMessage ?: "Failed to analyze chart context."
                )
            }
        }
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            historyRepository.deleteById(id)
        }
    }

    fun clearHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            historyRepository.clearAll()
        }
    }

    fun syncVerifiedSuperAdminStatus(isSuperAdmin: Boolean, email: String?) {
        val current = _brokerState.value
        if (isSuperAdmin) {
            if (!current.authState.isServerVerifiedSuperAdmin) {
                val safeEmail = email?.takeIf { it.isNotBlank() } ?: "Verified Super Admin"
                _brokerState.update { state ->
                    state.copy(
                        authState = state.authState.copy(
                            roleBoundary = com.example.domain.AdminRoleBoundary.SERVER_VERIFIED_SUPER_ADMIN,
                            isServerVerifiedSuperAdmin = true,
                            isLocalSandboxUnlocked = true,
                            serverAuthRequirementNote = "Verified Super Admin session active for $safeEmail (Gold Institutional + isSuperAdmin).",
                            lastSessionActionMillis = System.currentTimeMillis()
                        ),
                        statusMessage = "isSuperAdmin Governance unlocked for $safeEmail."
                    )
                }
            }
        } else if (current.authState.isServerVerifiedSuperAdmin) {
            _brokerState.update { state ->
                state.copy(
                    authState = SuperAdminAuthState()
                )
            }
        }
    }

    fun setSandboxConfirmationChecked(checked: Boolean) {
        _brokerState.update { it.copy(sandboxConfirmationChecked = checked, validationError = null) }
    }

    fun unlockLocalSuperAdminSandbox() {
        val current = _brokerState.value
        val result = brokerConfigRepository.unlockLocalAdminSandbox(
            authState = current.authState,
            operatorConfirmation = current.sandboxConfirmationChecked
        )
        result.fold(
            onSuccess = { (auth, audits) ->
                _brokerState.update {
                    it.copy(
                        authState = auth,
                        auditTrail = audits,
                        validationError = null,
                        statusMessage = "Local isSuperAdmin preview console unlocked (Client Sandbox only — production server claims stay unverified)."
                    )
                }
            },
            onFailure = { error ->
                _brokerState.update {
                    it.copy(validationError = error.message, statusMessage = null)
                }
            }
        )
    }

    fun lockSuperAdminSession() {
        val (lockedAuth, audits) = brokerConfigRepository.lockSuperAdminSession()
        _brokerState.update {
            it.copy(
                authState = lockedAuth,
                sandboxConfirmationChecked = false,
                showAddBrokerForm = false,
                auditTrail = audits,
                validationError = null,
                statusMessage = "Super Admin preview session locked & revoked."
            )
        }
    }

    fun attemptTenantSelfPromotion() {
        val (msg, audits) = brokerConfigRepository.attemptTenantSelfPromotion(_brokerState.value.authState)
        _brokerState.update {
            it.copy(
                auditTrail = audits,
                validationError = msg,
                statusMessage = null
            )
        }
    }

    fun selectBroker(brokerId: String) {
        _brokerState.update { state ->
            val target = state.brokers.firstOrNull { it.brokerId == brokerId } ?: return@update state
            state.copy(
                selectedBrokerId = target.brokerId,
                editor = BrokerEditorDraft.fromConfig(target),
                validationError = null,
                statusMessage = null
            )
        }
    }

    fun updateBrokerEditor(transform: (BrokerEditorDraft) -> BrokerEditorDraft) {
        _brokerState.update {
            it.copy(
                editor = transform(it.editor),
                validationError = null,
                statusMessage = null
            )
        }
    }

    fun saveSelectedBrokerIbConfig(onPublished: (BrokerPartnerConfig) -> Unit = {}) {
        val state = _brokerState.value
        val targetId = state.selectedBroker?.brokerId ?: return
        val editor = state.editor
        val result = brokerConfigRepository.saveBrokerIbConfig(
            authState = state.authState,
            brokerId = targetId,
            legalEntity = editor.legalEntityInput,
            officialWebsite = editor.officialWebsiteInput,
            legalDisclosure = editor.legalDisclosureInput,
            platformsCsv = editor.platformsCsvInput,
            marketsCsv = editor.marketsCsvInput,
            jurisdictionsCsv = editor.jurisdictionsCsvInput,
            accountTypesCsv = editor.accountTypesCsvInput,
            allowedHostsCsv = editor.allowedHostsCsvInput,
            commissionModel = editor.commissionModel,
            ibPartnerId = editor.ibPartnerIdInput,
            verificationEvidence = editor.verificationEvidenceInput,
            referralUrlInput = editor.referralUrlInput,
            isPublishedInDirectory = editor.isPublishedInDirectory
        )
        result.fold(
            onSuccess = { (updatedBrokers, audits) ->
                val refreshed = updatedBrokers.firstOrNull { it.brokerId == targetId }
                _brokerState.update {
                    it.copy(
                        brokers = updatedBrokers,
                        editor = refreshed?.let { cfg -> BrokerEditorDraft.fromConfig(cfg) } ?: it.editor,
                        auditTrail = audits,
                        validationError = null,
                        statusMessage = "${refreshed?.brokerName ?: targetId} IB configuration validated & saved."
                    )
                }
                if (refreshed != null) {
                    onPublished(refreshed)
                }
            },
            onFailure = { error ->
                _brokerState.update {
                    it.copy(
                        auditTrail = brokerConfigRepository.loadAuditTrail(),
                        validationError = error.message ?: "Failed to save broker IB configuration.",
                        statusMessage = null
                    )
                }
            }
        )
    }

    fun transitionSelectedBrokerLifecycle(
        targetState: PartnerLifecycleState,
        onPublished: (BrokerPartnerConfig) -> Unit = {}
    ) {
        val state = _brokerState.value
        val target = state.selectedBroker ?: return
        val result = brokerConfigRepository.transitionBrokerLifecycle(
            authState = state.authState,
            brokerId = target.brokerId,
            targetState = targetState
        )
        result.fold(
            onSuccess = { (updatedBrokers, audits) ->
                val refreshed = updatedBrokers.firstOrNull { it.brokerId == target.brokerId }
                _brokerState.update {
                    it.copy(
                        brokers = updatedBrokers,
                        editor = refreshed?.let { cfg -> BrokerEditorDraft.fromConfig(cfg) } ?: it.editor,
                        auditTrail = audits,
                        validationError = null,
                        statusMessage = "${target.brokerName} lifecycle updated to ${targetState.label}."
                    )
                }
                if (refreshed != null) {
                    onPublished(refreshed)
                }
            },
            onFailure = { error ->
                _brokerState.update {
                    it.copy(
                        auditTrail = brokerConfigRepository.loadAuditTrail(),
                        validationError = error.message ?: "Lifecycle transition blocked.",
                        statusMessage = null
                    )
                }
            }
        )
    }

    fun toggleAddBrokerForm(visible: Boolean) {
        _brokerState.update {
            it.copy(
                showAddBrokerForm = visible,
                validationError = null,
                statusMessage = null
            )
        }
    }

    fun updateAddBrokerDraft(transform: (AddSpecialBrokerDraft) -> AddSpecialBrokerDraft) {
        _brokerState.update {
            it.copy(
                addBrokerDraft = transform(it.addBrokerDraft),
                validationError = null
            )
        }
    }

    fun registerNewSpecialBroker(onPublished: (BrokerPartnerConfig) -> Unit = {}) {
        val state = _brokerState.value
        val draft = state.addBrokerDraft
        val result = brokerConfigRepository.registerSpecialBroker(
            authState = state.authState,
            brokerName = draft.brokerName,
            legalEntity = draft.legalEntity,
            officialWebsite = draft.officialWebsite,
            allowedHostsCsv = draft.allowedHostsCsv,
            platformsCsv = draft.platformsCsv,
            marketsCsv = draft.marketsCsv,
            commissionModel = draft.commissionModel,
            legalDisclosure = draft.legalDisclosure
        )
        result.fold(
            onSuccess = { (created, pair) ->
                val (updatedBrokers, audits) = pair
                _brokerState.update {
                    it.copy(
                        brokers = updatedBrokers,
                        selectedBrokerId = created.brokerId,
                        editor = BrokerEditorDraft.fromConfig(created),
                        showAddBrokerForm = false,
                        addBrokerDraft = AddSpecialBrokerDraft(),
                        auditTrail = audits,
                        validationError = null,
                        statusMessage = "Registered special broker '${created.brokerName}' in DRAFT state."
                    )
                }
                onPublished(created)
            },
            onFailure = { error ->
                _brokerState.update {
                    it.copy(
                        validationError = error.message ?: "Could not register broker.",
                        statusMessage = null
                    )
                }
            }
        )
    }

    fun removeSelectedCustomBroker() {
        val state = _brokerState.value
        val target = state.selectedBroker ?: return
        val result = brokerConfigRepository.removeCustomBroker(state.authState, target.brokerId)
        result.fold(
            onSuccess = { (updatedBrokers, audits) ->
                val nextSelected = updatedBrokers.firstOrNull()
                _brokerState.update {
                    it.copy(
                        brokers = updatedBrokers,
                        selectedBrokerId = nextSelected?.brokerId ?: "deriv",
                        editor = nextSelected?.let { cfg -> BrokerEditorDraft.fromConfig(cfg) } ?: BrokerEditorDraft(),
                        auditTrail = audits,
                        validationError = null,
                        statusMessage = "Removed custom broker '${target.brokerName}'."
                    )
                }
            },
            onFailure = { error ->
                _brokerState.update {
                    it.copy(validationError = error.message, statusMessage = null)
                }
            }
        )
    }

    private fun filterDecimal(input: String): String {
        val filtered = input.filter { it.isDigit() || it == '.' }
        val firstDot = filtered.indexOf('.')
        return if (firstDot == -1) {
            filtered
        } else {
            filtered.substring(0, firstDot + 1) + filtered.substring(firstDot + 1).replace(".", "")
        }
    }

    private fun recomputeMetrics(state: DeskFormState): DeskFormState {
        val eqTol = (state.equilibriumToleranceText.toDoubleOrNull() ?: 2.0).coerceIn(0.0, 10.0)
        val maxRisk = (state.maxRiskLimitText.toDoubleOrNull() ?: 2.0).coerceIn(0.1, 10.0)
        val maxDaily = (state.maxDailyLossText.toDoubleOrNull() ?: 4.0).coerceIn(0.5, 20.0)

        val policy = RiskManagerPolicy(
            operatingMode = AccountOperatingMode.ANALYSIS_ONLY,
            minAccountEquityUsd = DeterministicSmcEngine.MIN_ACCOUNT_EQUITY_USD,
            maxRiskPerTradePercent = maxRisk,
            maxDailyLossPercent = maxDaily,
            equilibriumTolerancePercent = eqTol
        )

        val high = state.rangeHighText.toDoubleOrNull()
        val low = state.rangeLowText.toDoubleOrNull()
        val price = state.currentPriceText.toDoubleOrNull()
        val sl = state.stopLossText.toDoubleOrNull()
        val tp = state.takeProfitText.toDoubleOrNull()
        val balance = state.accountBalanceText.toDoubleOrNull()
        val riskPct = state.riskPercentText.toDoubleOrNull()

        val equityErr = when {
            state.accountBalanceText.isBlank() ->
                "Account Equity ($) is required (minimum $20.00)."
            balance == null || balance < policy.minAccountEquityUsd ->
                "Minimum Account Equity is $20.00."
            else -> null
        }

        val range = DeterministicSmcEngine.computeDealingRange(high, low, price, eqTol)
        val rangeErr = when {
            state.rangeHighText.isBlank() && state.rangeLowText.isBlank() -> null
            high != null && low != null && high <= low -> "Dealing Range High must exceed Range Low."
            else -> null
        }

        val rr = DeterministicSmcEngine.computeRiskReward(
            pair = state.pair,
            entryPrice = price,
            stopLoss = sl,
            takeProfit = tp,
            accountBalance = balance,
            riskPercent = riskPct,
            policy = policy
        )
        val riskErr = when {
            equityErr != null -> null
            price != null && sl != null && tp != null && rr == null ->
                "SL & TP must be on opposite sides of Entry Price."
            rr != null && rr.minLotExceedsRiskCap ->
                "Min lot (${"%.3f".format(rr.minLotSize).trimEnd('0').trimEnd('.')}) forces ${"%.2f".format(rr.effectiveRiskPercent)}% ($${"%.2f".format(rr.effectiveDollarRisk)}) effective risk on $${"%.2f".format(rr.accountBalance)} equity — exceeds ${"%.2f".format(policy.maxRiskPerTradePercent)}% cap."
            rr != null && !rr.withinPolicyRiskCap ->
                "Risk ${"%.2f".format(rr.riskPercent)}% exceeds Risk Manager limit (${"%.2f".format(policy.maxRiskPerTradePercent)}%)."
            else -> null
        }

        return state.copy(
            riskPolicy = policy,
            liveDealingRange = range,
            liveRiskReward = rr,
            rangeError = rangeErr,
            equityError = equityErr,
            riskError = riskErr
        )
    }
}
