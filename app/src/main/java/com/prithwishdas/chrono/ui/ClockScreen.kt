@file:OptIn(ExperimentalMaterial3Api::class)

package com.prithwishdas.chrono.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetState
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.changedToDownIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.prithwishdas.chrono.data.settings.ClockSettings
import java.util.Locale

@Composable
fun ClockApp(viewModel: ClockViewModel = viewModel()) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val settings by viewModel.settings.collectAsState()
    var showSettings by rememberSaveable { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val stylePreset = ClockStylePreset.fromKey(settings.clockStyleKey)
    val palette = ClockThemePreset.fromKey(settings.clockThemeKey).toPalette()
    var batteryOptimizationIgnored by remember {
        mutableStateOf(isIgnoringBatteryOptimizations(context))
    }
    val batteryOptimizationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        batteryOptimizationIgnored = isIgnoringBatteryOptimizations(context)
    }
    val burnInOffset = rememberBurnInOffset(settings.burnInProtectionEnabled)
    var revealSecondaryUiToken by remember { mutableStateOf(0) }
    var secondaryUiLit by remember { mutableStateOf(false) }
    val secondaryUiAlpha by animateFloatAsState(
        targetValue = if (secondaryUiLit) 0.96f else 0.30f,
        label = "secondary_ui_alpha"
    )

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        viewModel.setLocationPermissionGranted(granted)
    }

    LaunchedEffect(Unit) {
        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarseGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val granted = fineGranted || coarseGranted
        viewModel.setLocationPermissionGranted(granted)

        if (!granted) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }

        batteryOptimizationIgnored = isIgnoringBatteryOptimizations(context)
    }

    LaunchedEffect(showSettings) {
        if (showSettings) {
            batteryOptimizationIgnored = isIgnoringBatteryOptimizations(context)
        }
    }

    LaunchedEffect(revealSecondaryUiToken) {
        if (revealSecondaryUiToken == 0) {
            return@LaunchedEffect
        }
        secondaryUiLit = true
        kotlinx.coroutines.delay(3_500)
        secondaryUiLit = false
    }

    BackHandler(enabled = showSettings) {
        showSettings = false
    }

    Surface(modifier = Modifier.fillMaxSize(), color = palette.backgroundBottom) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(palette.backgroundTop, palette.backgroundBottom)
                    )
                )
                .statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp)
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            if (event.changes.any { it.changedToDownIgnoreConsumed() }) {
                                revealSecondaryUiToken += 1
                            }
                        }
                    }
                }
        ) {
            TopStatusRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .graphicsLayer(alpha = secondaryUiAlpha),
                isOnline = uiState.isOnline,
                timezoneText = uiState.timezoneText,
                palette = palette,
                onOpenSettings = { showSettings = true },
                onRefreshWeather = viewModel::requestWeatherRefresh
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .align(Alignment.Center),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(x = burnInOffset.x, y = burnInOffset.y),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Long press the clock for settings",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.secondaryText,
                        modifier = Modifier.graphicsLayer(alpha = secondaryUiAlpha)
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    ClockFace(
                        uiState = uiState,
                        stylePreset = stylePreset,
                        palette = palette,
                        secondaryUiAlpha = secondaryUiAlpha,
                        onOpenSettings = { showSettings = true }
                    )
                }
            }

        }

        if (showSettings) {
            SettingsSheet(
                sheetState = sheetState,
                settings = settings,
                uiState = uiState,
                brightnessPercent = uiState.brightnessPercent,
                palette = palette,
                onDismiss = { showSettings = false },
                onUse24HourTimeChange = viewModel::updateUse24HourTime,
                onBrightnessChange = viewModel::updateScreenBrightness,
                onManualLocationChange = viewModel::updateManualLocation,
                onKioskModeChange = viewModel::updateKioskMode,
                onBurnInProtectionChange = viewModel::updateBurnInProtection,
                onAutoStartOnBootChange = viewModel::updateAutoStartOnBoot,
                onClockStyleChange = viewModel::updateClockStyle,
                onClockThemeChange = viewModel::updateClockTheme,
                batteryOptimizationIgnored = batteryOptimizationIgnored,
                onRequestBatteryOptimizationExemption = {
                    batteryOptimizationLauncher.launch(
                        createBatteryOptimizationIntent(context, batteryOptimizationIgnored)
                    )
                },
                onRefreshWeather = viewModel::requestWeatherRefresh
            )
        }
    }
}

@Composable
private fun ClockFace(
    uiState: ClockUiState,
    stylePreset: ClockStylePreset,
    palette: ClockPalette,
    secondaryUiAlpha: Float,
    onOpenSettings: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(Unit) {
                detectTapGestures(onLongPress = { onOpenSettings() })
            },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (stylePreset) {
            ClockStylePreset.Minimal -> MinimalClockFace(
                uiState = uiState,
                palette = palette,
                secondaryUiAlpha = secondaryUiAlpha
            )
            ClockStylePreset.Focused -> FocusedClockFace(
                uiState = uiState,
                palette = palette,
                secondaryUiAlpha = secondaryUiAlpha
            )
            ClockStylePreset.SplitFlap -> SplitFlapClockFace(
                uiState = uiState,
                palette = palette,
                secondaryUiAlpha = secondaryUiAlpha
            )
            ClockStylePreset.Studio -> StudioClockFace(
                uiState = uiState,
                palette = palette,
                secondaryUiAlpha = secondaryUiAlpha
            )
            ClockStylePreset.RetroRadio -> RetroRadioClockFace(
                uiState = uiState,
                palette = palette,
                secondaryUiAlpha = secondaryUiAlpha
            )
        }
    }
}

@Composable
private fun MinimalClockFace(uiState: ClockUiState, palette: ClockPalette, secondaryUiAlpha: Float) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = palette.panel.copy(alpha = 0.96f),
        shape = RoundedCornerShape(36.dp),
        shadowElevation = 22.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp, vertical = 34.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = uiState.timeText,
                fontSize = 74.sp,
                lineHeight = 78.sp,
                fontWeight = FontWeight.Light,
                color = palette.primaryText,
                fontFamily = FontFamily.SansSerif
            )
            if (uiState.meridiemText.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = uiState.meridiemText.lowercase(Locale.getDefault()),
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.secondaryText,
                    modifier = Modifier.graphicsLayer(alpha = secondaryUiAlpha)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
                DateWeatherLine(
                    uiState = uiState,
                    dateStyle = MaterialTheme.typography.titleMedium,
                    dateColor = palette.primaryText,
                    temperatureStyle = MaterialTheme.typography.labelLarge,
                    temperatureColor = palette.secondaryText,
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer(alpha = secondaryUiAlpha),
                    horizontalArrangement = Arrangement.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = uiState.timezoneText,
                style = MaterialTheme.typography.labelLarge,
                color = palette.secondaryText,
                modifier = Modifier.graphicsLayer(alpha = secondaryUiAlpha)
            )
        }
    }
}

@Composable
private fun FocusedClockFace(uiState: ClockUiState, palette: ClockPalette, secondaryUiAlpha: Float) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = palette.panel,
        shape = RoundedCornerShape(34.dp),
        shadowElevation = 24.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = uiState.hourText,
                    fontSize = 112.sp,
                    lineHeight = 104.sp,
                    fontWeight = FontWeight.Black,
                    color = palette.accent,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = ":",
                    fontSize = 104.sp,
                    fontWeight = FontWeight.Black,
                    color = palette.primaryText,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                )
                Text(
                    text = uiState.minuteText,
                    fontSize = 112.sp,
                    lineHeight = 104.sp,
                    fontWeight = FontWeight.Black,
                    color = palette.primaryText,
                    fontFamily = FontFamily.Monospace
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = uiState.secondsText,
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.secondaryText,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.graphicsLayer(alpha = secondaryUiAlpha)
                )
                if (uiState.meridiemText.isNotBlank()) {
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = uiState.meridiemText,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.secondaryText,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.graphicsLayer(alpha = secondaryUiAlpha)
                    )
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
            DateWeatherLine(
                uiState = uiState,
                dateStyle = MaterialTheme.typography.titleMedium,
                dateColor = palette.primaryText,
                temperatureStyle = MaterialTheme.typography.labelLarge,
                temperatureColor = palette.secondaryText,
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer(alpha = secondaryUiAlpha),
                horizontalArrangement = Arrangement.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (uiState.use24HourTime) "24-hour display" else "12-hour display",
                style = MaterialTheme.typography.labelLarge,
                color = palette.secondaryText,
                modifier = Modifier.graphicsLayer(alpha = secondaryUiAlpha)
            )
        }
    }
}

@Composable
private fun SplitFlapClockFace(uiState: ClockUiState, palette: ClockPalette, secondaryUiAlpha: Float) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = palette.panel.copy(alpha = 0.92f),
        shape = RoundedCornerShape(34.dp),
        shadowElevation = 22.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SplitFlapTile(
                    value = uiState.hourText,
                    label = if (uiState.use24HourTime) "hour" else uiState.meridiemText.ifBlank { "hour" },
                    palette = palette,
                    secondaryUiAlpha = secondaryUiAlpha,
                    modifier = Modifier.weight(1f)
                )
                SplitFlapTile(
                    value = uiState.minuteText,
                    label = "minute",
                    palette = palette,
                    secondaryUiAlpha = secondaryUiAlpha,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "${uiState.secondsText} sec",
                style = MaterialTheme.typography.titleMedium,
                color = palette.secondaryText,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.graphicsLayer(alpha = secondaryUiAlpha)
            )
            Spacer(modifier = Modifier.height(8.dp))
            DateWeatherLine(
                uiState = uiState,
                dateStyle = MaterialTheme.typography.bodyLarge,
                dateColor = palette.primaryText,
                temperatureStyle = MaterialTheme.typography.labelMedium,
                temperatureColor = palette.secondaryText,
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer(alpha = secondaryUiAlpha),
                horizontalArrangement = Arrangement.Center
            )
        }
    }
}

@Composable
private fun SplitFlapTile(
    value: String,
    label: String,
    palette: ClockPalette,
    secondaryUiAlpha: Float,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = palette.panelSecondary,
        shape = RoundedCornerShape(28.dp),
        shadowElevation = 12.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontSize = 86.sp,
                lineHeight = 80.sp,
                fontWeight = FontWeight.Black,
                color = palette.primaryText,
                fontFamily = FontFamily.Monospace
            )
            HorizontalDivider(
                modifier = Modifier
                    .padding(vertical = 8.dp)
                    .graphicsLayer(alpha = secondaryUiAlpha),
                color = palette.accentSoft.copy(alpha = 0.6f)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = palette.secondaryText,
                modifier = Modifier.graphicsLayer(alpha = secondaryUiAlpha)
            )
        }
    }
}

@Composable
private fun StudioClockFace(uiState: ClockUiState, palette: ClockPalette, secondaryUiAlpha: Float) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = palette.panel,
        shape = RoundedCornerShape(34.dp),
        shadowElevation = 20.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 34.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "${uiState.hourText} ${uiState.minuteText} ${uiState.secondsText}",
                fontSize = 70.sp,
                lineHeight = 72.sp,
                fontWeight = FontWeight.ExtraLight,
                color = palette.primaryText.copy(alpha = 0.94f),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = palette.accent.toHexString(),
                style = MaterialTheme.typography.titleMedium,
                color = palette.secondaryText,
                modifier = Modifier.graphicsLayer(alpha = secondaryUiAlpha)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (uiState.meridiemText.isBlank()) uiState.timezoneText else uiState.meridiemText,
                style = MaterialTheme.typography.bodyLarge,
                color = palette.secondaryText,
                modifier = Modifier.graphicsLayer(alpha = secondaryUiAlpha)
            )
            Spacer(modifier = Modifier.height(12.dp))
            DateWeatherLine(
                uiState = uiState,
                dateStyle = MaterialTheme.typography.bodyLarge,
                dateColor = palette.primaryText,
                temperatureStyle = MaterialTheme.typography.labelMedium,
                temperatureColor = palette.secondaryText,
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer(alpha = secondaryUiAlpha),
                horizontalArrangement = Arrangement.Center
            )
        }
    }
}

@Composable
private fun RetroRadioClockFace(uiState: ClockUiState, palette: ClockPalette, secondaryUiAlpha: Float) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = palette.panel,
        shape = RoundedCornerShape(30.dp),
        shadowElevation = 22.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Text(
                text = "Chrono radio",
                style = MaterialTheme.typography.labelLarge,
                color = palette.secondaryText,
                modifier = Modifier
                    .align(Alignment.End)
                    .graphicsLayer(alpha = secondaryUiAlpha)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = palette.panelSecondary,
                shape = RoundedCornerShape(22.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (uiState.meridiemText.isNotBlank()) {
                        Text(
                            text = uiState.meridiemText,
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.accentSoft,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.graphicsLayer(alpha = secondaryUiAlpha)
                        )
                    }
                    Text(
                        text = uiState.timeText,
                        fontSize = 72.sp,
                        lineHeight = 76.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.accent,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                DateWeatherLine(
                    uiState = uiState,
                    dateStyle = MaterialTheme.typography.bodyLarge,
                    dateColor = palette.primaryText,
                    temperatureStyle = MaterialTheme.typography.labelMedium,
                    temperatureColor = palette.secondaryText,
                    modifier = Modifier
                        .weight(1f)
                        .graphicsLayer(alpha = secondaryUiAlpha),
                    horizontalArrangement = Arrangement.Start
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = uiState.timezoneText,
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.secondaryText,
                    textAlign = TextAlign.End,
                    modifier = Modifier
                        .weight(1f)
                        .graphicsLayer(alpha = secondaryUiAlpha)
                )
            }
        }
    }
}

@Composable
private fun DateWeatherLine(
    uiState: ClockUiState,
    dateStyle: androidx.compose.ui.text.TextStyle,
    dateColor: Color,
    temperatureStyle: androidx.compose.ui.text.TextStyle,
    temperatureColor: Color,
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Center
) {
    Row(
        modifier = modifier,
        horizontalArrangement = horizontalArrangement,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = uiState.dateText,
            style = dateStyle,
            color = dateColor,
            textAlign = TextAlign.Center
        )
        if (uiState.weatherAvailable && uiState.weatherTemperature.isNotBlank()) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = uiState.weatherTemperature,
                style = temperatureStyle,
                color = temperatureColor
            )
        }
    }
}

@Composable
private fun TopStatusRow(
    modifier: Modifier = Modifier,
    isOnline: Boolean,
    timezoneText: String,
    palette: ClockPalette,
    onOpenSettings: () -> Unit,
    onRefreshWeather: () -> Unit
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        StatusPill(palette = palette) {
            Text(
                text = if (isOnline) "Online" else "Offline",
                color = if (isOnline) Color(0xFF9BE564) else Color(0xFFFFB703),
                style = MaterialTheme.typography.labelLarge
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            StatusPill(palette = palette) {
                Text(
                    text = timezoneText,
                    color = palette.secondaryText,
                    style = MaterialTheme.typography.labelLarge
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            TextButton(onClick = onRefreshWeather) {
                Text(text = "Refresh", color = palette.primaryText)
            }
            TextButton(onClick = onOpenSettings) {
                Text(text = "Settings", color = palette.primaryText)
            }
        }
    }
}

@Composable
private fun StatusPill(
    palette: ClockPalette,
    content: @Composable RowScope.() -> Unit
) {
    Surface(
        color = palette.panel.copy(alpha = 0.64f),
        shape = RoundedCornerShape(999.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

@Composable
private fun WeatherDetailsCard(
    modifier: Modifier = Modifier,
    uiState: ClockUiState,
    palette: ClockPalette
) {
    Surface(
        modifier = modifier,
        color = palette.panel.copy(alpha = 0.7f),
        shape = RoundedCornerShape(28.dp)
    ) {
        Column(modifier = Modifier.padding(22.dp)) {
            if (uiState.weatherAvailable) {
                Text(
                    text = uiState.locationName,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.primaryText
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = uiState.weatherTemperature,
                    fontSize = 34.sp,
                    lineHeight = 38.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.primaryText
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = uiState.weatherStatus,
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.secondaryText
                )
            } else {
                Text(
                    text = "Weather",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.primaryText
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = uiState.weatherStatus,
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.primaryText
                )
                if (uiState.weatherDetails.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = uiState.weatherDetails,
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.secondaryText
                    )
                }
            }
            if (uiState.lastWeatherRefresh.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = uiState.lastWeatherRefresh,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.secondaryText
                )
            }
        }
    }
}

@Composable
private fun SettingsSheet(
    sheetState: SheetState,
    settings: ClockSettings,
    uiState: ClockUiState,
    brightnessPercent: Int,
    palette: ClockPalette,
    onDismiss: () -> Unit,
    onUse24HourTimeChange: (Boolean) -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onManualLocationChange: (String) -> Unit,
    onKioskModeChange: (Boolean) -> Unit,
    onBurnInProtectionChange: (Boolean) -> Unit,
    onAutoStartOnBootChange: (Boolean) -> Unit,
    onClockStyleChange: (String) -> Unit,
    onClockThemeChange: (String) -> Unit,
    batteryOptimizationIgnored: Boolean,
    onRequestBatteryOptimizationExemption: () -> Unit,
    onRefreshWeather: () -> Unit
) {
    var manualLocationDraft by remember(settings.manualLocation) {
        mutableStateOf(settings.manualLocation)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        windowInsets = WindowInsets.safeDrawing,
        containerColor = palette.sheetSurface,
        contentColor = palette.sheetText
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp)
        ) {
            Text(
                text = "Chrono settings",
                style = MaterialTheme.typography.headlineSmall,
                color = palette.sheetText
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "These preferences stay saved between launches.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.sheetMuted
            )

            SettingsDivider(palette = palette)

            SettingToggleRow(
                title = "24-hour clock",
                description = "Switch between 24-hour and 12-hour time.",
                checked = settings.use24HourTime,
                titleColor = palette.sheetText,
                descriptionColor = palette.sheetMuted,
                onCheckedChange = onUse24HourTimeChange
            )

            SettingsDivider(palette = palette)

            SettingToggleRow(
                title = "Burn-in protection",
                description = "Slowly shifts the clock layout a few pixels over time to reduce screen retention.",
                checked = settings.burnInProtectionEnabled,
                titleColor = palette.sheetText,
                descriptionColor = palette.sheetMuted,
                onCheckedChange = onBurnInProtectionChange
            )

            SettingsDivider(palette = palette)

            SettingsSectionTitle(
                title = "Power management",
                description = "Keep Chrono running more reliably during long bedside sessions.",
                palette = palette
            )
            StylePickerCard(
                title = if (batteryOptimizationIgnored) {
                    "Battery optimization disabled"
                } else {
                    "Allow unrestricted battery use"
                },
                description = if (batteryOptimizationIgnored) {
                    "Chrono is already exempt from Doze restrictions on this device."
                } else {
                    "Request an exemption so the display and refresh logic are less likely to be paused overnight."
                },
                selected = batteryOptimizationIgnored,
                palette = palette,
                onClick = onRequestBatteryOptimizationExemption
            )

            SettingsDivider(palette = palette)

            SettingToggleRow(
                title = "Auto-start on boot",
                description = "Re-open Chrono after device reboot when the system allows background launches.",
                checked = settings.autoStartOnBootEnabled,
                titleColor = palette.sheetText,
                descriptionColor = palette.sheetMuted,
                onCheckedChange = onAutoStartOnBootChange
            )

            SettingsSectionTitle(
                title = "Clock style",
                description = "Pick a layout inspired by the references you shared.",
                palette = palette
            )
            ClockStylePreset.entries.forEach { preset ->
                StylePickerCard(
                    title = preset.title,
                    description = preset.summary,
                    selected = settings.clockStyleKey == preset.storageKey,
                    palette = palette,
                    onClick = { onClockStyleChange(preset.storageKey) }
                )
            }

            SettingsDivider(palette = palette)

            SettingsSectionTitle(
                title = "Theme palette",
                description = "Swap the overall mood without changing the layout.",
                palette = palette
            )
            ClockThemePreset.entries.forEach { preset ->
                ThemePickerRow(
                    preset = preset,
                    selected = settings.clockThemeKey == preset.storageKey,
                    onClick = { onClockThemeChange(preset.storageKey) }
                )
            }

            SettingsDivider(palette = palette)

            Text(
                text = "Screen brightness ${brightnessPercent}%",
                style = MaterialTheme.typography.titleMedium,
                color = palette.sheetText
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "This changes brightness only while Chrono is on screen.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.sheetMuted
            )
            Slider(
                value = settings.screenBrightness,
                onValueChange = onBrightnessChange,
                valueRange = 0.1f..1.0f
            )

            SettingsDivider(palette = palette)

            SettingsSectionTitle(
                title = "Weather",
                description = "Detailed weather stays here while the main screen only shows a compact temperature when available.",
                palette = palette
            )
            WeatherDetailsCard(
                modifier = Modifier.fillMaxWidth(),
                uiState = uiState,
                palette = palette
            )
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(onClick = onRefreshWeather) {
                Text("Refresh weather")
            }

            SettingsDivider(palette = palette)

            OutlinedTextField(
                value = manualLocationDraft,
                onValueChange = { manualLocationDraft = it },
                label = { Text("Manual weather location") },
                placeholder = { Text("Example: Kolkata") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Leave this blank to use device location.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.sheetMuted
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = {
                    onManualLocationChange(manualLocationDraft)
                    onRefreshWeather()
                }) {
                    Text("Save location")
                }
                TextButton(onClick = {
                    manualLocationDraft = ""
                    onManualLocationChange("")
                    onRefreshWeather()
                }) {
                    Text("Use device location")
                }
            }

            SettingsDivider(palette = palette)

            SettingToggleRow(
                title = "Kiosk mode",
                description = "Pins the app and keeps the system bars hidden so accidental exits are harder.",
                checked = settings.kioskModeEnabled,
                titleColor = palette.sheetText,
                descriptionColor = palette.sheetMuted,
                onCheckedChange = onKioskModeChange
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Android may ask you to confirm screen pinning the first time.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.sheetMuted
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SettingsSectionTitle(title: String, description: String, palette: ClockPalette) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = palette.sheetText
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = description,
        style = MaterialTheme.typography.bodyMedium,
        color = palette.sheetMuted
    )
    Spacer(modifier = Modifier.height(12.dp))
}

@Composable
private fun SettingsDivider(palette: ClockPalette) {
    HorizontalDivider(
        modifier = Modifier.padding(vertical = 18.dp),
        color = palette.sheetMuted.copy(alpha = 0.22f)
    )
}

@Composable
private fun StylePickerCard(
    title: String,
    description: String,
    selected: Boolean,
    palette: ClockPalette,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            .clickable(onClick = onClick),
        color = if (selected) palette.accentSoft.copy(alpha = 0.22f) else Color.Transparent,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) palette.accent else palette.sheetMuted.copy(alpha = 0.24f)
        )
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = palette.sheetText
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.sheetMuted
            )
        }
    }
}

@Composable
private fun ThemePickerRow(
    preset: ClockThemePreset,
    selected: Boolean,
    onClick: () -> Unit
) {
    val previewPalette = preset.toPalette()

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            .clickable(onClick = onClick),
        color = if (selected) previewPalette.accentSoft.copy(alpha = 0.18f) else Color.Transparent,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) previewPalette.accent else previewPalette.sheetMuted.copy(alpha = 0.22f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = preset.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = previewPalette.sheetText
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = preset.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = previewPalette.sheetMuted
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeSwatch(color = previewPalette.backgroundTop)
                ThemeSwatch(color = previewPalette.panel)
                ThemeSwatch(color = previewPalette.accent)
            }
        }
    }
}

@Composable
private fun ThemeSwatch(color: Color) {
    Box(
        modifier = Modifier
            .size(18.dp)
            .background(color = color, shape = CircleShape)
    )
}

@Composable
private fun SettingToggleRow(
    title: String,
    description: String,
    checked: Boolean,
    titleColor: Color,
    descriptionColor: Color,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 16.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = titleColor)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = descriptionColor
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

private fun Color.toHexString(): String {
    return String.format(
        Locale.US,
        "#%02X%02X%02X",
        (red * 255).toInt(),
        (green * 255).toInt(),
        (blue * 255).toInt()
    )
}

@Composable
private fun rememberBurnInOffset(enabled: Boolean): BurnInOffset {
    val offsets = remember {
        listOf(
            BurnInOffset(0.dp, 0.dp),
            BurnInOffset(6.dp, 2.dp),
            BurnInOffset((-5).dp, 4.dp),
            BurnInOffset(3.dp, (-4).dp),
            BurnInOffset((-6).dp, (-2).dp)
        )
    }
    var offsetIndex by remember(enabled) { mutableStateOf(0) }

    LaunchedEffect(enabled) {
        offsetIndex = 0
        if (!enabled) {
            return@LaunchedEffect
        }

        while (true) {
            kotlinx.coroutines.delay(70_000)
            offsetIndex = (offsetIndex + 1) % offsets.size
        }
    }

    val target = if (enabled) offsets[offsetIndex] else offsets.first()
    val animatedX by animateDpAsState(targetValue = target.x, label = "burn_in_x")
    val animatedY by animateDpAsState(targetValue = target.y, label = "burn_in_y")
    return BurnInOffset(animatedX, animatedY)
}

private data class BurnInOffset(val x: androidx.compose.ui.unit.Dp, val y: androidx.compose.ui.unit.Dp)

private fun isIgnoringBatteryOptimizations(context: Context): Boolean {
    val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
    return powerManager.isIgnoringBatteryOptimizations(context.packageName)
}

private fun createBatteryOptimizationIntent(
    context: Context,
    alreadyIgnored: Boolean
): Intent {
    return if (!alreadyIgnored) {
        Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
            data = Uri.parse("package:${context.packageName}")
        }
    } else {
        Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
    }
}