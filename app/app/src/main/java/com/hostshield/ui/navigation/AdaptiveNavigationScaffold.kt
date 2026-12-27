@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package com.hostshield.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.WideNavigationRail
import androidx.compose.material3.WideNavigationRailItem
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.hostshield.ui.HostShieldTestTags
import com.hostshield.ui.theme.Black

internal enum class HostShieldAdaptiveNavigationLayout(val testName: String) {
    None("none"),
    Bar("bar"),
    Rail("rail"),
}

internal fun hostShieldAdaptiveNavigationLayout(
    width: Dp,
    height: Dp,
    showTopLevelNavigation: Boolean,
): HostShieldAdaptiveNavigationLayout {
    if (!showTopLevelNavigation) return HostShieldAdaptiveNavigationLayout.None
    return if (width < 600.dp || height < 480.dp) {
        HostShieldAdaptiveNavigationLayout.Bar
    } else {
        HostShieldAdaptiveNavigationLayout.Rail
    }
}

@Composable
internal fun HostShieldAdaptiveNavigationScaffold(
    screens: List<Screen>,
    selectedRoute: String?,
    showTopLevelNavigation: Boolean,
    onNavigate: (Screen) -> Unit,
    modifier: Modifier = Modifier,
    isSelected: (Screen) -> Boolean = { screen -> screen.route == selectedRoute },
    content: @Composable () -> Unit,
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val layout = hostShieldAdaptiveNavigationLayout(maxWidth, maxHeight, showTopLevelNavigation)
        val bar = layout == HostShieldAdaptiveNavigationLayout.Bar
        val rail = layout == HostShieldAdaptiveNavigationLayout.Rail
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Black)
                .testTag(HostShieldTestTags.Nav.layout(layout.testName)),
        ) {
            Row(modifier = Modifier.weight(1f)) {
                if (rail) {
                    WideNavigationRail {
                        screens.forEach { screen ->
                            val selected = isSelected(screen)
                            WideNavigationRailItem(
                                selected = selected,
                                onClick = { onNavigate(screen) },
                                icon = { NavIcon(screen, selected) },
                                label = { NavLabel(screen) },
                                railExpanded = false,
                                modifier = Modifier.testTag(HostShieldTestTags.Nav.route(screen.route)),
                            )
                        }
                    }
                }
                // The bar/rail consumes its own edge; content pads the rest.
                var sides = WindowInsetsSides.Top + WindowInsetsSides.End
                if (!rail) sides += WindowInsetsSides.Start
                if (!bar) sides += WindowInsetsSides.Bottom
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(sides))
                        .then(
                            if (bar) Modifier.consumeWindowInsets(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                            else Modifier
                        ),
                ) {
                    content()
                }
            }
            if (bar) {
                ShortNavigationBar {
                    screens.forEach { screen ->
                        val selected = isSelected(screen)
                        ShortNavigationBarItem(
                            selected = selected,
                            onClick = { onNavigate(screen) },
                            icon = { NavIcon(screen, selected) },
                            label = { NavLabel(screen) },
                            modifier = Modifier.testTag(HostShieldTestTags.Nav.route(screen.route)),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NavIcon(screen: Screen, selected: Boolean) {
    Icon(
        imageVector = if (selected) screen.selectedIcon else screen.unselectedIcon,
        contentDescription = screen.title,
    )
}

@Composable
private fun NavLabel(screen: Screen) {
    Text(text = screen.title, style = MaterialTheme.typography.labelMedium, maxLines = 1)
}
