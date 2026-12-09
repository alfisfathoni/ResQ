package com.example.resq.data.remote

import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ResQApiService {

    // ── Auth & Profile ───────────────────────────────────────────────────────

    @POST("api/auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<ApiResponse<UserDto>>

    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): Response<ApiResponse<LoginData>>

    @POST("api/auth/social")
    suspend fun socialLogin(@Body body: SocialLoginRequest): Response<ApiResponse<LoginData>>

    @POST("api/auth/refresh")
    suspend fun refreshToken(@Body body: RefreshRequest): Response<ApiResponse<RefreshData>>

    @POST("api/auth/forgot-password")
    suspend fun forgotPassword(@Body body: ForgotPasswordRequest): Response<ApiResponse<Any?>>

    @POST("api/auth/resend-verification")
    suspend fun resendVerification(@Body body: ResendVerificationRequest): Response<ApiResponse<Any?>>

    @GET("api/auth/profile")
    suspend fun getProfile(): Response<ApiResponse<UserDto>>

    @PUT("api/auth/profile")
    suspend fun updateProfile(@Body body: UpdateProfileRequest): Response<ApiResponse<UserDto>>

    @DELETE("api/auth/profile")
    suspend fun deleteProfile(): Response<ApiResponse<Any?>>

    @POST("api/auth/logout")
    suspend fun logout(@Body body: LogoutRequest): Response<ApiResponse<Any?>>

    // ── Emergency Contacts ───────────────────────────────────────────────────

    @GET("api/emergency-contacts")
    suspend fun getEmergencyContacts(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
    ): Response<PaginatedResponse<EmergencyContactDto>>

    @POST("api/emergency-contacts")
    suspend fun createEmergencyContact(
        @Body body: CreateEmergencyContactRequest,
    ): Response<ApiResponse<EmergencyContactDto>>

    @PUT("api/emergency-contacts/{id}")
    suspend fun updateEmergencyContact(
        @Path("id") id: String,
        @Body body: UpdateEmergencyContactRequest,
    ): Response<ApiResponse<EmergencyContactDto>>

    @DELETE("api/emergency-contacts/{id}")
    suspend fun deleteEmergencyContact(@Path("id") id: String): Response<ApiResponse<Any?>>

    // ── Reports, Media, Likes, Comments, Hotspots ────────────────────────────

    @GET("api/reports")
    suspend fun getReports(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Query("category") category: String? = null,
        @Query("lat") lat: Double? = null,
        @Query("lng") lng: Double? = null,
        @Query("radiusKm") radiusKm: Double? = null,
        @Query("sort") sort: String? = null,
    ): Response<PaginatedResponse<ReportDto>>

    @GET("api/reports/mine")
    suspend fun getMyReports(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
    ): Response<PaginatedResponse<ReportDto>>

    @POST("api/reports")
    suspend fun createReport(@Body body: CreateReportRequest): Response<ApiResponse<ReportDto>>

    @Multipart
    @POST("api/reports/{reportId}/media")
    suspend fun uploadReportMedia(
        @Path("reportId") reportId: String,
        @Part file: MultipartBody.Part,
    ): Response<ApiResponse<ReportMediaDto>>

    @POST("api/reports/{id}/like")
    suspend fun likeReport(@Path("id") id: String): Response<ApiResponse<LikeToggleData>>

    @DELETE("api/reports/{id}/like")
    suspend fun unlikeReport(@Path("id") id: String): Response<ApiResponse<LikeToggleData>>

    @GET("api/reports/{id}/comments")
    suspend fun getReportComments(
        @Path("id") id: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 50,
    ): Response<PaginatedResponse<ReportCommentDto>>

    @POST("api/reports/{id}/comments")
    suspend fun createReportComment(
        @Path("id") id: String,
        @Body body: CreateCommentRequest,
    ): Response<ApiResponse<ReportCommentDto>>

    @DELETE("api/reports/{id}/comments/{commentId}")
    suspend fun deleteReportComment(
        @Path("id") id: String,
        @Path("commentId") commentId: String,
    ): Response<ApiResponse<Any?>>

    @GET("api/reports/hotspots")
    suspend fun getHotspots(
        @Query("lat") lat: Double,
        @Query("lng") lng: Double,
        @Query("radiusKm") radiusKm: Double = 5.0,
        @Query("days") days: Int = 30,
    ): Response<ApiResponse<List<HotspotDto>>>

    // ── Facilities ───────────────────────────────────────────────────────────

    @GET("api/facilities")
    suspend fun getNearbyFacilities(
        @Query("lat") lat: Double,
        @Query("lng") lng: Double,
        @Query("radiusKm") radiusKm: Double = 10.0,
        @Query("type") type: String? = null,
        @Query("limit") limit: Int = 30,
    ): Response<ApiResponse<List<FacilityDto>>>

    // ── SOS ──────────────────────────────────────────────────────────────────

    @POST("api/sos")
    suspend fun triggerSos(@Body body: TriggerSosRequest): Response<ApiResponse<SosTriggerData>>

    @GET("api/sos/active")
    suspend fun getActiveSos(): Response<ApiResponse<SosAlertDto?>>

    @PATCH("api/sos/{id}/resolve")
    suspend fun resolveSos(
        @Path("id") id: String,
        @Body body: ResolveSosRequest = ResolveSosRequest("CANCELLED"),
    ): Response<ApiResponse<SosAlertDto>>

    // ── Guides ───────────────────────────────────────────────────────────────

    @GET("api/guides")
    suspend fun getGuides(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 30,
    ): Response<PaginatedResponse<GuideDto>>

    @POST("api/guides")
    suspend fun createGuide(@Body body: CreateGuideRequest): Response<ApiResponse<GuideDto>>

    @DELETE("api/guides/{id}")
    suspend fun deleteGuide(@Path("id") id: String): Response<ApiResponse<Any?>>

    // ── Friendship, Sharing Sessions, Location, Users ────────────────────────

    @GET("api/users/search")
    suspend fun searchUsers(
        @Query("q") query: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
    ): Response<PaginatedResponse<UserSearchDto>>

    @POST("api/friendships/request")
    suspend fun sendFriendRequest(@Body body: FriendRequestBody): Response<ApiResponse<FriendshipDto>>

    @GET("api/friendships")
    suspend fun getFriends(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 30,
    ): Response<PaginatedResponse<FriendshipDto>>

    @GET("api/friendships/requests")
    suspend fun getFriendRequests(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 30,
    ): Response<PaginatedResponse<FriendshipDto>>

    @PATCH("api/friendships/{id}/accept")
    suspend fun acceptFriendRequest(@Path("id") id: String): Response<ApiResponse<FriendshipDto>>

    @PATCH("api/friendships/{id}/reject")
    suspend fun rejectFriendRequest(@Path("id") id: String): Response<ApiResponse<FriendshipDto>>

    @POST("api/sharing-sessions")
    suspend fun startSharingSession(@Body body: StartSharingRequest): Response<ApiResponse<List<SharingSessionDto>>>

    @GET("api/sharing-sessions/active")
    suspend fun getActiveSharingSessions(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 30,
    ): Response<PaginatedResponse<SharingSessionDto>>

    @PATCH("api/sharing-sessions/{id}/stop")
    suspend fun stopSharingSession(
        @Path("id") id: String,
        @Body body: StopSharingRequest = StopSharingRequest(false),
    ): Response<ApiResponse<List<SharingSessionDto>>>

    @PUT("api/location")
    suspend fun updateLiveLocation(@Body body: UpdateLocationRequest): Response<ApiResponse<OwnerLocationDto>>

    // ── Admin ────────────────────────────────────────────────────────────────

    @GET("api/admin/stats")
    suspend fun getAdminStats(): Response<ApiResponse<AdminStatsDto>>

    @GET("api/admin/users")
    suspend fun getAdminUsers(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 50,
    ): Response<PaginatedResponse<AdminUserDto>>

    @GET("api/admin/reports")
    suspend fun getAdminReports(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 50,
    ): Response<PaginatedResponse<AdminReportDto>>

    @PATCH("api/admin/reports/{id}/status")
    suspend fun updateAdminReportStatus(
        @Path("id") id: String,
        @Body body: UpdateReportStatusRequest,
    ): Response<ApiResponse<AdminReportDto>>

    @DELETE("api/admin/reports/{id}")
    suspend fun deleteAdminReport(@Path("id") id: String): Response<ApiResponse<Any?>>
}
