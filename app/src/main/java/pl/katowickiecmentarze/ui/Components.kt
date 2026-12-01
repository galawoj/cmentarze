package pl.katowickiecmentarze.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import pl.katowickiecmentarze.data.Grave
import pl.katowickiecmentarze.data.Photo
import pl.katowickiecmentarze.ui.theme.Palette

/** Zdjęcie grobu albo – gdy go jeszcze nie ma – kamienna plansza ze zniczem. */
@Composable
fun GravePhoto(photo: Photo?, modifier: Modifier = Modifier, contentScale: ContentScale = ContentScale.Crop) {
    if (photo == null) {
        PhotoPlaceholder(modifier)
    } else if (LocalInspectionMode.current) {
        // podgląd w Android Studio / testy zrzutów ekranu: wczytanie synchroniczne
        val ctx = LocalContext.current
        val bmp = remember(photo.file) {
            ctx.assets.open("photos/${photo.file}").use { android.graphics.BitmapFactory.decodeStream(it) }.asImageBitmap()
        }
        androidx.compose.foundation.Image(bmp, photo.caption, modifier, contentScale = contentScale)
    } else {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current).data(photo.uri).crossfade(250).build(),
            contentDescription = photo.caption,
            contentScale = contentScale,
            modifier = modifier.background(Palette.SlateRaised),
        )
    }
}

@Composable
fun PhotoPlaceholder(modifier: Modifier = Modifier, compact: Boolean = false) {
    Box(
        modifier
            .background(Brush.verticalGradient(listOf(Color(0xFF26262B), Color(0xFF1A1A1D)))),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Candle(Modifier.size(if (compact) 28.dp else 44.dp))
            if (!compact) {
                Spacer(Modifier.height(10.dp))
                Text(
                    "Zdjęcie wkrótce",
                    style = MaterialTheme.typography.labelMedium,
                    color = Palette.StoneMuted.copy(alpha = 0.7f),
                )
            }
        }
    }
}

/** Prosty znicz rysowany wektorowo. */
@Composable
fun Candle(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width; val h = size.height
        drawCircle(Palette.Candle.copy(alpha = 0.12f), radius = w * 0.42f, center = Offset(w / 2, h * 0.26f))
        val flame = Path().apply {
            moveTo(w * 0.5f, h * 0.02f)
            cubicTo(w * 0.62f, h * 0.18f, w * 0.68f, h * 0.27f, w * 0.66f, h * 0.36f)
            cubicTo(w * 0.64f, h * 0.44f, w * 0.36f, h * 0.44f, w * 0.34f, h * 0.36f)
            cubicTo(w * 0.32f, h * 0.27f, w * 0.38f, h * 0.18f, w * 0.5f, h * 0.02f)
            close()
        }
        drawPath(flame, Palette.Candle)
        drawRect(Palette.StoneMuted, topLeft = Offset(w * 0.3f, h * 0.47f), size = androidx.compose.ui.geometry.Size(w * 0.4f, h * 0.06f))
        drawRect(Color(0xFF6F6B65), topLeft = Offset(w * 0.33f, h * 0.53f), size = androidx.compose.ui.geometry.Size(w * 0.34f, h * 0.45f))
    }
}

/** Cienka linia z krzyżykiem pośrodku. */
@Composable
fun Ornament(modifier: Modifier = Modifier, color: Color = Palette.CandleSoft) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f).height(1.dp).background(Brush.horizontalGradient(listOf(Color.Transparent, color))))
        Canvas(Modifier.padding(horizontal = 10.dp).size(width = 9.dp, height = 13.dp)) {
            val s = 1.4.dp.toPx()
            drawRect(color, topLeft = Offset(size.width / 2 - s / 2, 0f), size = androidx.compose.ui.geometry.Size(s, size.height))
            drawRect(color, topLeft = Offset(0f, size.height * 0.3f - s / 2), size = androidx.compose.ui.geometry.Size(size.width, s))
        }
        Box(Modifier.weight(1f).height(1.dp).background(Brush.horizontalGradient(listOf(color, Color.Transparent))))
    }
}

/** Nagłówek ekranu sekcji. */
@Composable
fun ScreenHeader(overline: String, title: String, subtitle: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(overline.uppercase(), style = MaterialTheme.typography.labelMedium, color = Palette.CandleSoft)
        Spacer(Modifier.height(6.dp))
        Text(title, style = MaterialTheme.typography.displaySmall, color = Palette.Stone, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Palette.StoneMuted, textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        Ornament(Modifier.width(220.dp))
    }
}

fun categoryColor(grave: Grave): Color = if (grave.isInsurgent) Palette.Insurgent else Palette.Candle

/** Okrągły numer – używany w legendzie i na znacznikach mapy. */
@Composable
fun NumberBadge(number: Int, color: Color, modifier: Modifier = Modifier, selected: Boolean = false, size: Int = 30) {
    Box(
        modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(if (selected) color else Palette.Graphite)
            .border(2.dp, color, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            number.toString(),
            color = if (selected) Palette.Graphite else Palette.Stone,
            fontWeight = FontWeight.Bold,
            fontSize = (size * 0.43f).sp,
        )
    }
}

/** Znacznik na mapie: numer w kółku z „ogonkiem”. */
@Composable
fun MapPin(number: Int, color: Color, selected: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        NumberBadge(number, color, selected = selected, size = if (selected) 38 else 32)
        Canvas(Modifier.size(width = 10.dp, height = 7.dp)) {
            val p = Path().apply { moveTo(0f, 0f); lineTo(size.width, 0f); lineTo(size.width / 2, size.height); close() }
            drawPath(p, color)
        }
    }
}

@Composable
fun Chip(text: String, color: Color, modifier: Modifier = Modifier) {
    Text(
        text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = color,
        modifier = modifier
            .border(1.dp, color.copy(alpha = 0.6f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

@Composable
fun InfoBanner(text: String, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xE6242428))
            .border(1.dp, Palette.Line, RoundedCornerShape(12.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Candle(Modifier.size(18.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = Palette.StoneMuted)
    }
}

const val AUTHOR_NAME = "Wojciech Galas"
const val AUTHOR_EMAIL = "galawoj@gmail.com"
const val AUTHOR_INSTAGRAM = "galaswojciech"
const val PRIVACY_POLICY_URL = "https://gist.github.com/galawoj/e4a2b305fcd404bd9642abbc493064c3"

/** Dyskretna stopka z informacją o autorze – na samym dole listy cmentarzy. */
@Composable
fun AboutFooter(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Column(
        modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Ornament(Modifier.width(140.dp), color = Palette.Line)
        Spacer(Modifier.height(14.dp))
        Text(
            "Katowickie cmentarze · wersja ${pl.katowickiecmentarze.BuildConfig.VERSION_NAME}",
            style = MaterialTheme.typography.labelSmall,
            color = Palette.StoneMuted.copy(alpha = 0.7f),
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "Autor: $AUTHOR_NAME",
            style = MaterialTheme.typography.bodySmall,
            color = Palette.StoneMuted,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            FooterLink(AUTHOR_EMAIL, onClick = { writeToAuthor(context) }) {
                Icon(Icons.Outlined.MailOutline, contentDescription = "E-mail", tint = Palette.CandleSoft, modifier = Modifier.size(14.dp))
            }
            Spacer(Modifier.width(6.dp))
            FooterLink("@$AUTHOR_INSTAGRAM", onClick = { openInstagram(context) }) {
                InstagramGlyph(Palette.CandleSoft, Modifier.size(14.dp))
            }
        }
        Text(
            "Polityka prywatności",
            style = MaterialTheme.typography.labelSmall,
            color = Palette.StoneMuted.copy(alpha = 0.7f),
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .clickable { openUrl(context, PRIVACY_POLICY_URL) }
                .padding(horizontal = 6.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun FooterLink(text: String, onClick: () -> Unit, icon: @Composable () -> Unit) {
    Row(
        Modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        icon()
        Spacer(Modifier.width(5.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = Palette.CandleSoft)
    }
}

/** Znak Instagrama w oficjalnych proporcjach (siatka 24×24), jednokolorowy – link do profilu autora. */
@Composable
fun InstagramGlyph(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val u = size.minDimension / 24f
        fun rr(a: Float, b: Float, r: Float) = androidx.compose.ui.geometry.RoundRect(
            a * u, a * u, b * u, b * u, androidx.compose.ui.geometry.CornerRadius(r * u),
        )
        fun oval(cx: Float, cy: Float, r: Float) =
            androidx.compose.ui.geometry.Rect(Offset(cx * u, cy * u), r * u)
        val glyph = Path().apply {
            fillType = androidx.compose.ui.graphics.PathFillType.EvenOdd
            addRoundRect(rr(0.9f, 23.1f, 6.4f))     // ramka
            addRoundRect(rr(3.05f, 20.95f, 4.4f))
            addOval(oval(12f, 12f, 6.15f))           // obiektyw
            addOval(oval(12f, 12f, 4.0f))
            addOval(oval(18.4f, 5.6f, 1.44f))        // kropka
        }
        drawPath(glyph, color)
    }
}

/** Otwiera profil autora na Instagramie (aplikacja Instagram albo przeglądarka). */
fun openInstagram(context: Context) = openUrl(context, "https://www.instagram.com/$AUTHOR_INSTAGRAM/")

/** Otwiera adres w przeglądarce (albo w aplikacji, która go obsługuje). */
fun openUrl(context: Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (e: ActivityNotFoundException) {
        // brak przeglądarki – nic nie robimy
    }
}

/** Otwiera aplikację pocztową z wiadomością do autora. */
fun writeToAuthor(context: Context) {
    val mail = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$AUTHOR_EMAIL"))
        .putExtra(Intent.EXTRA_SUBJECT, "Katowickie cmentarze")
    try {
        context.startActivity(mail)
    } catch (e: ActivityNotFoundException) {
        // brak aplikacji pocztowej – nic nie robimy, adres i tak jest widoczny
    }
}

/** Otwiera nawigację pieszą do grobu w Google Maps (działa także bez klucza API). */
fun openNavigation(context: Context, grave: Grave) {
    val gmm = Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q=${grave.lat},${grave.lon}&mode=w"))
        .setPackage("com.google.android.apps.maps")
    try {
        context.startActivity(gmm)
    } catch (e: ActivityNotFoundException) {
        val web = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=${grave.lat},${grave.lon}&travelmode=walking")
        context.startActivity(Intent(Intent.ACTION_VIEW, web))
    }
}
