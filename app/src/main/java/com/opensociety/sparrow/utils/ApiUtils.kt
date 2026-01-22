package com.opensociety.sparrow.utils

import android.util.Log
import com.opensociety.sparrow.Models.ProfileData
import com.opensociety.sparrow.api.ApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ApiUtils @Inject constructor(
    private val apiService: ApiService,
//    private val profileDao: ProfileDao
) {


    fun fetchUserProfileData(
        onSuccess: (ProfileData) -> Unit,
        onFailure: (Throwable) -> Unit
    ) {
        val call = apiService.getUserProfileData()
        call.enqueue(object : Callback<ProfileData> {
            override fun onResponse(call: Call<ProfileData>, response: Response<ProfileData>) {
                Log.d("ApiUtils", "Response code: ${response.code()}")
                Log.d("ApiUtils", "Response body: ${response.body()}")
                Log.d("ApiUtils", "Response message: ${response.message()}")

                if (response.isSuccessful) {
                    val profileData = response.body()
                    if (profileData != null) {
                        Log.d("ApiUtils", "Fetched ProfileData: $profileData")
                        onSuccess(profileData)
                    } else {
                        Log.e("ApiUtils", "ProfileData is null")
                        onFailure(NullPointerException("ProfileData is null"))
                    }
                } else {
                    Log.e("ApiUtils", "Failed to fetch profile data: ${response.message()}")
                    onFailure(HttpException(response)) // ✅ real HttpException
                }
            }

            override fun onFailure(call: Call<ProfileData>, t: Throwable) {
                Log.e("ApiUtils", "Error fetching profile data: ${t.message}")
                onFailure(t)
            }
        })
    }
//    suspend fun fetchPostsByUser(username: String): List<Post> {
//        return apiService.getPostsByUser(username)
//
//    }
    suspend fun fetchOtherUserProfileData(username: String): ProfileData {
        return withContext(Dispatchers.IO) {
            try {
                Log.d("fetchOtherUserProfileData", "Fetching profile data for username: $username")

                val response = apiService.getOtherUserProfile(username)

                if (response.isSuccessful) {
                    val profileData = response.body()
                    Log.d(
                        "fetchOtherUserProfileData",
                        "Profile data fetched successfully for $username: $profileData"
                    )
                    profileData ?: throw NullPointerException("ProfileData is null")
                } else {
                    val errorMessage =
                        "Failed to fetch profile data: ${response.message()}, Code: ${response.code()}, ErrorBody: ${
                            response.errorBody()?.string()
                        }"
                    Log.e("fetchOtherUserProfileData", errorMessage)
                    throw Exception(errorMessage)
                }
            } catch (e: Exception) {
                Log.e(
                    "fetchOtherUserProfileData",
                    "Error while fetching profile data for $username: ${e.message}",
                    e
                )
                throw e
            }
        }

    }
}
// Convert ProfileDetails to ProfileEntity and insert into the database
/*     val profileEntity =
         profileData.profile.data.toProfileEntity(profileData.profile.id)

     CoroutineScope(Dispatchers.IO).launch {
         profileDao.insertProfile(profileEntity)
     }*/

