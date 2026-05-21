package com.teka.storemngr.data_layer

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import kotlin.text.toLong


const val DS_REPOSITORY_TAG = "DS_REPOSITORY_TAG"

val Context.onBoardingDataStore: DataStore<Preferences> by preferencesDataStore(name = "on_boarding_pref")
val Context.loggedInDataStore: DataStore<Preferences> by preferencesDataStore(name = "logged_in_pref")


class DataStoreRepository @Inject constructor(
    private val context: Context
) {

    private val onBoardingDataStore = context.onBoardingDataStore
    private val loggedInDataStore = context.loggedInDataStore


    private object PreferencesKey {
        val USER_TOKEN_KEY = stringPreferencesKey(name = "user_token")
        val onBoardingKey = booleanPreferencesKey(name = "on_boarding_completed")
        val isLoggedInKey = booleanPreferencesKey(name = "is_logged_in")
    }

    private object UserPreferencesKey {
        val USER_TOKEN_KEY = stringPreferencesKey("user_token")
        val ROLE_ID = intPreferencesKey("role_id")
        val LOCAL_PASSWORD = stringPreferencesKey("local_password")
        val BRANCH_ID = stringPreferencesKey("branch_id")
        val USER_ID = longPreferencesKey("user_id")
        val USER_NAME = stringPreferencesKey("user_name")
        val MOBILE = stringPreferencesKey("mobile")
        val CATEGORY = stringPreferencesKey("category")

    }


    suspend fun saveLoggedInUserData(userData: UserData) {
        loggedInDataStore.edit { preferences ->
            preferences[UserPreferencesKey.USER_ID] = userData.userID
            preferences[UserPreferencesKey.USER_NAME] = userData.user_name
            preferences[UserPreferencesKey.MOBILE] = userData.mobile
            preferences[UserPreferencesKey.CATEGORY] = userData.category
            preferences[UserPreferencesKey.BRANCH_ID] = userData.branch_id.toString()
            preferences[UserPreferencesKey.LOCAL_PASSWORD] = userData.password
        }
    }

    suspend fun clearUserData() {
        loggedInDataStore.edit { preferences ->
            preferences.remove(UserPreferencesKey.USER_ID)
            preferences.remove(UserPreferencesKey.LOCAL_PASSWORD)
            preferences.remove(UserPreferencesKey.USER_NAME)
            preferences.remove(UserPreferencesKey.BRANCH_ID)
            preferences.remove(UserPreferencesKey.MOBILE)
            preferences.remove(UserPreferencesKey.CATEGORY)
            preferences.remove(UserPreferencesKey.ROLE_ID)

        }
    }


    val isUserLoggedIn: Flow<Boolean> = loggedInDataStore.data
        .map { preferences ->
            val userID = preferences[UserPreferencesKey.USER_ID]
            val branchID = preferences[UserPreferencesKey.BRANCH_ID]
            userID != null && branchID != null
        }

    fun getLoggedInUserData(): Flow<UserData?> = loggedInDataStore.data.map { preferences ->
        UserData(
            userID = preferences[UserPreferencesKey.USER_ID] ?: 0L,
            password = preferences[UserPreferencesKey.LOCAL_PASSWORD] ?: "",
            user_name = preferences[UserPreferencesKey.USER_NAME] ?: "",
            branch_id = preferences[UserPreferencesKey.BRANCH_ID]?.toLong() ?: 0L,
            mobile = preferences[UserPreferencesKey.MOBILE] ?: "",
            category = preferences[UserPreferencesKey.CATEGORY] ?: "",
            manager_id = "",
            loader_id = "",
            agent_id = "",
            staff_id = preferences[UserPreferencesKey.USER_ID] ?: 0L
        )
    }


    suspend fun saveUserData(userData: LoggedInUser) {
        loggedInDataStore.edit { preferences ->
//            preferences[UserPreferencesKey.ROLE_ID] = userData.roles.first().pivot.roleId
        }
    }


    suspend fun saveOnBoardingState(completed: Boolean) {
        onBoardingDataStore.edit { preferences ->
            preferences[PreferencesKey.onBoardingKey] = completed
        }
    }

    suspend fun saveLoggedInState(isLoggedIn: Boolean) {
        loggedInDataStore.edit { preferences ->
            preferences[PreferencesKey.isLoggedInKey] = isLoggedIn
        }
    }

    fun readOnBoardingState(): Flow<Boolean> {
        return onBoardingDataStore.data
            .catch { exception ->
                if (exception is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw exception
                }
            }
            .map { preferences ->
                val onBoardingState = preferences[PreferencesKey.onBoardingKey] ?: false
                onBoardingState
            }
    }


    fun readLoggedInState(): Flow<Boolean> {
        return loggedInDataStore.data
            .catch { exception ->
                if (exception is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw exception
                }
            }
            .map { preferences ->
                val isLoggedIn = preferences[PreferencesKey.isLoggedInKey] ?: false
                isLoggedIn
            }
    }


    // Add to DataStoreRepository.kt

    private object SupabaseUserPreferencesKey {
        val USER_ID = stringPreferencesKey("supabase_user_id")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val USER_PHONE = stringPreferencesKey("user_phone")
        val USER_NAME = stringPreferencesKey("user_display_name")
        val CREATED_AT = stringPreferencesKey("user_created_at")
    }

    suspend fun saveSupabaseUserDetails(
        userId: String,
        email: String?,
        phone: String?,
        userName: String?,
        createdAt: String?
    ) {
        loggedInDataStore.edit { preferences ->
            preferences[SupabaseUserPreferencesKey.USER_ID] = userId
            email?.let { preferences[SupabaseUserPreferencesKey.USER_EMAIL] = it }
            phone?.let { preferences[SupabaseUserPreferencesKey.USER_PHONE] = it }
            userName?.let { preferences[SupabaseUserPreferencesKey.USER_NAME] = it }
            createdAt?.let { preferences[SupabaseUserPreferencesKey.CREATED_AT] = it }
        }
    }

    suspend fun clearSupabaseUserDetails() {
        loggedInDataStore.edit { preferences ->
            preferences.remove(SupabaseUserPreferencesKey.USER_ID)
            preferences.remove(SupabaseUserPreferencesKey.USER_EMAIL)
            preferences.remove(SupabaseUserPreferencesKey.USER_PHONE)
            preferences.remove(SupabaseUserPreferencesKey.USER_NAME)
            preferences.remove(SupabaseUserPreferencesKey.CREATED_AT)
        }
    }

    fun getSupabaseUserDetails(): Flow<SupabaseUserDetails?> = loggedInDataStore.data.map { preferences ->
        val userId = preferences[SupabaseUserPreferencesKey.USER_ID]

        if (userId != null) {
            SupabaseUserDetails(
                userId = userId,
                email = preferences[SupabaseUserPreferencesKey.USER_EMAIL],
                phone = preferences[SupabaseUserPreferencesKey.USER_PHONE],
                userName = preferences[SupabaseUserPreferencesKey.USER_NAME],
                createdAt = preferences[SupabaseUserPreferencesKey.CREATED_AT]
            )
        } else {
            null
        }
    }

    data class SupabaseUserDetails(
        val userId: String,
        val email: String?,
        val phone: String?,
        val userName: String?,
        val createdAt: String?

    )

}