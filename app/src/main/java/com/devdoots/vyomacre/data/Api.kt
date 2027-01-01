package com.devdoots.vyomacre.data

import android.content.Context
import com.google.gson.Gson
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

data class ApiEnvelope<T>(
    val status: String? = null,
    val code: Int? = null,
    val message: String? = null,
    val data: T? = null
)

/* ------------------------------- Auth ----------------------------- */

data class UserDto(
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val role: String = "seeker",
    val upi_id: String? = null
)

data class AuthDataDto(
    val user_id: String? = null,
    val token: String? = null,
    val user: UserDto? = null
)

data class SignupRequest(
    val name: String,
    val email: String,
    val phone: String,
    val password: String,
    val role: String,
    val consent: Boolean = true
)

data class LoginRequest(val email: String, val password: String)
data class ForgotPasswordRequest(val email: String)
data class ResetPasswordRequest(val token: String, val new_password: String)
data class ChangePasswordRequest(val current_password: String, val new_password: String)
data class UpiIdRequest(val upi_id: String)

data class AuthCapabilitiesDto(
    val google_login: Boolean = false,
    val google_client_id: String? = null,
    val email_reset: Boolean = false
)

/* ------------------------------- Roofs ---------------------------- */

data class RoofMediaDto(
    val id: String = "",
    val url: String = "",
    val media_type: String = "photo",
    val created_at: String? = null
)

data class RoofDto(
    val id: String = "",
    val owner_name: String = "",
    val phone_number: String = "",
    val area_sqft: Double = 0.0,
    val roof_type: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val status: String = "pending",
    val verification_status: String = "pending_verification",
    val gee_estimated_area_sqft: Double? = null,
    val measured_area_sqft: Double? = null,
    val verified_by: String? = null,
    val verification_message: String? = null,
    val created_at: String? = null,
    val media: List<RoofMediaDto> = emptyList()
)

data class RoofCreateRequest(
    val area_sqft: Double?,
    val roof_type: String,
    val latitude: Double,
    val longitude: Double
)

data class RoofStatusUpdate(val status: String)
data class RoofVerifyRequest(val measured_area_sqft: Double? = null, val note: String? = null)
data class RoofMediaCreate(val url: String, val media_type: String, val public_id: String? = null)

data class MediaConfigDto(
    val enabled: Boolean = false,
    val cloud_name: String? = null,
    val upload_preset: String? = null,
    val max_photos: Int = 5,
    val max_videos: Int = 1,
    val min_photos: Int = 2,
    val min_videos: Int = 1,
    val max_video_seconds: Int = 60
)

/* ------------------------------ Leases ---------------------------- */

data class LeaseDto(
    val id: String = "",
    val roof_id: String = "",
    val company_name: String = "",
    val seeker_id: String? = null,
    val status: String = "pending",
    val monthly_rent: Int? = null,
    val lease_months: Int? = null,
    val start_date: String? = null,
    val created_at: String? = null
)

data class LeaseCreateRequest(val roof_id: String, val company_name: String)
data class LeaseStatusUpdate(val status: String)

/** Owner accept/reject, optionally with the agreed terms. */
data class LeaseTermsUpdate(
    val status: String,
    val monthly_rent: Int? = null,
    val lease_months: Int? = null,
    val start_date: String? = null
)

/* ----------------------------- Agreement -------------------------- */

data class AgreementPartyDto(
    val name: String = "",
    val phone: String? = null,
    val email: String? = null,
    val upi_id: String? = null
)

data class AgreementRoofDto(
    val id: String = "",
    val roof_type: String = "",
    val area_sqft: Double = 0.0,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val verification_status: String = "",
    val gee_estimated_area_sqft: Double? = null
)

data class AgreementTermsDto(
    val monthly_rent: Int? = null,
    val lease_months: Int? = null,
    val start_date: String? = null,
    val total_payable: Int? = null
)

data class AgreementDto(
    val agreement_no: String = "",
    val status: String = "",
    val created_at: String? = null,
    val accepted_on: String? = null,
    val lease_id: String = "",
    val roof: AgreementRoofDto = AgreementRoofDto(),
    val owner: AgreementPartyDto = AgreementPartyDto(),
    val seeker: AgreementPartyDto = AgreementPartyDto(),
    val terms: AgreementTermsDto = AgreementTermsDto(),
    val can_edit: Boolean = false
)

/* ---------------------------- Rent ledger ------------------------- */

data class RentEntryDto(
    val id: String = "",
    val period: String = "",
    val amount: Int = 0,
    val status: String = "due",
    val paid_on: String? = null,
    val note: String? = null
)

data class RentSummaryDto(
    val months: Int = 0,
    val total: Int = 0,
    val paid: Int = 0,
    val due: Int = 0
)

data class RentLedgerDto(
    val entries: List<RentEntryDto> = emptyList(),
    val summary: RentSummaryDto = RentSummaryDto(),
    val can_edit: Boolean = false,
    val upi_id: String? = null
)

data class RentMarkUpdate(val status: String, val note: String? = null)
data class RentScheduleResponse(val months: Int = 0)

/* ------------------------------ Zones ----------------------------- */

data class ZoneDto(
    val grid_id: String = "",
    val status: String = "",
    val north: Double = 0.0,
    val south: Double = 0.0,
    val east: Double = 0.0,
    val west: Double = 0.0,
    val gee_estimated_area_sqft: Double? = null,
    val scanned_at: String? = null
)

/* -------------------------------- AI ------------------------------ */

// NOTE: the context string is also the backend's answer-cache namespace.
// The web app uses "landing"; matching it means the app shares the same
// 5-minute answer cache instead of always paying a fresh round trip.
data class AskRequest(val question: String, val context: String = "landing")
data class AskResponseDto(val question: String? = null, val answer: String? = null)

data class AiStatusDto(
    val provider: String? = null,
    val order: List<String> = emptyList(),
    val configured: Boolean = false,
    val models: Map<String, String> = emptyMap()
)

/* ------------------------------ Admin ----------------------------- */

data class AdminStatsDto(
    val total_roofs: Int = 0,
    val pending: Int = 0,
    val verified: Int = 0,
    val leased: Int = 0,
    val total_users: Int = 0,
    val total_leases: Int = 0
)

data class AdminUserDto(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val role: String = "",
    val created_at: String? = null,
    val roofs: Int = 0,
    val requests: Int = 0
)

data class AdminUsersResponse(val total: Int = 0, val users: List<AdminUserDto> = emptyList())

data class AdminLeaseRoofDto(
    val id: String = "",
    val owner_name: String = "",
    val phone_number: String = "",
    val area_sqft: Double = 0.0,
    val roof_type: String = ""
)

data class AdminLeaseSeekerDto(val name: String = "", val email: String = "", val phone: String = "")

data class AdminLeaseDto(
    val id: String = "",
    val status: String = "",
    val company_name: String = "",
    val created_at: String? = null,
    val monthly_rent: Int? = null,
    val lease_months: Int? = null,
    val roof: AdminLeaseRoofDto? = null,
    val seeker: AdminLeaseSeekerDto? = null
)

data class AdminLeasesResponse(val total: Int = 0, val leases: List<AdminLeaseDto> = emptyList())

/* ------------------------------ API ------------------------------- */

interface VyomAcreApi {

    @GET("api/health")
    suspend fun health(): ApiEnvelope<Map<String, Any>>

    @POST("api/auth/signup")
    suspend fun signup(@Body body: SignupRequest): ApiEnvelope<AuthDataDto>

    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): ApiEnvelope<AuthDataDto>

    @GET("api/auth/me")
    suspend fun me(): ApiEnvelope<UserDto>

    @GET("api/auth/capabilities")
    suspend fun capabilities(): ApiEnvelope<AuthCapabilitiesDto>

    @POST("api/auth/forgot-password")
    suspend fun forgotPassword(@Body body: ForgotPasswordRequest): ApiEnvelope<Map<String, Any>>

    @POST("api/auth/reset-password")
    suspend fun resetPassword(@Body body: ResetPasswordRequest): ApiEnvelope<Map<String, Any>>

    @POST("api/auth/change-password")
    suspend fun changePassword(@Body body: ChangePasswordRequest): ApiEnvelope<Map<String, Any>>

    @POST("api/auth/upi-id")
    suspend fun setUpiId(@Body body: UpiIdRequest): ApiEnvelope<UserDto>

    @GET("api/roofs")
    suspend fun roofs(
        @Query("status") status: String? = null,
        @Query("verification") verification: String? = null,
        @Query("min_area") minArea: Double? = null,
        @Query("roof_type") roofType: String? = null,
        @Query("owner_id") ownerId: String? = null
    ): ApiEnvelope<List<RoofDto>>

    @GET("api/roofs/verified")
    suspend fun verifiedRoofs(): ApiEnvelope<List<RoofDto>>

    @GET("api/roofs/owner/{phone}")
    suspend fun roofsByOwner(@Path("phone") phone: String): ApiEnvelope<List<RoofDto>>

    @GET("api/roofs/{id}")
    suspend fun roofById(@Path("id") id: String): ApiEnvelope<RoofDto>

    @POST("api/roofs/add")
    suspend fun addRoof(@Body body: RoofCreateRequest): ApiEnvelope<RoofDto>

    @GET("api/roofs/media-config")
    suspend fun mediaConfig(): ApiEnvelope<MediaConfigDto>

    @POST("api/roofs/{id}/media")
    suspend fun addRoofMedia(
        @Path("id") id: String,
        @Body body: RoofMediaCreate
    ): ApiEnvelope<RoofMediaDto>

    @DELETE("api/roofs/{id}/media/{mediaId}")
    suspend fun deleteRoofMedia(
        @Path("id") id: String,
        @Path("mediaId") mediaId: String
    ): ApiEnvelope<Map<String, Any>>

    @PATCH("api/roofs/{id}/status")
    suspend fun updateRoofStatus(
        @Path("id") id: String,
        @Body body: RoofStatusUpdate
    ): ApiEnvelope<RoofDto>

    @PATCH("api/roofs/{id}/verify")
    suspend fun verifyRoof(
        @Path("id") id: String,
        @Body body: RoofVerifyRequest
    ): ApiEnvelope<RoofDto>

    @PATCH("api/roofs/{id}/reject")
    suspend fun rejectRoof(
        @Path("id") id: String,
        @Body body: RoofVerifyRequest
    ): ApiEnvelope<RoofDto>

    @POST("api/lease-requests")
    suspend fun createLease(@Body body: LeaseCreateRequest): ApiEnvelope<LeaseDto>

    @GET("api/lease-requests/mine")
    suspend fun myLeases(): ApiEnvelope<List<LeaseDto>>

    @GET("api/lease-requests")
    suspend fun ownerLeases(): ApiEnvelope<List<LeaseDto>>

    @PATCH("api/lease-requests/{id}")
    suspend fun updateLease(
        @Path("id") id: String,
        @Body body: LeaseTermsUpdate
    ): ApiEnvelope<LeaseDto>

    @GET("api/lease-requests/{id}/agreement")
    suspend fun agreement(@Path("id") id: String): ApiEnvelope<AgreementDto>

    @GET("api/lease-requests/{id}/rent")
    suspend fun rentLedger(@Path("id") id: String): ApiEnvelope<RentLedgerDto>

    @POST("api/lease-requests/{id}/rent/schedule")
    suspend fun createRentSchedule(@Path("id") id: String): ApiEnvelope<RentScheduleResponse>

    @PATCH("api/lease-requests/{id}/rent/{entryId}")
    suspend fun markRentEntry(
        @Path("id") id: String,
        @Path("entryId") entryId: String,
        @Body body: RentMarkUpdate
    ): ApiEnvelope<RentEntryDto>

    @GET("api/zones/scanned")
    suspend fun scannedZones(): ApiEnvelope<List<ZoneDto>>

    @POST("api/ai/ask")
    suspend fun askAi(@Body body: AskRequest): ApiEnvelope<AskResponseDto>

    @GET("api/ai/status")
    suspend fun aiStatus(): ApiEnvelope<AiStatusDto>

    @GET("api/admin/roofs")
    suspend fun adminRoofs(@Query("status") status: String? = null): ApiEnvelope<List<RoofDto>>

    @GET("api/admin/stats")
    suspend fun adminStats(): ApiEnvelope<AdminStatsDto>

    @GET("api/admin/users")
    suspend fun adminUsers(
        @Query("q") q: String? = null,
        @Query("role") role: String? = null
    ): ApiEnvelope<AdminUsersResponse>

    @GET("api/admin/leases")
    suspend fun adminLeases(@Query("status") status: String? = null): ApiEnvelope<AdminLeasesResponse>

    @DELETE("api/admin/roofs/{id}")
    suspend fun adminDeleteRoof(@Path("id") id: String): ApiEnvelope<Map<String, Any>>
}

/* --------------------------- Session store ------------------------ */

class SessionStore(context: Context) {

    private val prefs = context.getSharedPreferences("vyomacre_session", Context.MODE_PRIVATE)

    var token: String?
        get() = prefs.getString("token", null)
        set(value) = prefs.edit().putString("token", value).apply()

    var user: UserDto?
        get() {
            val raw = prefs.getString("user", null) ?: return null
            return runCatching { Gson().fromJson(raw, UserDto::class.java) }.getOrNull()
        }
        set(value) = prefs.edit().putString("user", Gson().toJson(value)).apply()

    val isLoggedIn: Boolean get() = !token.isNullOrBlank()

    fun save(token: String?, user: UserDto?) {
        prefs.edit().putString("token", token).putString("user", Gson().toJson(user)).apply()
    }

    fun clear() = prefs.edit().clear().apply()
}

/* ------------------------------ Client ---------------------------- */

object ApiClient {

    const val BASE_URL = "https://devdoots-vyomacre-y0gr.onrender.com/"
    const val DISPLAY_HOST = "devdoots-vyomacre-y0gr.onrender.com"

    @Volatile private var service: VyomAcreApi? = null
    @Volatile private var aiService: VyomAcreApi? = null

    private lateinit var session: SessionStore

    fun init(context: Context) { session = SessionStore(context) }
    fun session(): SessionStore = session

    fun api(): VyomAcreApi =
        service ?: synchronized(this) { service ?: build(60, false).also { service = it } }

    /** The AI call goes out to a provider through the backend, so it gets a
     *  much longer read window (plus Render's free-tier cold start). */
    fun ai(): VyomAcreApi =
        aiService ?: synchronized(this) { aiService ?: build(240, true).also { aiService = it } }

    private fun build(readSeconds: Long, verbose: Boolean): VyomAcreApi {
        val logging = HttpLoggingInterceptor().apply {
            level = if (verbose) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
        }

        val client = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(readSeconds, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .callTimeout(readSeconds + 20, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .addInterceptor { chain ->
                val builder = chain.request().newBuilder().header("Accept", "application/json")
                val token = session.token
                if (!token.isNullOrBlank()) builder.header("Authorization", "Bearer $token")
                chain.proceed(builder.build())
            }
            .addInterceptor(logging)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(VyomAcreApi::class.java)
    }
}
