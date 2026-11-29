package id.santap.core.data.source.remote.network

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ApiPinsTest {

    private val pinFormat = Regex("sha256/[A-Za-z0-9+/]{43}=")

    @Test
    fun hostIsTheRestaurantApi() {
        assertEquals("restaurant-api.dicoding.dev", ApiPins.HOST)
    }

    @Test
    fun atLeastThreeDistinctPinsInSha256Form() {
        assertTrue(ApiPins.PINS.toSet().size >= 3)
        assertEquals(ApiPins.PINS.size, ApiPins.PINS.toSet().size)
        assertTrue(ApiPins.PINS.all { pinFormat.matches(it) })
    }

    @Test
    fun pinnerHoldsEveryPinForTheHost() {
        val pinner = ApiPins.certificatePinner()

        assertEquals(ApiPins.PINS.size, pinner.pins.size)
        assertTrue(pinner.pins.all { it.pattern == ApiPins.HOST })
        assertEquals(ApiPins.PINS.toSet(), pinner.pins.map { "${it.hashAlgorithm}/${it.hash.base64()}" }.toSet())
    }
}
