package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PostalRepository
import com.example.domain.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

enum class AppScreen {
    HOME,
    TRACKING,
    SENDING,
    DELIVERIES,
    LOCATIONS,
    COLLECTIONS,
    RETURNS,
    ACCOUNT,
    BUSINESS,
    SCANNING
}

sealed interface TrackingState {
    object Idle : TrackingState
    object Loading : TrackingState
    data class Success(val parcel: Parcel) : TrackingState
    data class Error(val message: String) : TrackingState
}

sealed interface PaymentState {
    object Idle : PaymentState
    object Processing : PaymentState
    data class Success(val transactionId: String) : PaymentState
    data class Error(val message: String) : PaymentState
}

class PostalViewModel : ViewModel() {

    private val repository = PostalRepository()

    // Screen State
    private val _currentScreen = MutableStateFlow(AppScreen.HOME)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    // Tracking States
    private val _trackingSearchQuery = MutableStateFlow("")
    val trackingSearchQuery: StateFlow<String> = _trackingSearchQuery.asStateFlow()

    private val _trackingState = MutableStateFlow<TrackingState>(TrackingState.Idle)
    val trackingState: StateFlow<TrackingState> = _trackingState.asStateFlow()

    // Observable Flows from DB
    val parcels = repository.parcelsFlow.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val collections = repository.collectionsFlow.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val returns = repository.returnsFlow.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val notifications = repository.notificationsFlow.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val customer = repository.customerFlow.stateIn(viewModelScope, SharingStarted.Eagerly, Customer())

    // Address list state
    private val _addresses = MutableStateFlow<List<Address>>(emptyList())
    val addresses: StateFlow<List<Address>> = _addresses.asStateFlow()

    // Locations filtering state
    private val _locationFilterType = MutableStateFlow<String?>("All") // All, Post Office, Parcel Shop, Drop-off, Collection point
    val locationFilterType: StateFlow<String?> = _locationFilterType.asStateFlow()

    private val _locationFilterServices = MutableStateFlow<Set<String>>(emptySet())
    val locationFilterServices: StateFlow<Set<String>> = _locationFilterServices.asStateFlow()

    private val _selectedLocation = MutableStateFlow<Location?>(null)
    val selectedLocation: StateFlow<Location?> = _selectedLocation.asStateFlow()

    // --- SENDING PARCEL WORKFLOW STATES ---
    private val _sendStep = MutableStateFlow(1) // 1 to 10
    val sendStep: StateFlow<Int> = _sendStep.asStateFlow()

    // Step 1: Sender Address Input
    var senderName = MutableStateFlow("")
    var senderLine1 = MutableStateFlow("")
    var senderCity = MutableStateFlow("")
    var senderPostcode = MutableStateFlow("")
    var senderType = MutableStateFlow("Home")

    // Step 2: Recipient Address Input
    var recipientName = MutableStateFlow("")
    var recipientLine1 = MutableStateFlow("")
    var recipientCity = MutableStateFlow("")
    var recipientPostcode = MutableStateFlow("")
    var recipientType = MutableStateFlow("Home")

    // Step 3: Dimensions
    var parcelWeight = MutableStateFlow("1.5") // kg
    var parcelLength = MutableStateFlow("32") // cm
    var parcelWidth = MutableStateFlow("24") // cm
    var parcelHeight = MutableStateFlow("15") // cm
    var unitWeight = MutableStateFlow("kg") // kg or g
    var unitSize = MutableStateFlow("cm") // cm or mm

    // Step 4: Service Engine pricing options
    private val _calculatedPricing = MutableStateFlow<List<ServicePriceResult>>(emptyList())
    val calculatedPricing: StateFlow<List<ServicePriceResult>> = _calculatedPricing.asStateFlow()

    private val _selectedPriceResult = MutableStateFlow<ServicePriceResult?>(null)
    val selectedPriceResult: StateFlow<ServicePriceResult?> = _selectedPriceResult.asStateFlow()

    // Step 5: Options
    var isInternational = MutableStateFlow(false)
    var speedTier = MutableStateFlow("Standard") // Economy, Standard, Express
    var requireTracking = MutableStateFlow(true)
    var requireInsurance = MutableStateFlow(false)
    var requireSignature = MutableStateFlow(false)

    // Step 6 & 7: Price Summary
    val calculatedPriceSum: StateFlow<Double> = combine(
        _selectedPriceResult, requireInsurance, requireSignature
    ) { result, insurance, signature ->
        if (result == null) return@combine 0.0
        var base = result.calculatedPrice
        if (insurance) base += 1.50
        if (signature) base += 1.50
        Math.round(base * 100.0) / 100.0
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Step 8: Payment Screen
    var paymentCardNumber = MutableStateFlow("")
    var paymentExpiry = MutableStateFlow("")
    var paymentCvv = MutableStateFlow("")
    var selectedPaymentMethod = MutableStateFlow(PaymentMethod.CARD)

    private val _paymentState = MutableStateFlow<PaymentState>(PaymentState.Idle)
    val paymentState: StateFlow<PaymentState> = _paymentState.asStateFlow()

    // Step 9 & 10: Label & Confirmation
    private val _generatedLabel = MutableStateFlow<Label?>(null)
    val generatedLabel: StateFlow<Label?> = _generatedLabel.asStateFlow()

    private val _selectedLabelSize = MutableStateFlow(LabelSize.FOUR_BY_SIX)
    val selectedLabelSize: StateFlow<LabelSize> = _selectedLabelSize.asStateFlow()

    // --- COLLECTION BOOKING STATE ---
    var collectionAddressIndex = MutableStateFlow(0)
    var collectionDate = MutableStateFlow("Tomorrow")
    var collectionTimeWindow = MutableStateFlow("08:00–12:00")
    var collectionParcelCount = MutableStateFlow("1")
    private val _collectionSuccess = MutableStateFlow<CollectionBooking?>(null)
    val collectionSuccess: StateFlow<CollectionBooking?> = _collectionSuccess.asStateFlow()

    // --- RETURNS STATE ---
    var returnOrderNumber = MutableStateFlow("")
    var returnParcelSelection = MutableStateFlow("Seeded Order #RM10293")
    var returnReason = MutableStateFlow("Size didn't fit")
    var returnMethod = MutableStateFlow("Drop off at Post Office")
    private val _returnSuccess = MutableStateFlow<Return?>(null)
    val returnSuccess: StateFlow<Return?> = _returnSuccess.asStateFlow()

    // --- BUSINESS MODE STATE ---
    private val _businessStats = MutableStateFlow(BusinessStats(1284, 842, 1103, 37, 94))
    val businessStats: StateFlow<BusinessStats> = _businessStats.asStateFlow()

    private val _bulkShipments = MutableStateFlow<List<BulkImportRow>>(emptyList())
    val bulkShipments: StateFlow<List<BulkImportRow>> = _bulkShipments.asStateFlow()

    private val _bulkValidationResults = MutableStateFlow<List<String>>(emptyList())
    val bulkValidationResults: StateFlow<List<String>> = _bulkValidationResults.asStateFlow()

    private val _bulkPostageTotal = MutableStateFlow(0.0)
    val bulkPostageTotal: StateFlow<Double> = _bulkPostageTotal.asStateFlow()

    private val _bulkState = MutableStateFlow("IDLE") // IDLE, UPLOADED, VALIDATED, PAID, LABELS_GEN
    val bulkState: StateFlow<String> = _bulkState.asStateFlow()

    init {
        loadAddresses()
        resetSendingWizard()
    }

    fun setScreen(screen: AppScreen) {
        _currentScreen.value = screen
        if (screen == AppScreen.SCANNING) {
            // Simulated Scanning is active
        }
    }

    private fun loadAddresses() {
        _addresses.value = repository.getAddresses()
    }

    fun saveNewAddress(name: String, line1: String, city: String, postcode: String, type: String): Pair<Boolean, String> {
        if (!isValidUKPostcode(postcode)) {
            return false to "Invalid UK postcode format. Use W5 4DP or similar."
        }
        val address = Address(name = name, line1 = line1, city = city, postcode = postcode, type = type)
        repository.saveAddress(address)
        loadAddresses()
        return true to "Address saved successfully"
    }

    fun searchParcel(query: String) {
        _trackingSearchQuery.value = query
        if (query.isBlank()) {
            _trackingState.value = TrackingState.Error("Please enter a valid tracking number.")
            return
        }
        _trackingState.value = TrackingState.Loading
        viewModelScope.launch {
            val result = repository.getTracking(query)
            if (result != null) {
                _trackingState.value = TrackingState.Success(result)
            } else {
                _trackingState.value = TrackingState.Error("No parcel found with reference \"$query\". Check format and try again.")
            }
        }
    }

    fun scanMockCode(code: String) {
        _currentScreen.value = AppScreen.TRACKING
        searchParcel(code)
    }

    fun selectLocation(location: Location?) {
        _selectedLocation.value = location
    }

    fun setLocationFilter(type: String?) {
        _locationFilterType.value = type
    }

    fun toggleLocationServiceFilter(service: String) {
        val current = _locationFilterServices.value
        _locationFilterServices.value = if (current.contains(service)) {
            current - service
        } else {
            current + service
        }
    }

    // Filter location lists by type and accessibility checklist
    fun getFilteredLocations(): List<Location> {
        val type = _locationFilterType.value
        val services = _locationFilterServices.value
        val allLocs = com.example.data.MockDatabase.sampleLocations

        return allLocs.filter { loc ->
            val typeMatch = type == "All" || type == null || loc.type.equals(type, ignoreCase = true)
            val servicesMatch = services.isEmpty() || services.all { req ->
                loc.services.any { s -> s.contains(req, ignoreCase = true) }
            }
            typeMatch && servicesMatch
        }
    }

    // --- SENDING WORKFLOW CONTROLLERS ---
    fun setSendStep(step: Int) {
        _sendStep.value = step
        if (step == 4) {
            calculatePostageOptions()
        }
    }

    fun resetSendingWizard() {
        _sendStep.value = 1
        senderName.value = "Sarah Jenkins"
        senderLine1.value = "14 Maple Grove"
        senderCity.value = "London"
        senderPostcode.value = "W5 4DP"
        senderType.value = "Home"

        recipientName.value = "Arthur Jenkins"
        recipientLine1.value = "22 Heather Way"
        recipientCity.value = "Edinburgh"
        recipientPostcode.value = "EH3 9HJ"
        recipientType.value = "Family"

        parcelWeight.value = "1.5"
        parcelLength.value = "32"
        parcelWidth.value = "24"
        parcelHeight.value = "15"

        _paymentState.value = PaymentState.Idle
        _generatedLabel.value = null
    }

    private fun calculatePostageOptions() {
        val len = parcelLength.value.toDoubleOrNull() ?: 10.0
        val wid = parcelWidth.value.toDoubleOrNull() ?: 10.0
        val hgt = parcelHeight.value.toDoubleOrNull() ?: 10.0
        var wgt = parcelWeight.value.toDoubleOrNull() ?: 1.0

        // Handle unit conversions
        val convertedLength = if (unitSize.value == "mm") len / 10.0 else len
        val convertedWidth = if (unitSize.value == "mm") wid / 10.0 else wid
        val convertedHeight = if (unitSize.value == "mm") hgt / 10.0 else hgt
        val convertedWeight = if (unitWeight.value == "g") wgt / 1000.0 else wgt

        val pricing = PostalEngine.calculatePostage(
            weightKg = convertedWeight,
            lengthCm = convertedLength,
            widthCm = convertedWidth,
            heightCm = convertedHeight,
            isInternational = isInternational.value,
            speedTier = speedTier.value,
            addTracking = requireTracking.value,
            addInsurance = requireInsurance.value,
            requireSignature = requireSignature.value
        )
        _calculatedPricing.value = pricing
        if (pricing.isNotEmpty()) {
            _selectedPriceResult.value = pricing.first()
        }
    }

    fun selectPriceOption(option: ServicePriceResult) {
        _selectedPriceResult.value = option
    }

    fun submitPayment() {
        _paymentState.value = PaymentState.Processing
        val sum = calculatedPriceSum.value

        viewModelScope.launch {
            val intent = PaymentIntent(amount = sum, paymentMethod = selectedPaymentMethod.value)
            val result = repository.processPayment(intent)

            if (result.success) {
                _paymentState.value = PaymentState.Success(result.transactionId)
                generateLabel(result.transactionId)
                _sendStep.value = 9
            } else {
                _paymentState.value = PaymentState.Error(result.error ?: "Payment Failed")
            }
        }
    }

    private fun generateLabel(transactionId: String) {
        val trackingNum = "RM" + (100000..999999).random().toString() + "GB"
        val label = Label(
            trackingNumber = trackingNum,
            barcodeData = "BARCODE-$trackingNum",
            qrCodeData = "https://postaluk.co.uk/track/$trackingNum",
            dateString = SimpleDateFormat("dd MMM yyyy", Locale.UK).format(Date()),
            size = _selectedLabelSize.value
        )
        _generatedLabel.value = label

        // Save generated parcel to the "database" ecosystem
        val len = parcelLength.value.toDoubleOrNull() ?: 10.0
        val wid = parcelWidth.value.toDoubleOrNull() ?: 10.0
        val hgt = parcelHeight.value.toDoubleOrNull() ?: 10.0
        var wgt = parcelWeight.value.toDoubleOrNull() ?: 1.0

        val sizeCat = PostalEngine.determineSizeCategory(len, wid, hgt, wgt)
        val volWgt = PostalEngine.calculateVolumetricWeight(len, wid, hgt)

        val parcel = Parcel(
            trackingNumber = trackingNum,
            sender = Address(name = senderName.value, line1 = senderLine1.value, city = senderCity.value, postcode = senderPostcode.value, type = senderType.value),
            recipient = Address(name = recipientName.value, line1 = recipientLine1.value, city = recipientCity.value, postcode = recipientPostcode.value, type = recipientType.value),
            weightKg = wgt,
            lengthCm = len,
            widthCm = wid,
            heightCm = hgt,
            sizeCategory = sizeCat,
            volumetricWeightKg = volWgt,
            service = _selectedPriceResult.value?.service ?: PostalEngine.baseServices.first(),
            currentStatus = ParcelStatus.CREATED,
            estimatedDelivery = _selectedPriceResult.value?.estimatedDelivery ?: "2-3 business days",
            latestScan = "Shipping label created, parcel pending collection/drop-off.",
            deliveryHistory = listOf(
                TrackingEvent(
                    id = UUID.randomUUID().toString(),
                    status = ParcelStatus.CREATED,
                    description = "Shipping details registered with Postal UK. Shipping label generated.",
                    timestamp = System.currentTimeMillis(),
                    locationName = senderCity.value
                ),
                TrackingEvent(
                    id = UUID.randomUUID().toString(),
                    status = ParcelStatus.LABEL_GENERATED,
                    description = "Postage paid. Barcode label generated in ${selectedLabelSize.value.name} format.",
                    timestamp = System.currentTimeMillis() + 1000,
                    locationName = senderCity.value
                )
            )
        )

        viewModelScope.launch {
            repository.createShipment(parcel)
        }
    }

    fun updateLabelSize(size: LabelSize) {
        _selectedLabelSize.value = size
        val label = _generatedLabel.value
        if (label != null) {
            _generatedLabel.value = label.copy(size = size)
        }
    }

    fun updateDeliveryPreferences(
        trackingNum: String,
        safePlace: String,
        neighbourName: String,
        redeliveryDate: String,
        instructions: String,
        colPoint: String
    ) {
        viewModelScope.launch {
            repository.updateDeliveryPreferences(
                trackingNum, safePlace, neighbourName, redeliveryDate, instructions, colPoint
            )
        }
    }

    // --- COLLECTION BOOKING ACTION ---
    fun confirmBookCollection(): Boolean {
        val addr = repository.getAddresses().getOrNull(collectionAddressIndex.value) ?: return false
        val ref = "PKG-" + (100000..999999).random().toString()
        val count = collectionParcelCount.value.toIntOrNull() ?: 1
        val coll = CollectionBooking(
            reference = ref,
            address = addr,
            parcelCount = count,
            preferredDate = collectionDate.value,
            timeWindow = collectionTimeWindow.value,
            serviceName = "Tracked Collection",
            price = count * 0.50 + 1.50,
            status = "Pending"
        )
        viewModelScope.launch {
            repository.bookCollection(coll)
            _collectionSuccess.value = coll
        }
        return true
    }

    fun resetCollectionForm() {
        _collectionSuccess.value = null
        collectionParcelCount.value = "1"
        collectionDate.value = "Tomorrow"
        collectionTimeWindow.value = "08:00–12:00"
    }

    // --- RETURNS WORKFLOW ACTION ---
    fun confirmRequestReturn(): Boolean {
        if (returnOrderNumber.value.isBlank()) return false
        val ref = "RET-" + (100000..999999).random().toString()
        val trackNum = "RM-RET-" + (10000..99999).random().toString()
        val ret = Return(
            reference = ref,
            trackingNumber = trackNum,
            orderNumber = returnOrderNumber.value,
            reason = returnReason.value,
            returnMethod = returnMethod.value,
            status = "Pending"
        )
        viewModelScope.launch {
            repository.createReturn(ret)
            _returnSuccess.value = ret
        }
        return true
    }

    fun resetReturnsForm() {
        _returnSuccess.value = null
        returnOrderNumber.value = ""
        returnReason.value = "Size didn't fit"
    }

    // --- BUSINESS CSV BULK IMPORTER ---
    fun importCSVData() {
        // Simulating the upload and parse of a CSV shipment file
        val mockCSV = listOf(
            BulkImportRow("John Smith", "18 High St", "Cardiff", "CF10 1AA", 1.4, 30.0, 20.0, 12.0, "Standard 1st Class"),
            BulkImportRow("Mary Berry", "2 Bakery Ln", "Bath", "BA1 1LT", 0.5, 20.0, 15.0, 5.0, "Tracked 48"),
            BulkImportRow("William Shakes", "4 Avon Rd", "Stratford", "CV37 6EE", 2.5, 40.0, 30.0, 18.0, "Tracked 24"),
            BulkImportRow("Invalid Postcode Row", "10 Broad St", "Bristol", "INVALID-123", 0.2, 10.0, 10.0, 1.0, "Standard 2nd Class"),
            BulkImportRow("David Jones", "12 Dragon Dr", "Swansea", "SA1 1UN", 22.0, 50.0, 50.0, 50.0, "Special Delivery 1pm") // Exceeds Medium Parcel Weight Limit for Standard
        )
        _bulkShipments.value = mockCSV
        _bulkState.value = "UPLOADED"
        _bulkValidationResults.value = emptyList()
    }

    fun validateBulkAddresses() {
        if (_bulkShipments.value.isEmpty()) return

        val validationLogs = mutableListOf<String>()
        var validCount = 0
        var totalCost = 0.0

        _bulkShipments.value.forEachIndexed { index, row ->
            val isPostcodeValid = isValidUKPostcode(row.postcode)
            val isWeightValid = row.weightKg <= 20.0 // Let's mock a weight safety check for express bulk

            if (!isPostcodeValid) {
                validationLogs.add("Row ${index + 1}: Invalid UK Postcode format (${row.postcode})")
            } else if (!isWeightValid) {
                validationLogs.add("Row ${index + 1}: Warning - Weight (${row.weightKg}kg) exceeds medium bulk category limit")
            } else {
                validCount++
                val sizeCategory = PostalEngine.determineSizeCategory(row.length, row.width, row.height, row.weightKg)
                val base = when (sizeCategory) {
                    "Letter" -> 1.50
                    "Large Letter" -> 2.20
                    "Small Parcel" -> 3.50
                    else -> 5.50
                }
                totalCost += base
            }
        }

        validationLogs.add("Validation Complete: $validCount of ${_bulkShipments.value.size} rows successfully verified.")
        _bulkValidationResults.value = validationLogs
        _bulkPostageTotal.value = Math.round(totalCost * 100.0) / 100.0
        _bulkState.value = "VALIDATED"
    }

    fun purchaseBulkPostage() {
        if (_bulkState.value != "VALIDATED") return
        _bulkState.value = "PAID"
        com.example.data.MockDatabase.addNotification("Bulk shipping complete! ${_bulkShipments.value.size} labels generated, manifest registered with local depot.")
    }

    fun clearBulkImport() {
        _bulkShipments.value = emptyList()
        _bulkValidationResults.value = emptyList()
        _bulkPostageTotal.value = 0.0
        _bulkState.value = "IDLE"
    }

    // --- UTILS ---
    fun isValidUKPostcode(postcode: String): Boolean {
        val trimmed = postcode.replace(" ", "").uppercase()
        // Broad validation matching standard UK Postcode syntax
        val regex = "^[A-Z]{1,2}[0-9][0-9A-Z]?[0-9][A-Z]{2}$".toRegex()
        return trimmed.matches(regex) || trimmed.length in 5..7
    }

    fun getAddresses(): List<Address> {
        return repository.getAddresses()
    }
}

data class BusinessStats(
    val shipmentsToday: Int,
    val inTransit: Int,
    val delivered: Int,
    val returns: Int,
    val collections: Int
)

data class BulkImportRow(
    val recipient: String,
    val addressLine1: String,
    val city: String,
    val postcode: String,
    val weightKg: Double,
    val length: Double,
    val width: Double,
    val height: Double,
    val preferredService: String
)


