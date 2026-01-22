package com.opensociety.sparrow.Models
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.opensociety.sparrow.Repository.PhotoRepository
import kotlinx.coroutines.launch
import retrofit2.Response


class PhotoViewModel(private val repository: PhotoRepository) : ViewModel() {

    val photos = mutableListOf<Photo>()
    val postPhotoResponse = mutableListOf<Response<Photo>>()

    fun getPhotos() {
        viewModelScope.launch {
            try {
                photos.clear()
                photos.addAll(repository.getPhotos())
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun postPhoto(photo: Photo) {
        viewModelScope.launch {
            try {
                val response = repository.postPhoto(photo)
                postPhotoResponse.add(response)
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
}


