package com.opensociety.sparrow.Models


import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.opensociety.sparrow.Repository.UserSearchRepository
import com.opensociety.sparrow.searchmodels.SearchUserData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserSearchViewModel @Inject constructor(
    private val repository: UserSearchRepository // Assuming you have a repository to handle API calls
) : ViewModel() {

    private val _userProfiles = MutableLiveData<List<SearchUserData>>()
    val userProfiles: LiveData<List<SearchUserData>> get() = _userProfiles

    fun searchUser(username: String) {
        viewModelScope.launch {
            try {
                val response = repository.searchUser(username)
                if (response.isSuccessful) {
                    _userProfiles.value = response.body()?.data ?: emptyList()
                } else {
                    Log.e("UserSearchViewModel", "Search failed: ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("UserSearchViewModel", "Exception during search: ${e.message}")
            }
        }
    }
}







