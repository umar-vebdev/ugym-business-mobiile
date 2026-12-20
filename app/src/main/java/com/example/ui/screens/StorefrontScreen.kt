package com.example.ui.screens

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.example.R
import com.example.data.StorefrontStatus
import com.example.data.UGymUiState
import com.example.ui.components.StatusBadge
import com.example.ui.components.SubScreenTopBar
import com.example.ui.components.UGymCard
import com.example.ui.theme.MonoSmallStyle
import com.example.ui.theme.UGymThemeTokens

@Composable
fun StorefrontScreen(
    state: UGymUiState,
    onBack: () -> Unit,
    onUpdateStorefront: (address: String, hours: String, gpsEnabled: Boolean, radiusMeters: Int) -> Unit,
    onAddPhotoUri: (String) -> Unit,
    onSendToModeration: () -> Unit,
) {
    val semantic = UGymThemeTokens.semantic
    val sf = state.storefront
    var address by remember(sf.districtAndAddress) { mutableStateOf(sf.districtAndAddress) }
    var hours by remember(sf.workingHours) { mutableStateOf(sf.workingHours) }
    var gpsEnabled by remember(sf.gpsCheckEnabled) { mutableStateOf(sf.gpsCheckEnabled) }
    var radius by remember(sf.geofenceRadiusMeters) { mutableFloatStateOf(sf.geofenceRadiusMeters.toFloat()) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            onAddPhotoUri(uri.toString())
        }
    }

    val (statusBg, statusFg) = when (sf.status) {
        StorefrontStatus.PUBLISHED -> semantic.successContainer to semantic.onSuccessContainer
        StorefrontStatus.DRAFT -> semantic.warningContainer to semantic.onWarningContainer
        StorefrontStatus.MODERATION -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        SubScreenTopBar(
            title = "Витрина и фото",
            subtitle = state.selectedBranch.shortName,
            onBack = onBack,
            trailing = {
                StatusBadge(sf.status.label, statusBg, statusFg)
            },
            modifier = Modifier.widthIn(max = 600.dp),
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Moderation Info Banner
            item {
                UGymCard(
                    containerColor = semantic.warningContainer.copy(alpha = 0.65f),
                    borderColor = semantic.warning.copy(alpha = 0.35f),
                    contentPadding = PaddingValues(14.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = semantic.onWarningContainer,
                            modifier = Modifier.size(18.dp).padding(top = 2.dp),
                        )
                        Text(
                            text = "При сохранении изменений или фото витрина вернётся в статус «Черновик» и временно скроется из каталога до модерации.",
                            style = MaterialTheme.typography.bodySmall,
                            color = semantic.onWarningContainer,
                        )
                    }
                }
            }

            // Photo Gallery
            item {
                UGymCard(contentPadding = PaddingValues(16.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Фотогалерея",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = "${sf.photos.size} / 10",
                                style = MonoSmallStyle,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(sf.photos, key = { it.id }) { photo ->
                                val context = LocalContext.current
                                val resId = when (photo.drawableResName) {
                                    "img_gym_interior_1" -> R.drawable.img_gym_interior_1
                                    "img_gym_interior_2" -> R.drawable.img_gym_interior_2
                                    else -> null
                                }
                                Box(
                                    modifier = Modifier
                                        .width(168.dp)
                                        .height(106.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surfaceContainer),
                                ) {
                                    if (resId != null) {
                                        Image(
                                            painter = painterResource(id = resId),
                                            contentDescription = photo.caption,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    } else if (photo.uriString != null) {
                                        val bitmap = remember(photo.uriString) {
                                            runCatching {
                                                context.contentResolver.openInputStream(photo.uriString.toUri())
                                                    ?.use { BitmapFactory.decodeStream(it) }
                                                    ?.asImageBitmap()
                                            }.getOrNull()
                                        }
                                        if (bitmap != null) {
                                            Image(
                                                bitmap = bitmap,
                                                contentDescription = photo.caption,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                        }
                                    }
                                }
                            }
                            item {
                                Surface(
                                    modifier = Modifier
                                        .width(118.dp)
                                        .height(106.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            photoPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                            )
                                        }
                                        .testTag("storefront_add_photo_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.AddAPhoto,
                                            contentDescription = "Добавить фото",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(24.dp),
                                        )
                                        Text(
                                            text = "Добавить",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(top = 6.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Address, Hours & GPS Geofence
            item {
                UGymCard(contentPadding = PaddingValues(16.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        OutlinedTextField(
                            value = address,
                            onValueChange = {
                                address = it
                                onUpdateStorefront(it, hours, gpsEnabled, radius.toInt())
                            },
                            label = { Text("Район и адрес") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                        )
                        OutlinedTextField(
                            value = hours,
                            onValueChange = {
                                hours = it
                                onUpdateStorefront(address, it, gpsEnabled, radius.toInt())
                            },
                            label = { Text("График работы") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Проверка GPS при чекине",
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    text = "Радиус геозоны: ${radius.toInt()} м · ${if (gpsEnabled) "Включена" else "Выключена"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = gpsEnabled,
                                onCheckedChange = {
                                    gpsEnabled = it
                                    onUpdateStorefront(address, hours, it, radius.toInt())
                                },
                            )
                        }
                        if (gpsEnabled) {
                            Slider(
                                value = radius,
                                onValueChange = { radius = it },
                                onValueChangeFinished = {
                                    onUpdateStorefront(address, hours, gpsEnabled, radius.toInt())
                                },
                                valueRange = 50f..500f,
                            )
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = onSendToModeration,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("send_moderation_button"),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Text("Отправить на модерацию", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
