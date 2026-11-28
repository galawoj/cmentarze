package pl.katowickiecmentarze.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.GoogleMapOptions
import com.google.android.gms.maps.model.CameraPosition
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.MarkerComposable
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState
import pl.katowickiecmentarze.BuildConfig
import pl.katowickiecmentarze.data.AppData
import pl.katowickiecmentarze.data.Grave
import pl.katowickiecmentarze.ui.theme.Palette

@Composable
fun GraveDetailScreen(
    data: AppData,
    grave: Grave,
    onBack: () -> Unit,
    onShowOnMap: () -> Unit,
) {
    val context = LocalContext.current
    val cemetery = data.cemetery(grave.cemetery)
    val accent = categoryColor(grave)

    Box(Modifier.fillMaxSize().background(Palette.Graphite)) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            PhotoPager(grave)

            Column(Modifier.padding(horizontal = 20.dp)) {
                Spacer(Modifier.height(20.dp))
                Chip(if (grave.isInsurgent) "Powstańcy śląscy" else "Zasłużeni", accent)
                Spacer(Modifier.height(12.dp))
                Text(grave.name, style = MaterialTheme.typography.headlineMedium, color = Palette.Stone)
                if (grave.years.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(grave.years, style = MaterialTheme.typography.titleMedium, color = accent)
                }
                if (grave.role.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(grave.role, style = MaterialTheme.typography.bodyLarge, color = Palette.StoneMuted)
                }
                Spacer(Modifier.height(20.dp))
                Ornament()
                if (grave.bio.isNotBlank()) {
                    Spacer(Modifier.height(20.dp))
                    Text(grave.bio, style = MaterialTheme.typography.bodyLarge, color = Palette.Stone)
                }

                Spacer(Modifier.height(28.dp))
                Text("MIEJSCE SPOCZYNKU", style = MaterialTheme.typography.labelMedium, color = Palette.CandleSoft)
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.Top) {
                    NumberBadge(grave.number, accent, size = 30)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(cemetery.name, style = MaterialTheme.typography.titleMedium, color = Palette.Stone)
                        Text(cemetery.fullName, style = MaterialTheme.typography.bodySmall, color = Palette.StoneMuted)
                        Text(cemetery.address, style = MaterialTheme.typography.bodySmall, color = Palette.StoneMuted)
                    }
                }
                if (grave.location.isNotBlank()) {
                    Spacer(Modifier.height(12.dp))
                    Row {
                        Icon(Icons.Outlined.LocationOn, null, tint = Palette.Candle, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(grave.location, style = MaterialTheme.typography.bodyMedium, color = Palette.Stone)
                    }
                }
                Spacer(Modifier.height(16.dp))
                MiniMap(grave, Modifier.fillMaxWidth().aspectRatio(16f / 9f))
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = onShowOnMap,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Palette.Candle, contentColor = Palette.OnCandle),
                    ) {
                        Icon(Icons.Outlined.Map, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Mapa cmentarza")
                    }
                    OutlinedButton(onClick = { openNavigation(context, grave) }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Outlined.DirectionsWalk, null, Modifier.size(18.dp), tint = Palette.Stone)
                        Spacer(Modifier.width(8.dp))
                        Text("Prowadź", color = Palette.Stone)
                    }
                }
                Spacer(Modifier.height(32.dp))
            }
        }

        FilledIconButton(
            onClick = onBack,
            modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars).padding(12.dp),
            colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color(0xB3141416), contentColor = Palette.Stone),
        ) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Wstecz") }
    }
}

@Composable
private fun PhotoPager(grave: Grave) {
    val photos = grave.photos
    if (photos.isEmpty()) {
        PhotoPlaceholder(Modifier.fillMaxWidth().aspectRatio(4f / 3f))
        return
    }
    val pager = rememberPagerState { photos.size }
    Box(Modifier.fillMaxWidth().aspectRatio(4f / 3.4f)) {
        HorizontalPager(state = pager, modifier = Modifier.fillMaxSize()) { page ->
            GravePhoto(photos[page], Modifier.fillMaxSize())
        }
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(110.dp)
                .background(Brush.verticalGradient(listOf(Color.Transparent, Palette.Graphite)))
        )
        Column(Modifier.align(Alignment.BottomStart).padding(horizontal = 20.dp, vertical = 8.dp)) {
            val caption = photos[pager.currentPage].caption
            if (caption.isNotBlank()) {
                Text(caption, style = MaterialTheme.typography.bodySmall, color = Palette.StoneMuted)
            }
            if (photos.size > 1) {
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(photos.size) { i ->
                        Box(
                            Modifier
                                .size(if (i == pager.currentPage) 8.dp else 6.dp)
                                .clip(CircleShape)
                                .background(if (i == pager.currentPage) Palette.Candle else Palette.StoneMuted.copy(alpha = 0.5f))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniMap(grave: Grave, modifier: Modifier) {
    val shape = RoundedCornerShape(16.dp)
    Box(modifier.clip(shape).border(1.dp, Palette.Line, shape).background(Palette.Slate)) {
        if (BuildConfig.HAS_MAPS_KEY) {
            val camera = rememberCameraPositionState {
                position = CameraPosition.fromLatLngZoom(grave.latLng, 17.5f)
            }
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = camera,
                googleMapOptionsFactory = { GoogleMapOptions().liteMode(true) },
                properties = MapProperties(mapStyleOptions = FuneralMapStyle),
                uiSettings = MapUiSettings(mapToolbarEnabled = false, zoomControlsEnabled = false),
            ) {
                MarkerComposable(grave.id, state = rememberMarkerState(key = grave.id, position = grave.latLng)) {
                    MapPin(grave.number, categoryColor(grave), selected = true)
                }
            }
        } else {
            Column(
                Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    "%.6f, %.6f".format(java.util.Locale.US, grave.lat, grave.lon),
                    style = MaterialTheme.typography.titleSmall,
                    color = Palette.Stone,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Podgląd mapy pojawi się po dodaniu klucza Google Maps. Przycisk „Prowadź” działa już teraz.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Palette.StoneMuted,
                )
            }
        }
    }
}
