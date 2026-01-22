package com.opensociety.sparrow.Repository

import com.opensociety.sparrow.Models.Photo
import com.opensociety.sparrow.api.ApiService
import retrofit2.Response

class PhotoRepository(private val apiService: ApiService) {
    suspend fun getPhotos(): List<Photo> {
        return apiService.getPhotos()
    }

    suspend fun postPhoto(photo: Photo): Response<Photo> {
        return apiService.postPhoto(photo)
    }
}
