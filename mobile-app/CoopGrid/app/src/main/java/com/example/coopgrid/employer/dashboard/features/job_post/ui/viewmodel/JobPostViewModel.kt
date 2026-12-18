package com.example.coopgrid.employer.dashboard.features.job_post.ui.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.coopgrid.employer.dashboard.features.job_post.data.JobPostRepository
import com.example.coopgrid.employer.dashboard.features.job_post.ui.components.CommonJobCardErrors
import com.example.coopgrid.employer.dashboard.features.job_post.ui.components.CompanyJobErrors
import com.example.coopgrid.employer.dashboard.features.job_post.ui.components.FarmerJobErrors
import com.example.coopgrid.employer.dashboard.features.job_post.ui.components.HouseholdJobErrors
import com.example.coopgrid.employer.dashboard.features.job_post.ui.components.WholesalerJobErrors
import com.example.coopgrid.employer.data.local.EmployerTokenManager
import com.example.coopgrid.employer.data.local.EmployerUserPreferences
import com.example.coopgrid.employer.data.repo.EmpMediaUploader
import com.example.coopgrid.employer.registration.data.details.local.dao.EmployerDao
import com.example.coopgrid.worker.data.repo.MediaUploader
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class JobPostViewModel @Inject constructor(
    private val repository: JobPostRepository,
    private val employerTokenManager: EmployerTokenManager,
    private val mediaUploader: EmpMediaUploader,
    private val emploerDao: EmployerDao,
    private val employerPreferences: EmployerUserPreferences,
) : ViewModel() {

    private val _uiState = MutableStateFlow(JobPostUiStates())
    val uiState: StateFlow<JobPostUiStates> = _uiState.asStateFlow()

    private val _effectChannel = Channel<JobPostEffect>(Channel.BUFFERED)
    val effect = _effectChannel.receiveAsFlow()
    private var userEditedLocation = false
    private val  employerId = employerTokenManager.getUserId()

    val employerCategoryFlow: StateFlow<String> = employerPreferences.employerCategory
        .map { it?.trim().orEmpty() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ""
        )

    val fullAddressFlow: StateFlow<String> = employerPreferences.fullAddress
        .map { it?.trim().orEmpty() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ""
        )

    init {
        observeUserCoordinates()
    }

    private fun observeUserCoordinates() {
        viewModelScope.launch {
            emploerDao.observeCoordinates(employerId)
                .distinctUntilChanged()
                .collect { coords ->
                    if (coords == null) return@collect
                    _uiState.update { state ->
                        state.copy(
                            commonState = state.commonState.copy(
                                latitude = coords.latitude,
                                longitude = coords.longitude
                            )
                        )
                    }
                }
        }
    }


    fun initializeFromPreferences(
        rawCategory: String?,
        savedAddress: String?
    ) {
        val cleanCategory = rawCategory?.trim().orEmpty()
        val category = EmployerJobCategory.fromKey(cleanCategory)
        val cleanAddress = savedAddress?.trim().orEmpty()

        _uiState.update { current ->
            val shouldFillLocation = !userEditedLocation &&
                    current.commonState.locationText.isBlank() &&
                    cleanAddress.isNotBlank() &&
                    !cleanAddress.equals("Address not updated", ignoreCase = true) &&
                    !cleanAddress.equals("Employer", ignoreCase = true)

            val updatedLocation = if (shouldFillLocation) {
                cleanAddress
            } else {
                current.commonState.locationText
            }

            val badgeText = if (cleanCategory.isNotBlank() && !cleanCategory.equals("Employer", ignoreCase = true)) {
                "Posting as: ${category.name.lowercase().replaceFirstChar { it.uppercase() }}"
            } else {
                "Posting as: ${category.name.lowercase().replaceFirstChar { it.uppercase() }}"
            }

            current.copy(
                employerCategory = category,
                postingAsLabel = badgeText,
                commonState = current.commonState.copy(locationText = updatedLocation)
            )
        }
    }

    fun onLocationChanged(location: String) {
        userEditedLocation = true
        _uiState.update {
            it.copy(
                commonState = it.commonState.copy(locationText = location),
                commonErrors = it.commonErrors.copy(locationError = null)
            )
        }
    }

    fun onEvent(event: JobPostEvent) {
        when (event) {
            // Common
            is JobPostEvent.TitleChanged -> _uiState.update {
                it.copy(
                    commonState = it.commonState.copy(jobTitle = event.value),
                    commonErrors = it.commonErrors.copy(titleError = null)
                )
            }

            is JobPostEvent.DescriptionChanged -> _uiState.update {
                it.copy(
                    commonState = it.commonState.copy(description = event.value),
                    commonErrors = it.commonErrors.copy(descriptionError = null)
                )
            }

            is JobPostEvent.WorkersCountChanged -> _uiState.update {
                val safeCount = event.count.coerceAtLeast(1)
                it.copy(
                    commonState = it.commonState.copy(workersCount = safeCount),
                    commonErrors = it.commonErrors.copy(workersError = null)
                )
            }

            is JobPostEvent.LocationChanged -> _uiState.update {
                it.copy(
                    commonState = it.commonState.copy(locationText = event.location),
                    commonErrors = it.commonErrors.copy(locationError = null)
                )
            }

            JobPostEvent.StartDateClicked -> sendEffect(JobPostEffect.OpenDatePicker)

            is JobPostEvent.StartDateSelected -> _uiState.update {
                it.copy(
                    commonState = it.commonState.copy(startDateText = event.dateText),
                    commonErrors = it.commonErrors.copy(startDateError = null)
                )
            }

            is JobPostEvent.DurationChanged -> _uiState.update {
                it.copy(commonState = it.commonState.copy(durationText = event.duration))
            }

            is JobPostEvent.PhotoSelected -> handlePhotoSelection(event.context, event.uri)

            // Household
            is JobPostEvent.HouseholdWageAmountChanged -> _uiState.update {
                it.copy(
                    householdState = it.householdState.copy(wageAmount = event.amount),
                    householdErrors = it.householdErrors.copy(wageAmountError = null)
                )
            }

            is JobPostEvent.HouseholdWageUnitSelected -> _uiState.update {
                it.copy(
                    householdState = it.householdState.copy(selectedWageUnit = event.unitCode),
                    householdErrors = it.householdErrors.copy(wageUnitError = null)
                )
            }

            is JobPostEvent.HouseholdWorkTypeSelected -> _uiState.update {
                it.copy(
                    householdState = it.householdState.copy(workType = event.workType),
                    householdErrors = it.householdErrors.copy(workTypeError = null)
                )
            }

            is JobPostEvent.HouseholdTimeSlotSelected -> _uiState.update {
                it.copy(
                    householdState = it.householdState.copy(timeSlot = event.timeSlot),
                    householdErrors = it.householdErrors.copy(timeSlotError = null)
                )
            }

            is JobPostEvent.HouseholdToolsProvidedSelected -> _uiState.update {
                it.copy(
                    householdState = it.householdState.copy(toolsProvidedAtHome = event.provided),
                    householdErrors = it.householdErrors.copy(toolsProvidedError = null)
                )
            }

            is JobPostEvent.HouseholdGenderPreferenceSelected -> _uiState.update {
                it.copy(householdState = it.householdState.copy(genderPreference = event.gender))
            }

            // Farmer
            is JobPostEvent.FarmerWageAmountChanged -> _uiState.update {
                it.copy(
                    farmerState = it.farmerState.copy(wageAmount = event.amount),
                    farmerErrors = it.farmerErrors.copy(wageAmountError = null)
                )
            }

            is JobPostEvent.FarmerWageUnitSelected -> _uiState.update {
                it.copy(
                    farmerState = it.farmerState.copy(selectedWageUnit = event.unitCode),
                    farmerErrors = it.farmerErrors.copy(wageUnitError = null)
                )
            }

            is JobPostEvent.FarmerFarmWorkTypeSelected -> _uiState.update {
                it.copy(
                    farmerState = it.farmerState.copy(farmWorkType = event.workType),
                    farmerErrors = it.farmerErrors.copy(farmWorkTypeError = null)
                )
            }

            is JobPostEvent.FarmerCropOrLandInfoChanged -> _uiState.update {
                it.copy(farmerState = it.farmerState.copy(cropOrLandInfo = event.info))
            }

            is JobPostEvent.FarmerToolsArrangementSelected -> _uiState.update {
                it.copy(
                    farmerState = it.farmerState.copy(toolsArrangement = event.arrangement),
                    farmerErrors = it.farmerErrors.copy(toolsArrangementError = null)
                )
            }

            is JobPostEvent.FarmerFoodProvidedSelected -> _uiState.update {
                it.copy(farmerState = it.farmerState.copy(foodProvided = event.provided))
            }

            // Company
            is JobPostEvent.CompanyWageAmountChanged -> _uiState.update {
                it.copy(
                    companyState = it.companyState.copy(wageAmount = event.amount),
                    companyErrors = it.companyErrors.copy(wageAmountError = null)
                )
            }

            is JobPostEvent.CompanyWageUnitSelected -> _uiState.update {
                it.copy(
                    companyState = it.companyState.copy(selectedWageUnit = event.unitCode),
                    companyErrors = it.companyErrors.copy(wageUnitError = null)
                )
            }

            is JobPostEvent.CompanyRoleTypeSelected -> _uiState.update {
                it.copy(
                    companyState = it.companyState.copy(roleType = event.role),
                    companyErrors = it.companyErrors.copy(roleTypeError = null)
                )
            }

            is JobPostEvent.CompanyExperienceLevelSelected -> _uiState.update {
                it.copy(
                    companyState = it.companyState.copy(experienceLevel = event.experience),
                    companyErrors = it.companyErrors.copy(experienceLevelError = null)
                )
            }

            is JobPostEvent.CompanyShiftTimingSelected -> _uiState.update {
                it.copy(
                    companyState = it.companyState.copy(shiftTiming = event.shift),
                    companyErrors = it.companyErrors.copy(shiftTimingError = null)
                )
            }

            is JobPostEvent.CompanyCustomShiftNoteChanged -> _uiState.update {
                it.copy(companyState = it.companyState.copy(customShiftNote = event.note))
            }

            // Wholesaler
            is JobPostEvent.WholesalerWageAmountChanged -> _uiState.update {
                it.copy(
                    wholesalerState = it.wholesalerState.copy(wageAmount = event.amount),
                    wholesalerErrors = it.wholesalerErrors.copy(wageAmountError = null)
                )
            }

            is JobPostEvent.WholesalerWageUnitSelected -> _uiState.update {
                it.copy(
                    wholesalerState = it.wholesalerState.copy(selectedWageUnit = event.unitCode),
                    wholesalerErrors = it.wholesalerErrors.copy(wageUnitError = null)
                )
            }

            is JobPostEvent.WholesalerTradeWorkTypeSelected -> _uiState.update {
                it.copy(
                    wholesalerState = it.wholesalerState.copy(tradeWorkType = event.workType),
                    wholesalerErrors = it.wholesalerErrors.copy(tradeWorkTypeError = null)
                )
            }

            is JobPostEvent.WholesalerGoodsTypeSelected -> _uiState.update {
                it.copy(
                    wholesalerState = it.wholesalerState.copy(goodsType = event.goodsType),
                    wholesalerErrors = it.wholesalerErrors.copy(goodsTypeError = null)
                )
            }

            is JobPostEvent.WholesalerHeavyLiftingSelected -> _uiState.update {
                it.copy(
                    wholesalerState = it.wholesalerState.copy(heavyLiftingRequired = event.required),
                    wholesalerErrors = it.wholesalerErrors.copy(heavyLiftingError = null)
                )
            }

            JobPostEvent.SubmitJobPost -> submitJobPost()
            JobPostEvent.ClearGeneralError -> _uiState.update {
                it.copy(
                    generalErrorMessage = null,
                    submitStatus = if (it.submitStatus is RequestStatus.Error) RequestStatus.Idle else it.submitStatus
                )
            }
        }
    }

    private fun handlePhotoSelection(context: Context, uri: Uri) {
        _uiState.update {
            it.copy(
                commonState = it.commonState.copy(
                    photoModel = uri,
                    isPhotoUploading = true,
                    photoMediaId = null
                ),
                commonErrors = it.commonErrors.copy(photoError = null)
            )
        }

        viewModelScope.launch {
            val uploadResult = mediaUploader.compressAndUpload(
                uri = uri,
                contextLabel = "EMP_POST"
            )

            uploadResult
                .onSuccess { mediaId ->
                    _uiState.update {
                        it.copy(
                            commonState = it.commonState.copy(
                                isPhotoUploading = false,
                                photoMediaId = mediaId
                            )
                        )
                    }
                }
                .onFailure { throwable ->
                    val errMsg = throwable.message ?: "Failed to upload photo"
                    _uiState.update {
                        it.copy(
                            commonState = it.commonState.copy(isPhotoUploading = false),
                            commonErrors = it.commonErrors.copy(photoError = errMsg)
                        )
                    }
                }
        }
    }

    private fun submitJobPost() {
        val current = _uiState.value
        if (current.submitStatus is RequestStatus.Loading || current.isSubmitting) return

        if (current.commonState.isPhotoUploading) {
            sendEffect(JobPostEffect.ShowMessage("Please wait until photo upload finishes"))
            return
        }

        if (!validateForm(current)) {
            sendEffect(JobPostEffect.ShowMessage("Please check the highlighted fields"))
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    submitStatus = RequestStatus.Loading,
                    generalErrorMessage = null
                )
            }

            val result = repository.postJob(
                state = _uiState.value,
                employerId = employerId
            )

            result
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            submitStatus = RequestStatus.Success
                        )
                    }
                    sendEffect(JobPostEffect.JobPostedSuccess)
                }
                .onFailure { throwable ->
                    val errMsg = throwable.message ?: "Could not post job. Please try again."
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            submitStatus = RequestStatus.Error(errMsg),
                            generalErrorMessage = errMsg
                        )
                    }
                }
        }
    }

    private fun validateForm(state: JobPostUiStates): Boolean {
        val common = state.commonState
        val titleError = if (common.jobTitle.trim().isEmpty()) "Please enter a job title" else null
        val descriptionError = if (common.description.trim().isEmpty()) "Please enter job description" else null
        val workersError = if (common.workersCount < 1) "At least 1 worker is required" else null
        val locationError = if (common.locationText.trim().isEmpty()) "Please enter work location" else null
        val startDateError = if (common.startDateText.trim().isEmpty()) "Please select a start date" else null

        val commonErrors = CommonJobCardErrors(
            titleError = titleError,
            descriptionError = descriptionError,
            workersError = workersError,
            locationError = locationError,
            startDateError = startDateError
        )
        val hasCommonError = listOf(titleError, descriptionError, workersError, locationError, startDateError).any { it != null }

        return when (state.employerCategory) {
            EmployerJobCategory.HOUSEHOLD -> {
                val h = state.householdState
                val wageAmount = h.wageAmount.toDoubleOrNull()
                val wageError = if (wageAmount == null || wageAmount <= 0.0) "Enter a valid amount" else null
                val unitError = if (h.selectedWageUnit.isBlank()) "Select wage unit" else null
                val workError = if (h.workType.isBlank()) "Select work type" else null
                val slotError = if (h.timeSlot.isBlank()) "Select time slot" else null
                val toolsError = if (h.toolsProvidedAtHome == null) "Select Yes or No" else null

                val hErrors = HouseholdJobErrors(
                    wageAmountError = wageError,
                    wageUnitError = unitError,
                    workTypeError = workError,
                    timeSlotError = slotError,
                    toolsProvidedError = toolsError
                )
                val hasCatError = listOf(wageError, unitError, workError, slotError, toolsError).any { it != null }
                _uiState.update { it.copy(commonErrors = commonErrors, householdErrors = hErrors) }
                !hasCommonError && !hasCatError
            }

            EmployerJobCategory.FARMER -> {
                val f = state.farmerState
                val wageAmount = f.wageAmount.toDoubleOrNull()
                val wageError = if (wageAmount == null || wageAmount <= 0.0) "Enter a valid amount" else null
                val unitError = if (f.selectedWageUnit.isBlank()) "Select rate unit" else null
                val workError = if (f.farmWorkType.isBlank()) "Select farm activity" else null
                val toolsError = if (f.toolsArrangement.isBlank()) "Select tools arrangement" else null

                val fErrors = FarmerJobErrors(
                    wageAmountError = wageError,
                    wageUnitError = unitError,
                    farmWorkTypeError = workError,
                    toolsArrangementError = toolsError
                )
                val hasCatError = listOf(wageError, unitError, workError, toolsError).any { it != null }
                _uiState.update { it.copy(commonErrors = commonErrors, farmerErrors = fErrors) }
                !hasCommonError && !hasCatError
            }

            EmployerJobCategory.COMPANY -> {
                val c = state.companyState
                val wageAmount = c.wageAmount.toDoubleOrNull()
                val wageError = if (wageAmount == null || wageAmount <= 0.0) "Enter a valid amount" else null
                val unitError = if (c.selectedWageUnit.isBlank()) "Select pay unit" else null
                val roleError = if (c.roleType.isBlank()) "Select role type" else null
                val expError = if (c.experienceLevel.isBlank()) "Select experience level" else null
                val shiftError = if (c.shiftTiming.isBlank()) "Select shift timing" else null

                val cErrors = CompanyJobErrors(
                    wageAmountError = wageError,
                    wageUnitError = unitError,
                    roleTypeError = roleError,
                    experienceLevelError = expError,
                    shiftTimingError = shiftError
                )
                val hasCatError = listOf(wageError, unitError, roleError, expError, shiftError).any { it != null }
                _uiState.update { it.copy(commonErrors = commonErrors, companyErrors = cErrors) }
                !hasCommonError && !hasCatError
            }

            EmployerJobCategory.WHOLESALER -> {
                val w = state.wholesalerState
                val wageAmount = w.wageAmount.toDoubleOrNull()
                val wageError = if (wageAmount == null || wageAmount <= 0.0) "Enter a valid amount" else null
                val unitError = if (w.selectedWageUnit.isBlank()) "Select rate unit" else null
                val workError = if (w.tradeWorkType.isBlank()) "Select trade work type" else null
                val goodsError = if (w.goodsType.isBlank()) "Select goods type" else null
                val liftError = if (w.heavyLiftingRequired == null) "Select Yes or No" else null

                val wErrors = WholesalerJobErrors(
                    wageAmountError = wageError,
                    wageUnitError = unitError,
                    tradeWorkTypeError = workError,
                    goodsTypeError = goodsError,
                    heavyLiftingError = liftError
                )
                val hasCatError = listOf(wageError, unitError, workError, goodsError, liftError).any { it != null }
                _uiState.update { it.copy(commonErrors = commonErrors, wholesalerErrors = wErrors) }
                !hasCommonError && !hasCatError
            }
        }
    }

    private fun sendEffect(effect: JobPostEffect) {
        viewModelScope.launch {
            _effectChannel.send(effect)
        }
    }
}