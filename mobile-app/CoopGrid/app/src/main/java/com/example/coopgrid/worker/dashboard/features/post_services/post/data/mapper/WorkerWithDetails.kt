package com.example.coopgrid.worker.dashboard.features.post_services.post.data.mapper

import com.example.coopgrid.worker.dashboard.features.post_services.post.viewmodel.SavedMachineOption
import com.example.coopgrid.worker.dashboard.features.post_services.post.viewmodel.VerifiedProviderProfile
import com.example.coopgrid.worker.dashboard.features.post_services.post.viewmodel.WorkerPostCategory
import com.example.coopgrid.worker.registration.data.form.local.WorkerWithDetails
import com.example.coopgrid.worker.registration.data.form.local.entity.WorkerAddressEntity


fun WorkerWithDetails.toVerifiedProviderProfile(
    preferredSkill: String? = null
): VerifiedProviderProfile {
    val resolvedCategory = profile.categories
        .firstNotNullOfOrNull { rawCat ->
            when (rawCat.trim().uppercase()) {
                WorkerPostCategory.MACHINERY_RENTAL.name, "MACHINERY" -> WorkerPostCategory.MACHINERY_RENTAL
                WorkerPostCategory.AGRI_SUPPLIES.name, "AGRI", "AGRI_SUPPLY" -> WorkerPostCategory.AGRI_SUPPLIES
                WorkerPostCategory.SKILLED_WORKER.name, "SKILLED", "WORKER" -> WorkerPostCategory.SKILLED_WORKER
                else -> null
            }
        } ?: WorkerPostCategory.SKILLED_WORKER

    val savedSkills: List<String> = skills
        .mapNotNull { skillEntity ->
            val mainSkill = skillEntity.specificSkill.trim()
            val subSkill = skillEntity.subSpecificSkill.trim()
            when {
                mainSkill.isBlank() -> null
                subSkill.isBlank() || subSkill.equals(mainSkill, ignoreCase = true) -> mainSkill
                else -> "$mainSkill - $subSkill"
            }
        }
        .distinct()

    val matchedSkillEntity = skills.firstOrNull { entity ->
        if (preferredSkill.isNullOrBlank()) return@firstOrNull false
        val combined = "${entity.specificSkill} - ${entity.subSpecificSkill}"
        entity.specificSkill.equals(preferredSkill, ignoreCase = true) ||
                entity.subSpecificSkill.equals(preferredSkill, ignoreCase = true) ||
                combined.equals(preferredSkill, ignoreCase = true)
    } ?: skills.firstOrNull()

    val formattedExperience = matchedSkillEntity?.experienceYears
        ?.trim()
        ?.takeIf { it.isNotBlank() }
        ?.let { exp ->
            if (exp.endsWith("year", ignoreCase = true) || exp.endsWith("years", ignoreCase = true)) {
                exp
            } else {
                "$exp Years"
            }
        }
        .orEmpty()

    val rawRadiusFloat: Float? = when (resolvedCategory) {
        WorkerPostCategory.SKILLED_WORKER -> matchedSkillEntity?.workRadiusKm
        WorkerPostCategory.AGRI_SUPPLIES -> agriSupplyProfile?.serviceRadiusKm
        WorkerPostCategory.MACHINERY_RENTAL -> machineryItems.firstOrNull()?.serviceRadiusKm
    }

    val formattedRadius = rawRadiusFloat
        ?.takeIf { it > 0f }
        ?.let { radius ->
            val cleanNumber = if (radius % 1f == 0f) radius.toInt().toString() else radius.toString()
            "$cleanNumber km"
        }
        .orEmpty()

    val savedMachines: List<SavedMachineOption> = machineryItems
        .take(5)
        .map { item ->
            val machineTitle = item.customMachineName.trim().ifBlank { item.subCategoryId.trim() }
            val subtitleText = listOfNotNull(
                item.rate.trim().takeIf { it.isNotBlank() }?.let { r ->
                    if (item.rateUnit.isNotBlank()) "₹$r / ${item.rateUnit}" else "₹$r"
                },
                item.subCategoryId.trim().takeIf { it.isNotBlank() && it != machineTitle }
            ).joinToString(" • ").ifBlank { null }

            SavedMachineOption(
                id = item.id.toString(),
                name = machineTitle,
                subtitle = subtitleText
            )
        }

    val savedAgriItems: List<String> = agriSupplyProfile
        ?.let { agri ->
            val sourceList = agri.subCategoryIds.ifEmpty { agri.categoryIds }
            sourceList
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .distinct()
                .ifEmpty {
                    listOfNotNull(agri.businessName.trim().takeIf { it.isNotBlank() })
                }
        }
        .orEmpty()

    // Address parts jod kar readable full location banana + pincode attach karna
    val defaultLocation = address?.buildComposedAddress().orEmpty()

    val lat: Double = address?.latitude ?: 0.0
    val lng: Double = address?.longitude ?: 0.0

    return VerifiedProviderProfile(
        category = resolvedCategory,
        savedSkills = savedSkills,
        experienceText = formattedExperience,
        serviceRadiusText = formattedRadius,
        savedMachines = savedMachines,
        operatorIncluded = null,
        savedAgriItems = savedAgriItems,
        defaultLocation = defaultLocation,
        latitude = lat,
        longitude = lng
    )
}

// WorkerAddressEntity ke fields se clean address string banata hai
fun WorkerAddressEntity.buildComposedAddress(): String {
    val localityAndArea = listOfNotNull(
        houseOrBuildingNo.trim().takeIf { it.isNotBlank() },
        streetLocality.trim().takeIf { it.isNotBlank() },
        blockName.trim().takeIf { it.isNotBlank() },
        districtName.trim().takeIf { it.isNotBlank() },
        stateName.trim().takeIf { it.isNotBlank() }
    ).distinct().joinToString(", ")

    val cleanPin = pincode.trim().takeIf { it.isNotBlank() }
    return when {
        localityAndArea.isNotBlank() && cleanPin != null -> "$localityAndArea - $cleanPin"
        localityAndArea.isNotBlank() -> localityAndArea
        cleanPin != null -> cleanPin
        else -> fullAddress.trim()
    }
}