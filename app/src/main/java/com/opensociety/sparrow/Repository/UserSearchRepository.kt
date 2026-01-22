package com.opensociety.sparrow.Repository


import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.searchmodels.SearchResponse
import retrofit2.Response
import javax.inject.Inject

class UserSearchRepository @Inject constructor(private val apiService: ApiService) {

    suspend fun searchUser(username: String): Response<SearchResponse> {
        return apiService.searchUser(username)
    }
}



