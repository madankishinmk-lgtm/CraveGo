package com.example.cravego

import org.junit.Assert.assertEquals
import org.junit.Test

class CheckoutLogicTest {

    @Test
    fun testSubtotalCalculation() {
        val item1Price = 28000.0
        val item1Qty = 2
        val item2Price = 15000.0
        val item2Qty = 1

        val subtotal = (item1Price * item1Qty) + (item2Price * item2Qty)
        assertEquals(71000.0, subtotal, 0.001)
    }

    @Test
    fun testDeliveryFeeAdjustment() {
        val subtotal = 50000.0

        val deliveryFee = 10000.0
        val pickupFee = 0.0

        assertEquals(60000.0, subtotal + deliveryFee, 0.001)
        assertEquals(50000.0, subtotal + pickupFee, 0.001)
    }

    @Test
    fun testTipPercentageCalculation() {
        val subtotal = 100000.0

        val tip0 = subtotal * (0 / 100.0)
        val tip5 = subtotal * (5 / 100.0)
        val tip10 = subtotal * (10 / 100.0)
        val tip20 = subtotal * (20 / 100.0)

        assertEquals(0.0, tip0, 0.001)
        assertEquals(5000.0, tip5, 0.001)
        assertEquals(10000.0, tip10, 0.001)
        assertEquals(20000.0, tip20, 0.001)
    }

    @Test
    fun testGrandTotalCalculation() {
        val subtotal = 50000.0
        val deliveryFee = 10000.0
        val tipPercentage = 10
        val tipAmount = subtotal * (tipPercentage / 100.0)

        val grandTotal = subtotal + deliveryFee + tipAmount
        assertEquals(65000.0, grandTotal, 0.001)
    }
}
