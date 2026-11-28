# Katowickie Cmentarze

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

**Nowe zdjęcie:** zapisz je jako `.webp` lub `.jpg` (dłuższy bok ok. 1280 px) w folderze [`app/src/main/assets/photos/`](app/src/main/assets/photos). Następnie dopisz je do grobu, np.:

```json
"photos": [{ "file": "grob_kutz.webp", "caption": "Grób Kazimierza Kutza" }]
```

Skrypt [`tools/process_photos.py`](tools/process_photos.py) automatycznie zmniejsza zdjęcia do właściwego rozmiaru.

## 4. (Opcjonalnie) Wspólny klucz podpisu, żeby aktualizacje instalowały się bez odinstalowywania

Dodaj w **Settings → Secrets → Actions** cztery sekrety: `KEYSTORE_BASE64` (plik `.jks` zakodowany w base64), `KEYSTORE_PASSWORD`, `KEY_ALIAS` i `KEY_PASSWORD`. Kolejne wersje będą wtedy podpisywane tym samym kluczem.

---

## Do weryfikacji: rozbieżności w materiałach

Podczas zestawiania map, Briefu i zdjęć nagrobków wyszły następujące różnice. W aplikacji zastosowano wersję z nagrobka lub ze źródeł.

| Mapa / Brief | Na nagrobku / w źródłach | Zastosowano |
|---|---|---|
| „Stefan Steller” | **Paweł Steller** (1895–1974), grafik | Paweł |
| „Jerzy Polański” | **prof. Kazimierz Polański** (1929–2009) | Kazimierz |
| „Jan »Kawa« Kawalec” | **Jerzy „Kawa” Kawalec** (1954–2003), basista | Jerzy |
| „Bp Henryk Zganiacz” | **ks. prał.** Henryk Zganiacz; w tym grobie spoczywa też **bp Gerard Bernacki** | oba nazwiska |
| Brief: „p.por. Józef Skuła” | tabliczka: **Józef Stuła** (1905–1970) | Stuła |
| Brief: „kpt. Józef Oszek” | DXF i źródła: **kpt. mar. Robert Oszek** | Robert |

Brakuje jeszcze opisów dla **Nepomucena Wielebskiego** i **ppor. pil. Piotra Błahuta** (Panewniki). Nie udało się ich potwierdzić w źródłach.

Groby bez zdjęć, w których wyświetla się „Zdjęcie wkrótce”: Górecki, Ligoń, Kutz, Kawalec, Cybulski, Duda-Gracz, grób zbiorowy w Janowie, Oszek, Gawrych, Mastalerz, Krawczyk, Wielebski, Błahut i Szabelski.

## Dla programistów

- Kotlin, Jetpack Compose (Material 3), Maps Compose, Coil, kotlinx.serialization.
- `minSdk 26`, `targetSdk 35`. Budowanie: `./gradlew assembleDebug`. Klucz map podaje się w `local.properties` jako `MAPS_API_KEY=...` albo w zmiennej środowiskowej.
- Klucz map jest w `keys.properties` (sekret `MAPS_API_KEY` w GitHub Actions ma pierwszeństwo).
- Pliki źródłowe (DXF, Brief, oryginalne zdjęcia) nie trafiają do repozytorium (`.gitignore`). Narzędzie do zdjęć: `tools/process_photos.py`.
