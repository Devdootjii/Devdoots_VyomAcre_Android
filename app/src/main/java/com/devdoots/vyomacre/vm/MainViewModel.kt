package com.devdoots.vyomacre.vm

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.devdoots.vyomacre.data.*
import com.google.gson.Gson
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class ChatLine(val fromUser: Boolean, val text: String, val failed: Boolean = false)

class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val api = ApiClient.api()
    private val ai = ApiClient.ai()
    private val session = ApiClient.session()

    private val _user = MutableStateFlow(session.user)
    val user: StateFlow<UserDto?> = _user

    private val _loggedIn = MutableStateFlow(session.isLoggedIn)
    val loggedIn: StateFlow<Boolean> = _loggedIn

    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _toast = MutableStateFlow<String?>(null)
    val toast: StateFlow<String?> = _toast

    fun consumeToast() { _toast.value = null }
    fun consumeError() { _error.value = null }

    private val _roofs = MutableStateFlow<List<RoofDto>>(emptyList())
    val roofs: StateFlow<List<RoofDto>> = _roofs

    private val _verified = MutableStateFlow<List<RoofDto>>(emptyList())
    val verified: StateFlow<List<RoofDto>> = _verified

    private val _myRoofs = MutableStateFlow<List<RoofDto>>(emptyList())
    val myRoofs: StateFlow<List<RoofDto>> = _myRoofs

    private val _myLeases = MutableStateFlow<List<LeaseDto>>(emptyList())
    val myLeases: StateFlow<List<LeaseDto>> = _myLeases

    private val _incomingLeases = MutableStateFlow<List<LeaseDto>>(emptyList())
    val incomingLeases: StateFlow<List<LeaseDto>> = _incomingLeases

    private val _zones = MutableStateFlow<List<ZoneDto>>(emptyList())
    val zones: StateFlow<List<ZoneDto>> = _zones

    private val _stats = MutableStateFlow<AdminStatsDto?>(null)
    val stats: StateFlow<AdminStatsDto?> = _stats

    private val _adminRoofs = MutableStateFlow<List<RoofDto>>(emptyList())
    val adminRoofs: StateFlow<List<RoofDto>> = _adminRoofs

    private val _detail = MutableStateFlow<RoofDto?>(null)
    val detail: StateFlow<RoofDto?> = _detail

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _chat = MutableStateFlow(
        listOf(
            ChatLine(
                false,
                "Namaste! Main VyomAcre ka AI assistant hoon. Rooftop list karna, satellite verification, lease process — kuch bhi poochhiye, Hindi ya English me."
            )
        )
    )
    val chat: StateFlow<List<ChatLine>> = _chat

    private val _aiThinking = MutableStateFlow(false)
    val aiThinking: StateFlow<Boolean> = _aiThinking

    private val _aiElapsed = MutableStateFlow(0)
    val aiElapsed: StateFlow<Int> = _aiElapsed

    private var lastQuestion: String = ""

    val roofTypeFilter = MutableStateFlow("ALL")
    val minAreaFilter = MutableStateFlow(0.0)
    val searchText = MutableStateFlow("")

    private fun messageOf(t: Throwable): String {
        if (t is HttpException) {
            val body = t.response()?.errorBody()?.string()
            if (!body.isNullOrBlank()) {
                runCatching {
                    val env = Gson().fromJson(body, ApiEnvelope::class.java)
                    if (!env.message.isNullOrBlank()) return env.message!!
                }
            }
            return when (t.code()) {
                401 -> "Session expired. Please sign in again."
                403 -> "You don't have permission for this action."
                404 -> "Not found."
                409 -> "An account with this email or phone already exists."
                503 -> "The AI assistant is not configured on the server yet (GEMINI_API_KEY missing)."
                else -> "Server error (${t.code()})."
            }
        }
        val msg = t.message ?: ""
        return when {
            msg.contains("timeout", true) || msg.contains("timed out", true) ->
                "The server took too long to respond. It may be waking up (free hosting) — tap Retry in a few seconds."
            msg.contains("Unable to resolve host", true) || msg.contains("Failed to connect", true) ->
                "No internet connection, or the server is unreachable."
            else -> msg.ifBlank { "Something went wrong. Please try again." }
        }
    }

    /* ------------------------------- auth ------------------------------- */

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _error.value = "Enter your email and password."
            return
        }
        _busy.value = true
        viewModelScope.launch {
            try {
                val res = api.login(LoginRequest(email.trim(), password))
                val data = res.data
                session.save(data?.token, data?.user)
                _user.value = data?.user
                _loggedIn.value = true
                refreshAll()
            } catch (t: Throwable) {
                _error.value = messageOf(t)
            } finally {
                _busy.value = false
            }
        }
    }

    fun signup(name: String, email: String, phone: String, password: String, role: String) {
        if (name.isBlank() || email.isBlank() || phone.isBlank() || password.length < 6) {
            _error.value = "Fill every field. Password must be at least 6 characters."
            return
        }
        if (!phone.trim().matches(Regex("\\d{10}"))) {
            _error.value = "Phone number must be exactly 10 digits."
            return
        }
        _busy.value = true
        viewModelScope.launch {
            try {
                val res = api.signup(SignupRequest(name.trim(), email.trim(), phone.trim(), password, role))
                val data = res.data
                session.save(data?.token, data?.user)
                _user.value = data?.user
                _loggedIn.value = true
                refreshAll()
            } catch (t: Throwable) {
                _error.value = messageOf(t)
            } finally {
                _busy.value = false
            }
        }
    }

    fun logout() {
        session.clear()
        _user.value = null
        _loggedIn.value = false
        _roofs.value = emptyList()
        _verified.value = emptyList()
        _myRoofs.value = emptyList()
        _myLeases.value = emptyList()
        _incomingLeases.value = emptyList()
        _stats.value = null
        _adminRoofs.value = emptyList()
        _detail.value = null
    }

    /* ------------------------------ loading ----------------------------- */

    fun refreshAll() {
        loadRoofs()
        loadVerified()
        when (_user.value?.role) {
            "owner" -> { loadMyRoofs(); loadIncomingLeases() }
            "seeker" -> loadMyLeases()
            "admin" -> loadAdmin()
        }
    }

    fun loadRoofs() {
        viewModelScope.launch {
            _loading.value = true
            try {
                val type = roofTypeFilter.value.takeIf { it != "ALL" }
                val min = minAreaFilter.value.takeIf { it > 0.0 }
                _roofs.value = api.roofs(roofType = type, minArea = min).data ?: emptyList()
            } catch (t: Throwable) {
                _error.value = messageOf(t)
            } finally {
                _loading.value = false
            }
        }
    }

    fun loadVerified() {
        viewModelScope.launch {
            runCatching { api.verifiedRoofs().data ?: emptyList() }.onSuccess { _verified.value = it }
        }
    }

    fun loadRoof(id: String) {
        _detail.value = (_roofs.value + _verified.value + _myRoofs.value).firstOrNull { it.id == id }
        viewModelScope.launch {
            runCatching { api.roofById(id).data }.onSuccess { if (it != null) _detail.value = it }
        }
    }

    fun loadMyRoofs() {
        val phone = _user.value?.phone ?: return
        viewModelScope.launch {
            try {
                _myRoofs.value = api.roofsByOwner(phone).data ?: emptyList()
            } catch (t: Throwable) {
                _error.value = messageOf(t)
            }
        }
    }

    fun loadMyLeases() {
        viewModelScope.launch {
            try {
                _myLeases.value = api.myLeases().data ?: emptyList()
            } catch (t: Throwable) {
                _error.value = messageOf(t)
            }
        }
    }

    fun loadIncomingLeases() {
        viewModelScope.launch {
            try {
                _incomingLeases.value = api.ownerLeases().data ?: emptyList()
            } catch (t: Throwable) {
                _error.value = messageOf(t)
            }
        }
    }

    fun loadZones() {
        viewModelScope.launch {
            runCatching { api.scannedZones().data ?: emptyList() }.onSuccess { _zones.value = it }
        }
    }

    fun loadAdmin() {
        viewModelScope.launch {
            try {
                _stats.value = api.adminStats().data
                _adminRoofs.value = api.adminRoofs().data ?: emptyList()
            } catch (t: Throwable) {
                _error.value = messageOf(t)
            }
        }
    }

    /* ------------------------------ actions ----------------------------- */

    fun addRoof(area: Double?, type: String, lat: Double, lon: Double, onDone: () -> Unit) {
        _busy.value = true
        viewModelScope.launch {
            try {
                api.addRoof(RoofCreateRequest(area, type, lat, lon))
                _toast.value = "Rooftop submitted — satellite verification is running."
                loadMyRoofs()
                loadRoofs()
                onDone()
            } catch (t: Throwable) {
                _error.value = messageOf(t)
            } finally {
                _busy.value = false
            }
        }
    }

    fun sendLease(roofId: String, company: String, onDone: () -> Unit) {
        if (company.isBlank()) {
            _error.value = "Please enter your company name."
            return
        }
        _busy.value = true
        viewModelScope.launch {
            try {
                api.createLease(LeaseCreateRequest(roofId, company.trim()))
                _toast.value = "Lease request sent to the owner."
                loadMyLeases()
                onDone()
            } catch (t: Throwable) {
                _error.value = messageOf(t)
            } finally {
                _busy.value = false
            }
        }
    }

    fun decideLease(id: String, status: String) {
        viewModelScope.launch {
            try {
                api.updateLease(id, LeaseStatusUpdate(status))
                _toast.value = "Request ${status}."
                loadIncomingLeases()
            } catch (t: Throwable) {
                _error.value = messageOf(t)
            }
        }
    }

    fun decideRoof(id: String, status: String) {
        viewModelScope.launch {
            try {
                api.updateRoofStatus(id, RoofStatusUpdate(status))
                _toast.value = "Listing ${status}."
                loadAdmin()
                loadRoofs()
            } catch (t: Throwable) {
                _error.value = messageOf(t)
            }
        }
    }

    /* --------------------------------- AI -------------------------------- */

    fun ask(question: String) {
        if (question.isBlank() || _aiThinking.value) return
        lastQuestion = question
        _chat.value = _chat.value + ChatLine(true, question)
        runAi()
    }

    fun retryAi() {
        if (lastQuestion.isBlank() || _aiThinking.value) return
        _chat.value = _chat.value.dropLastWhile { it.failed }
        runAi()
    }

    private fun runAi() {
        _aiThinking.value = true
        _aiElapsed.value = 0
        viewModelScope.launch {
            val ticker = launch {
                while (true) {
                    delay(1000)
                    _aiElapsed.value = _aiElapsed.value + 1
                }
            }
            try {
                var attempt = 0
                var answer: String? = null
                var lastError: Throwable? = null
                while (attempt < 2 && answer == null) {
                    attempt++
                    try {
                        answer = ai.askAi(AskRequest(lastQuestion)).data?.answer
                    } catch (t: Throwable) {
                        lastError = t
                        // Retry once — the first call is often just the free
                        // hosting container waking up.
                        if (attempt < 2) delay(2500)
                    }
                }
                if (answer.isNullOrBlank()) {
                    if (lastError != null) {
                        _chat.value = _chat.value + ChatLine(false, messageOf(lastError), failed = true)
                    } else {
                        _chat.value = _chat.value + ChatLine(
                            false,
                            "The assistant returned an empty answer. Please try asking again.",
                            failed = true
                        )
                    }
                } else {
                    _chat.value = _chat.value + ChatLine(false, answer)
                }
            } finally {
                ticker.cancel()
                _aiThinking.value = false
            }
        }
    }
}
