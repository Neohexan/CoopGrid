package com.example.coopgrid.worker.dashboard.features.post_services.post.ui


import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.coopgrid.worker.dashboard.features.post_services.post.viewmodel.SavedMachineOption
import com.example.coopgrid.worker.dashboard.features.post_services.post.viewmodel.WorkerPostCategory
import com.example.coopgrid.worker.dashboard.features.post_services.post.viewmodel.WorkerPostUiState
import com.example.coopgrid.worker.dashboard.features.post_services.strings.AgriSuppliesConfig
import com.example.coopgrid.worker.dashboard.features.post_services.strings.CategoryMeta
import com.example.coopgrid.worker.dashboard.features.post_services.strings.CommonPostConfig
import com.example.coopgrid.worker.dashboard.features.post_services.strings.MachineryRentalConfig
import com.example.coopgrid.worker.dashboard.features.post_services.strings.OptionItem
import com.example.coopgrid.worker.dashboard.features.post_services.strings.SkilledWorkerConfig
import com.example.coopgrid.worker.dashboard.features.post_services.strings.WorkerPostConfig

private fun previewWorkerPostConfig(): WorkerPostConfig = WorkerPostConfig(
    screenTitle = "Create Availability & Offer Post",
    submitButtonText = "Publish Offer Post",
    submittingButtonText = "Publishing...",
    categories = listOf(
        CategoryMeta("SKILLED_WORKER", "Skilled Worker", "Offer service"),
        CategoryMeta("MACHINERY_RENTAL", "Machinery Rental", "Rent equipment"),
        CategoryMeta("AGRI_SUPPLIES", "Agri Supplies", "Sell produce")
    ),
    common = CommonPostConfig(
        titleLabel = "Offer Headline",
        titlePlaceholder = "Available today at special rate",
        pricingSectionTitle = "Offer Pricing",
        originalPriceLabel = "Normal Price (₹)",
        originalPricePlaceholder = "700",
        offerPriceLabel = "Offer Price (₹)",
        offerPricePlaceholder = "500",
        rateUnitLabel = "Rate Per",
        availabilityLabel = "Available When",
        availabilityOptions = listOf(
            OptionItem("NOW", "Right Now"),
            OptionItem("TODAY", "Today"),
            OptionItem("TOMORROW", "Tomorrow")
        ),
        locationLabel = "Location",
        locationPlaceholder = "Village / Town",
        photoSectionTitle = "Photo",
        photoUploadHint = "Tap to add photo",
        photoUploadingText = "Uploading...",
    ),
    skilledWorker = SkilledWorkerConfig(
        sectionTitle = "Skilled Work Details",
        skillLabel = "Skill",
        rateUnits = listOf(OptionItem("PER_DAY", "Per Day"), OptionItem("PER_HOUR", "Per Hour")),
        profileExperienceLabel = "Experience",
        profileRadiusLabel = "Service Radius",
        radiusOverrideHint = "From your profile"
    ),
    machineryRental = MachineryRentalConfig(
        sectionTitle = "Machinery Details",
        savedMachinesLabel = "Saved Machines",
        savedMachinesHelper = "Up to 5 from profile",
        noSavedMachinesText = "No saved machines",
        manualMachineLabel = "Machine Name",
        manualMachinePlaceholder = "Tractor / Rotavator",
        rateUnits = listOf(OptionItem("PER_HOUR", "Per Hour"), OptionItem("PER_ACRE", "Per Acre")),
        operatorIncludedLabel = "Operator Included",
        operatorYesLabel = "Yes",
        operatorNoLabel = "No",
        fuelIncludedLabel = "Fuel Included",
        fuelYesLabel = "Included",
        fuelNoLabel = "Renter Pays"
    ),
    agriSupplies = AgriSuppliesConfig(
        sectionTitle = "Agri Supplies Details",
        itemNameLabel = "Item Name",
        quantityLabel = "Available Quantity",
        quantityPlaceholder = "25",
        quantityUnitLabel = "Unit",
        quantityUnits = listOf(OptionItem("QUINTAL", "Quintal"), OptionItem("KG", "Kg")),
        rateUnits = listOf(
            OptionItem("PER_QUINTAL", "Per Quintal"),
            OptionItem("PER_KG", "Per Kg")
        ),
        fulfillmentLabel = "Pickup / Delivery",
        fulfillmentOptions = listOf(
            OptionItem("SELF_PICKUP", "Pickup"),
            OptionItem("LOCAL_DELIVERY", "Delivery")
        )
    )
)

@Preview(showBackground = true, name = "Skilled Worker")
@Composable
private fun WorkerPostScreenSkilledPreview() {
    MaterialTheme {
        WorkerPostScreen(
            state = WorkerPostUiState(
                config = previewWorkerPostConfig(),
                selectedCategory = WorkerPostCategory.SKILLED_WORKER,
                title = "Fast Wiring & Switchboard Repair",
                originalPrice = "700",
                offerPrice = "500",
                selectedRateUnitId = "PER_DAY",
                profileExperienceText = "4 Years",
                profileServiceRadiusText = "10 km",
                locationText = "Rampur Block"
            ),
            onEvent = {},
            onPickPhotoClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Machinery Rental")
@Composable
private fun WorkerPostScreenMachineryPreview() {
    MaterialTheme {
        WorkerPostScreen(
            state = WorkerPostUiState(
                config = previewWorkerPostConfig(),
                selectedCategory = WorkerPostCategory.MACHINERY_RENTAL,
                title = "Rotavator Ready for Field Prep",
                originalPrice = "1200",
                offerPrice = "950",
                selectedRateUnitId = "PER_ACRE",
                savedMachines = listOf(
                    SavedMachineOption("m1", "Mahindra 575", "Tractor"),
                    SavedMachineOption("m2", "9-Feet Rotavator", "Tillage")
                ),
                selectedMachineId = "m2",
                operatorIncluded = true,
                fuelIncluded = false,
                locationText = "Sonpur"
            ),
            onEvent = {},
            onPickPhotoClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Agri Supplies")
@Composable
private fun WorkerPostScreenAgriPreview() {
    MaterialTheme {
        WorkerPostScreen(
            state = WorkerPostUiState(
                config = previewWorkerPostConfig(),
                selectedCategory = WorkerPostCategory.AGRI_SUPPLIES,
                title = "Fresh Graded Red Onion Stock",
                originalPrice = "2200",
                offerPrice = "1850",
                selectedRateUnitId = "PER_QUINTAL",
                availableQuantity = "40",
                selectedQuantityUnitId = "QUINTAL",
                selectedFulfillmentId = "BOTH",
                locationText = "Mandi Road"
            ),
            onEvent = {},
            onPickPhotoClick = {}
        )
    }
}