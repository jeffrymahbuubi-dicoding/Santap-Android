package id.santap.app.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NavigateOnceTest {

    private var current: Int? = HOME
    private var navigations = 0

    private val openDetail = {
        navigations += 1
        current = DETAIL
    }

    @Test
    fun navigatesWhileTheOriginIsStillTheCurrentDestination() {
        assertTrue(navigateOnce({ current }, HOME, openDetail))

        assertEquals(1, navigations)
        assertEquals(DETAIL, current)
    }

    @Test
    fun aSecondTapAfterTheFirstTransitionStartedIsDropped() {
        assertTrue(navigateOnce({ current }, HOME, openDetail))
        assertFalse(navigateOnce({ current }, HOME, openDetail))

        assertEquals(1, navigations)
    }

    @Test
    fun noCurrentDestinationMeansNoNavigation() {
        current = null

        assertFalse(navigateOnce({ current }, HOME, openDetail))
        assertEquals(0, navigations)
    }

    private companion object {
        const val HOME = 1
        const val DETAIL = 2
    }
}
