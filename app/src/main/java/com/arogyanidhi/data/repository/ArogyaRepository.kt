package com.arogyanidhi.data.repository

import android.content.Context
import com.arogyanidhi.data.json.JsonAssetReader
import com.arogyanidhi.data.local.ArogyaDao
import com.arogyanidhi.data.local.DocumentProgressEntity
import com.arogyanidhi.data.local.EligibilityHistoryEntity
import com.arogyanidhi.data.local.SessionEntity
import com.arogyanidhi.data.local.UserEntity
import com.arogyanidhi.data.model.AuthResult
import com.arogyanidhi.data.model.AuthUser
import com.arogyanidhi.data.model.EligibilityAnswers
import com.arogyanidhi.data.model.EligibleSchemeResult
import com.arogyanidhi.data.model.Hospital
import com.arogyanidhi.data.model.Scheme
import com.arogyanidhi.utils.EligibilityEngine
import com.arogyanidhi.utils.PasswordHasher
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

class ArogyaRepository(
    context: Context,
    private val dao: ArogyaDao
) {
    private val jsonAssetReader = JsonAssetReader(context.applicationContext)
    private val schemeListType = object : TypeToken<List<Scheme>>() {}.type
    private val hospitalListType = object : TypeToken<List<Hospital>>() {}.type
    private val documentProgressFlow = MutableStateFlow<List<DocumentProgressEntity>>(emptyList())
    private val eligibilityHistoryFlow = MutableStateFlow<List<EligibilityHistoryEntity>>(emptyList())
    private val currentUserFlow = MutableStateFlow<AuthUser?>(null)
    private var schemesCache: List<Scheme>? = null
    private var hospitalsCache: List<Hospital>? = null

    fun observeCurrentUser(): Flow<AuthUser?> {
        return currentUserFlow.asStateFlow()
    }

    suspend fun refreshCurrentUser() = withContext(Dispatchers.IO) {
        val session = dao.getActiveSession()
        val user = session?.let { dao.getUserById(it.userId) }
        currentUserFlow.value = user?.toAuthUser()
        refreshUserScopedData()
    }

    suspend fun registerUser(
        fullName: String,
        phone: String,
        email: String,
        district: String,
        password: String
    ): AuthResult = withContext(Dispatchers.IO) {
        val normalizedPhone = phone.filter { it.isDigit() }
        if (dao.getUserByPhone(normalizedPhone) != null) {
            return@withContext AuthResult.Error("An account already exists with this phone number.")
        }
        val userId = dao.insertUser(
            UserEntity(
                0,
                fullName.trim(),
                normalizedPhone,
                email.trim(),
                district.trim(),
                PasswordHasher.hash(password),
                System.currentTimeMillis()
            )
        )
        val user = dao.getUserById(userId)
        setActiveUser(user)
        AuthResult.Success(user.toAuthUser())
    }

    suspend fun loginUser(phone: String, password: String): AuthResult = withContext(Dispatchers.IO) {
        val normalizedPhone = phone.filter { it.isDigit() }
        val user = dao.getUserByPhone(normalizedPhone)
            ?: return@withContext AuthResult.Error("No account found with this phone number.")
        if (user.passwordHash != PasswordHasher.hash(password)) {
            return@withContext AuthResult.Error("Incorrect password. Please try again.")
        }
        setActiveUser(user)
        AuthResult.Success(user.toAuthUser())
    }

    suspend fun logoutUser() = withContext(Dispatchers.IO) {
        dao.clearSession()
        currentUserFlow.value = null
        documentProgressFlow.value = emptyList()
        eligibilityHistoryFlow.value = emptyList()
    }

    suspend fun getSchemes(): List<Scheme> = withContext(Dispatchers.IO) {
        schemesCache ?: jsonAssetReader.readAsset<List<Scheme>>("schemes.json", schemeListType)
            .also { schemesCache = it }
    }

    suspend fun getHospitals(): List<Hospital> = withContext(Dispatchers.IO) {
        hospitalsCache ?: jsonAssetReader.readAsset<List<Hospital>>("hospitals.json", hospitalListType)
            .also { hospitalsCache = it }
    }

    suspend fun evaluateAndSave(answers: EligibilityAnswers): List<EligibleSchemeResult> {
        val schemes = getSchemes()
        val results = EligibilityEngine.evaluate(answers, schemes)
        if (answers.isComplete()) {
            saveEligibilityHistory(answers, results.map { it.scheme.id })
        }
        return results
    }

    fun observeDocumentProgress(): Flow<List<DocumentProgressEntity>> {
        return documentProgressFlow.asStateFlow()
    }

    fun observeEligibilityHistory(): Flow<List<EligibilityHistoryEntity>> {
        return eligibilityHistoryFlow.asStateFlow()
    }

    suspend fun refreshDocumentProgress() = withContext(Dispatchers.IO) {
        documentProgressFlow.value = dao.getDocumentProgress(currentUserId())
    }

    suspend fun refreshEligibilityHistory() = withContext(Dispatchers.IO) {
        eligibilityHistoryFlow.value = dao.getEligibilityHistory(currentUserId())
    }

    suspend fun setDocumentChecked(schemeId: String, documentName: String, isChecked: Boolean) {
        withContext(Dispatchers.IO) {
            dao.upsertDocumentProgress(
                DocumentProgressEntity(
                    currentUserId(),
                    schemeId,
                    documentName,
                    isChecked,
                    System.currentTimeMillis()
                )
            )
            documentProgressFlow.value = dao.getDocumentProgress(currentUserId())
        }
    }

    private suspend fun saveEligibilityHistory(
        answers: EligibilityAnswers,
        eligibleSchemeIds: List<String>
    ) = withContext(Dispatchers.IO) {
        dao.insertEligibilityHistory(
            EligibilityHistoryEntity(
                0,
                currentUserId(),
                System.currentTimeMillis(),
                answers.annualIncome ?: 0,
                answers.hasBplCard == true,
                answers.occupation?.name.orEmpty(),
                answers.residenceType?.name.orEmpty(),
                answers.hasSeniorCitizen == true,
                answers.hasDisability == true,
                answers.familyMembers ?: 0,
                eligibleSchemeIds.joinToString(",")
            )
        )
        eligibilityHistoryFlow.value = dao.getEligibilityHistory(currentUserId())
    }

    private fun currentUserId(): Long {
        return currentUserFlow.value?.id ?: 0L
    }

    private fun setActiveUser(user: UserEntity) {
        dao.upsertSession(SessionEntity("current", user.id, System.currentTimeMillis()))
        currentUserFlow.value = user.toAuthUser()
        refreshUserScopedData()
    }

    private fun refreshUserScopedData() {
        val userId = currentUserId()
        documentProgressFlow.value = if (userId == 0L) emptyList() else dao.getDocumentProgress(userId)
        eligibilityHistoryFlow.value = if (userId == 0L) emptyList() else dao.getEligibilityHistory(userId)
    }

    private fun UserEntity.toAuthUser(): AuthUser {
        return AuthUser(
            id = id,
            fullName = fullName,
            phone = phone,
            email = email,
            district = district
        )
    }
}
