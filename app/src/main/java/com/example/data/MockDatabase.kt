package com.example.data

import com.example.domain.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

object MockDatabase {

    // Pre-configured Address Books
    val sampleAddresses = mutableListOf(
        Address("addr_1", "Sarah Jenkins (Home)", "14 Maple Grove", "London", "W5 4DP", "Home"),
        Address("addr_2", "Jenkins E-Commerce (Work)", "Tech Hub, 40 Commercial St", "London", "E1 6TB", "Work"),
        Address("addr_3", "Arthur Jenkins (Grandfather)", "22 Heather Way", "Edinburgh", "EH3 9HJ", "Family"),
        Address("addr_4", "Apex Logistics Depot", "Unit 8, Enterprise Industrial Estate", "Manchester", "M17 1UP", "Business")
    )

    // Pre-configured postal service points
    val sampleLocations = listOf(
        Location(
            "loc_1",
            "Broadway Post Office",
            "Post Office",
            "12 Broadway, London, W5 2NH",
            "09:00 - 17:30",
            listOf("Parcel drop-off", "Returns", "Label printing", "Collections", "Cash withdrawals", "Accessibility ramp"),
            51.5146,
            -0.3015,
            0.4,
            true
        ),
        Location(
            "loc_2",
            "Commercial St Parcel Shop",
            "Parcel Shop",
            "44 Commercial St, London, E1 6TB",
            "08:00 - 22:00",
            listOf("Parcel drop-off", "Returns", "Label printing"),
            51.5204,
            -0.0764,
            1.1,
            true
        ),
        Location(
            "loc_3",
            "Manchester Central Drop-off",
            "Drop-off point",
            "8 Piccadilly, Manchester, M1 3AA",
            "24/7 Access",
            listOf("Parcel drop-off", "Returns"),
            53.4808,
            -2.2354,
            2.5,
            true
        ),
        Location(
            "loc_4",
            "Edinburgh Central Delivery Office",
            "Delivery Office",
            "24 Brunswick St, Edinburgh, EH7 5YY",
            "07:00 - 12:00",
            listOf("Collections", "Label printing"),
            55.9592,
            -3.1812,
            3.2,
            false
        ),
        Location(
            "loc_5",
            "Westfield Parcel Locker",
            "Collection point",
            "Lower Ground, Westfield, London, W12 7GF",
            "06:00 - 23:00",
            listOf("Collections", "Parcel drop-off"),
            51.5076,
            -0.2206,
            1.8,
            true
        )
    )

    // Initial Mock Services for Seeded Parcels
    private val standardService = Service("std_2nd", "Standard 2nd Class", "2-3 business days", 2.49, false, "£20", false)
    private val tracked24Service = Service("trk_24", "Tracked 24", "Next business day", 5.49, true, "£150", false)
    private val specialService = Service("exp_nd", "Special Delivery Guaranteed by 1pm", "Next day by 1pm", 8.45, true, "£750", true)

    // Tracking Event generators
    private fun createEventsForOutForDelivery(trackingNum: String): List<TrackingEvent> {
        val now = System.currentTimeMillis()
        val hour = 3600000L
        return listOf(
            TrackingEvent("e1", ParcelStatus.CREATED, "Sender registered parcel details", now - 48 * hour, "London E-Commerce Hub"),
            TrackingEvent("e2", ParcelStatus.LABEL_GENERATED, "Shipping label generated", now - 47 * hour, "London E-Commerce Hub"),
            TrackingEvent("e3", ParcelStatus.POSTED, "Parcel dropped off at Broadway Post Office", now - 24 * hour, "Broadway Post Office"),
            TrackingEvent("e4", ParcelStatus.ACCEPTED, "Parcel accepted at local depot", now - 20 * hour, "Ealing Delivery Office"),
            TrackingEvent("e5", ParcelStatus.PROCESSING, "Parcel sorted at distribution hub", now - 16 * hour, "London Distribution Centre"),
            TrackingEvent("e6", ParcelStatus.IN_TRANSIT, "Parcel in transit to delivery depot", now - 10 * hour, "Midlands Transport"),
            TrackingEvent("e7", ParcelStatus.AT_DELIVERY_DEPOT, "Parcel received at local delivery depot", now - 4 * hour, "Ealing Delivery Office"),
            TrackingEvent("e8", ParcelStatus.OUT_FOR_DELIVERY, "Parcel is out for delivery with postperson Sarah", now - 1 * hour, "Ealing Area")
        )
    }

    private fun createEventsForAtDepot(trackingNum: String): List<TrackingEvent> {
        val now = System.currentTimeMillis()
        val hour = 3600000L
        return listOf(
            TrackingEvent("e2_1", ParcelStatus.CREATED, "Sender registered parcel details", now - 30 * hour, "Manchester Depot"),
            TrackingEvent("e2_2", ParcelStatus.LABEL_GENERATED, "Shipping label generated", now - 29 * hour, "Manchester Depot"),
            TrackingEvent("e2_3", ParcelStatus.POSTED, "Collected by courier from sender", now - 22 * hour, "Manchester Business Park"),
            TrackingEvent("e2_4", ParcelStatus.ACCEPTED, "Parcel accepted at local sorting office", now - 18 * hour, "Manchester Depot"),
            TrackingEvent("e2_5", ParcelStatus.PROCESSING, "Processed through sorting machine", now - 12 * hour, "North West Distribution Centre"),
            TrackingEvent("e2_6", ParcelStatus.IN_TRANSIT, "Forwarded to delivery depot", now - 6 * hour, "Transport Route M6"),
            TrackingEvent("e2_7", ParcelStatus.AT_DELIVERY_DEPOT, "Arrived at London Central Delivery Office", now - 2 * hour, "London Delivery Office")
        )
    }

    private fun createEventsForDelivered(trackingNum: String): List<TrackingEvent> {
        val now = System.currentTimeMillis()
        val hour = 3600000L
        return listOf(
            TrackingEvent("e3_1", ParcelStatus.CREATED, "Sender registered parcel details", now - 72 * hour, "Arthur Jenkins Home"),
            TrackingEvent("e3_2", ParcelStatus.LABEL_GENERATED, "Shipping label generated", now - 71 * hour, "Arthur Jenkins Home"),
            TrackingEvent("e3_3", ParcelStatus.POSTED, "Parcel dropped off at Edinburgh Post Office", now - 48 * hour, "Edinburgh Post Office"),
            TrackingEvent("e3_4", ParcelStatus.ACCEPTED, "Accepted at Edinburgh Sorting Office", now - 42 * hour, "Edinburgh Depot"),
            TrackingEvent("e3_5", ParcelStatus.PROCESSING, "Parcel sorted at Scottish Distribution Hub", now - 36 * hour, "Scottish Distribution Centre"),
            TrackingEvent("e3_6", ParcelStatus.IN_TRANSIT, "In transit to local delivery office", now - 24 * hour, "Scottish Transport"),
            TrackingEvent("e3_7", ParcelStatus.AT_DELIVERY_DEPOT, "Arrived at local delivery office", now - 18 * hour, "Ealing Delivery Office"),
            TrackingEvent("e3_8", ParcelStatus.OUT_FOR_DELIVERY, "Out for delivery", now - 12 * hour, "Ealing Area"),
            TrackingEvent("e3_9", ParcelStatus.DELIVERED, "Delivered and signed by Arthur Jenkins. Left in safe place.", now - 10 * hour, "Ealing Area")
        )
    }

    // Reactive database state tables
    private val _parcels = MutableStateFlow<List<Parcel>>(emptyList())
    val parcels: StateFlow<List<Parcel>> = _parcels.asStateFlow()

    private val _collections = MutableStateFlow<List<CollectionBooking>>(emptyList())
    val collections: StateFlow<List<CollectionBooking>> = _collections.asStateFlow()

    private val _returns = MutableStateFlow<List<Return>>(emptyList())
    val returns: StateFlow<List<Return>> = _returns.asStateFlow()

    private val _notifications = MutableStateFlow<List<Notification>>(emptyList())
    val notifications: StateFlow<List<Notification>> = _notifications.asStateFlow()

    private val _customer = MutableStateFlow(Customer())
    val customer: StateFlow<Customer> = _customer.asStateFlow()

    init {
        seedDatabase()
    }

    private fun seedDatabase() {
        val now = System.currentTimeMillis()
        val p1History = createEventsForOutForDelivery("RM10293")
        val p1 = Parcel(
            id = "p_1",
            trackingNumber = "RM10293",
            sender = sampleAddresses[1], // Jenkins E-Commerce
            recipient = sampleAddresses[0], // Sarah Jenkins
            weightKg = 1.2,
            lengthCm = 30.0,
            widthCm = 20.0,
            heightCm = 10.0,
            sizeCategory = "Small Parcel",
            volumetricWeightKg = 1.2,
            service = tracked24Service,
            currentStatus = ParcelStatus.OUT_FOR_DELIVERY,
            estimatedDelivery = "Today, by 3:00 PM",
            latestScan = "Out for delivery with postperson Sarah (09:30 AM)",
            deliveryHistory = p1History
        )

        val p2History = createEventsForAtDepot("RM10942")
        val p2 = Parcel(
            id = "p_2",
            trackingNumber = "RM10942",
            sender = sampleAddresses[3], // Apex Logistics
            recipient = sampleAddresses[0], // Sarah Jenkins
            weightKg = 4.5,
            lengthCm = 40.0,
            widthCm = 30.0,
            heightCm = 25.0,
            sizeCategory = "Medium Parcel",
            volumetricWeightKg = 6.0,
            service = standardService,
            currentStatus = ParcelStatus.AT_DELIVERY_DEPOT,
            estimatedDelivery = "Tomorrow, by 1:00 PM",
            latestScan = "Arrived at London Central Delivery Office (10:15 AM)",
            deliveryHistory = p2History
        )

        val p3History = createEventsForDelivered("RM09172")
        val p3 = Parcel(
            id = "p_3",
            trackingNumber = "RM09172",
            sender = sampleAddresses[0], // Sarah Jenkins
            recipient = sampleAddresses[2], // Arthur Jenkins
            weightKg = 0.5,
            lengthCm = 22.0,
            widthCm = 15.0,
            heightCm = 2.0,
            sizeCategory = "Large Letter",
            volumetricWeightKg = 0.132,
            service = specialService,
            currentStatus = ParcelStatus.DELIVERED,
            estimatedDelivery = "Completed",
            latestScan = "Delivered and signed by Arthur Jenkins. (02:40 PM)",
            deliveryHistory = p3History
        )

        _parcels.value = listOf(p1, p2, p3)

        // Seed some collections
        _collections.value = listOf(
            CollectionBooking(
                "coll_1",
                "PKG-284719",
                sampleAddresses[1],
                2,
                "Tomorrow",
                "08:00–12:00",
                "Tracked 24",
                10.98,
                "Pending"
            )
        )

        // Seed some returns
        _returns.value = listOf(
            Return(
                "ret_1",
                "RET-992147",
                "RM-RET-29381",
                "ORD-98412",
                "Item was damaged on arrival",
                "Drop off",
                "Pending"
            )
        )

        // Seed some notifications
        _notifications.value = listOf(
            Notification("n_1", "Your collection reference PKG-284719 is scheduled for tomorrow between 08:00 and 12:00.", now - 10000),
            Notification("n_2", "Parcel #RM10293 is out for delivery with Sarah. Expected by 3:00 PM.", now - 50000),
            Notification("n_3", "Your return RET-992147 has been requested successfully.", now - 120000)
        )
    }

    // Dynamic actions mutating state
    fun addParcel(parcel: Parcel) {
        _parcels.value = _parcels.value + parcel
        addNotification("A new shipment with tracking number ${parcel.trackingNumber} has been created.")
    }

    fun updateParcelPreferences(
        trackingNum: String,
        safePlace: String,
        neighbourName: String,
        redeliveryDate: String,
        instructions: String,
        colPoint: String
    ): Boolean {
        val list = _parcels.value.toMutableList()
        val index = list.indexOfFirst { it.trackingNumber == trackingNum }
        if (index != -1) {
            val original = list[index]
            list[index] = original.copy(
                safePlace = safePlace,
                neighbourName = neighbourName,
                redeliveryDate = redeliveryDate,
                deliveryInstructions = instructions,
                collectionPoint = colPoint
            )
            _parcels.value = list
            addNotification("Delivery preferences for parcel #$trackingNum have been updated.")
            return true
        }
        return false
    }

    fun addCollection(collection: CollectionBooking) {
        _collections.value = _collections.value + collection
        addNotification("Postal Collection booked! Reference: ${collection.reference} for ${collection.preferredDate} (${collection.timeWindow}).")
    }

    fun addReturn(ret: Return) {
        _returns.value = _returns.value + ret
        addNotification("Return request generated! Reference: ${ret.reference}. Return label is ready.")
    }

    fun addNotification(text: String) {
        val newNotification = Notification(text = text)
        _notifications.value = listOf(newNotification) + _notifications.value
    }

    fun updateCustomer(customer: Customer) {
        _customer.value = customer
    }

    fun addAddress(address: Address) {
        sampleAddresses.add(address)
    }
}
