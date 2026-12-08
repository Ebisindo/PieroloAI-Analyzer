package com.example.data.local

import android.content.Context
import com.example.domain.AdminRoleBoundary
import com.example.domain.BrokerPartnerConfig
import com.example.domain.BrokerPartnerDefaults
import com.example.domain.BrokerReferralValidator
import com.example.domain.DeterministicSmcEngine
import com.example.domain.IbCommissionModel
import com.example.domain.PartnerLifecycleState
import com.example.domain.ReferralValidationResult
import com.example.domain.SuperAdminAuditEntry
import com.example.domain.SuperAdminAuthState
import com.example.domain.SuperAdminGovernanceValidator
import org.json.JSONArray
import org.json.JSONObject

class BrokerConfigRepository(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    fun loadBrokerRegistry(): List<BrokerPartnerConfig> {
        val rawJson = prefs.getString(KEY_BROKERS_JSON, null)
        if (!rawJson.isNullOrBlank()) {
            val parsed = parseBrokersJson(rawJson)
            if (parsed.isNotEmpty()) {
                val catalogDefaults = BrokerPartnerDefaults.defaultCatalog()
                val existingIds = parsed.map { it.brokerId }.toSet()
                val missingDefaults = catalogDefaults.filter { it.brokerId !in existingIds }
                if (missingDefaults.isEmpty()) {
                    return parsed
                }
                val backfilled = (missingDefaults + parsed).distinctBy { it.brokerId }
                saveBrokersJson(backfilled)
                return backfilled
            }
        }

        // Migrate legacy single-Deriv preference if it exists
        val defaults = BrokerPartnerDefaults.defaultCatalog().toMutableList()
        val legacyDerivUrl = prefs.getString(KEY_DERIV_REFERRAL_URL, "").orEmpty()
        val legacyUpdated = prefs.getLong(KEY_DERIV_UPDATED_AT, 0L).takeIf { it > 0L }
        if (legacyDerivUrl.isNotBlank()) {
            val validation = BrokerReferralValidator.validateDerivReferralLink(legacyDerivUrl)
            if (validation is ReferralValidationResult.Valid) {
                val derivIdx = defaults.indexOfFirst { it.brokerId == "deriv" }
                if (derivIdx >= 0) {
                    defaults[derivIdx] = defaults[derivIdx].copy(
                        referralUrl = validation.normalizedUrl,
                        extractedIbCode = validation.extractedIbCode,
                        lastUpdatedMillis = legacyUpdated,
                        isServerVerified = false
                    )
                }
            }
        }
        saveBrokersJson(defaults)
        return defaults
    }

    fun loadAuditTrail(): List<SuperAdminAuditEntry> {
        val rawJson = prefs.getString(KEY_AUDIT_JSON, null) ?: return emptyList()
        return parseAuditJson(rawJson)
    }

    fun unlockLocalAdminSandbox(
        authState: SuperAdminAuthState,
        operatorConfirmation: Boolean
    ): Result<Pair<SuperAdminAuthState, List<SuperAdminAuditEntry>>> {
        if (!operatorConfirmation) {
            return Result.failure(
                IllegalArgumentException("Acknowledge server-auth & Risk Manager governance notice before opening the Admin Sandbox.")
            )
        }
        val now = System.currentTimeMillis()
        val updatedAuth = authState.copy(
            roleBoundary = AdminRoleBoundary.CLIENT_SANDBOX_ADMIN,
            isServerVerifiedSuperAdmin = false,
            isLocalSandboxUnlocked = true,
            lastSessionActionMillis = now
        )
        val audits = appendAudit(
            actor = AdminRoleBoundary.CLIENT_SANDBOX_ADMIN.label,
            action = "SANDBOX_SESSION_UNLOCKED",
            brokerId = "platform",
            detail = "Opened local isSuperAdmin preview control plane (client sandbox only; server claim remains unverified).",
            outcome = "ALLOWED_LOCAL_PREVIEW"
        )
        return Result.success(updatedAuth to audits)
    }

    fun lockSuperAdminSession(): Pair<SuperAdminAuthState, List<SuperAdminAuditEntry>> {
        val now = System.currentTimeMillis()
        val lockedAuth = SuperAdminAuthState(
            roleBoundary = AdminRoleBoundary.TENANT_USER,
            isServerVerifiedSuperAdmin = false,
            isLocalSandboxUnlocked = false,
            lastSessionActionMillis = now
        )
        val audits = appendAudit(
            actor = AdminRoleBoundary.CLIENT_SANDBOX_ADMIN.label,
            action = "SESSION_LOCKED_REVOKED",
            brokerId = "platform",
            detail = "Super Admin preview session locked and returned to standard Tenant/Analyst view.",
            outcome = "REVOKED"
        )
        return lockedAuth to audits
    }

    fun attemptTenantSelfPromotion(
        authState: SuperAdminAuthState
    ): Pair<String, List<SuperAdminAuditEntry>> {
        val msg =
            "Blocked: Standard tenants/analysts cannot self-promote to server isSuperAdmin. Production elevation requires backend IAM + MFA verification."
        val audits = appendAudit(
            actor = authState.roleBoundary.label,
            action = "TENANT_SELF_PROMOTION_BLOCKED",
            brokerId = "platform",
            detail = "Rejected unverified attempt to escalate tenant role to production isSuperAdmin.",
            outcome = "DENIED"
        )
        return msg to audits
    }

    fun saveBrokerIbConfig(
        authState: SuperAdminAuthState,
        brokerId: String,
        legalEntity: String,
        officialWebsite: String,
        legalDisclosure: String,
        platformsCsv: String,
        marketsCsv: String,
        jurisdictionsCsv: String,
        accountTypesCsv: String,
        allowedHostsCsv: String,
        commissionModel: IbCommissionModel,
        ibPartnerId: String,
        verificationEvidence: String,
        referralUrlInput: String,
        isPublishedInDirectory: Boolean
    ): Result<Pair<List<BrokerPartnerConfig>, List<SuperAdminAuditEntry>>> {
        if (!authState.isLocalSandboxUnlocked) {
            val audits = appendAudit(
                actor = authState.roleBoundary.label,
                action = "UNAUTHORIZED_BROKER_MUTATION_BLOCKED",
                brokerId = brokerId,
                detail = "Blocked broker IB configuration edit while Super Admin session is locked.",
                outcome = "DENIED"
            )
            return Result.failure(SecurityException("Super Admin session is locked. Unlock Admin Preview to configure brokers."))
        }

        val current = loadBrokerRegistry().toMutableList()
        val index = current.indexOfFirst { it.brokerId == brokerId }
        if (index < 0) {
            return Result.failure(IllegalArgumentException("Broker '$brokerId' not found in directory."))
        }
        val existing = current[index]

        val websiteCheck = BrokerReferralValidator.validateOfficialWebsite(officialWebsite)
        if (websiteCheck.isFailure) {
            return Result.failure(websiteCheck.exceptionOrNull()!!)
        }
        val validWebsite = websiteCheck.getOrThrow()

        val parsedHosts = BrokerReferralValidator.parseAllowlistedHosts(allowedHostsCsv.split(","))
        if (parsedHosts.isEmpty()) {
            return Result.failure(IllegalArgumentException("Provide at least one valid HTTPS domain in Allowlisted Hosts."))
        }

        val trimmedReferral = referralUrlInput.trim()
        val validatedReferral: ReferralValidationResult.Valid? = if (trimmedReferral.isNotBlank()) {
            when (val res = BrokerReferralValidator.validateBrokerReferralLink(trimmedReferral, parsedHosts, existing.brokerName)) {
                is ReferralValidationResult.Invalid -> return Result.failure(IllegalArgumentException(res.reason))
                is ReferralValidationResult.Valid -> res
            }
        } else {
            null
        }

        val now = System.currentTimeMillis()
        val updated = existing.copy(
            legalEntity = legalEntity.trim().ifBlank { existing.legalEntity },
            officialWebsite = validWebsite,
            legalDisclosure = legalDisclosure.trim().ifBlank { existing.legalDisclosure },
            platforms = parseCsvList(platformsCsv, existing.platforms),
            supportedMarkets = parseCsvList(marketsCsv, existing.supportedMarkets),
            supportedJurisdictions = parseCsvList(jurisdictionsCsv, existing.supportedJurisdictions),
            accountTypes = parseCsvList(accountTypesCsv, existing.accountTypes),
            allowedHosts = parsedHosts,
            minPlatformEquityUsd = DeterministicSmcEngine.MIN_ACCOUNT_EQUITY_USD,
            commissionModel = commissionModel,
            ibPartnerId = ibPartnerId.trim(),
            verificationEvidence = verificationEvidence.trim(),
            referralUrl = validatedReferral?.normalizedUrl ?: "",
            extractedIbCode = validatedReferral?.extractedIbCode ?: ibPartnerId.trim().takeIf { it.isNotBlank() },
            isPublishedInDirectory = isPublishedInDirectory,
            lastUpdatedMillis = now,
            isServerVerified = false
        )

        // If referral was cleared while active/approved, demote safely back to DRAFT
        val finalConfig = if (
            updated.referralUrl.isBlank() &&
            (updated.lifecycleState == PartnerLifecycleState.ACTIVE || updated.lifecycleState == PartnerLifecycleState.APPROVED)
        ) {
            updated.copy(lifecycleState = PartnerLifecycleState.DRAFT)
        } else {
            updated
        }

        current[index] = finalConfig
        saveBrokersJson(current)

        if (finalConfig.brokerId == "deriv") {
            prefs.edit()
                .putString(KEY_DERIV_REFERRAL_URL, finalConfig.referralUrl)
                .putLong(KEY_DERIV_UPDATED_AT, now)
                .apply()
        }

        val audits = appendAudit(
            actor = authState.roleBoundary.label,
            action = "BROKER_IB_UPDATED",
            brokerId = finalConfig.brokerId,
            detail = "Saved IB config (${finalConfig.commissionModel.label}, ${finalConfig.allowedHosts.size} allowlisted hosts, referral=${if (finalConfig.referralUrl.isBlank()) "unset" else "allowlisted"}).",
            outcome = "SAVED_LOCAL_PREVIEW"
        )
        return Result.success(current to audits)
    }

    fun transitionBrokerLifecycle(
        authState: SuperAdminAuthState,
        brokerId: String,
        targetState: PartnerLifecycleState
    ): Result<Pair<List<BrokerPartnerConfig>, List<SuperAdminAuditEntry>>> {
        if (!authState.isLocalSandboxUnlocked) {
            return Result.failure(SecurityException("Super Admin session is locked."))
        }
        val current = loadBrokerRegistry().toMutableList()
        val index = current.indexOfFirst { it.brokerId == brokerId }
        if (index < 0) {
            return Result.failure(IllegalArgumentException("Broker '$brokerId' not found."))
        }
        val existing = current[index]
        val validation = SuperAdminGovernanceValidator.validatePublicationTransition(existing, targetState)
        if (validation.isFailure) {
            val reason = validation.exceptionOrNull()?.message ?: "Lifecycle gate failed."
            appendAudit(
                actor = authState.roleBoundary.label,
                action = "LIFECYCLE_GATE_BLOCKED",
                brokerId = brokerId,
                detail = "Transition to ${targetState.label} blocked: $reason",
                outcome = "BLOCKED"
            )
            return Result.failure(IllegalArgumentException(reason))
        }

        val now = System.currentTimeMillis()
        current[index] = existing.copy(
            lifecycleState = targetState,
            isPublishedInDirectory = when (targetState) {
                PartnerLifecycleState.SUSPENDED,
                PartnerLifecycleState.EXPIRED,
                PartnerLifecycleState.ARCHIVED -> false
                PartnerLifecycleState.APPROVED,
                PartnerLifecycleState.ACTIVE -> true
                else -> existing.isPublishedInDirectory
            },
            lastUpdatedMillis = now,
            isServerVerified = false
        )
        saveBrokersJson(current)

        val audits = appendAudit(
            actor = authState.roleBoundary.label,
            action = "BROKER_LIFECYCLE_CHANGED",
            brokerId = brokerId,
            detail = "Lifecycle moved from ${existing.lifecycleState.label} to ${targetState.label}.",
            outcome = "UPDATED_LOCAL_PREVIEW"
        )
        return Result.success(current to audits)
    }

    fun registerSpecialBroker(
        authState: SuperAdminAuthState,
        brokerName: String,
        legalEntity: String,
        officialWebsite: String,
        allowedHostsCsv: String,
        platformsCsv: String,
        marketsCsv: String,
        commissionModel: IbCommissionModel,
        legalDisclosure: String
    ): Result<Pair<BrokerPartnerConfig, Pair<List<BrokerPartnerConfig>, List<SuperAdminAuditEntry>>>> {
        if (!authState.isLocalSandboxUnlocked) {
            return Result.failure(SecurityException("Unlock Super Admin Preview to register a special broker."))
        }
        val cleanName = brokerName.trim()
        if (cleanName.length < 2) {
            return Result.failure(IllegalArgumentException("Broker name must be at least 2 characters."))
        }
        val idSlug = cleanName.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
        if (idSlug.isBlank()) {
            return Result.failure(IllegalArgumentException("Broker name must contain alphanumeric characters."))
        }

        val current = loadBrokerRegistry().toMutableList()
        if (current.any { it.brokerId == idSlug || it.brokerName.equals(cleanName, ignoreCase = true) }) {
            return Result.failure(IllegalArgumentException("Broker '$cleanName' is already registered."))
        }

        val websiteCheck = BrokerReferralValidator.validateOfficialWebsite(officialWebsite)
        if (websiteCheck.isFailure) {
            return Result.failure(websiteCheck.exceptionOrNull()!!)
        }
        val hosts = BrokerReferralValidator.parseAllowlistedHosts(allowedHostsCsv.split(","))
        if (hosts.isEmpty()) {
            return Result.failure(IllegalArgumentException("Provide at least one allowlisted HTTPS domain (e.g., partners.broker.com)."))
        }

        val newBroker = BrokerPartnerConfig(
            brokerId = idSlug,
            brokerName = cleanName,
            legalEntity = legalEntity.trim().ifBlank { "$cleanName Global Entity" },
            officialWebsite = websiteCheck.getOrThrow(),
            legalDisclosure = legalDisclosure.trim().ifBlank {
                "$cleanName partner configuration. Minimum Account Equity enforced by PieroloAI is $20.00."
            },
            platforms = parseCsvList(platformsCsv, listOf("MT4", "MT5")),
            supportedMarkets = parseCsvList(marketsCsv, listOf("Forex", "Metals", "Indices")),
            supportedJurisdictions = listOf("Entity-Dependent"),
            accountTypes = listOf("Standard", "Raw"),
            allowedHosts = hosts,
            minPlatformEquityUsd = DeterministicSmcEngine.MIN_ACCOUNT_EQUITY_USD,
            commissionModel = commissionModel,
            verificationEvidence = "Pending agreement verification",
            lifecycleState = PartnerLifecycleState.DRAFT,
            isPublishedInDirectory = true,
            lastUpdatedMillis = System.currentTimeMillis(),
            isServerVerified = false,
            isCustomBroker = true
        )

        current += newBroker
        saveBrokersJson(current)

        val audits = appendAudit(
            actor = authState.roleBoundary.label,
            action = "SPECIAL_BROKER_REGISTERED",
            brokerId = newBroker.brokerId,
            detail = "Registered custom special broker '$cleanName' with ${hosts.size} allowlisted host(s).",
            outcome = "CREATED_DRAFT"
        )
        return Result.success(newBroker to (current to audits))
    }

    fun removeCustomBroker(
        authState: SuperAdminAuthState,
        brokerId: String
    ): Result<Pair<List<BrokerPartnerConfig>, List<SuperAdminAuditEntry>>> {
        if (!authState.isLocalSandboxUnlocked) {
            return Result.failure(SecurityException("Unlock Super Admin Preview to remove custom brokers."))
        }
        val current = loadBrokerRegistry().toMutableList()
        val target = current.firstOrNull { it.brokerId == brokerId }
            ?: return Result.failure(IllegalArgumentException("Broker not found."))
        if (!target.isCustomBroker) {
            return Result.failure(IllegalArgumentException("Core catalog brokers (${target.brokerName}) can be suspended or archived, not deleted."))
        }
        current.removeAll { it.brokerId == brokerId }
        saveBrokersJson(current)
        val audits = appendAudit(
            actor = authState.roleBoundary.label,
            action = "CUSTOM_BROKER_REMOVED",
            brokerId = brokerId,
            detail = "Removed custom broker '${target.brokerName}' from local registry.",
            outcome = "DELETED"
        )
        return Result.success(current to audits)
    }

    private fun parseCsvList(raw: String, fallback: List<String>): List<String> =
        raw.split(",").map { it.trim() }.filter { it.isNotBlank() }.distinct().ifEmpty { fallback }

    private fun appendAudit(
        actor: String,
        action: String,
        brokerId: String,
        detail: String,
        outcome: String
    ): List<SuperAdminAuditEntry> {
        val now = System.currentTimeMillis()
        val existing = loadAuditTrail()
        val nextId = (existing.maxOfOrNull { it.id } ?: 0L) + 1L
        val updated = (listOf(
            SuperAdminAuditEntry(
                id = nextId,
                timestampMillis = now,
                actorLabel = actor,
                action = action,
                brokerId = brokerId,
                detail = detail,
                outcome = outcome
            )
        ) + existing).take(MAX_AUDIT_ENTRIES)
        saveAuditJson(updated)
        return updated
    }

    private fun saveBrokersJson(brokers: List<BrokerPartnerConfig>) {
        val arr = JSONArray()
        brokers.forEach { b ->
            val obj = JSONObject().apply {
                put("brokerId", b.brokerId)
                put("brokerName", b.brokerName)
                put("legalEntity", b.legalEntity)
                put("officialWebsite", b.officialWebsite)
                put("legalDisclosure", b.legalDisclosure)
                put("platforms", JSONArray(b.platforms))
                put("supportedMarkets", JSONArray(b.supportedMarkets))
                put("supportedJurisdictions", JSONArray(b.supportedJurisdictions))
                put("accountTypes", JSONArray(b.accountTypes))
                put("allowedHosts", JSONArray(b.allowedHosts))
                put("minPlatformEquityUsd", b.minPlatformEquityUsd)
                put("commissionModel", b.commissionModel.name)
                put("ibPartnerId", b.ibPartnerId)
                put("attributionNote", b.attributionNote)
                put("verificationEvidence", b.verificationEvidence)
                put("lifecycleState", b.lifecycleState.name)
                put("isPublishedInDirectory", b.isPublishedInDirectory)
                put("referralUrl", b.referralUrl)
                put("extractedIbCode", b.extractedIbCode ?: "")
                put("lastUpdatedMillis", b.lastUpdatedMillis ?: 0L)
                put("isServerVerified", false)
                put("isCustomBroker", b.isCustomBroker)
            }
            arr.put(obj)
        }
        prefs.edit().putString(KEY_BROKERS_JSON, arr.toString()).apply()
    }

    private fun parseBrokersJson(raw: String): List<BrokerPartnerConfig> {
        val arr = runCatching { JSONArray(raw) }.getOrNull() ?: return emptyList()
        val list = mutableListOf<BrokerPartnerConfig>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val hosts = jsonArrayToList(obj.optJSONArray("allowedHosts"))
            val rawUrl = obj.optString("referralUrl", "")
            val validReferral = if (rawUrl.isNotBlank() && hosts.isNotEmpty()) {
                BrokerReferralValidator.validateBrokerReferralLink(rawUrl, hosts, obj.optString("brokerName", "Broker"))
                    as? ReferralValidationResult.Valid
            } else {
                null
            }
            val parsedLifecycle = runCatching {
                PartnerLifecycleState.valueOf(obj.optString("lifecycleState", PartnerLifecycleState.DRAFT.name))
            }.getOrDefault(PartnerLifecycleState.DRAFT)

            val safeLifecycle = if (
                validReferral == null &&
                (parsedLifecycle == PartnerLifecycleState.ACTIVE || parsedLifecycle == PartnerLifecycleState.APPROVED)
            ) {
                PartnerLifecycleState.DRAFT
            } else {
                parsedLifecycle
            }

            val commission = runCatching {
                IbCommissionModel.valueOf(obj.optString("commissionModel", IbCommissionModel.REVENUE_SHARE.name))
            }.getOrDefault(IbCommissionModel.REVENUE_SHARE)

            list += BrokerPartnerConfig(
                brokerId = obj.optString("brokerId"),
                brokerName = obj.optString("brokerName"),
                legalEntity = obj.optString("legalEntity"),
                officialWebsite = obj.optString("officialWebsite"),
                legalDisclosure = obj.optString("legalDisclosure"),
                platforms = jsonArrayToList(obj.optJSONArray("platforms")),
                supportedMarkets = jsonArrayToList(obj.optJSONArray("supportedMarkets")),
                supportedJurisdictions = jsonArrayToList(obj.optJSONArray("supportedJurisdictions")),
                accountTypes = jsonArrayToList(obj.optJSONArray("accountTypes")),
                allowedHosts = hosts,
                minPlatformEquityUsd = obj.optDouble("minPlatformEquityUsd", DeterministicSmcEngine.MIN_ACCOUNT_EQUITY_USD)
                    .coerceAtLeast(DeterministicSmcEngine.MIN_ACCOUNT_EQUITY_USD),
                commissionModel = commission,
                ibPartnerId = obj.optString("ibPartnerId", ""),
                attributionNote = obj.optString("attributionNote", ""),
                verificationEvidence = obj.optString("verificationEvidence", ""),
                lifecycleState = safeLifecycle,
                isPublishedInDirectory = obj.optBoolean("isPublishedInDirectory", true),
                referralUrl = validReferral?.normalizedUrl ?: "",
                extractedIbCode = validReferral?.extractedIbCode
                    ?: obj.optString("extractedIbCode", "").takeIf { it.isNotBlank() },
                lastUpdatedMillis = obj.optLong("lastUpdatedMillis", 0L).takeIf { it > 0L },
                isServerVerified = false,
                isCustomBroker = obj.optBoolean("isCustomBroker", false)
            )
        }
        return list.filter { it.brokerId.isNotBlank() && it.brokerName.isNotBlank() }
    }

    private fun saveAuditJson(entries: List<SuperAdminAuditEntry>) {
        val arr = JSONArray()
        entries.forEach { e ->
            arr.put(
                JSONObject().apply {
                    put("id", e.id)
                    put("timestampMillis", e.timestampMillis)
                    put("actorLabel", e.actorLabel)
                    put("action", e.action)
                    put("brokerId", e.brokerId)
                    put("detail", e.detail)
                    put("outcome", e.outcome)
                }
            )
        }
        prefs.edit().putString(KEY_AUDIT_JSON, arr.toString()).apply()
    }

    private fun parseAuditJson(raw: String): List<SuperAdminAuditEntry> {
        val arr = runCatching { JSONArray(raw) }.getOrNull() ?: return emptyList()
        val list = mutableListOf<SuperAdminAuditEntry>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            list += SuperAdminAuditEntry(
                id = obj.optLong("id", 0L),
                timestampMillis = obj.optLong("timestampMillis", 0L),
                actorLabel = obj.optString("actorLabel", ""),
                action = obj.optString("action", ""),
                brokerId = obj.optString("brokerId", ""),
                detail = obj.optString("detail", ""),
                outcome = obj.optString("outcome", "")
            )
        }
        return list
    }

    private fun jsonArrayToList(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val item = arr.optString(i, "").trim()
                if (item.isNotBlank()) add(item)
            }
        }
    }

    private companion object {
        const val PREFS_NAME = "pierolo_broker_ib_prefs"
        const val KEY_DERIV_REFERRAL_URL = "deriv_referral_url"
        const val KEY_DERIV_UPDATED_AT = "deriv_updated_at"
        const val KEY_BROKERS_JSON = "brokers_registry_v1"
        const val KEY_AUDIT_JSON = "superadmin_audit_v1"
        const val MAX_AUDIT_ENTRIES = 100
    }
}
