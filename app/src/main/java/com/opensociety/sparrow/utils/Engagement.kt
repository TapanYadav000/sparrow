package com.opensociety.sparrow.utils

import android.util.Log
import com.opensociety.sparrow.api.ApiService
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response



object Engagement {

    fun triggerPostAction(
        postId: String,
        actionType: String,
        apiService: ApiService
    ) {
        apiService.addLikeOrDislike(postId, actionType).enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful) {
                    Log.d("Engagement", "Successfully posted $actionType for $postId")
                } else {
                    Log.e("Engagement", "Failed with code ${response.code()} while posting $actionType")
                }
            }

            override fun onFailure(call: Call<Void>, t: Throwable) {
                Log.e("Engagement", "Failed to post $actionType for $postId", t)
            }
        })
    }

    fun triggerRemoveAction(
        postId: String,
        actionType: String,
        apiService: ApiService
    ) {
        apiService.removeLikeOrDislike(postId, actionType).enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful) {
                    Log.d("Engagement", "Successfully removed engagement for $postId")
                } else {
                    Log.e("Engagement", "Failed with code ${response.code()} while removing engagement")
                }
            }

            override fun onFailure(call: Call<Void>, t: Throwable) {
                Log.e("Engagement", "Failed to remove engagement for $postId", t)
            }
        })
    }
}
