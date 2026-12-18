package com.example.coopgrid.worker.dashboard.features.post_services.strings


import kotlinx.serialization.Serializable


@Serializable
data class OptionItem(
    val id: String,
    val label: String
)

@Serializable
data class CategoryMeta(
    val id: String,
    val label: String,
    val subtitle: String
)

@Serializable
data class CommonValidationConfig(
    val titleRequired: String = "Title is required",
    val descriptionRequired: String = "Description is required",
    val offerPriceRequired: String = "Offer price is required",
    val invalidOfferPrice: String = "Offer price cannot exceed normal price",
    val locationRequired: String = "Location is required",
    val photoStillUploading: String = "Please wait until photo upload finishes"
)

@Serializable
data class CommonPostConfig(
    val titleLabel: String = "Title",
    val titlePlaceholder: String = "",
    val descriptionLabel: String = "Description",
    val descriptionPlaceholder: String = "",
    val pricingSectionTitle: String = "Offer Pricing",
    val originalPriceLabel: String = "Normal Price (₹)",
    val originalPricePlaceholder: String = "",
    val offerPriceLabel: String = "Offer Price (₹)",
    val offerPricePlaceholder: String = "",
    val rateUnitLabel: String = "Rate Per",
    val availabilityLabel: String = "Available When",
    val availabilityOptions: List<OptionItem> = listOf(
        OptionItem(id = "TODAY", label = "Today"),
        OptionItem(id = "TOMORROW", label = "Tomorrow"),
        OptionItem(id = "THIS_WEEK", label = "This Week")
    ),
    val locationLabel: String = "Location",
    val locationPlaceholder: String = "",
    val photoSectionTitle: String = "Add Photo",
    val photoUploadHint: String = "",
    val photoUploadingText: String = "Uploading...",
    val validation: CommonValidationConfig = CommonValidationConfig()
)

@Serializable
data class SkilledWorkerValidationConfig(
    val skillRequired: String = "Skill is required"
)

@Serializable
data class SkilledWorkerConfig(
    val sectionTitle: String = "Skilled Work Details",
    val skillLabel: String = "Skill",
    val noSavedSkillsText: String = "",
    val rateUnits: List<OptionItem> = listOf(
        OptionItem(id = "PER_DAY", label = "Per Day"),
        OptionItem(id = "PER_HOUR", label = "Per Hour"),
        OptionItem(id = "PER_JOB", label = "Per Job")
    ),
    val profileExperienceLabel: String = "Experience",
    val profileRadiusLabel: String = "Service Radius",
    val radiusOverrideHint: String = "",
    val validation: SkilledWorkerValidationConfig = SkilledWorkerValidationConfig()
)

@Serializable
data class MachineryValidationConfig(
    val machineRequired: String = "Machine is required"
)

@Serializable
data class MachineryRentalConfig(
    val sectionTitle: String = "Machinery Details",
    val savedMachinesLabel: String = "Saved Machines",
    val savedMachinesHelper: String = "",
    val noSavedMachinesText: String = "",
    val manualMachineLabel: String = "Machine Name",
    val manualMachinePlaceholder: String = "",
    val rateUnits: List<OptionItem> = listOf(
        OptionItem(id = "PER_HOUR", label = "Per Hour"),
        OptionItem(id = "PER_DAY", label = "Per Day"),
        OptionItem(id = "PER_ACRE", label = "Per Acre")
    ),
    val operatorIncludedLabel: String = "Operator Included",
    val operatorYesLabel: String = "Yes",
    val operatorNoLabel: String = "No",
    val fuelIncludedLabel: String = "Fuel Included",
    val fuelYesLabel: String = "Included",
    val fuelNoLabel: String = "Renter Pays",
    val validation: MachineryValidationConfig = MachineryValidationConfig()
)

@Serializable
data class AgriValidationConfig(
    val itemNameRequired: String = "Item name is required",
    val quantityRequired: String = "Quantity is required"
)

@Serializable
data class AgriSuppliesConfig(
    val sectionTitle: String = "Agri Supplies Details",
    val itemNameLabel: String = "Item Name",
    val noSavedItemsText: String = "",
    val quantityLabel: String = "Available Quantity",
    val quantityPlaceholder: String = "",
    val quantityUnitLabel: String = "Unit",
    val quantityUnits: List<OptionItem> = listOf(
        OptionItem(id = "KG", label = "kg"),
        OptionItem(id = "QUINTAL", label = "Quintal"),
        OptionItem(id = "BAG", label = "Bag")
    ),
    val rateUnits: List<OptionItem> = listOf(
        OptionItem(id = "PER_KG", label = "Per kg"),
        OptionItem(id = "PER_QUINTAL", label = "Per Quintal"),
        OptionItem(id = "PER_BAG", label = "Per Bag")
    ),
    val fulfillmentLabel: String = "Delivery / Pickup",
    val fulfillmentOptions: List<OptionItem> = emptyList(),
    val validation: AgriValidationConfig = AgriValidationConfig()
)

@Serializable
data class WorkerPostConfig(
    val screenTitle: String = "Create Post",
    val submitButtonText: String = "Publish",
    val submittingButtonText: String = "Publishing...",
    val categories: List<CategoryMeta> = emptyList(),
    val common: CommonPostConfig = CommonPostConfig(),
    val skilledWorker: SkilledWorkerConfig = SkilledWorkerConfig(),
    val machineryRental: MachineryRentalConfig = MachineryRentalConfig(),
    val agriSupplies: AgriSuppliesConfig = AgriSuppliesConfig()
)

