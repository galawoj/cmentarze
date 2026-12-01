package pl.katowickiecmentarze.ui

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.MarkerComposable
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState
import pl.katowickiecmentarze.BuildConfig
import pl.katowickiecmentarze.data.AppData
import pl.katowickiecmentarze.data.Category
import pl.katowickiecmentarze.data.Cemetery
import pl.katowickiecmentarze.ui.theme.Palette

@Composable
fun CemeteriesScreen(data: AppData, onOpen: (Cemetery) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Spacer(Modifier.height(28.dp))
            ScreenHeader(
                overline = "Katowickie cmentarze",
                title = "Cmentarze",
                subtitle = "Wybierz cmentarz, aby zobaczyć mapę z zaznaczonymi grobami i legendą",
            )
            Spacer(Modifier.height(18.dp))
            OverviewMap(data, onOpen, Modifier.padding(horizontal = 16.dp).fillMaxWidth().height(260.dp))
            Spacer(Modifier.height(4.dp))
        }
        items(data.cemeteries, key = { it.id }) { c ->
            CemeteryCard(data, c, onClick = { onOpen(c) }, modifier = Modifier.padding(horizontal = 16.dp))
        }
        item {
            Spacer(Modifier.height(18.dp))
            AboutFooter()
        }
    }
}

@Composable
private fun OverviewMap(data: AppData, onOpen: (Cemetery) -> Unit, modifier: Modifier) {
    val shape = RoundedCornerShape(18.dp)
    Box(modifier.clip(shape).border(1.dp, Palette.Line, shape).background(Palette.Slate)) {
        if (!BuildConfig.HAS_MAPS_KEY) {
            Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                InfoBanner("Mapa przeglądowa pojawi się po dodaniu klucza Google Maps (instrukcja w pliku README).")
            }
            return@Box
        }
        val bounds = remember(data) {
            LatLngBounds.builder().apply { data.cemeteries.forEach { include(it.latLng) } }.build()
        }
        val camera = rememberCameraPositionState {
            position = CameraPosition.fromLatLngZoom(LatLng(50.255, 19.03), 11.5f)
        }
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = camera,
            properties = MapProperties(mapStyleOptions = FuneralMapStyle),
            uiSettings = MapUiSettings(zoomControlsEnabled = false, mapToolbarEnabled = false, rotationGesturesEnabled = false),
            onMapLoaded = { camera.move(CameraUpdateFactory.newLatLngBounds(bounds, 90)) },
        ) {
            data.cemeteries.forEachIndexed { i, c ->
                MarkerComposable(
                    c.id,
                    state = rememberMarkerState(key = c.id, position = c.latLng),
                    title = c.name,
                    onClick = { onOpen(c); true },
                ) {
                    NumberBadge(i + 1, Palette.Candle, size = 30)
                }
            }
        }
    }
}

@Composable
private fun CemeteryCard(data: AppData, c: Cemetery, onClick: () -> Unit, modifier: Modifier) {
    val graves = remember(c.id) { data.gravesIn(c.id) }
    val insurgents = graves.count { it.category == Category.Insurgents.key }
    val notables = graves.size - insurgents
    val index = data.cemeteries.indexOf(c) + 1
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Palette.Slate)
            .border(1.dp, Palette.Line, shape)
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            NumberBadge(index, Palette.Candle, size = 30)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(c.name, style = MaterialTheme.typography.titleLarge, color = Palette.Stone)
                Text(c.fullName, style = MaterialTheme.typography.bodySmall, color = Palette.StoneMuted)
            }
            Icon(Icons.AutoMirrored.Outlined.ArrowForward, null, tint = Palette.Candle)
        }
        Spacer(Modifier.height(10.dp))
        Text(c.address, style = MaterialTheme.typography.bodySmall, color = Palette.StoneMuted)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (insurgents > 0) Chip("Powstańcy: $insurgents", Palette.Insurgent)
            if (notables > 0) Chip("Zasłużeni: $notables", Palette.Candle)
        }
        // miniatury zdjęć grobów z tego cmentarza
        val withPhotos = graves.filter { it.photos.isNotEmpty() }
        if (withPhotos.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(withPhotos, key = { it.id }) { g ->
                    GravePhoto(g.mainPhoto, Modifier.size(64.dp).clip(RoundedCornerShape(10.dp)))
                }
            }
        }
    }
}
