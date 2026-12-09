package com.example.resq.data.remote

import com.google.gson.annotations.SerializedName

// ── Standard Response Envelopes ──────────────────────────────────────────────

data class ApiResponse<T>(
    val status  : String? = null,
    val success : Boolean = false,
    val message : String = "",
    val data    : T? = null,
)

data class PaginationMeta(
    val page       : Int = 1,
    val limit      : Int = 10,
    val total      : Int = 0,
    val totalPages : Int = 1,
)

data class PaginatedResponse<T>(
    val status  : String? = null,
    val success : Boolean = false,
    val message : String = "",
    val data    : List<T> = emptyList(),
    val meta    : PaginationMeta? = null,
)

data class ApiErrorResponse(
    val success : Boolean = false,
    val message : String = "Terjadi kesalahan.",
    val errors  : Map<String, String>? = null,
)

// ── Auth & Profile ───────────────────────────────────────────────────────────

data class RegisterRequest(
    val fullName    : String,
    val username    : String,
    val email       : String,
    val phoneNumber : String,
    val password    : String,
)

data class LoginRequest(
    val identifier : String,
    val password   : String,
)

data class SocialLoginRequest(val provider: String, val email: String, val fullName: String)

data class RefreshRequest(
    val refreshToken : String,
)

data class ForgotPasswordRequest(
    val email : String,
)

data class ResendVerificationRequest(
    val email : String,
)

data class LogoutRequest(
    val refreshToken : String,
)

data class UpdateProfileRequest(
    val fullName       : String? = null,
    val phoneNumber    : String? = null,
    val profilePicture : String? = null,
)

data class UserDto(
    val id             : String = "",
    val fullName       : String = "",
    val username       : String = "",
    val email          : String = "",
    val phoneNumber    : String? = null,
    val profilePicture : String? = null,
    val role           : String = "USER",
    val isVerified     : Boolean = false,
    val createdAt      : String? = null,
)

data class LoginData(
    val accessToken  : String = "",
    val refreshToken : String = "",
    val user         : UserDto = UserDto(),
)

data class RefreshData(
    val accessToken : String = "",
)

// ── Emergency Contacts ───────────────────────────────────────────────────────

data class EmergencyContactDto(
    val id           : String = "",
    val userId       : String = "",
    val contactName  : String = "",
    val phoneNumber  : String = "",
    val relationship : String? = null,
    val priority     : Int = 1,
    val createdAt    : String? = null,
)

data class CreateEmergencyContactRequest(
    val contactName  : String,
    val phoneNumber  : String,
    val relationship : String? = null,
    val priority     : Int? = null,
)

data class UpdateEmergencyContactRequest(
    val contactName  : String? = null,
    val phoneNumber  : String? = null,
    val relationship : String? = null,
    val priority     : Int? = null,
)

// ── Incident Reports, Media, Likes, Comments, Hotspots ───────────────────────

data class ReportAuthorDto(
    val id             : String = "",
    val username       : String = "",
    val fullName       : String = "",
    val profilePicture : String? = null,
)

data class ReportMediaDto(
    val id        : String = "",
    val reportId  : String = "",
    val mediaUrl  : String = "",
    val mediaType : String = "IMAGE",
    val createdAt : String? = null,
)

data class ReportDto(
    val id           : String = "",
    val userId       : String? = null,
    val category     : String = "OTHER",
    val title        : String = "",
    val description  : String? = null,
    val latitude     : Double = 0.0,
    val longitude    : Double = 0.0,
    val status       : String = "SUBMITTED",
    val statusNote   : String? = null,
    val isAnonymous  : Boolean = false,
    val createdAt    : String = "",
    val updatedAt    : String? = null,
    val author       : ReportAuthorDto? = null,
    val media        : ReportMediaDto? = null,
    val isMine       : Boolean = false,
    val likeCount    : Int = 0,
    val commentCount : Int = 0,
    val likedByMe    : Boolean = false,
    val distanceKm   : Double? = null,
)

data class CreateReportRequest(
    val category    : String,
    val title       : String? = null,
    val description : String? = null,
    val latitude    : Double,
    val longitude   : Double,
    val isAnonymous : Boolean = false,
)

data class LikeToggleData(
    val reportId  : String = "",
    val liked     : Boolean = false,
    val likeCount : Int = 0,
)

data class ReportCommentDto(
    val id        : String = "",
    val reportId  : String = "",
    val content   : String = "",
    val createdAt : String = "",
    val author    : ReportAuthorDto? = null,
    val isMine    : Boolean = false,
)

data class CreateCommentRequest(
    val content : String,
)

data class HotspotDto(
    val latitude    : Double = 0.0,
    val longitude   : Double = 0.0,
    val count       : Int = 0,
    val topCategory : String = "OTHER",
    val level       : String = "LOW",
)

// ── Facilities ───────────────────────────────────────────────────────────────

data class FacilityDto(
    val id         : String = "",
    val name       : String = "",
    val type       : String = "HOSPITAL",
    val address    : String? = null,
    val phone      : String? = null,
    val latitude   : Double = 0.0,
    val longitude  : Double = 0.0,
    val distanceKm : Double? = null,
)

// ── SOS ──────────────────────────────────────────────────────────────────────

data class TriggerSosRequest(
    val category  : String, // POLICE, MEDICAL, FIRE
    val latitude  : Double,
    val longitude : Double,
    val message   : String? = null,
)

data class ResolveSosRequest(
    val status : String = "CANCELLED", // RESOLVED or CANCELLED
)

data class SosAlertDto(
    val id         : String = "",
    val category   : String = "MEDICAL",
    val status     : String = "ACTIVE",
    val latitude   : Double = 0.0,
    val longitude  : Double = 0.0,
    val message    : String? = null,
    val createdAt  : String = "",
    val resolvedAt : String? = null,
)

data class SosContactPreviewDto(
    val contactName : String = "",
    val phoneNumber : String = "",
    val priority    : Int = 1,
)

data class SosTriggerData(
    val alert             : SosAlertDto = SosAlertDto(),
    val emergencyContacts : List<SosContactPreviewDto> = emptyList(),
    val shareText         : String = "",
)

// ── Guides ───────────────────────────────────────────────────────────────────

data class GuideDto(
    val id        : String = "",
    val title     : String = "",
    val content   : String = "",
    val thumbnail : String? = null,
    val createdAt : String? = null,
)

data class CreateGuideRequest(
    val title     : String,
    val content   : String,
    val thumbnail : String? = null,
)

// ── Friendship, Sharing Sessions, Location, & Users ──────────────────────────

data class UserSearchDto(
    val id               : String = "",
    val fullName         : String = "",
    val username         : String = "",
    val profilePicture   : String? = null,
    val phoneNumber      : String? = null,
    val friendshipStatus : String? = null,
    val createdAt        : String? = null,
)

data class FriendRequestBody(
    val addresseeId : String,
)

data class FriendshipDto(
    val id          : String = "",
    val requesterId : String = "",
    val addresseeId : String = "",
    val status      : String = "PENDING",
    val requester   : UserSearchDto? = null,
    val addressee   : UserSearchDto? = null,
    val createdAt   : String? = null,
)

data class DestinationDto(
    val name      : String? = null,
    val latitude  : Double = 0.0,
    val longitude : Double = 0.0,
)

data class OwnerLocationDto(
    val latitude  : Double = 0.0,
    val longitude : Double = 0.0,
    val updatedAt : String? = null,
)

data class SharingSessionDto(
    val id            : String = "",
    val ownerId       : String = "",
    val viewerId      : String = "",
    val isActive      : Boolean = true,
    val startedAt     : String? = null,
    val endedAt       : String? = null,
    val expiresAt     : String? = null,
    val destination   : DestinationDto? = null,
    val owner         : ReportAuthorDto? = null,
    val viewer        : ReportAuthorDto? = null,
    val ownerLocation : OwnerLocationDto? = null,
)

data class StartSharingRequest(
    val viewerIds       : List<String>? = null,
    val durationMinutes : Int = 120,
    val destination     : DestinationDto? = null,
)

data class StopSharingRequest(
    val arrived : Boolean = false,
)

data class UpdateLocationRequest(
    val latitude  : Double,
    val longitude : Double,
)

// ── Admin ────────────────────────────────────────────────────────────────────

data class AdminStatsUsersDto(
    val total        : Int = 0,
    val verified     : Int = 0,
    val newLast7Days : Int = 0,
)

data class AdminStatsReportsDto(
    val total     : Int = 0,
    val last24h   : Int = 0,
    val last7Days : Int = 0,
)

data class AdminStatsSosDto(
    val total   : Int = 0,
    val active  : Int = 0,
    val last24h : Int = 0,
)

data class AdminStatsFacilitiesDto(
    val total : Int = 0,
)

data class AdminStatsDto(
    val users      : AdminStatsUsersDto = AdminStatsUsersDto(),
    val reports    : AdminStatsReportsDto = AdminStatsReportsDto(),
    val sos        : AdminStatsSosDto = AdminStatsSosDto(),
    val facilities : AdminStatsFacilitiesDto = AdminStatsFacilitiesDto(),
)

data class AdminUserDto(
    val id          : String = "",
    val fullName    : String = "",
    val username    : String = "",
    val email       : String = "",
    val phoneNumber : String? = null,
    val role        : String = "USER",
    val isVerified  : Boolean = false,
    val createdAt   : String? = null,
)

data class AdminReportAuthorDto(
    val id          : String = "",
    val fullName    : String = "",
    val username    : String = "",
    val phoneNumber : String? = null,
)

data class AdminReportDto(
    val id          : String = "",
    val category    : String = "OTHER",
    val title       : String = "",
    val description : String? = null,
    val status      : String = "SUBMITTED",
    val statusNote  : String? = null,
    val isAnonymous : Boolean = false,
    val createdAt   : String = "",
    val author      : AdminReportAuthorDto? = null,
)

data class UpdateReportStatusRequest(
    val status     : String,
    val statusNote : String? = null,
)
