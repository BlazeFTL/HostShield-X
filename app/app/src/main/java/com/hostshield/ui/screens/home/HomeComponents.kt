@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package com.hostshield.ui.screens.home

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hostshield.R
import com.hostshield.ui.HostShieldTestTags
import com.hostshield.ui.components.HostShieldStatusBanner
import com.hostshield.ui.accessibility.rememberAnimationsEnabled
import com.hostshield.ui.theme.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import com.hostshield.ui.components.HostShieldIconBadge
import java.text.NumberFormat
import kotlin.math.cos
import kotlin.math.sin

// ── Brand Header ────────────────────────────────────────────

@Composable
fun BrandHeader() {
    val appName = stringResource(R.string.app_name)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .semantics(mergeDescendants = true) {
                heading()
                contentDescription = appName
            },
    ) {
        HostShieldIconBadge(Icons.Filled.Shield, Teal, size = 48.dp)
        Spacer(Modifier.width(12.dp))
        Text(appName, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
    }
}

// ── Shield Orb ──────────────────────────────────────────────

@Composable
fun ShieldOrb(
    isEnabled: Boolean,
    isApplying: Boolean,
    blockedCount: Int,
    onToggle: () -> Unit
) {
    val animationsEnabled = rememberAnimationsEnabled()
    val rotation: State<Float> = if (animationsEnabled && isEnabled) {
        rememberInfiniteTransition(label = "orb").animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(24_000, easing = LinearEasing)),
            label = "rotation",
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }
    val scale by animateFloatAsState(
        if (isEnabled) 1f else 0.9f,
        spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessLow),
        label = "scale",
    )
    val core by animateColorAsState(if (isEnabled) Teal else Surface3, tween(400), label = "core")
    val shape = if (isEnabled) MaterialShapes.Cookie12Sided.toShape() else MaterialShapes.Circle.toShape()

    val applyingDescription = stringResource(R.string.home_shield_applying)
    val activeDescription = stringResource(R.string.home_shield_active_a11y)
    val offDescription = stringResource(R.string.home_shield_off_a11y)
    val applyingState = stringResource(R.string.home_status_applying)
    val activeState = stringResource(R.string.status_active)
    val inactiveState = stringResource(R.string.status_inactive)

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(208.dp)
            .testTag(HostShieldTestTags.Home.ShieldOrb)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                contentDescription = when {
                    isApplying -> applyingDescription
                    isEnabled -> activeDescription
                    else -> offDescription
                }
                stateDescription = when {
                    isApplying -> applyingState
                    isEnabled -> activeState
                    else -> inactiveState
                }
                if (isApplying) disabled()
            }
            .clip(CircleShape)
            .clickable(enabled = !isApplying, role = Role.Button) { onToggle() }
    ) {
        if (isApplying) {
            ContainedLoadingIndicator(modifier = Modifier.size(192.dp))
        } else {
            Box(
                Modifier
                    .size(204.dp)
                    .graphicsLayer { scaleX = scale; scaleY = scale; rotationZ = -rotation.value }
                    .background(core.copy(alpha = 0.22f), shape)
            )
            Box(
                Modifier
                    .size(168.dp)
                    .graphicsLayer { scaleX = scale; scaleY = scale; rotationZ = rotation.value }
                    .background(core, shape)
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                val content = if (isEnabled) Surface0 else TextSecondary
                Icon(
                    imageVector = if (isEnabled) Icons.Filled.Shield else Icons.Filled.PowerSettingsNew,
                    contentDescription = null,
                    tint = content,
                    modifier = Modifier.size(64.dp)
                )
                if (blockedCount > 0 && isEnabled) {
                    Text(formatCompact(blockedCount), color = content, style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    }
}

// ── Status Label ────────────────────────────────────────────

@Composable
fun StatusLabel(isEnabled: Boolean, isApplying: Boolean) {
    val color by animateColorAsState(
        targetValue = when {
            isEnabled -> MaterialTheme.colorScheme.onPrimaryContainer
            else -> TextPrimary
        },
        animationSpec = tween(400), label = "statusColor"
    )

    val applying = stringResource(R.string.home_status_applying)
    val active = stringResource(R.string.home_status_protection_active)
    val tapToActivate = stringResource(R.string.home_status_tap_activate)
    val activeState = stringResource(R.string.status_active)
    val inactiveState = stringResource(R.string.status_inactive)

    Text(
        text = when {
            isApplying -> applying
            isEnabled -> active
            else -> tapToActivate
        },
        style = MaterialTheme.typography.headlineSmall,
        color = color,
        textAlign = TextAlign.Center,
        modifier = Modifier.semantics {
            liveRegion = LiveRegionMode.Polite
            stateDescription = when {
                isApplying -> applying
                isEnabled -> activeState
                else -> inactiveState
            }
        }
    )
}

// ── Stat Tile ───────────────────────────────────────────────

@Composable
fun StatTile(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    value: String,
    label: String,
    accent: Color,
    shape: Shape = RoundedCornerShape(24.dp),
    onClick: (() -> Unit)? = null
) {
    val a11yLabel = stringResource(R.string.home_stat_tile_a11y, label, value)
    Column(
        modifier = modifier
            .clip(shape)
            .background(Surface0)
            .background(accent.copy(alpha = 0.12f))
            .then(
                if (onClick != null) {
                    Modifier
                        .semantics { contentDescription = a11yLabel }
                        .clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                }
            )
            .padding(18.dp)
    ) {
        HostShieldIconBadge(icon, accent, size = 40.dp)
        Spacer(Modifier.height(14.dp))
        Text(value, style = MaterialTheme.typography.headlineLarge, color = TextPrimary, maxLines = 1)
        Text(label, style = MaterialTheme.typography.labelLarge, color = TextSecondary, maxLines = 1)
    }
}

// ── Mode Chip ───────────────────────────────────────────────

@Composable
fun ModeChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shapes: ToggleButtonShapes,
) {
    val modeA11y = stringResource(R.string.home_mode_a11y, label)
    val selectedState = stringResource(R.string.label_selected)
    val unavailableState = stringResource(R.string.label_unavailable)
    val notSelectedState = stringResource(R.string.label_not_selected)

    ToggleButton(
        checked = selected,
        onCheckedChange = { onClick() },
        enabled = enabled,
        shapes = shapes,
        modifier = modifier
            .heightIn(min = 56.dp)
            .semantics {
                contentDescription = modeA11y
                stateDescription = when {
                    !enabled -> unavailableState
                    selected -> selectedState
                    else -> notSelectedState
                }
                if (!enabled) disabled()
            }
    ) {
        Icon(icon, null, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(label, style = MaterialTheme.typography.titleSmall, maxLines = 1)
        if (!enabled) {
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.home_not_available), style = MaterialTheme.typography.labelSmall)
        }
    }
}

// ── Action Row ──────────────────────────────────────────────

@Composable
fun ActionRow(
    icon: ImageVector,
    label: String,
    subtitle: String,
    color: Color,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val a11yLabel = stringResource(R.string.home_action_a11y, label, subtitle)
    val availableState = stringResource(R.string.label_available)
    val unavailableState = stringResource(R.string.label_unavailable)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics {
                contentDescription = a11yLabel
                stateDescription = if (enabled) availableState else unavailableState
                if (!enabled) disabled()
            }
            .background(Surface2)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HostShieldIconBadge(icon, if (enabled) color else TextDim)
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, color = if (enabled) TextPrimary else TextDim, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, color = TextSecondary, style = MaterialTheme.typography.bodySmall)
        }
        Icon(Icons.Filled.ChevronRight, null, tint = TextDim)
    }
}

// ── Error Banner ────────────────────────────────────────────

@Composable
fun ErrorBanner(error: String, onDismiss: () -> Unit) {
    HostShieldStatusBanner(
        icon = Icons.Filled.Error,
        title = stringResource(R.string.home_action_failed),
        message = error,
        accent = Red,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        onDismiss = onDismiss,
    )
}

// ── Module Card (Protection Modules) ────────────────────────

@Composable
fun ModuleCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    title: String,
    status: String,
    detail: String,
    accent: Color,
    isActive: Boolean,
    onClick: () -> Unit
) {
    val container by animateColorAsState(if (isActive) accent else Surface0, tween(300), label = "moduleBg")
    val corner by animateDpAsState(
        if (isActive) 36.dp else 20.dp,
        spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "moduleCorner",
    )
    val content = if (isActive) Surface0 else TextPrimary

    val a11yLabel = stringResource(R.string.home_module_a11y, title, status, detail)
    val activeState = stringResource(R.string.status_active)
    val offState = stringResource(R.string.status_off)
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(corner.coerceAtLeast(0.dp)))
            .background(container)
            .semantics {
                role = Role.Button
                contentDescription = a11yLabel
                stateDescription = if (isActive) activeState else offState
            }
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, null, tint = if (isActive) content else accent, modifier = Modifier.size(30.dp))
        Spacer(Modifier.height(10.dp))
        Text(title, color = content, style = MaterialTheme.typography.titleSmall, maxLines = 1)
        Text(status, color = content, style = MaterialTheme.typography.labelMedium, maxLines = 1)
        Text(detail, color = content.copy(alpha = 0.8f), style = MaterialTheme.typography.labelSmall, maxLines = 1)
    }
}

// ── Live Log Row ────────────────────────────────────────────

@Composable
fun LiveLogRow(
    entry: com.hostshield.data.model.DnsLogEntry,
    blocked: Boolean = entry.blocked
) {
    val statusColor = if (blocked) Red else Green
    val timeStr = remember(entry.timestamp) {
        try {
            java.time.Instant.ofEpochMilli(entry.timestamp)
                .atZone(java.time.ZoneId.systemDefault())
                .format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"))
        } catch (_: Exception) { "" }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (blocked) Red.copy(alpha = 0.10f) else Surface2)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            if (blocked) Icons.Filled.Block else Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = statusColor,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = entry.hostname,
                color = if (blocked) Red else TextPrimary,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
            if (entry.appLabel.isNotEmpty()) {
                Text(entry.appLabel, color = TextSecondary, style = MaterialTheme.typography.labelSmall, maxLines = 1)
            }
        }
        Spacer(Modifier.width(8.dp))
        Text(timeStr, color = TextSecondary, style = MaterialTheme.typography.labelSmall)
    }
}

// ── Feature Access Card ─────────────────────────────────────

@Composable
fun FeatureAccessCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    shape: Shape,
    onClick: () -> Unit
) {
    val a11yLabel = stringResource(R.string.home_feature_a11y, title, subtitle)
    Column(
        modifier = modifier
            .clip(shape)
            .background(Surface0)
            .semantics { contentDescription = a11yLabel }
            .clickable(role = Role.Button, onClick = onClick)
            .padding(18.dp)
    ) {
        HostShieldIconBadge(icon, accent)
        Spacer(Modifier.height(12.dp))
        Text(title, color = TextPrimary, style = MaterialTheme.typography.titleSmall, maxLines = 1)
        Text(subtitle, color = TextSecondary, style = MaterialTheme.typography.bodySmall, minLines = 2, maxLines = 2)
    }
}

// ── Feature Badge ───────────────────────────────────────────

@Composable
fun FeatureBadge(label: String, color: Color) {
    Surface(shape = CircleShape, color = color.copy(alpha = 0.14f)) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            color = color,
            style = MaterialTheme.typography.labelMedium,
        )
    }
}

// ── Glass Card ──────────────────────────────────────────────

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
            .clip(RoundedCornerShape(24.dp))
            .background(Surface0)
    ) {
        content()
    }
}

// ── Helpers ─────────────────────────────────────────────────

fun formatNumber(n: Int): String =
    NumberFormat.getNumberInstance().format(n)

fun formatCompact(n: Int): String = when {
    n >= 1_000_000 -> "${n / 1_000_000}.${(n % 1_000_000) / 100_000}M"
    n >= 10_000 -> "${n / 1_000}.${(n % 1_000) / 100}K"
    n >= 1_000 -> "${n / 1_000}.${(n % 1_000) / 100}K"
    else -> n.toString()
}

fun formatLastApply(ms: Long): String = try {
    java.time.Instant.ofEpochMilli(ms)
        .atZone(java.time.ZoneId.systemDefault())
        .format(java.time.format.DateTimeFormatter.ofPattern("MMM d, h:mm a"))
} catch (e: Exception) { "Unknown" }
