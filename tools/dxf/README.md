# Odczyt lokalizacji grobów z plików DXF

1. `python 1_wyciagnij_mapy_z_dxf.py "mapa cmentarzy.dxf" <katalog_roboczy>` – wyciąga osadzone (OLE) mapki do `<katalog_roboczy>/ole_cm/`.
2. `python 2_georeferencja_osm.py "mapa cmentarzy.dxf" <katalog_roboczy>` – dopasowuje każdą mapkę do kafelków OpenStreetMap
   (template matching w wielu skalach), przelicza okręgi-znaczniki z DXF na współrzędne GPS i zapisuje `georef.json`
   oraz obrazy kontrolne `geo<N>.png` (mapka nałożona na OSM) do weryfikacji wzrokowej.

Wymagania: `pip install ezdxf opencv-python-headless pillow numpy`.
