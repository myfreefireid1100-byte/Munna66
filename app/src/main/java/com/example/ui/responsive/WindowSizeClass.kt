package com.example.ui.responsive

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Standard Material 3 Window Width Size Classes:
 * Compact: < 600 dp (typical phones in portrait)
 * Medium: 600 dp - 839 dp (foldables unfolded, small tablets, phones in landscape)
 * Expanded: >= 840 dp (tablets, desktops, large foldables)
 */
enum class WindowWidthClass {
    COMPACT,
    MEDIUM,
    EXPANDED
}

/**
 * Standard Material 3 Window Height Size Classes:
 * Compact: < 480 dp (phones in landscape)
 * Medium: 480 dp - 899 dp (typical phones in portrait)
 * Expanded: >= 900 dp (tablets, tall screens)
 */
enum class WindowHeightClass {
    COMPACT,
    MEDIUM,
    EXPANDED
}

data class WindowSizeClass(
    val widthClass: WindowWidthClass,
    val heightClass: WindowHeightClass,
    val screenWidthDp: Dp,
    val screenHeightDp: Dp,
    val isLandscape: Boolean
) {
    val isCompact: Boolean get() = widthClass == WindowWidthClass.COMPACT
    val isMedium: Boolean get() = widthClass == WindowWidthClass.MEDIUM
    val isExpanded: Boolean get() = widthClass == WindowWidthClass.EXPANDED

    // Use NavigationRail / side panel on wide screens or landscape
    val useNavigationRail: Boolean get() = isExpanded || (isMedium && isLandscape)

    // Two-column or side-by-side content arrangement
    val useTwoPane: Boolean get() = widthClass != WindowWidthClass.COMPACT

    // Dynamic padding according to M3 design specs
    val horizontalPadding: Dp
        get() = when (widthClass) {
            WindowWidthClass.COMPACT -> 16.dp
            WindowWidthClass.MEDIUM -> 24.dp
            WindowWidthClass.EXPANDED -> 32.dp
        }

    // Maximum content container width for tablet readability
    val maxContentWidth: Dp
        get() = when (widthClass) {
            WindowWidthClass.COMPACT -> Dp.Unspecified
            WindowWidthClass.MEDIUM -> 720.dp
            WindowWidthClass.EXPANDED -> 1000.dp
        }
}

@Composable
fun rememberWindowSizeClass(): WindowSizeClass {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp
    val screenHeight = configuration.screenHeightDp.dp
    val isLandscape = configuration.screenWidthDp > configuration.screenHeightDp

    val widthClass = when {
        configuration.screenWidthDp < 600 -> WindowWidthClass.COMPACT
        configuration.screenWidthDp < 840 -> WindowWidthClass.MEDIUM
        else -> WindowWidthClass.EXPANDED
    }

    val heightClass = when {
        configuration.screenHeightDp < 480 -> WindowHeightClass.COMPACT
        configuration.screenHeightDp < 900 -> WindowHeightClass.MEDIUM
        else -> WindowHeightClass.EXPANDED
    }

    return WindowSizeClass(
        widthClass = widthClass,
        heightClass = heightClass,
        screenWidthDp = screenWidth,
        screenHeightDp = screenHeight,
        isLandscape = isLandscape
    )
}
