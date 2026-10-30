package com.devdoots.vyomacre.data

import android.content.Context
import com.google.gson.Gson
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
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
    val role: String = "seeker"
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
    val role: String
)

data class LoginRequest(val email: String, val password: String)

/* ------------------------------- Roofs ---------------------------- */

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
    val verification_message: String? = null,
    val created_at: String? = null
)

data class RoofCreateRequest(
    val area_sqft: Double?,
    val roof_type: String,
    val latitude: Double,
    val longitude: Double
)

data class RoofStatusUpdate(val status: String)

/* ------------------------------ Leases ---------------------------- */

data class LeaseDto(
    val id: String = "",
    val roof_id: String = "",
    val company_name: String = "",
    val seeker_id: String? = null,
    val status: String = "pending",
    val created_at: String? = null
)

data class LeaseCreateRequest(val roof_id: String, val company_name: String)
data class LeaseStatusUpdate(val status: String)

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
// 5-minute Gemini answer cache instead of always paying a fresh round trip.
data class AskRequest(val question: String, val context: String = "landing")
data class AskResponseDto(val question: String? = null, val answer: String? = null)

/* ------------------------------ Admin ----------------------------- */

data class AdminStatsDto(
    val total_roofs: Int = 0,
    val pending: Int = 0,
    val verified: Int = 0,
    val leased: Int = 0,
    val total_users: Int = 0,
    val total_leases: Int = 0
)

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

    @PATCH("api/roofs/{id}/status")
    suspend fun updateRoofStatus(
        @Path("id") id: String,
        @Body body: RoofStatusUpdate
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
        @Body body: LeaseStatusUpdate
    ): ApiEnvelope<LeaseDto>

    @GET("api/zones/scanned")
    suspend fun scannedZones(): ApiEnvelope<List<ZoneDto>>

    @POST("api/ai/ask")
    suspend fun askAi(@Body body: AskRequest): ApiEnvelope<AskResponseDto>

    @GET("api/admin/roofs")
    suspend fun adminRoofs(@Query("status") status: String? = null): ApiEnvelope<List<RoofDto>>

    @GET("api/admin/stats")
    suspend fun adminStats(): ApiEnvelope<AdminStatsDto>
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

    /** The AI call goes out to Gemini through the backend, so it gets a much
     *  longer read window (plus Render's free-tier cold start). */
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
