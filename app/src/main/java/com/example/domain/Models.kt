package com.example.domain

import java.util.UUID

enum class ParcelStatus {
    CREATED,
    LABEL_GENERATED,
    POSTED,
    ACCEPTED,
    PROCESSING,
    IN_TRANSIT,
    AT_DELIVERY_DEPOT,
    OUT_FOR_DELIVERY,
    DELIVERED,
    DELIVERY_ATTEMPTED,
    HELD,
    RETURNED
}

data class Address(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val line1: String,
    val city: String,
    val postcode: String,
    val type: String = "Home" // Home, Work, Family, Business, Custom
)

data class TrackingEvent(
    val id: String = UUID.randomUUID().toString(),
    val status: ParcelStatus,
    val description: String,
    val timestamp: Long,
    val locationName: String
)

data class Service(
    val id: String,
    val name: String, // Standard, Tracked, Express, Signed, International
    val estimate: String,
    val basePrice: Double,
    val trackingAvailable: Boolean,
    val insuranceLevel: String,
    val requiresSignature: Boolean
)

data class Parcel(
    val id: String = UUID.randomUUID().toString(),
    val trackingNumber: String,
    val sender: Address,
    val recipient: Address,
    val weightKg: Double,
    val lengthCm: Double,
    val widthCm: Double,
    val heightCm: Double,
    val sizeCategory: String, // Letter, Large Letter, Small Parcel, Medium Parcel, Large Parcel
    val volumetricWeightKg: Double,
    val service: Service,
    val currentStatus: ParcelStatus,
    val estimatedDelivery: String,
    val latestScan: String,
    val deliveryHistory: List<TrackingEvent> = emptyList(),
    // Delivery preferences
    val safePlace: String = "",
    val neighbourName: String = "",
    val redeliveryDate: String = "",
    val deliveryInstructions: String = "",
    val collectionPoint: String = "",
    val isReturn: Boolean = false
)

data class CollectionBooking(
    val id: String = UUID.randomUUID().toString(),
    val reference: String,
    val address: Address,
    val parcelCount: Int,
    val preferredDate: String,
    val timeWindow: String, // 08:00–12:00, 12:00–16:00, 16:00–20:00
    val serviceName: String,
    val price: Double,
    val status: String // Pending, Collected, Cancelled
)

data class Return(
    val id: String = UUID.randomUUID().toString(),
    val reference: String,
    val trackingNumber: String,
    val orderNumber: String,
    val reason: String,
    val returnMethod: String, // Drop off, Book collection
    val status: String // Pending, In Transit, Received
)

data class Location(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val type: String, // Post Office, Parcel Shop, Drop-off point, Collection point, Delivery Office
    val address: String,
    val openingHours: String,
    val services: List<String>,
    val latitude: Double,
    val longitude: Double,
    val distanceMiles: Double,
    val isOpenNow: Boolean
)

data class Notification(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

data class Customer(
    val name: String = "Sarah Jenkins",
    val email: String = "sarah.jenkins@ukpost.co.uk",
    val accountType: String = "Personal", // Personal, Business
    val companyName: String = "Jenkins E-Commerce Ltd"
)

enum class PaymentMethod {
    CARD,
    DIGITAL_WALLET,
    SAVED_METHOD
}

data class PaymentIntent(
    val id: String = "PI-" + UUID.randomUUID().toString().take(8).uppercase(),
    val amount: Double,
    val currency: String = "GBP",
    val paymentMethod: PaymentMethod
)

data class PaymentResult(
    val success: Boolean,
    val transactionId: String,
    val error: String? = null
)

enum class LabelSize {
    A4,
    A5,
    THERMAL,
    FOUR_BY_SIX
}

data class Label(
    val trackingNumber: String,
    val barcodeData: String,
    val qrCodeData: String,
    val dateString: String,
    val size: LabelSize
)
