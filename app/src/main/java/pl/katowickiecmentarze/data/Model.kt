package pl.katowickiecmentarze.data

import android.content.Context
import com.google.android.gms.maps.model.LatLng
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class Photo(val file: String, val caption: String = "") {
    val uri: String get() = "file:///android_asset/photos/$file"
}

@Serializable
data class Cemetery(
    val id: String,
    val name: String,
    val fullName: String,
    val address: String,
    val lat: Double,
    val lon: Double,
    val zoom: Float,
    val description: String = "",
) {
    val latLng: LatLng get() = LatLng(lat, lon)
}

@Serializable
data class Grave(
    val id: String,
    val category: String,
    val cemetery: String,
    val number: Int,
    val name: String,
    val years: String = "",
    val role: String = "",
    val bio: String = "",
    val location: String = "",
    val lat: Double,
    val lon: Double,
    val photos: List<Photo> = emptyList(),
) {
    val latLng: LatLng get() = LatLng(lat, lon)
    val isInsurgent: Boolean get() = category == Category.Insurgents.key
    val mainPhoto: Photo? get() = photos.firstOrNull()
}

enum class Category(val key: String, val title: String, val subtitle: String) {
    Insurgents("powstancy", "Powstańcy śląscy", "Miejsca spoczynku uczestników powstań 1919–1921"),
    Notables("zasluzeni", "Zasłużeni", "Groby osób zasłużonych dla Katowic i Śląska");

    companion object {
        fun of(key: String) = entries.first { it.key == key }
    }
}

@Serializable
data class AppData(val cemeteries: List<Cemetery>, val graves: List<Grave>) {
    fun cemetery(id: String) = cemeteries.first { it.id == id }
    fun grave(id: String) = graves.first { it.id == id }
    fun gravesIn(cemeteryId: String) = graves.filter { it.cemetery == cemeteryId }.sortedBy { it.number }
    fun gravesOf(category: Category) = graves.filter { it.category == category.key }
}

object Repository {
    @Volatile private var cached: AppData? = null
    private val json = Json { ignoreUnknownKeys = true }

    fun load(context: Context): AppData = cached ?: synchronized(this) {
        cached ?: context.assets.open("graves.json").bufferedReader(Charsets.UTF_8).use {
            json.decodeFromString(AppData.serializer(), it.readText())
        }.also { cached = it }
    }
}
