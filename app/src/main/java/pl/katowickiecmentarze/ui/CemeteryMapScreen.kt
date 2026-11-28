package pl.katowickiecmentarze.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Satellite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.MarkerComposable
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState
import kotlinx.coroutines.launch
import pl.katowickiecmentarze.BuildConfig
import pl.katowickiecmentarze.data.AppData
import pl.katowickiecmentarze.data.Cemetery
import pl.katowickiecmentarze.data.Grave
import pl.katowickiecmentarze.ui.theme.Palette

private const val GRAVE_ZOOM = 19f

@Composable
fun CemeteryMapScreen(
    data: AppData,
    cemetery: Cemetery,
    focusGraveId: String?,
    onBack: () -> Unit,
    onOpenGrave: (Grave) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val graves = remember(cemetery.id) { data.gravesIn(cemetery.id) }
    var selectedId by rememberSaveable { mutableStateOf(focusGraveId) }
    val selected = graves.firstOrNull { it.id == selectedId }
    var satellite by rememberSaveable { mutableStateOf(true) }
    var legendOpen by rememberSaveable { mutableStateOf(true) }

    fun hasLocation() = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED
    var locationGranted by remember { mutableStateOf(hasLocation()) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        locationGranted = hasLocation()
    }

    val camera = rememberCameraPositionState {
        val focus = graves.firstOrNull { it.id == focusGraveId }
        position = if (focus != null) CameraPosition.fromLatLngZoom(focus.latLng, GRAVE_ZOOM)
        else CameraPosition.fromLatLngZoom(cemetery.latLng, cemetery.zoom)
    }

    // po wybraniu grobu (pinezka lub legenda) przesuń mapę
    LaunchedEffect(selectedId) {
        val g = graves.firstOrNull { it.id == selectedId } ?: return@LaunchedEffect
        camera.animate(
            CameraUpdateFactory.newLatLngZoom(g.latLng, maxOf(camera.position.zoom, GRAVE_ZOOM - 0.5f)),
            durationMs = 600,
        )
    }

    Box(Modifier.fillMaxSize().background(Palette.Graphite)) {
        if (BuildConfig.HAS_MAPS_KEY) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = camera,
                properties = MapProperties(
                    mapType = if (satellite) MapType.SATELLITE else MapType.NORMAL,
                    mapStyleOptions = if (satellite) null else FuneralMapStyle,
                    isMyLocationEnabled = locationGranted,
                    maxZoomPreference = 21f,
                ),
                uiSettings = MapUiSettings(
                    zoomControlsEnabled = false,
                    mapToolbarEnabled = false,
                    myLocationButtonEnabled = false,
                    compassEnabled = true,
                ),
                contentPadding = PaddingValues(top = 72.dp, bottom = 230.dp),
                onMapClick = { selectedId = null },
                onMapLoaded = {
                    if (focusGraveId == null && graves.size > 1) {
                        val b = LatLngBounds.builder().apply { graves.forEach { include(it.latLng) } }.build()
                        camera.move(CameraUpdateFactory.newLatLngBounds(b, 140))
                    }
                },
            ) {
                graves.forEach { g ->
                    val isSel = g.id == selectedId
                    MarkerComposable(
                        g.id, isSel,
                        state = rememberMarkerState(key = g.id, position = g.latLng),
                        title = g.name,
                        zIndex = if (isSel) 2f else 1f,
                        onClick = { selectedId = g.id; legendOpen = false; true },
                    ) {
                        MapPin(g.number, categoryColor(g), selected = isSel)
                    }
                }
            }
        } else {
            Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                InfoBanner(
                    "Mapa Google wymaga klucza API (instrukcja w pliku README projektu). " +
                        "Legenda i przycisk „Prowadź” działają – otworzą lokalizację w aplikacji Google Maps."
                )
            }
        }

        // górny pasek
        Row(
            Modifier
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RoundButton(onClick = onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Wstecz") }
            Spacer(Modifier.width(10.dp))
            Column(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xE0141416))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(cemetery.name, style = MaterialTheme.typography.titleMedium, color = Palette.Stone, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(cemetery.address, style = MaterialTheme.typography.bodySmall, color = Palette.StoneMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (BuildConfig.HAS_MAPS_KEY) {
                Spacer(Modifier.width(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    RoundButton(onClick = { satellite = !satellite }) {
                        Icon(if (satellite) Icons.Outlined.Layers else Icons.Outlined.Satellite, if (satellite) "Mapa" else "Satelita")
                    }
                }
            }
        }

        if (BuildConfig.HAS_MAPS_KEY) {
            RoundButton(
                onClick = {
                    if (!locationGranted) {
                        permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                    } else {
                        @Suppress("MissingPermission")
                        com.google.android.gms.location.LocationServices.getFusedLocationProviderClient(context)
                            .lastLocation.addOnSuccessListener { loc ->
                                if (loc != null) scope.launch {
                                    camera.animate(CameraUpdateFactory.newLatLng(com.google.android.gms.maps.model.LatLng(loc.latitude, loc.longitude)), 600)
                                }
                            }
                    }
                },
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 12.dp),
            ) { Icon(Icons.Outlined.MyLocation, "Moja lokalizacja") }
        }

        // dolny panel: karta wybranego grobu albo legenda
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(12.dp)
        ) {
            AnimatedContent(
                targetState = selected,
                transitionSpec = { (slideInVertically { it / 3 } + fadeIn()) togetherWith fadeOut() },
                label = "panel",
            ) { g ->
                if (g != null) {
                    SelectedGraveCard(
                        grave = g,
                        onClose = { selectedId = null },
                        onDetails = { onOpenGrave(g) },
                        onNavigate = { openNavigation(context, g) },
                    )
                } else {
                    Legend(
                        graves = graves,
                        open = legendOpen,
                        onToggle = { legendOpen = !legendOpen },
                        onPick = { selectedId = it.id },
                    )
                }
            }
        }
    }
}

@Composable
private fun RoundButton(onClick: () -> Unit, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    FilledIconButton(
        onClick = onClick,
        modifier = modifier.size(44.dp),
        colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color(0xE0141416), contentColor = Palette.Stone),
    ) { content() }
}

private val panelShape = RoundedCornerShape(20.dp)

@Composable
private fun Panel(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier
            .fillMaxWidth()
            .clip(panelShape)
            .background(Color(0xF21C1C1F))
            .border(1.dp, Palette.Line, panelShape)
    ) { content() }
}

@Composable
private fun Legend(graves: List<Grave>, open: Boolean, onToggle: () -> Unit, onPick: (Grave) -> Unit) {
    Panel {
        Column(Modifier.padding(vertical = 6.dp)) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("LEGENDA", style = MaterialTheme.typography.labelMedium, color = Palette.CandleSoft)
                Spacer(Modifier.width(8.dp))
                Text(
                    if (graves.size == 1) "1 grób" else "${graves.size} " + if (graves.size in 2..4) "groby" else "grobów",
                    style = MaterialTheme.typography.bodySmall,
                    color = Palette.StoneMuted,
                )
                Spacer(Modifier.weight(1f))
                if (graves.any { it.isInsurgent }) LegendDot(Palette.Insurgent, "Powstańcy")
                if (graves.any { !it.isInsurgent }) { Spacer(Modifier.width(10.dp)); LegendDot(Palette.Candle, "Zasłużeni") }
                Spacer(Modifier.width(6.dp))
                Icon(if (open) Icons.Outlined.ExpandMore else Icons.Outlined.ExpandLess, null, tint = Palette.StoneMuted)
            }
            if (open) {
                LazyColumn(Modifier.heightIn(max = 300.dp)) {
                    items(graves, key = { it.id }) { g ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable { onPick(g) }
                                .padding(horizontal = 16.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            NumberBadge(g.number, categoryColor(g), size = 28)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(g.name, style = MaterialTheme.typography.titleSmall, color = Palette.Stone, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                if (g.years.isNotBlank() || g.role.isNotBlank()) {
                                    Text(
                                        listOf(g.years, g.role).filter { it.isNotBlank() }.joinToString(" · "),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Palette.StoneMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            if (g.photos.isNotEmpty()) {
                                GravePhoto(g.mainPhoto, Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(9.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(5.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = Palette.StoneMuted)
    }
}

@Composable
private fun SelectedGraveCard(grave: Grave, onClose: () -> Unit, onDetails: () -> Unit, onNavigate: () -> Unit) {
    val accent = categoryColor(grave)
    Panel {
        Column {
            Box {
                if (grave.mainPhoto != null) {
                    GravePhoto(grave.mainPhoto, Modifier.fillMaxWidth().height(190.dp).clickable(onClick = onDetails))
                } else {
                    PhotoPlaceholder(Modifier.fillMaxWidth().height(110.dp))
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.align(Alignment.TopEnd).padding(6.dp).size(36.dp)
                        .clip(CircleShape).background(Color(0xB3141416)),
                ) { Icon(Icons.Outlined.Close, "Zamknij", tint = Palette.Stone) }
                NumberBadge(grave.number, accent, selected = true, size = 34, modifier = Modifier.align(Alignment.TopStart).padding(10.dp))
            }
            Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text(grave.name, style = MaterialTheme.typography.titleLarge, color = Palette.Stone)
                val sub = listOf(grave.years, grave.role).filter { it.isNotBlank() }.joinToString(" · ")
                if (sub.isNotBlank()) Text(sub, style = MaterialTheme.typography.bodyMedium, color = accent)
                if (grave.location.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(grave.location, style = MaterialTheme.typography.bodySmall, color = Palette.StoneMuted)
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onDetails,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Palette.Candle, contentColor = Palette.OnCandle),
                    ) { Text("Szczegóły") }
                    OutlinedButton(onClick = onNavigate, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Outlined.DirectionsWalk, null, Modifier.size(18.dp), tint = Palette.Stone)
                        Spacer(Modifier.width(6.dp))
                        Text("Prowadź", color = Palette.Stone)
                    }
                }
            }
        }
    }
}
