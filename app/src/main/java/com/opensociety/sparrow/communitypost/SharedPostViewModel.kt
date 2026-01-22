package com.opensociety.sparrow.communitypost

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class SharedPostViewModel : ViewModel() {
    private val _posts = MutableLiveData<List<Post>>()
    val posts: LiveData<List<Post>> get() = _posts

    private val _startPosition = MutableLiveData<Int>()
    val startPosition: LiveData<Int> get() = _startPosition

    private val _userInfo = MutableLiveData<UserInfo>()
    val userInfo: LiveData<UserInfo> get() = _userInfo

    // Combined LiveData of posts and userInfo
    val combinedData = MediatorLiveData<Pair<List<Post>, UserInfo>>().apply {
        var currentPosts: List<Post>? = null
        var currentUserInfo: UserInfo? = null

        addSource(_posts) { posts ->
            currentPosts = posts
            if (currentPosts != null && currentUserInfo != null) {
                value = Pair(currentPosts!!, currentUserInfo!!)
            }
        }

        addSource(_userInfo) { user ->
            currentUserInfo = user
            if (currentPosts != null && currentUserInfo != null) {
                value = Pair(currentPosts!!, currentUserInfo!!)
            }
        }
    }

    fun setPosts(postList: List<Post>, position: Int) {
        Log.d("SharedPostViewModel", "Setting posts. Size: ${postList.size}")
        _posts.value = postList
        _startPosition.value = position
    }

    fun setUserInfo(userInfo: UserInfo) {
        _userInfo.value = userInfo
    }
}

