package com.example.coopgrid.employer.dashboard.features.job_post.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "job_posts",
    indices = [
        Index(value = ["employerId"]),
        Index(value = ["remoteJobId"], unique = false)
    ]
)
data class JobPostEntity(
    @PrimaryKey(autoGenerate = true)
    val localId: Long = 0L,

    val employerId: String = "",
    val remoteJobId: String? = null,
    val category: String = "",
    val jobTitle: String = "",
    val description: String = "",
    val workersCount: Int = 1,
    val locationText: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val startDateText: String = "Today",
    val durationText: String = "1 Day",
    val photoMediaId: String? = null,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false,

    @Embedded(prefix = "household_")
    val household: HouseholdJobEmbedded? = null,

    @Embedded(prefix = "farmer_")
    val farmer: FarmerJobEmbedded? = null,

    @Embedded(prefix = "company_")
    val company: CompanyJobEmbedded? = null,

    @Embedded(prefix = "wholesaler_")
    val wholesaler: WholesalerJobEmbedded? = null
)

data class HouseholdJobEmbedded(
    val wageAmount: String = "",
    val selectedWageUnit: String = "",
    val workType: String = "",
    val timeSlot: String = "",
    val toolsProvidedAtHome: Boolean? = null,
    val genderPreference: String? = null
)

data class FarmerJobEmbedded(
    val wageAmount: String = "",
    val selectedWageUnit: String = "",
    val farmWorkType: String = "",
    val cropOrLandInfo: String = "",
    val toolsArrangement: String = "",
    val foodProvided: Boolean? = null
)

data class CompanyJobEmbedded(
    val wageAmount: String = "",
    val selectedWageUnit: String = "",
    val roleType: String = "",
    val experienceLevel: String = "",
    val shiftTiming: String = "",
    val customShiftNote: String = ""
)

data class WholesalerJobEmbedded(
    val wageAmount: String = "",
    val selectedWageUnit: String = "",
    val tradeWorkType: String = "",
    val goodsType: String = "",
    val heavyLiftingRequired: Boolean? = null
)