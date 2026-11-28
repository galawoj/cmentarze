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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import pl.katowickiecmentarze.data.AppData
import pl.katowickiecmentarze.data.Category
import pl.katowickiecmentarze.data.Grave
import pl.katowickiecmentarze.ui.theme.Palette
import java.text.Normalizer

@Composable
fun GraveListScreen(
    data: AppData,
    category: Category,
    onOpen: (Grave) -> Unit,
    onShowOnMap: (Grave) -> Unit,
) {
    var query by rememberSaveable(category) { mutableStateOf("") }
    val all = remember(category) {
        // najpierw groby ze zdjęciem, potem według cmentarza i numeru z mapy
        data.gravesOf(category).sortedWith(
            compareBy<Grave>({ it.photos.isEmpty() }, { data.cemeteries.indexOfFirst { c -> c.id == it.cemetery } }, { it.number })
        )
    }
    val shown = remember(query, all) {
        val q = query.fold()
        if (q.isBlank()) all else all.filter {
            it.name.fold().contains(q) || it.role.fold().contains(q) || data.cemetery(it.cemetery).name.fold().contains(q)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            Spacer(Modifier.height(28.dp))
            ScreenHeader(
                overline = "Katowickie Cmentarze",
                title = category.title,
                subtitle = category.subtitle,
            )
            Spacer(Modifier.height(18.dp))
            SearchField(query, onChange = { query = it }, Modifier.padding(horizontal = 16.dp))
        }
        items(shown, key = { it.id }) { grave ->
            GraveCard(
                grave = grave,
                cemeteryName = data.cemetery(grave.cemetery).name,
                onClick = { onOpen(grave) },
                onShowOnMap = { onShowOnMap(grave) },
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
        if (shown.isEmpty()) item {
            Text(
                "Brak wyników dla „$query”",
                style = MaterialTheme.typography.bodyMedium,
                color = Palette.StoneMuted,
                modifier = Modifier.fillMaxWidth().padding(32.dp),
            )
        }
    }
}

@Composable
private fun SearchField(value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        placeholder = { Text("Szukaj osoby lub cmentarza") },
        leadingIcon = { Icon(Icons.Outlined.Search, null) },
        trailingIcon = {
            if (value.isNotEmpty()) IconButton(onClick = { onChange("") }) { Icon(Icons.Outlined.Close, "Wyczyść") }
        },
        shape = RoundedCornerShape(50),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Palette.CandleSoft,
            unfocusedBorderColor = Palette.Line,
            focusedContainerColor = Palette.Slate,
            unfocusedContainerColor = Palette.Slate,
            cursorColor = Palette.Candle,
            focusedLeadingIconColor = Palette.Candle,
            unfocusedLeadingIconColor = Palette.StoneMuted,
            unfocusedPlaceholderColor = Palette.StoneMuted,
            focusedPlaceholderColor = Palette.StoneMuted,
        ),
    )
}

@Composable
fun GraveCard(
    grave: Grave,
    cemeteryName: String,
    onClick: () -> Unit,
    onShowOnMap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = categoryColor(grave)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .border(1.dp, Palette.Line, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        color = Palette.Slate,
    ) {
        Column {
            Box(Modifier.fillMaxWidth().aspectRatio(16f / 10f)) {
                GravePhoto(grave.mainPhoto, Modifier.fillMaxSize())
                // przyciemnienie dla czytelności podpisu
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.verticalGradient(0.45f to Color.Transparent, 1f to Color(0xE6141416))
                    )
                )
                Column(Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                    Text(
                        grave.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Palette.Stone,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (grave.years.isNotBlank()) {
                        Text(grave.years, style = MaterialTheme.typography.titleSmall, color = accent)
                    }
                }
                if (grave.photos.size > 1) {
                    Chip("${grave.photos.size} zdjęcia", Palette.Stone, Modifier.align(Alignment.TopEnd).padding(12.dp))
                }
            }
            Column(Modifier.padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 6.dp)) {
                if (grave.role.isNotBlank()) {
                    Text(grave.role, style = MaterialTheme.typography.bodyMedium, color = Palette.Stone)
                    Spacer(Modifier.height(8.dp))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    NumberBadge(grave.number, accent, size = 22)
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Outlined.LocationOn, null, tint = Palette.StoneMuted, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        cemeteryName,
                        style = MaterialTheme.typography.bodySmall,
                        color = Palette.StoneMuted,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    TextButton(onClick = onShowOnMap) {
                        Icon(Icons.Outlined.Map, null, modifier = Modifier.size(18.dp), tint = Palette.Candle)
                        Spacer(Modifier.width(6.dp))
                        Text("Mapa", color = Palette.Candle)
                    }
                }
            }
        }
    }
}

/** Porównywanie bez polskich znaków i wielkości liter. */
private fun String.fold(): String =
    Normalizer.normalize(lowercase().replace('ł', 'l'), Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "")
