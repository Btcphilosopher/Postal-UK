package com.example.data

import com.example.domain.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class PostalRepository {

    // GET /tracking/{trackingNumber}
    suspend fun getTracking(trackingNumber: String): Parcel? {
        // Simulate network latency
        delay(300)
        return MockDatabase.parcels.value.firstOrNull { 
            it.trackingNumber.equals(trackingNumber, ignoreCase = true) 
        }
    }

    // POST /shipments
    suspend fun createShipment(parcel: Parcel): Boolean {
        delay(400)
        MockDatabase.addParcel(parcel)
        return true
    }

    // GET /shipments/{id}
    suspend fun getShipment(id: String): Parcel? {
        delay(200)
        return MockDatabase.parcels.value.firstOrNull { it.id == id }
    }

    // POST /collections
    suspend fun bookCollection(collection: CollectionBooking): Boolean {
        delay(400)
        MockDatabase.addCollection(collection)
        return true
    }

    // GET /locations
    suspend fun getLocations(): List<Location> {
        delay(300)
        return MockDatabase.sampleLocations
    }

    // POST /payments
    suspend fun processPayment(intent: PaymentIntent): PaymentResult {
        delay(500)
        // Basic simulation of payments validation
        return if (intent.amount <= 0.0) {
            PaymentResult(false, "", "Amount must be greater than £0")
        } else {
            PaymentResult(
                success = true,
                transactionId = "TXN-" + UUID.randomUUID().toString().take(12).uppercase()
            )
        }
    }

    // GET /deliveries
    suspend fun getDeliveries(): Flow<List<Parcel>> {
        return MockDatabase.parcels
    }

    // POST /returns
    suspend fun createReturn(ret: Return): Boolean {
        delay(400)
        MockDatabase.addReturn(ret)
        return true
    }

    // Update preferences for parcel delivery
    suspend fun updateDeliveryPreferences(
        trackingNum: String,
        safePlace: String,
        neighbourName: String,
        redeliveryDate: String,
        instructions: String,
        colPoint: String
    ): Boolean {
        delay(300)
        return MockDatabase.updateParcelPreferences(
            trackingNum, safePlace, neighbourName, redeliveryDate, instructions, colPoint
        )
    }

    // Observable Flows for reactive UI updates
    val parcelsFlow: Flow<List<Parcel>> = MockDatabase.parcels
    val collectionsFlow: Flow<List<CollectionBooking>> = MockDatabase.collections
    val returnsFlow: Flow<List<Return>> = MockDatabase.returns
    val notificationsFlow: Flow<List<Notification>> = MockDatabase.notifications
    val customerFlow: Flow<Customer> = MockDatabase.customer

    fun saveAddress(address: Address) {
        MockDatabase.addAddress(address)
    }

    fun getAddresses(): List<Address> {
        return MockDatabase.sampleAddresses
    }
}
