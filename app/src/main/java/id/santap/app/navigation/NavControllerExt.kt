package id.santap.app.navigation

import androidx.annotation.IdRes
import androidx.navigation.NavController
import androidx.navigation.NavDirections

/**
 * Navigates only while the screen the tap came from is still the current destination. A second tap that arrives
 * while the first transition runs finds another destination on top and is dropped, so one screen is opened once.
 */
fun NavController.navigateFrom(@IdRes origin: Int, directions: NavDirections) {
    navigateOnce(currentId = { currentDestination?.id }, origin = origin) { navigate(directions) }
}

internal inline fun navigateOnce(currentId: () -> Int?, origin: Int, navigate: () -> Unit): Boolean {
    if (currentId() != origin) return false
    navigate()
    return true
}
