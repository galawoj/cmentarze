# Katowickie cmentarze

Aplikacja na Androida, która pomaga odnaleźć groby znanych Katowiczan i osób związanych ze Śląskiem.

Aplikacja ma trzy działy:

- **Powstańcy śląscy**: groby uczestników powstań 1919–1921.
- **Zasłużeni**: groby osób zasłużonych dla Katowic i Śląska.
- **Cmentarze**: mapa Google każdego cmentarza z ponumerowanymi pinezkami i legendą. Po dotknięciu pinezki pojawia się zdjęcie grobu, a przycisk **Prowadź** uruchamia nawigację pieszą w Google Maps.

Aplikacja obejmuje 7 cmentarzy i 28 miejsc pochówku. Położenia grobów odczytano z map DXF i dopasowano do prawdziwej mapy z dokładnością około 1–2 m.

---

## 1. Jak pobrać aplikację na telefon

Każda zmiana wysłana na GitHub automatycznie buduje nową wersję aplikacji.

1. Na telefonie otwórz stronę **https://github.com/galawoj/cmentarze/releases/latest**.
2. Pobierz plik **KatowickieCmentarze.apk**.
3. Otwórz pobrany plik. Android zapyta o zgodę na instalację z nieznanego źródła. Zezwól na nią dla przeglądarki.

> Uwaga: dopóki nie skonfigurujesz wspólnego klucza podpisu (punkt 4), przed instalacją nowej wersji trzeba odinstalować poprzednią.

## 2. Klucz Google Maps (wymagany, żeby mapy się wyświetlały)

Bez klucza aplikacja działa: listy, zdjęcia, opisy i przycisk „Prowadź” są dostępne. Pola map pokazują jednak tylko komunikat. Klucz jest bezpłatny, bo mapy w aplikacjach na Androida nie mają limitu opłat.

1. Wejdź na **https://console.cloud.google.com/** i zaloguj się kontem Google.
2. Utwórz nowy projekt (np. „Katowickie Cmentarze”). Google może poprosić o podpięcie karty płatniczej. To wymóg formalny i za samo wyświetlanie map nic nie zapłacisz.
3. W menu wybierz **APIs & Services → Library** i wyszukaj **Maps SDK for Android**. Kliknij **Enable**.
4. Wybierz **APIs & Services → Credentials → Create credentials → API key**. Skopiuj klucz, który zaczyna się od `AIza…`.
5. Zalecane: kliknij klucz i w sekcji **API restrictions** zaznacz tylko **Maps SDK for Android**.
6. Na GitHubie otwórz repozytorium i przejdź do **Settings → Secrets and variables → Actions → New repository secret**:
   - Name: `MAPS_API_KEY`
   - Secret: wklej klucz
7. Wejdź w zakładkę **Actions → Budowanie APK → Run workflow**. Po około 5 minutach w „Releases” pojawi się wersja z działającymi mapami.

## 3. Jak dodać opis albo zdjęcie

Wszystkie dane znajdują się w jednym pliku: [`app/src/main/assets/graves.json`](app/src/main/assets/graves.json). Można go edytować bezpośrednio na stronie GitHuba (ikona ołówka). Każdy grób ma pola:

| pole | znaczenie |
|---|---|
| `name`, `years`, `role` | imię i nazwisko, lata życia, krótki opis („Kompozytor”) |
| `bio` | dłuższy opis |
| `category` | `powstancy` albo `zasluzeni` (decyduje o dziale) |
| `cemetery`, `number` | cmentarz i numer z mapy/legendy |
| `location` | wskazówka, jak dojść („Przy głównej alei, tuż na północ od kaplicy.”) |
| `lat`, `lon` | współrzędne GPS grobu |
| `photos` | lista zdjęć; pierwsze jest zdjęciem głównym |

**Nowe zdjęcie:** zapisz oryginał w folderze `zdjecia/` jako `grob_<nazwa>.jpg` i dopisz go w skrypcie [`tools/process_photos.py`](tools/process_photos.py) razem z kadrem. Skrypt przycina zdjęcie do proporcji 4:3 tak, żeby płyta z imieniem i nazwiskiem była na środku, zmniejsza je i zapisuje w [`app/src/main/assets/photos/`](app/src/main/assets/photos). Polecenie `python tools/process_photos.py --review` tworzy dodatkowo arkusz podglądu wszystkich kadrów. Na koniec dopisz zdjęcie do grobu w `graves.json`, np.:

```json
"photos": [{ "file": "grob_kutz.webp", "caption": "Grób Kazimierza Kutza" }]
```

**Nazwiska, daty i tytuły podajemy wyłącznie według napisów na nagrobkach.**

## 4. Klucz podpisu i Google Play

Dodaj w **Settings → Secrets → Actions** cztery sekrety: `KEYSTORE_BASE64` (plik `.jks` zakodowany w base64), `KEYSTORE_PASSWORD`, `KEY_ALIAS` i `KEY_PASSWORD`. Kolejne wersje będą wtedy podpisywane tym samym kluczem, a GitHub zbuduje też plik `.aab` dla Google Play.

Publikacja w sklepie krok po kroku: [`GOOGLE_PLAY.md`](GOOGLE_PLAY.md).

---

## Dla programistów

- Kotlin, Jetpack Compose (Material 3), Maps Compose, Coil, kotlinx.serialization.
- `minSdk 26`, `targetSdk 35`. Budowanie: `./gradlew assembleDebug`. Klucz map podaje się w `local.properties` jako `MAPS_API_KEY=...` albo w zmiennej środowiskowej.
- Klucz map: na GitHubie sekret `MAPS_API_KEY` (wymagany – bez niego budowanie się zatrzyma); lokalnie plik `keys.properties` (`MAPS_API_KEY=...`), który nie trafia do repozytorium.
- Pliki źródłowe (DXF, Brief, oryginalne zdjęcia w `zdjecia/`) nie trafiają do repozytorium (`.gitignore`). Narzędzie do zdjęć: `tools/process_photos.py`.
- Ikona aplikacji to wektor [`ic_launcher_foreground.xml`](app/src/main/res/drawable/ic_launcher_foreground.xml) na granatowym tle. Generuje go skrypt [`tools/logo/design.py`](tools/logo/design.py); pierwotny szkic autora to `tools/logo/projekt_autora.png`.
