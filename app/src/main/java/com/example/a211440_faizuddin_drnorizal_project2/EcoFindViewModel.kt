package com.example.a211440_faizuddin_drnorizal_project2

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.JsonParseException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import retrofit2.HttpException
import java.io.IOException
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.launch

// What the Find Centres screen is showing
sealed interface CentresState {
    data object Idle : CentresState
    data object Locating : CentresState
    data object Searching : CentresState
    data class Ready(val centres: List<RecyclingCentre>, val radiusKm: Int) : CentresState
    data class Error(val message: String) : CentresState
}

// What the Community screen is showing
sealed interface CommunityState {
    data object Loading : CommunityState
    data object NotConfigured : CommunityState
    data class Ready(val posts: List<CommunityPost>) : CommunityState
    data class Error(val message: String) : CommunityState
}

class EcoFindViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = EcoFindRepository(
        EcoFindDatabase.getDatabase(application).ecoFindDao()
    )

    val userData: StateFlow<UserData> = repository.userData
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserData())

    val recycleLogs: StateFlow<List<RecycleLog>> = repository.recycleLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val reports: StateFlow<List<IssueReport>> = repository.reports
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())


    private val userLock = Mutex()

    private fun updateUser(transform: (UserData) -> UserData) {
        viewModelScope.launch {
            userLock.withLock {
                val current = repository.userData.first()
                repository.saveUser(transform(current))
            }
        }
    }

    fun updateProfile(name: String, state: String) =
        updateUser { it.copy(userName = name, userState = state) }

    fun setDarkMode(enabled: Boolean) = updateUser { it.copy(darkMode = enabled) }

    fun calculateEarnings(counts: Map<String, Int>): Double =
        recycleCategories.sumOf { (counts[it.name] ?: 0) * it.ratePerItem }

    fun logRecycling(counts: Map<String, Int>) {
        val items = counts.values.sum()
        if (items <= 0) return
        val earned = calculateEarnings(counts)
        val summary = recycleCategories
            .filter { (counts[it.name] ?: 0) > 0 }
            .joinToString(", ") { "${counts[it.name]} ${it.name}" }

        viewModelScope.launch {
            repository.addRecycleLog(RecycleLog(summary, items, earned))
        }
        updateUser {
            it.copy(
                totalRecycled = it.totalRecycled + items,
                totalEarned = it.totalEarned + earned
            )
        }
    }

    fun addReport(report: IssueReport) {
        viewModelScope.launch { repository.addReport(report) }
    }

    fun deleteReport(report: IssueReport) {
        viewModelScope.launch { repository.deleteReport(report) }
    }

    // ---------- GPS + Web API: centres near the user ----------

    private val _centresState = MutableStateFlow<CentresState>(CentresState.Idle)
    val centresState: StateFlow<CentresState> = _centresState.asStateFlow()

    private var searchJob: Job? = null

    // Call only after the location permission has been granted
    fun findCentres(radiusKm: Int) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _centresState.value = CentresState.Locating
            val location = currentLocation(getApplication<Application>())
            if (location == null) {
                _centresState.value =
                    CentresState.Error("Could not get your location. Turn on GPS and try again.")
                return@launch
            }

            _centresState.value = CentresState.Searching
            _centresState.value = try {
                val response = searchOverpass(
                    recyclingQuery(location.latitude, location.longitude, radiusKm)
                )
                val centres = response.elements.orEmpty()
                    .mapNotNull { it.toCentre(location.latitude, location.longitude) }
                    .sortedBy { it.distanceMeters }
                CentresState.Ready(centres, radiusKm)
            } catch (e: HttpException) {
                CentresState.Error(
                    "The map server is busy (error ${e.code()}). Wait a minute and try again."
                )
            } catch (e: IOException) {
                // Show the real reason, so problems are easier to track down
                CentresState.Error(
                    "Could not reach the map servers (${e.javaClass.simpleName}: ${e.message})."
                )
            } catch (e: JsonParseException) {
                CentresState.Error("The server sent data the app could not read.")
            }
        }
    }

    fun locationDenied() {
        _centresState.value =
            CentresState.Error("Location permission is needed to find centres near you.")
    }

    private val _selectedCentre = MutableStateFlow<RecyclingCentre?>(null)
    val selectedCentre: StateFlow<RecyclingCentre?> = _selectedCentre.asStateFlow()

    fun selectCentre(centre: RecyclingCentre) {
        _selectedCentre.value = centre
    }

    // Fills in the location box on the Report screen
    fun readLocation(onResult: (String?) -> Unit) {
        viewModelScope.launch {
            val location = currentLocation(getApplication<Application>())
            onResult(location?.let { "%.5f, %.5f".format(it.latitude, it.longitude) })
        }
    }

    // ---------- Room: saved centres and visits ----------

    val savedCentres: StateFlow<List<RecyclingCentre>> = repository.savedCentres
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val visits: StateFlow<List<CentreVisit>> = repository.visits
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun saveCentre(centre: RecyclingCentre) {
        viewModelScope.launch { repository.saveCentre(centre) }
    }

    fun removeCentre(centre: RecyclingCentre) {
        viewModelScope.launch { repository.removeCentre(centre) }
    }

    fun logVisit(centre: RecyclingCentre) {
        viewModelScope.launch { repository.addVisit(CentreVisit(centre.name)) }
        updateUser { it.copy(totalVisits = it.totalVisits + 1) }
    }

    // ---------- Firestore: community board ----------

    private val community = CommunityRepository(application)

    val communityState: StateFlow<CommunityState> =
        if (!community.isConfigured) {
            MutableStateFlow<CommunityState>(CommunityState.NotConfigured)
        } else {
            community.posts()
                .map<List<CommunityPost>, CommunityState> { CommunityState.Ready(it) }
                .catch { emit(CommunityState.Error(it.message ?: "Could not load posts.")) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CommunityState.Loading)
        }

    private val _shareMessage = MutableStateFlow("")
    val shareMessage: StateFlow<String> = _shareMessage.asStateFlow()

    fun shareCentre(centre: RecyclingCentre) {
        val accepts = centre.materials.ifEmpty { "materials not listed" }
        share(
            "Centre",
            centre.name,
            "${centre.type}, accepts: $accepts. " +
                    "Location: %.5f, %.5f".format(centre.latitude, centre.longitude)
        )
    }

    fun shareReport(report: IssueReport) =
        share("Issue", report.type, "${report.location}: ${report.description}")

    private fun share(kind: String, title: String, detail: String) {
        if (!community.isConfigured) {
            _shareMessage.value = "Firebase is not set up yet."
            return
        }
        val user = userData.value
        // Firestore keeps the write on the phone and syncs it when there is internet.
        _shareMessage.value = "Sharing \"$title\"... it will sync when online."
        community.add(
            CommunityPost(
                kind = kind,
                title = title,
                detail = detail,
                author = user.userName,
                state = user.userState
            ),
            onSuccess = { _shareMessage.value = "Shared \"$title\" with the community." },
            onError = { _shareMessage.value = "Could not share: ${it.message}" }
        )
    }

    fun clearShareMessage() {
        _shareMessage.value = ""
    }
}
