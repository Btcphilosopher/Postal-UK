package com.example.domain

import java.text.DecimalFormat

object PostalEngine {

    // Estimate Volumetric Weight (cm) using standard IATA shipping factor: (L * W * H) / 5000
    fun calculateVolumetricWeight(lengthCm: Double, widthCm: Double, heightCm: Double): Double {
        return (lengthCm * widthCm * heightCm) / 5000.0
    }

    // Classify size category based on dimensions and weight
    fun determineSizeCategory(
        lengthCm: Double,
        widthCm: Double,
        heightCm: Double,
        weightKg: Double
    ): String {
        return when {
            lengthCm <= 24.0 && widthCm <= 16.5 && heightCm <= 0.5 && weightKg <= 0.1 -> "Letter"
            lengthCm <= 35.3 && widthCm <= 25.0 && heightCm <= 2.5 && weightKg <= 0.75 -> "Large Letter"
            lengthCm <= 45.0 && widthCm <= 35.0 && heightCm <= 16.0 && weightKg <= 2.0 -> "Small Parcel"
            lengthCm <= 61.0 && widthCm <= 46.0 && heightCm <= 46.0 && weightKg <= 20.0 -> "Medium Parcel"
            weightKg <= 30.0 -> "Large Parcel"
            else -> "Oversized (Contact Business Center)"
        }
    }

    // Validate if the parcel exceeds limits
    fun validateParcel(
        lengthCm: Double,
        widthCm: Double,
        heightCm: Double,
        weightKg: Double
    ): Pair<Boolean, String> {
        if (weightKg <= 0.0) return false to "Weight must be greater than 0"
        if (lengthCm <= 0.0 || widthCm <= 0.0 || heightCm <= 0.0) return false to "Dimensions must be greater than 0"
        if (weightKg > 30.0) return false to "Maximum parcel weight is 30kg"
        if (lengthCm > 150.0 || widthCm > 150.0 || heightCm > 150.0) return false to "Dimension exceeds maximum allowable limit of 150cm"
        return true to "Eligible"
    }

    // Standard available service templates
    val baseServices = listOf(
        Service("std_1st", "Standard 1st Class", "1-2 business days", 3.19, false, "£20", false),
        Service("std_2nd", "Standard 2nd Class", "2-3 business days", 2.49, false, "£20", false),
        Service("trk_24", "Tracked 24", "Next business day", 5.49, true, "£150", false),
        Service("trk_48", "Tracked 48", "2-3 business days", 4.39, true, "£150", false),
        Service("exp_nd", "Special Delivery Guaranteed by 1pm", "Next day by 1pm", 8.45, true, "£750", true),
        Service("exp_9am", "Special Delivery Guaranteed by 9am", "Next day by 9am", 22.95, true, "£750", true),
        Service("signed_1st", "1st Class Signed For", "1-2 business days", 4.69, true, "£50", true),
        Service("intl_std", "International Standard", "5-7 business days", 9.95, false, "£20", false),
        Service("intl_trk", "International Tracked & Signed", "3-5 business days", 14.50, true, "£250", true)
    )

    // Advanced configurable pricing calculations
    fun calculatePostage(
        weightKg: Double,
        lengthCm: Double,
        widthCm: Double,
        heightCm: Double,
        isInternational: Boolean,
        speedTier: String, // Economy, Standard, Express
        addTracking: Boolean,
        addInsurance: Boolean,
        requireSignature: Boolean
    ): List<ServicePriceResult> {
        val sizeCategory = determineSizeCategory(lengthCm, widthCm, heightCm, weightKg)
        val volumetricWeight = calculateVolumetricWeight(lengthCm, widthCm, heightCm)
        
        // Base weight multiplier
        val weightMultiplier = 1.0 + (weightKg * 0.4)
        
        // Size category multiplier
        val sizeMultiplier = when (sizeCategory) {
            "Letter" -> 0.6
            "Large Letter" -> 0.8
            "Small Parcel" -> 1.2
            "Medium Parcel" -> 1.8
            "Large Parcel" -> 2.5
            else -> 3.5
        }

        val filteredServices = baseServices.filter { service ->
            if (isInternational) {
                service.id.startsWith("intl_")
            } else {
                !service.id.startsWith("intl_")
            }
        }

        return filteredServices.map { service ->
            var finalPrice = service.basePrice * weightMultiplier * sizeMultiplier

            // Apply modifications based on speed, tracking, insurance, signature
            if (speedTier == "Express" && !service.name.contains("Guaranteed")) {
                finalPrice += 2.50
            }
            if (addTracking && !service.trackingAvailable) {
                finalPrice += 1.20
            }
            if (addInsurance) {
                finalPrice += 1.50
            }
            if (requireSignature && !service.requiresSignature) {
                finalPrice += 1.50
            }

            // Clean pricing to 2 decimals
            val df = DecimalFormat("#.##")
            val roundedPrice = df.format(finalPrice).toDouble()

            ServicePriceResult(
                service = service.copy(
                    trackingAvailable = service.trackingAvailable || addTracking,
                    requiresSignature = service.requiresSignature || requireSignature,
                    insuranceLevel = if (addInsurance) "£1000" else service.insuranceLevel
                ),
                calculatedPrice = roundedPrice,
                estimatedDelivery = when {
                    service.id.contains("9am") || service.id.contains("1pm") -> service.estimate
                    speedTier == "Express" -> "Next business day"
                    isInternational -> "3-5 business days"
                    else -> service.estimate
                }
            )
        }
    }
}

data class ServicePriceResult(
    val service: Service,
    val calculatedPrice: Double,
    val estimatedDelivery: String
)
