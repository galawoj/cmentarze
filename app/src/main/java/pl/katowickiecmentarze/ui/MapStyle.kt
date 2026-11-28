package pl.katowickiecmentarze.ui

import com.google.android.gms.maps.model.MapStyleOptions

/** Stonowany, grafitowy styl mapy Google dopasowany do kolorystyki aplikacji. */
val FuneralMapStyle = MapStyleOptions(
    """
    [
      {"elementType":"geometry","stylers":[{"color":"#242427"}]},
      {"elementType":"labels.icon","stylers":[{"saturation":-100},{"lightness":-20}]},
      {"elementType":"labels.text.fill","stylers":[{"color":"#a8a39a"}]},
      {"elementType":"labels.text.stroke","stylers":[{"color":"#1c1c1f"}]},
      {"featureType":"administrative","elementType":"geometry","stylers":[{"color":"#3a3a3f"}]},
      {"featureType":"landscape.man_made","elementType":"geometry","stylers":[{"color":"#2a2a2e"}]},
      {"featureType":"poi","elementType":"geometry","stylers":[{"color":"#29292d"}]},
      {"featureType":"poi.business","stylers":[{"visibility":"off"}]},
      {"featureType":"poi.park","elementType":"geometry","stylers":[{"color":"#26302a"}]},
      {"featureType":"poi.place_of_worship","elementType":"labels.text.fill","stylers":[{"color":"#c9a96e"}]},
      {"featureType":"road","elementType":"geometry","stylers":[{"color":"#3b3b40"}]},
      {"featureType":"road","elementType":"geometry.stroke","stylers":[{"color":"#2a2a2e"}]},
      {"featureType":"road.highway","elementType":"geometry","stylers":[{"color":"#4a4740"}]},
      {"featureType":"road","elementType":"labels.text.fill","stylers":[{"color":"#8f8a82"}]},
      {"featureType":"transit","elementType":"geometry","stylers":[{"color":"#303034"}]},
      {"featureType":"water","elementType":"geometry","stylers":[{"color":"#1b252c"}]},
      {"featureType":"water","elementType":"labels.text.fill","stylers":[{"color":"#5d6a73"}]}
    ]
    """.trimIndent()
)
