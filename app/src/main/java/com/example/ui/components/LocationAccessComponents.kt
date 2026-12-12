package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.GpsOff
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOff
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TravelExplore
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.LocationAccessStatus
import com.example.model.LocationDiagnostics
import com.example.ui.theme.SkyAzureLight
import com.example.ui.theme.StatusDeniedRed
import com.example.ui.theme.StatusGrantedGreen
import com.example.ui.theme.StatusWarningAmber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

data class LocationStatusVisual(
    val label: String,
    val accentColor: Color,
    val icon: ImageVector
)

@Composable
fun locationStatusVisual(diagnostics: LocationDiagnostics): LocationStatusVisual {
    return when {
        diagnostics.isUsingManualCity -> LocationStatusVisual(
            label = stringResource(R.string.location_status_manual_city),
            accentColor = SkyAzureLight,
            icon = Icons.Rounded.TravelExplore
        )
        diagnostics.status == LocationAccessStatus.GRANTED_PRECISE -> LocationStatusVisual(
            label = stringResource(R.string.location_status_precise),
            accentColor = StatusGrantedGreen,
            icon = Icons.Rounded.GpsFixed
        )
        diagnostics.status == LocationAccessStatus.GRANTED_APPROXIMATE -> LocationStatusVisual(
            label = stringResource(R.string.location_status_approximate),
            accentColor = StatusGrantedGreen,
            icon = Icons.Rounded.LocationOn
        )
        diagnostics.status == LocationAccessStatus.GPS_DISABLED -> LocationStatusVisual(
            label = stringResource(R.string.location_status_gps_off),
            accentColor = StatusWarningAmber,
            icon = Icons.Rounded.GpsOff
        )
        diagnostics.status == LocationAccessStatus.DENIED -> LocationStatusVisual(
            label = stringResource(R.string.location_status_denied),
            accentColor = StatusDeniedRed,
            icon = Icons.Rounded.LocationOff
        )
        else -> LocationStatusVisual(
            label = stringResource(R.string.location_status_not_requested),
            accentColor = StatusWarningAmber,
            icon = Icons.Rounded.LocationOn
        )
    }
}

@Composable
fun LocationAccessPill(
    diagnostics: LocationDiagnostics,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visual = locationStatusVisual(diagnostics)
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .testTag("location_access_pill"),
        shape = RoundedCornerShape(50),
        color = Color.Black.copy(alpha = 0.28f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(visual.accentColor)
            )
            Icon(
                imageVector = visual.icon,
                contentDescription = visual.label,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = diagnostics.resolvedPlaceName ?: visual.label,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun LocationAccessBannerCard(
    diagnostics: LocationDiagnostics,
    onOpenDetails: () -> Unit,
    onRequestPermission: () -> Unit,
    onOpenGpsSettings: () -> Unit,
    onUseGpsLocation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visual = locationStatusVisual(diagnostics)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onOpenDetails)
            .testTag("location_access_banner_card"),
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF0B162C).copy(alpha = 0.56f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(visual.accentColor.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = visual.icon,
                            contentDescription = visual.label,
                            tint = visual.accentColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.location_access_title),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.72f)
                        )
                        Text(
                            text = visual.label,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.14f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = stringResource(R.string.action_view_location_details),
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Detalles",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
            }

            if (diagnostics.latitude != null && diagnostics.longitude != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatCoordinates(diagnostics.latitude, diagnostics.longitude),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.90f)
                    )
                    if (diagnostics.accuracyMeters != null && !diagnostics.isUsingManualCity) {
                        Text(
                            text = "±${diagnostics.accuracyMeters.roundToInt()} m",
                            style = MaterialTheme.typography.labelMedium,
                            color = visual.accentColor
                        )
                    } else if (!diagnostics.provider.isNullOrBlank()) {
                        Text(
                            text = diagnostics.provider,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.72f)
                        )
                    }
                }
            }

            when {
                !diagnostics.hasAnyPermission -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Permiso requerido para lectura GPS automática",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.80f),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = onRequestPermission,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("banner_grant_location_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SkyAzureLight,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(text = stringResource(R.string.action_grant_location))
                        }
                    }
                }
                !diagnostics.isLocationServiceEnabled -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.location_gps_disabled_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.80f),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = onOpenGpsSettings,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("banner_enable_gps_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = StatusWarningAmber,
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(text = stringResource(R.string.action_enable_gps))
                        }
                    }
                }
                diagnostics.isUsingManualCity -> {
                    OutlinedButton(
                        onClick = onUseGpsLocation,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("banner_use_my_location_button"),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MyLocation,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = stringResource(R.string.action_use_my_location))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationAccessBottomSheet(
    diagnostics: LocationDiagnostics,
    onDismiss: () -> Unit,
    onRequestPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onOpenGpsSettings: () -> Unit,
    onUseGpsLocation: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val visual = locationStatusVisual(diagnostics)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(visual.accentColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = visual.icon,
                        contentDescription = visual.label,
                        tint = visual.accentColor,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Column {
                    Text(
                        text = stringResource(R.string.location_access_title),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = stringResource(R.string.location_detail_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = visual.accentColor.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, visual.accentColor.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (diagnostics.hasAnyPermission && diagnostics.isLocationServiceEnabled) {
                            Icons.Rounded.CheckCircle
                        } else {
                            Icons.Rounded.WarningAmber
                        },
                        contentDescription = null,
                        tint = visual.accentColor
                    )
                    Text(
                        text = visual.label,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    DiagnosticRow(
                        label = stringResource(R.string.location_permission_label),
                        value = if (diagnostics.hasAnyPermission) "Concedido" else "No concedido"
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                    DiagnosticRow(
                        label = stringResource(R.string.location_precision_label),
                        value = when {
                            diagnostics.hasFinePermission -> stringResource(R.string.location_precision_fine)
                            diagnostics.hasCoarsePermission -> stringResource(R.string.location_precision_coarse)
                            else -> stringResource(R.string.location_precision_none)
                        }
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                    DiagnosticRow(
                        label = stringResource(R.string.location_gps_service_label),
                        value = if (diagnostics.isLocationServiceEnabled) {
                            stringResource(R.string.location_service_enabled)
                        } else {
                            stringResource(R.string.location_service_disabled)
                        }
                    )
                    if (diagnostics.latitude != null && diagnostics.longitude != null) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                        DiagnosticRow(
                            label = stringResource(R.string.location_coordinates_label),
                            value = formatCoordinates(diagnostics.latitude, diagnostics.longitude),
                            isMono = true
                        )
                    }
                    if (diagnostics.accuracyMeters != null) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                        DiagnosticRow(
                            label = stringResource(R.string.location_accuracy_label),
                            value = "± ${diagnostics.accuracyMeters.roundToInt()} metros",
                            isMono = true
                        )
                    }
                    if (!diagnostics.provider.isNullOrBlank()) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                        DiagnosticRow(
                            label = stringResource(R.string.location_provider_label),
                            value = diagnostics.provider
                        )
                    }
                    if (diagnostics.timestampMillis != null) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                        DiagnosticRow(
                            label = stringResource(R.string.location_updated_label),
                            value = formatTimestamp(diagnostics.timestampMillis),
                            isMono = true
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (!diagnostics.hasAnyPermission || !diagnostics.hasFinePermission) {
                    Button(
                        onClick = {
                            onDismiss()
                            onRequestPermission()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("sheet_request_location_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MyLocation,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (!diagnostics.hasAnyPermission) {
                                stringResource(R.string.action_grant_location)
                            } else {
                                "Solicitar alta precisión"
                            }
                        )
                    }
                }

                if (diagnostics.hasAnyPermission && diagnostics.isLocationServiceEnabled) {
                    Button(
                        onClick = {
                            onDismiss()
                            onUseGpsLocation()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("sheet_refresh_gps_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = stringResource(R.string.action_use_my_location))
                    }
                }

                if (!diagnostics.isLocationServiceEnabled) {
                    Button(
                        onClick = {
                            onDismiss()
                            onOpenGpsSettings()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("sheet_enable_gps_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GpsFixed,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = stringResource(R.string.action_enable_gps))
                    }
                }

                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onOpenAppSettings()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("sheet_open_settings_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = stringResource(R.string.action_open_settings))
                }
            }
        }
    }
}

@Composable
private fun DiagnosticRow(
    label: String,
    value: String,
    isMono: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = if (isMono) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

fun formatCoordinates(lat: Double, lon: Double): String {
    val latHemisphere = if (lat >= 0) "N" else "S"
    val lonHemisphere = if (lon >= 0) "E" else "O"
    return String.format(
        Locale.US,
        "%.4f° %s, %.4f° %s",
        abs(lat),
        latHemisphere,
        abs(lon),
        lonHemisphere
    )
}

private fun formatTimestamp(millis: Long): String {
    val fmt = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    return fmt.format(Date(millis))
}
