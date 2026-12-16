package com.demo.mygate.viewmodels

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.demo.mygate.models.DailyHelper
import com.demo.mygate.models.DemoAppState
import com.demo.mygate.models.EntryUpdate
import com.demo.mygate.models.FamilyMember
import com.demo.mygate.models.FlatItem
import com.demo.mygate.models.PetItem
import com.demo.mygate.models.defaultDemoState
import com.demo.mygate.repositories.DemoRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.random.Random

enum class ImageSlot {
    AVATAR,
    HERO_BANNER,
    WIFI_BANNER,
}

data class MainUiState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val data: DemoAppState = defaultDemoState(),
    val activePasscode: String = "482910",
    val showIncomingVisitorDialog: Boolean = false,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = DemoRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private var visitorTimerJob: Job? = null

    init {
        loadSavedData()
    }

    fun retryLoad() {
        loadSavedData()
    }

    private fun loadSavedData() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, hasError = false) }
            repository.demoStateFlow
                .catch {
                    _uiState.update { it.copy(isLoading = false, hasError = true) }
                }
                .collect { savedState ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            hasError = false,
                            data = savedState,
                        )
                    }
                }
        }
    }

    private fun updateAndPersist(transform: (DemoAppState) -> DemoAppState) {
        val updated = transform(_uiState.value.data)
        _uiState.update { it.copy(data = updated) }
        viewModelScope.launch {
            repository.saveState(updated)
        }
    }

    fun toggleDarkMode(enabled: Boolean) {
        updateAndPersist { it.copy(darkMode = enabled) }
    }

    fun toggleCalling(enabled: Boolean) {
        updateAndPersist { it.copy(callingEnabled = enabled) }
    }

    fun updateNotificationPrefs(
        notificationsEnabled: Boolean,
        visitorAlertsEnabled: Boolean,
        communityUpdatesEnabled: Boolean,
    ) {
        updateAndPersist {
            it.copy(
                notificationsEnabled = notificationsEnabled,
                visitorAlertsEnabled = visitorAlertsEnabled,
                communityUpdatesEnabled = communityUpdatesEnabled,
            )
        }
    }

    fun updateResidentDetails(
        residentName: String,
        myGateId: String,
        flatNumber: String,
        residentRole: String,
        societyName: String,
        fullAddress: String,
        planLabel: String,
        profileCompletion: Int,
    ) {
        val cleanFlat = flatNumber.trim().ifBlank { "H H1901" }
        val profileTag = cleanFlat.replace(" ", "-")
        val safeCompletion = profileCompletion.coerceIn(0, 100)
        updateAndPersist {
            it.copy(
                residentName = residentName.trim().ifBlank { it.residentName },
                myGateId = myGateId.filter { ch -> ch.isDigit() }.take(6).ifBlank { it.myGateId },
                flatNumber = cleanFlat,
                profileFlatTag = profileTag,
                residentRole = residentRole.trim().ifBlank { it.residentRole },
                societyName = societyName.trim().ifBlank { it.societyName },
                fullAddress = fullAddress.trim().ifBlank { it.fullAddress },
                planLabel = planLabel.trim().ifBlank { it.planLabel },
                profileCompletion = safeCompletion,
            )
        }
    }

    fun updateProfileDetails(
        bio: String,
        work: String,
        hometown: String,
        interests: List<String>,
    ) {
        updateAndPersist {
            it.copy(
                bio = bio.trim(),
                work = work.trim(),
                hometown = hometown.trim(),
                interests = interests.map { item -> item.trim() }.filter { item -> item.isNotEmpty() },
            )
        }
    }

    fun savePickedImage(slot: ImageSlot, uri: Uri) {
        viewModelScope.launch {
            val prefix = when (slot) {
                ImageSlot.AVATAR -> "avatar"
                ImageSlot.HERO_BANNER -> "hero"
                ImageSlot.WIFI_BANNER -> "wifi"
            }
            val savedPath = repository.copyImageToInternalStorage(uri, prefix) ?: return@launch
            updateAndPersist { current ->
                when (slot) {
                    ImageSlot.AVATAR -> current.copy(avatarUri = savedPath)
                    ImageSlot.HERO_BANNER -> current.copy(heroBannerUri = savedPath)
                    ImageSlot.WIFI_BANNER -> current.copy(wifiBannerUri = savedPath)
                }
            }
        }
    }

    fun clearCustomPhotos() {
        viewModelScope.launch {
            repository.clearSavedImages()
            updateAndPersist {
                it.copy(
                    avatarUri = null,
                    heroBannerUri = null,
                    wifiBannerUri = null,
                )
            }
        }
    }

    fun addFamilyMember(name: String, gateId: String, phone: String) {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) return
        val cleanId = gateId.filter { it.isDigit() }.take(6).ifBlank {
            Random.nextInt(100000, 999999).toString()
        }
        val member = FamilyMember(
            id = "fam_${UUID.randomUUID()}",
            name = trimmedName,
            gateId = cleanId,
            phone = phone.trim().ifBlank { "+91 98400 00000" },
        )
        updateAndPersist { it.copy(familyMembers = it.familyMembers + member) }
    }

    fun deleteFamilyMember(memberId: String) {
        updateAndPersist {
            it.copy(familyMembers = it.familyMembers.filterNot { m -> m.id == memberId })
        }
    }

    fun addPet(name: String, breed: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        val pet = PetItem(
            id = "pet_${UUID.randomUUID()}",
            name = trimmed,
            breed = breed.trim(),
        )
        updateAndPersist { it.copy(pets = it.pets + pet) }
    }

    fun deletePet(petId: String) {
        updateAndPersist { it.copy(pets = it.pets.filterNot { p -> p.id == petId }) }
    }

    fun addDailyHelper(name: String, role: String) {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) return
        val helper = DailyHelper(
            id = "help_${UUID.randomUUID()}",
            name = trimmedName,
            role = role.trim().ifBlank { "House Help" },
            insideSociety = true,
        )
        updateAndPersist { it.copy(dailyHelpers = it.dailyHelpers + helper) }
    }

    fun deleteDailyHelper(helperId: String) {
        updateAndPersist {
            it.copy(dailyHelpers = it.dailyHelpers.filterNot { h -> h.id == helperId })
        }
    }

    fun addExtraFlat(flatNumber: String, societyName: String) {
        val trimmedFlat = flatNumber.trim()
        val trimmedSociety = societyName.trim()
        if (trimmedFlat.isEmpty() || trimmedSociety.isEmpty()) return
        val newFlat = FlatItem(
            id = "flat_${UUID.randomUUID()}",
            flatNumber = trimmedFlat,
            societyName = trimmedSociety,
            isActive = false,
        )
        updateAndPersist { it.copy(extraFlats = it.extraFlats + newFlat) }
    }

    fun selectActiveFlat(flatNumber: String, societyName: String) {
        updateAndPersist {
            it.copy(
                flatNumber = flatNumber,
                profileFlatTag = flatNumber.replace(" ", "-"),
                societyName = societyName,
            )
        }
    }

    fun generateNewPasscode() {
        val code = Random.nextInt(100000, 999999).toString()
        _uiState.update { it.copy(activePasscode = code) }
    }

    fun addEntryUpdate(visitorName: String, category: String, status: String = "Approved") {
        val cleanName = visitorName.trim()
        if (cleanName.isEmpty()) return
        val entry = EntryUpdate(
            id = "entry_${UUID.randomUUID()}",
            visitorName = cleanName,
            category = category,
            timeLabel = "Just now",
            status = status,
            passcode = _uiState.value.activePasscode,
        )
        updateAndPersist { it.copy(entryUpdates = listOf(entry) + it.entryUpdates) }
    }

    fun scheduleIncomingVisitorAlert() {
        visitorTimerJob?.cancel()
        visitorTimerJob = viewModelScope.launch {
            delay(5000L)
            _uiState.update { it.copy(showIncomingVisitorDialog = true) }
        }
    }

    fun respondToIncomingVisitor(approved: Boolean) {
        _uiState.update { it.copy(showIncomingVisitorDialog = false) }
        addEntryUpdate(
            visitorName = "Swiggy Delivery (Ramesh K.)",
            category = "Delivery",
            status = if (approved) "Approved" else "Denied",
        )
    }

    fun resetAllData() {
        viewModelScope.launch {
            repository.resetToDefaults()
        }
    }
}