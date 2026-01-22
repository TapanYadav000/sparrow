package com.opensociety.sparrow.onboard

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.opensociety.sparrow.Models.User
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.collegename.College
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel

class SignUpViewModel @Inject constructor(
    val apiService: ApiService
) : ViewModel() {
//    val user = MutableLiveData(User())
 /*   val selectedCollege: LiveData<College?> = _selectedCollege

    fun selectCollege(college: College) {
        _selectedCollege.value = college
    }*/
//    fun updateUser(username: String? = null, email: String? = null, password: String? = null) {
//        val currentUser = user.value ?: User()
//        user.value = currentUser.copy(
//            username = username ?: currentUser.username,
////            email = email ?: currentUser.email,
//            password = password ?: currentUser.password
//        )
    }
//}

