package com.opensociety.sparrow.api

import com.opensociety.sparrow.Models.ApiResponse
import com.opensociety.sparrow.Models.Feedback
import com.opensociety.sparrow.Models.Liked
import com.opensociety.sparrow.Models.LoginRequest
import com.opensociety.sparrow.Models.LoginResponse
import com.opensociety.sparrow.Models.Photo
import com.opensociety.sparrow.Models.ProfileData
import com.opensociety.sparrow.Models.ReelResponse
import com.opensociety.sparrow.Models.UploadPhotoResponse
import com.opensociety.sparrow.Models.UploadProfileRequest
import com.opensociety.sparrow.Models.UploadProfileResponse
import com.opensociety.sparrow.Models.User
import com.opensociety.sparrow.Models.VerifyOtpRequest
import com.opensociety.sparrow.Models.VerifyOtpResponse
import com.opensociety.sparrow.chats.BlockUserRequest
import com.opensociety.sparrow.chats.BlockUserResponse
import com.opensociety.sparrow.chats.ChatHistoryResponse
import com.opensociety.sparrow.chats.ReportMessageRequest
import com.opensociety.sparrow.chats.TruthDare
import com.opensociety.sparrow.collegename.AddCollegeRequest
import com.opensociety.sparrow.collegename.AddCollegeResponse
import com.opensociety.sparrow.collegename.CollegeRequest
import com.opensociety.sparrow.collegename.CollegeResponse
import com.opensociety.sparrow.communitypost.AddCommentRequest
import com.opensociety.sparrow.communitypost.CommentPostResponse
import com.opensociety.sparrow.communitypost.CommentReply
import com.opensociety.sparrow.communitypost.CommentResponse
import com.opensociety.sparrow.communitypost.CommunityResponse
import com.opensociety.sparrow.communitypost.ReplyResponse
import com.opensociety.sparrow.communitypost.response.GetPostByIdResponse
import com.opensociety.sparrow.fragments.response.ProfileResponse
import com.opensociety.sparrow.gamemessage.TruthAndDareRequest
import com.opensociety.sparrow.home.GenericResponse
import com.opensociety.sparrow.home.ReportRequest
import com.opensociety.sparrow.inboxdata.DataModel
import com.opensociety.sparrow.notification.ReceiveNotificationResponse
import com.opensociety.sparrow.notification.SendNotificationResponse
import com.opensociety.sparrow.notifications.data.ConnectionRequest
import com.opensociety.sparrow.notifications.data.ConnectionStatusRequest
import com.opensociety.sparrow.notifications.data.DeleteConnectionRequest
import com.opensociety.sparrow.notifications.data.NotificationResponse
import com.opensociety.sparrow.password.OtpRequest
import com.opensociety.sparrow.password.OtpResponse
import com.opensociety.sparrow.password.ResetPasswordActivity
import com.opensociety.sparrow.payment.MembershipResponse
import com.opensociety.sparrow.payment.OrderData
import com.opensociety.sparrow.payment.OrderResponse
import com.opensociety.sparrow.payment.PaymentVerificationRequest
import com.opensociety.sparrow.payment.PaymentVerificationResponse
import com.opensociety.sparrow.payment.RazorpayKeyResponse
import com.opensociety.sparrow.profile.ConnectionResponse
import com.opensociety.sparrow.profile.ReportUserRequest
import com.opensociety.sparrow.profile.ReportUserResponse
import com.opensociety.sparrow.profile.UpdatePhotoResponse
import com.opensociety.sparrow.profile.UpdateProfileRequest
import com.opensociety.sparrow.searchmodels.SearchResponse
import com.opensociety.sparrow.settings.AboutResponse
import com.opensociety.sparrow.settings.ChangePasswordRequest
import com.opensociety.sparrow.settings.ChangePasswordResponse
import com.opensociety.sparrow.settings.HelpResponse
import com.opensociety.sparrow.settings.PrivacyResponse
import com.opensociety.sparrow.settings.TermsResponse
import com.opensociety.sparrow.tokens.RefreshTokenRequest
import com.opensociety.sparrow.tokens.RefreshTokenResponse
import com.opensociety.sparrow.userprofile.UserPostsResponse
import com.opensociety.sparrow.verification.VerificationStatusResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.Call
import retrofit2.http.DELETE
import retrofit2.http.Multipart
import retrofit2.http.Part
import retrofit2.http.PartMap
import retrofit2.http.Path
import retrofit2.http.QueryMap

interface ApiService {
    @POST("auth/register")
    fun registerUser(@Body user: User): Call<Unit>

    @GET("profile/checkProfile")
    suspend fun checkProfile(): Response<com.opensociety.sparrow.checkProfile.ProfileCheckResponse>

    @POST("auth/checkusername")
    fun checkUsername(@Body request: Map<String, String>): Call<Void>

    @POST("auth/register/verifyotp")
    fun verifyOtp(@Body request: VerifyOtpRequest): Call<VerifyOtpResponse>

    @POST("profile/createProfile")
    suspend fun createProfile(
        @Body profileData: UploadProfileRequest
    ): Response<UploadProfileResponse>

    @Multipart
    @POST("profile/createProfile/mainPhoto")
    suspend fun uploadProfileImage(
        @Part attachments: MultipartBody.Part
    ): Response<UploadProfileResponse>

    // College Name Search
    @GET("search/college")
    suspend fun searchColleges(@Query("collegeQuery") query: String): CollegeResponse

    @POST("/college/addCollege")
    suspend fun AddCollege(
        @Body collegeRequest: AddCollegeRequest
    ): Response<AddCollegeResponse>

    @GET("/feedback")
    suspend fun getFeedback(): Response<List<Feedback>>

    @POST("user/blockUser")
    suspend fun blockUser(
        @Body blockUserRequest: BlockUserRequest
    ): Response<BlockUserResponse>


    @POST("profile/createProfile/addCollege")
    suspend fun addCollege(@Body body: CollegeRequest): AddCollegeResponse

    //Login
    @POST("auth/login")
    suspend fun login(@Body loginRequest: LoginRequest): Response<LoginResponse>

    //Refresh Token
    @POST("auth/refresh")
    suspend fun refreshToken(@Body request: RefreshTokenRequest): Response<RefreshTokenResponse>


    @GET("photos")
    suspend fun getPhotos(): List<Photo>

    //HomePage
    @GET("profileServe")
    suspend fun getReels(@Query("lastId") lastId: String?): ReelResponse

    //HomePage message button
    @POST("chat/sendRequest")
    fun sendRequest(@Body requestBody: Map<String, String>): Call<com.opensociety.sparrow.home.ResponseBody>

    //HomePage Like button
    @POST("free/features/like")
    suspend fun likeFeature(
        @Body requestBody: RequestBody
    ): Response<Liked>

    @POST("post/picPost")
    suspend fun postPhoto(@Body photo: Photo): Response<Photo>


    //EditProfile
    @POST("/profile/editProfile")
    fun updateProfile(@Body requestBody: UpdateProfileRequest): Call<Void>


    //Wrong method
//    @GET("profile/getprofile")
//    fun getUserProfile(@Query("username") username: String): Call<ProfileData>


    // UserProfile
    @GET("profile/getMyProfile")
    suspend fun getUserProfile(): Response<ProfileData>

    @GET("/profile/users/me/posts")
    suspend fun getMyPosts(
        @Query("page") page: Int,
         @Query("size") size: Int
    ): Response<ProfileResponse>


    //Edit Profile
    @GET("profile/getMyProfile")
    fun getUserProfileData(): Call<ProfileData>

    //OtherUserProfile
    @GET("profile/getprofile")
    suspend fun getOtherUserProfile(@Query("username") username: String): Response<ProfileData>

    @GET("/profile/users/posts")
    suspend fun getUserPosts(@Query("username") username: String): Response<UserPostsResponse>
    //UserProfilePosts
//    @GET("postServe/userPosts")
//    fun getUserPosts(@Query("page") page: Int): Call<ApiResponse>

//    @GET("search")
//    suspend fun searchUser(@Query("search") username: String): SearchResponse

    //New Search function
    @GET("usersearch/")
    suspend fun searchUser(@Query("user") username: String): Response<SearchResponse>

    //Message
    @GET("chat/myChats") // Replace with your actual endpoint
    fun getUserChats(): Call<DataModel>


    //Chathistory
    @GET("/chat/{chatId}")
    suspend fun getChatHistory(
        @Path("chatId") chatId: String,
        @Query("page") page: Int
    ): Response<ChatHistoryResponse>

    @Multipart
    @POST("profile/createProfile/addPhoto")
    suspend fun uploadPhoto(
        @Part photo: MultipartBody.Part
    ): Response<ResponseBody> // Replace with the actual response type

    //Message Button
    @POST("chat/newChat")
    suspend fun createNewChat(@Body requestBody: RequestBody): Response<ResponseBody>

    //Truth - Dare
    @POST("chat/truthanddare")
    suspend fun getTruthOrDare(@Body request: TruthAndDareRequest): Response<TruthDare>

    // Attachments
    @Multipart
    @POST("chat/sendAttachment")
    suspend fun uploadImage(
        @Part file: MultipartBody.Part,
        @Part("chatId") chatId: RequestBody,
        @Part("content") content: RequestBody,
        @Part("type") type: RequestBody,
        @Part("message") message: RequestBody,
        @Part("isLocal") isLocal: RequestBody,
        @Part("localMessageId") localMessageId: RequestBody,
        @Part("status") status: RequestBody,
        @Part("timestamp") timestamp: RequestBody,
        @Part("members") members: RequestBody,
        @Part("replyToMsg") replyToMsg: RequestBody,
        @Part("username") username: RequestBody
    ): Response<ResponseBody>


    //Payment
    @GET("payment/getkey")
    suspend fun getRazorpayKey(): Response<RazorpayKeyResponse>

    @POST("payment/paymentverification")
    suspend fun verifyPayment(@Body request: PaymentVerificationRequest): Response<PaymentVerificationResponse>

    @GET("altauth/Account")
    fun getAccountDetails(): Call<MembershipResponse>

    @POST("payment/checkout")
    suspend fun createOrder(@Body orderData: OrderData): OrderResponse

    //like notifications
    @GET("free/features/myRequests/recive")
    fun getReceivedLikes(): Call<ReceiveNotificationResponse>

    @GET("free/features/myRequests/sent")
    fun getSentLikes(): Call<SendNotificationResponse>

    //LogOut
    @POST("altauth/logout")
    fun logout(): Call<Void>  // Define the method for logout

    //Change Password
    @POST("altauth/changePassword")
    fun changePassword(
        @Body changePasswordRequest: ChangePasswordRequest
    ): Call<ChangePasswordResponse>

    @Multipart
    @POST("profile/editProfile/mainPhoto")
    suspend fun updateProfilePhoto(
        @Part image: MultipartBody.Part
    ): Response<UpdatePhotoResponse>

    @POST("/report/post")
    suspend fun submitReport(@Body reportRequest: ReportRequest): Response<GenericResponse>

    @POST("report/user")
    suspend fun reportUser(@Body reportRequest: ReportUserRequest): Response<ReportUserResponse>

    @POST("report/message")
    suspend fun reportMessage(@Body reportRequest: ReportMessageRequest): Response<Unit>

    @GET("info/terms")
    fun getTerms(): Call<TermsResponse>

    @GET("info/privacy")
    fun getPrivacyPolicy(): Call<PrivacyResponse>

    @GET("info/about")
    fun getAboutInfo(): Call<AboutResponse>

    @GET("info/help")
    fun getHelpInfo(): Call<HelpResponse>

    @POST("profile/editProfile/deletePhoto")
    suspend fun deletePhoto(@Body photoToDelete: Map<String, String>): Response<Unit>

    @POST("/profile/editProfile/updateMainPhoto")
    suspend fun updateMainPhoto(@Body body: Map<String, String>): Response<Unit>

    @POST("/auth/forgotPassword")
    suspend fun forgotPassword(@Body body: Map<String, String>): Response<Unit>

    @POST("/auth/forgotPassword/verify")
    fun verifyOtp(@Body otpRequest: OtpRequest): Call<OtpResponse>

    @POST("/auth/forgotPassword/change")
    fun resetPassword(@Body request: ResetPasswordActivity.ResetPasswordRequest): Call<Void>


    //Community Post
    @Multipart
    @POST("/community/addPost")
    fun addPost(
        @PartMap data: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part attachments: MultipartBody.Part?
    ): Call<Unit>

    @GET("/community")
    fun getCommunityPosts(
        @QueryMap options: Map<String, @JvmSuppressWildcards Any>
    ): Call<CommunityResponse>

    @GET("community/post")
    suspend fun getPostById(@Query("postId") postId: String): GetPostByIdResponse

    @POST("/community/post/addcomment")
    suspend fun addComment(@Body request: AddCommentRequest): Response<CommentPostResponse>

    @GET("/community/post/comments")
    suspend fun getComments(@Query("post") postId: String): Response<CommentResponse>

    @POST("community/post/addcomment/reply")
    suspend fun replyToComment(
        @Body body: CommentReply
    ):Response<ReplyResponse>

    @GET("community/post/like")
    fun performPostAction(
        @Query("postId") postId: String,
        @Query("action") action: String
    ): Call<Void>

    @GET("/user/notifications")
    suspend fun getUserNotifications(): Response<NotificationResponse>

    //Connections
    @GET("/connections/")
    suspend fun getConnections(): ConnectionResponse

    @POST("/connections/update")
    suspend fun updateConnectionStatus(
        @Body request: ConnectionStatusRequest
    ): Response<ResponseBody>

    @POST("/connections/new")
    suspend fun createConnection(@Body request: ConnectionRequest): Response<ResponseBody>

    @POST("/connections/delete")
    suspend fun deleteConnection(@Body request: DeleteConnectionRequest): Response<ResponseBody>


    @GET("community/post/like")
    fun addLikeOrDislike(
        @Query("postId") postId: String,
        @Query("type") type: String // "like" or "dislike"
    ): Call<Void>

    @GET("community/post/like/remove")
    fun removeLikeOrDislike(
        @Query("postId") postId: String,
        @Query("type") type: String
    ): Call<Void>

    @GET("community/post/share")
    fun sharePost(@Query("postId") postId: String): Call<ResponseBody>

    @Multipart
    @POST("verification/verification-requests")
    suspend fun uploadVerificationFile(
        @Part attachments: MultipartBody.Part
    ): Response<ResponseBody>

    @GET("/verification/verification/status")
    suspend fun getVerificationStatus(): Response<VerificationStatusResponse>

    @DELETE("/community/post/delete")
    fun deletePost(
        @Query("postId") postId: String
    ): Call<Void>

}
