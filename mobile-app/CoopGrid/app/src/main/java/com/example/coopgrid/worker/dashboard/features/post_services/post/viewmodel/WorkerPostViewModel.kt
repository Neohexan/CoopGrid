package com.example.coopgrid.worker.dashboard.features.post_services.post.viewmodel

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.coopgrid.worker.dashboard.features.post_services.post.data.WorkerPostRepository
import com.example.coopgrid.worker.dashboard.features.post_services.post.data.WorkerPostResult
import com.example.coopgrid.worker.dashboard.features.post_services.post.data.mapper.toVerifiedProviderProfile
import com.example.coopgrid.worker.dashboard.features.post_services.post.ui.WorkerPostEffect
import com.example.coopgrid.worker.dashboard.features.post_services.strings.WorkerPostConfig
import com.example.coopgrid.worker.data.local.WorkerTokenManager
import com.example.coopgrid.worker.registration.data.form.local.dao.WorkerDao
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map

data class VerifiedProviderProfile(
    val category: WorkerPostCategory = WorkerPostCategory.SKILLED_WORKER,
    val savedSkills: List<String> = emptyList(),
    val experienceText: String = "",
    val serviceRadiusText: String = "",
    val savedMachines: List<SavedMachineOption> = emptyList(),
    val operatorIncluded: Boolean? = null,
    val savedAgriItems: List<String> = emptyList(),
    val defaultLocation: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0
)

@HiltViewModel
class WorkerPostViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context,
    private val workerTokenManager: WorkerTokenManager,
    private val workerDao: WorkerDao,
    private val repository: WorkerPostRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WorkerPostUiState())
    val uiState: StateFlow<WorkerPostUiState> = _uiState.asStateFlow()

    private val _effects = Channel<WorkerPostEffect>(Channel.BUFFERED)
    val effects: Flow<WorkerPostEffect> = _effects.receiveAsFlow()

    private var profileObserverJob: Job? = null

    init {
        initDefaultState()
        startObservingCurrentWorker()
    }

    private fun startObservingCurrentWorker() {
        val workerId = workerTokenManager.getUserId()?.trim().orEmpty()
        if (workerId.isBlank()) {
            Log.w(TAG, "[startObservingCurrentWorker] workerId not found in WorkerTokenManager")
            return
        }
        observeWorkerProfile(workerId)
    }

    fun observeWorkerProfile(workerId: String) {
        if (workerId.isBlank()) {
            Log.w(TAG, "[observeWorkerProfile] Blank workerId ignored")
            return
        }

        profileObserverJob?.cancel()
        profileObserverJob = viewModelScope.launch {
            Log.d(TAG, "[observeWorkerProfile] Subscribing to Flow for workerId=$workerId")
            workerDao.getWorkerWithDetails(workerId)
                .filterNotNull()
                .map { details ->
                    val currentSelectedSkill = _uiState.value.selectedSkill.ifBlank { null }
                    details.toVerifiedProviderProfile(preferredSkill = currentSelectedSkill)
                }
                .distinctUntilChanged()
                .catch { ex ->
                    Log.e(TAG, "[observeWorkerProfile] Flow error for workerId=$workerId", ex)
                }
                .collect { profile ->
                    applyVerifiedProfile(profile)
                }
        }
    }

    fun applyVerifiedProfile(profile: VerifiedProviderProfile, customConfig: WorkerPostConfig? = null) {
        val cfg = customConfig ?: _uiState.value.config
        val verifiedMachines = profile.savedMachines.take(5)

        val defaultRateUnit = when (profile.category) {
            WorkerPostCategory.SKILLED_WORKER -> cfg.skilledWorker.rateUnits.firstOrNull()?.id.orEmpty()
            WorkerPostCategory.MACHINERY_RENTAL -> cfg.machineryRental.rateUnits.firstOrNull()?.id.orEmpty()
            WorkerPostCategory.AGRI_SUPPLIES -> cfg.agriSupplies.rateUnits.firstOrNull()?.id.orEmpty()
        }
        val defaultQuantityUnit = cfg.agriSupplies.quantityUnits.firstOrNull()?.id.orEmpty()
        val defaultFulfillment = cfg.agriSupplies.fulfillmentOptions.firstOrNull()?.id.orEmpty()
        val defaultAvailability = cfg.common.availabilityOptions.firstOrNull { it.id == "TODAY" }?.id
            ?: cfg.common.availabilityOptions.firstOrNull()?.id
            ?: "TODAY"

        _uiState.update { current ->
            val resolvedSkill = when {
                current.selectedSkill.isNotBlank() &&
                        profile.savedSkills.any { it.equals(current.selectedSkill, ignoreCase = true) } -> current.selectedSkill
                else -> profile.savedSkills.firstOrNull().orEmpty()
            }

            val resolvedMachineId = when {
                current.selectedMachineId != null &&
                        verifiedMachines.any { it.id == current.selectedMachineId } -> current.selectedMachineId
                else -> verifiedMachines.firstOrNull()?.id
            }

            val resolvedAgriItem = when {
                current.selectedAgriItem.isNotBlank() &&
                        profile.savedAgriItems.any { it.equals(current.selectedAgriItem, ignoreCase = true) } -> current.selectedAgriItem
                else -> profile.savedAgriItems.firstOrNull().orEmpty()
            }

            current.copy(
                config = cfg,
                selectedCategory = profile.category,
                selectedRateUnitId = current.selectedRateUnitId.ifBlank { defaultRateUnit },
                selectedAvailabilityId = current.selectedAvailabilityId.ifBlank { defaultAvailability },
                locationText = current.locationText.ifBlank { profile.defaultLocation },
                latitude = profile.latitude,
                longitude = profile.longitude,

                savedSkills = profile.savedSkills,
                selectedSkill = resolvedSkill,
                profileExperienceText = profile.experienceText,
                profileServiceRadiusText = profile.serviceRadiusText,

                savedMachines = verifiedMachines,
                selectedMachineId = resolvedMachineId,
                operatorIncluded = profile.operatorIncluded,

                savedAgriItems = profile.savedAgriItems,
                selectedAgriItem = resolvedAgriItem,
                selectedQuantityUnitId = current.selectedQuantityUnitId.ifBlank { defaultQuantityUnit },
                selectedFulfillmentId = current.selectedFulfillmentId.ifBlank { defaultFulfillment }
            )
        }

        Log.d(
            TAG,
            "[applyVerifiedProfile] Synced category=${profile.category}, lat=${profile.latitude}, lng=${profile.longitude}"
        )
    }

    fun onEvent(event: WorkerPostEvent) {
        when (event) {
            is WorkerPostEvent.TitleChanged -> {
                _uiState.update { it.copy(title = event.value, titleError = null, generalError = null) }
            }

            is WorkerPostEvent.DescriptionChanged -> {
                _uiState.update { it.copy(description = event.value, descriptionError = null, generalError = null) }
            }

            is WorkerPostEvent.OriginalPriceChanged -> {
                _uiState.update { it.copy(originalPrice = event.value, offerPriceError = null, generalError = null) }
            }

            is WorkerPostEvent.OfferPriceChanged -> {
                _uiState.update { it.copy(offerPrice = event.value, offerPriceError = null, generalError = null) }
            }

            is WorkerPostEvent.RateUnitSelected -> {
                _uiState.update { it.copy(selectedRateUnitId = event.unitId, generalError = null) }
            }

            is WorkerPostEvent.AvailabilitySelected -> {
                _uiState.update { it.copy(selectedAvailabilityId = event.availabilityId, generalError = null) }
            }

            is WorkerPostEvent.LocationChanged -> {
                _uiState.update { it.copy(locationText = event.value, locationError = null, generalError = null) }
            }

            is WorkerPostEvent.PhotoPicked -> handlePhotoPicked(event.uri)

            WorkerPostEvent.ClearPhoto -> {
                _uiState.update {
                    it.copy(
                        selectedPhotoUri = null,
                        uploadedPhotoMediaId = null,
                        isPhotoUploading = false,
                        generalError = null
                    )
                }
            }

            is WorkerPostEvent.SkillSelected -> {
                _uiState.update { it.copy(selectedSkill = event.skill, skillError = null, generalError = null) }
            }

            is WorkerPostEvent.SavedMachineSelected -> {
                _uiState.update { it.copy(selectedMachineId = event.machineId, machineError = null, generalError = null) }
            }

            is WorkerPostEvent.FuelIncludedChanged -> {
                _uiState.update { it.copy(fuelIncluded = event.included, generalError = null) }
            }

            is WorkerPostEvent.AgriItemSelected -> {
                _uiState.update { it.copy(selectedAgriItem = event.item, agriItemError = null, generalError = null) }
            }

            is WorkerPostEvent.AvailableQuantityChanged -> {
                _uiState.update { it.copy(availableQuantity = event.value, quantityError = null, generalError = null) }
            }

            is WorkerPostEvent.QuantityUnitSelected -> {
                _uiState.update { it.copy(selectedQuantityUnitId = event.unitId, generalError = null) }
            }

            is WorkerPostEvent.FulfillmentOptionSelected -> {
                _uiState.update { it.copy(selectedFulfillmentId = event.fulfillmentId, generalError = null) }
            }

            WorkerPostEvent.SubmitClicked -> submitPost()
        }
    }

    private fun initDefaultState() {
        val cfg = WorkerPostConfig()
        val defaultAvailability = cfg.common.availabilityOptions.firstOrNull { it.id == "TODAY" }?.id
            ?: cfg.common.availabilityOptions.firstOrNull()?.id
            ?: "TODAY"
        val defaultRateUnit = cfg.skilledWorker.rateUnits.firstOrNull()?.id.orEmpty()

        _uiState.update {
            it.copy(
                config = cfg,
                selectedAvailabilityId = defaultAvailability,
                selectedRateUnitId = defaultRateUnit
            )
        }
    }

    private fun handlePhotoPicked(uri: Uri?) {
        if (uri == null) return

        _uiState.update {
            it.copy(
                selectedPhotoUri = uri,
                uploadedPhotoMediaId = null,
                isPhotoUploading = true,
                generalError = null
            )
        }

        viewModelScope.launch {
            val part = withContext(Dispatchers.IO) { buildPhotoMultipartPart(uri) }
            if (part == null) {
                _uiState.update {
                    it.copy(
                        isPhotoUploading = false,
                        generalError = it.config.common.validation.photoStillUploading
                    )
                }
                return@launch
            }

            when (val result = repository.uploadPostPhoto(part)) {
                is WorkerPostResult.Success -> {
                    _uiState.update {
                        it.copy(uploadedPhotoMediaId = result.data.mediaId, isPhotoUploading = false)
                    }
                }

                is WorkerPostResult.Error -> {
                    _uiState.update { it.copy(isPhotoUploading = false, generalError = result.message) }
                }
            }
        }
    }

    private fun buildPhotoMultipartPart(uri: Uri): MultipartBody.Part? {
        val resolver = appContext.contentResolver
        val mimeType = resolver.getType(uri) ?: "image/jpeg"
        val bytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
        if (bytes.isEmpty()) return null

        val extension = when {
            mimeType.contains("png", ignoreCase = true) -> "png"
            mimeType.contains("webp", ignoreCase = true) -> "webp"
            else -> "jpg"
        }
        val requestBody = bytes.toRequestBody(mimeType.toMediaTypeOrNull())
        return MultipartBody.Part.createFormData("file", "post_photo.$extension", requestBody)
    }

    private fun submitPost() {
        val current = _uiState.value
        if (current.isSubmitting) return

        if (current.isPhotoUploading) {
            _uiState.update { it.copy(generalError = it.config.common.validation.photoStillUploading) }
            return
        }

        if (!validateForm(current)) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, generalError = null) }
            when (val result = repository.createWorkerPost(_uiState.value)) {
                is WorkerPostResult.Success -> {
                    _uiState.update { it.copy(isSubmitting = false) }
                    _effects.send(WorkerPostEffect.PostCreated(result.data.id))
                }

                is WorkerPostResult.Error -> {
                    _uiState.update { it.copy(isSubmitting = false, generalError = result.message) }
                }
            }
        }
    }

    private fun validateForm(state: WorkerPostUiState): Boolean {
        val commonVal = state.config.common.validation

        val titleErr = if (state.title.isBlank()) commonVal.titleRequired else null
        val descErr = if (state.description.isBlank()) commonVal.descriptionRequired else null
        val locErr = if (state.locationText.isBlank()) commonVal.locationRequired else null

        val origPrice = state.originalPrice.trim().toIntOrNull()
        val offerPrice = state.offerPrice.trim().toIntOrNull()
        val priceErr = when {
            offerPrice == null || offerPrice <= 0 -> commonVal.offerPriceRequired
            origPrice != null && origPrice > 0 && offerPrice > origPrice -> commonVal.invalidOfferPrice
            else -> null
        }

        var skillErr: String? = null
        var machineErr: String? = null
        var agriItemErr: String? = null
        var qtyErr: String? = null

        when (state.selectedCategory) {
            WorkerPostCategory.SKILLED_WORKER -> {
                if (state.selectedSkill.isBlank() || state.savedSkills.none { it.equals(state.selectedSkill, ignoreCase = true) }) {
                    skillErr = state.config.skilledWorker.validation.skillRequired
                }
            }

            WorkerPostCategory.MACHINERY_RENTAL -> {
                val validMachine = state.savedMachines.take(5).any { it.id == state.selectedMachineId }
                if (!validMachine) {
                    machineErr = state.config.machineryRental.validation.machineRequired
                }
            }

            WorkerPostCategory.AGRI_SUPPLIES -> {
                if (state.selectedAgriItem.isBlank() || state.savedAgriItems.none { it.equals(state.selectedAgriItem, ignoreCase = true) }) {
                    agriItemErr = state.config.agriSupplies.validation.itemNameRequired
                }
                val qty = state.availableQuantity.trim().toDoubleOrNull()
                if (qty == null || qty <= 0.0) {
                    qtyErr = state.config.agriSupplies.validation.quantityRequired
                }
            }
        }

        val hasError = listOf(
            titleErr, descErr, priceErr, locErr,
            skillErr, machineErr, agriItemErr, qtyErr
        ).any { it != null }

        _uiState.update {
            it.copy(
                titleError = titleErr,
                descriptionError = descErr,
                offerPriceError = priceErr,
                locationError = locErr,
                skillError = skillErr,
                machineError = machineErr,
                agriItemError = agriItemErr,
                quantityError = qtyErr,
                generalError = null
            )
        }

        return !hasError
    }

    companion object {
        private const val TAG = "WorkerPostVM"
    }
}