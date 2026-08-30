package com.example

import com.example.domain.PostalEngine
import com.example.domain.ParcelStatus
import com.example.ui.PostalViewModel
import com.example.ui.AppScreen
import com.example.ui.PaymentState
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun testDetermineSizeCategory() {
        // Letter dimensions
        assertEquals("Letter", PostalEngine.determineSizeCategory(15.0, 10.0, 0.2, 0.05))
        
        // Large Letter dimensions
        assertEquals("Large Letter", PostalEngine.determineSizeCategory(30.0, 20.0, 1.5, 0.5))
        
        // Small Parcel dimensions
        assertEquals("Small Parcel", PostalEngine.determineSizeCategory(40.0, 30.0, 10.0, 1.5))
        
        // Medium Parcel dimensions
        assertEquals("Medium Parcel", PostalEngine.determineSizeCategory(50.0, 40.0, 30.0, 15.0))
        
        // Large Parcel dimensions
        assertEquals("Large Parcel", PostalEngine.determineSizeCategory(70.0, 50.0, 50.0, 25.0))
        
        // Oversized dimensions
        assertEquals("Oversized (Contact Business Center)", PostalEngine.determineSizeCategory(80.0, 60.0, 60.0, 35.0))
    }

    @Test
    fun testValidateParcel() {
        // Valid parcel
        val valid = PostalEngine.validateParcel(30.0, 20.0, 10.0, 2.5)
        assertTrue(valid.first)
        assertEquals("Eligible", valid.second)

        // Invalid weight (<= 0)
        val invalidWeight = PostalEngine.validateParcel(30.0, 20.0, 10.0, 0.0)
        assertFalse(invalidWeight.first)
        assertEquals("Weight must be greater than 0", invalidWeight.second)

        // Invalid dimensions (<= 0)
        val invalidDims = PostalEngine.validateParcel(0.0, 20.0, 10.0, 1.0)
        assertFalse(invalidDims.first)
        assertEquals("Dimensions must be greater than 0", invalidDims.second)

        // Overweight (> 30kg)
        val overweight = PostalEngine.validateParcel(30.0, 20.0, 10.0, 31.0)
        assertFalse(overweight.first)
        assertEquals("Maximum parcel weight is 30kg", overweight.second)

        // Oversized dimensions (> 150cm)
        val oversized = PostalEngine.validateParcel(151.0, 20.0, 10.0, 5.0)
        assertFalse(oversized.first)
        assertEquals("Dimension exceeds maximum allowable limit of 150cm", oversized.second)
    }

    @Test
    fun testCalculateVolumetricWeight() {
        // Volumetric calculation: (L * W * H) / 5000.0
        val volWeight = PostalEngine.calculateVolumetricWeight(30.0, 20.0, 10.0)
        assertEquals(1.2, volWeight, 0.001)
    }

    @Test
    fun testCalculatePostage() {
        // Test domestic, standard postage options
        val domesticOptions = PostalEngine.calculatePostage(
            weightKg = 1.0,
            lengthCm = 30.0,
            widthCm = 20.0,
            heightCm = 10.0,
            isInternational = false,
            speedTier = "Standard",
            addTracking = false,
            addInsurance = false,
            requireSignature = false
        )
        assertNotNull(domesticOptions)
        assertTrue(domesticOptions.isNotEmpty())
        
        // Ensure only domestic services are returned (i.e. not starting with intl_)
        for (option in domesticOptions) {
            assertFalse(option.service.id.startsWith("intl_"))
        }

        // Test international postage options
        val internationalOptions = PostalEngine.calculatePostage(
            weightKg = 1.5,
            lengthCm = 30.0,
            widthCm = 20.0,
            heightCm = 10.0,
            isInternational = true,
            speedTier = "Standard",
            addTracking = true,
            addInsurance = true,
            requireSignature = true
        )
        assertNotNull(internationalOptions)
        assertTrue(internationalOptions.isNotEmpty())
        
        // Ensure only international services are returned
        for (option in internationalOptions) {
            assertTrue(option.service.id.startsWith("intl_"))
        }
    }

    @Test
    fun testPostalViewModelCheckoutFlow() {
        val viewModel = PostalViewModel()
        
        // Start sending parcel workflow
        viewModel.setSendStep(1)
        assertEquals(AppScreen.HOME, viewModel.currentScreen.value) // Navigation is separate from flow steps

        // Set dimensions and weight
        viewModel.parcelLength.value = "30"
        viewModel.parcelWidth.value = "20"
        viewModel.parcelHeight.value = "10"
        viewModel.parcelWeight.value = "1.5"

        // Advance step to trigger option calculations
        viewModel.setSendStep(4)
        
        // Verify we have calculated price list and selected pricing option
        val pricingList = viewModel.calculatedPricing.value
        assertNotNull(pricingList)
        assertTrue(pricingList.isNotEmpty())
        assertNotNull(viewModel.selectedPriceResult.value)

        // Choose a payment method and submit payment
        viewModel.selectedPaymentMethod.value = com.example.domain.PaymentMethod.CARD
        viewModel.submitPayment()

        // Wait for coroutine execution since submitPayment is launch-based
        // Advancing Robolectric's main looper with a time offset (5000ms) executes scheduled delayed tasks
        org.robolectric.shadows.ShadowLooper.idleMainLooper(5000)

        // Let's verify that payment succeeds and generates a shipping label
        val label = viewModel.generatedLabel.value
        if (label == null) {
            println("TEST_DEBUG: Payment State is ${viewModel.paymentState.value}")
            println("TEST_DEBUG: Calculated Price Sum is ${viewModel.calculatedPriceSum.value}")
            println("TEST_DEBUG: Selected Price Result is ${viewModel.selectedPriceResult.value}")
        }
        assertNotNull(label)
        assertNotNull(label?.trackingNumber)
        assertTrue(label?.trackingNumber?.startsWith("RM") == true)
    }
}
