# Jak opublikować aplikację w Google Play – krok po kroku

Wszystko, co trzeba wpisać lub wgrać, jest w folderze [`sklep/`](sklep/):

| plik | do czego |
|---|---|
| [`sklep/opis.md`](sklep/opis.md) | nazwa, krótki i pełny opis, kategoria |
| [`sklep/ikona_512.png`](sklep/ikona_512.png) | ikona w sklepie |
| [`sklep/grafika_1024x500.png`](sklep/grafika_1024x500.png) | grafika promocyjna (baner) |
| [`sklep/polityka-prywatnosci.md`](sklep/polityka-prywatnosci.md) | polityka prywatności |

Aplikacja jest już przystosowana do wymagań Google na 2026 r. (Android 16, API 36). Google Play nie przyjmuje plików `.apk`, tylko pliki **`.aab`**. GitHub buduje taki plik automatycznie, gdy ustawisz klucz podpisu (krok 1).

> **Ważne – ile to trwa:** konta prywatne założone po 13.11.2023 muszą najpierw przeprowadzić **test zamknięty: co najmniej 12 testerów przez 14 dni bez przerwy**. Dopiero potem Google pozwala opublikować aplikację dla wszystkich. Licz więc minimum 3–4 tygodnie od pierwszego wgrania.

---

## Krok 1. Klucz podpisu (jednorazowo)

Każda wersja aplikacji wysyłana do Google musi być podpisana tym samym **kluczem przesyłania**. Klucz to plik `keystore/release.jks` i hasło w pliku `local.properties`. Oba są tylko na Twoim komputerze i nie trafiają do repozytorium.

1. **Zrób kopię zapasową** folderu `keystore/` i pliku `local.properties`, np. na pendrive albo na prywatny Dysk Google. Jeśli je zgubisz, Google pozwala zgłosić nowy klucz, ale trwa to kilka dni.
2. Na GitHubie wejdź w repozytorium → **Settings → Secrets and variables → Actions → New repository secret** i dodaj cztery sekrety:

   | Name | Secret (co wkleić) |
   |---|---|
   | `KEYSTORE_BASE64` | cała zawartość pliku `keystore/KEYSTORE_BASE64.txt` |
   | `KEYSTORE_PASSWORD` | hasło z pliku `local.properties` (linia `KEYSTORE_PASSWORD=`) |
   | `KEY_ALIAS` | `cmentarze` |
   | `KEY_PASSWORD` | to samo hasło co wyżej |

3. Wejdź w **Actions → Budowanie APK → Run workflow**. Po około 5 minutach w **Releases** (wydanie „najnowsza”) pojawi się obok `.apk` także plik **`KatowickieCmentarze-GooglePlay.aab`**. To ten plik wgrywasz do Google Play.

> Od tej chwili plik `.apk` z GitHuba też będzie podpisany nowym kluczem. Na telefonie trzeba **raz** odinstalować starą wersję, potem aktualizacje będą się instalować normalnie.

## Krok 2. Polityka prywatności (link publiczny)

Google wymaga linku do polityki prywatności. Repozytorium jest prywatne, więc trzeba ją wystawić osobno. Najprościej:

1. Wejdź na **https://gist.github.com** (zalogowany na GitHub).
2. W polu nazwy pliku wpisz `polityka-prywatnosci.md`, a w treść wklej całą zawartość pliku [`sklep/polityka-prywatnosci.md`](sklep/polityka-prywatnosci.md).
3. Kliknij strzałkę obok przycisku i wybierz **Create public gist**.
4. Skopiuj adres strony z paska przeglądarki. To jest link do polityki prywatności.

## Krok 3. Utworzenie aplikacji w Play Console

Gdy Google zweryfikuje Twoje dokumenty, wejdź na **https://play.google.com/console** → **Utwórz aplikację**:

- Nazwa aplikacji: `Katowickie cmentarze`
- Język domyślny: **polski – pl-PL**
- Aplikacja czy gra: **Aplikacja**
- Bezpłatna czy płatna: **Bezpłatna** (tego nie da się później zmienić na płatną)
- Zaznacz obie deklaracje → **Utwórz aplikację**

## Krok 4. „Skonfiguruj aplikację” – formularze

Na panelu aplikacji jest lista zadań. Odpowiedzi:

| zadanie | odpowiedź |
|---|---|
| **Polityka prywatności** | https://gist.github.com/galawoj/e4a2b305fcd404bd9642abbc493064c3 (link jest też w stopce aplikacji) |
| **Dostęp do aplikacji** | „Wszystkie funkcje są dostępne bez specjalnych uprawnień” |
| **Reklamy** | „Nie, aplikacja nie zawiera reklam” |
| **Ocena treści** | e-mail: galawoj@gmail.com; kategoria: **„Wszystkie inne typy aplikacji”**; na wszystkie pytania (przemoc, seks, hazard, wulgaryzmy, treści generowane przez użytkowników, udostępnianie lokalizacji innym użytkownikom, zakupy cyfrowe) odpowiedz **Nie** |
| **Grupa docelowa** | zaznacz **13–15, 16–17 i 18+** (nie zaznaczaj grup poniżej 13 lat – wtedy obowiązują dodatkowe zasady dla dzieci); „czy może przyciągać dzieci” → **Nie** |
| **Aplikacje z wiadomościami** | **Nie** |
| **Aplikacje rządowe** | **Nie** |
| **Funkcje finansowe** | „Moja aplikacja nie ma żadnych funkcji finansowych” |
| **Aplikacje zdrowotne** | nic nie zaznaczaj |
| **Bezpieczeństwo danych** | patrz niżej |

### Bezpieczeństwo danych

Autor nic nie zbiera, ale biblioteka Map Google wysyła do Google dane techniczne. Google każe je zadeklarować.

1. Czy aplikacja zbiera lub udostępnia dane? → **Tak**
2. Czy dane są szyfrowane podczas przesyłania? → **Tak**
3. Czy użytkownicy mogą poprosić o usunięcie danych? → **Nie** (nie ma kont)
4. Rodzaje danych – zaznacz:
   - **Lokalizacja → Przybliżona lokalizacja** i **Dokładna lokalizacja**
   - **Informacje o aplikacji i jej wydajności → Logi awarii** i **Diagnostyka**
   - **Identyfikatory urządzenia lub inne**
   - **Aktywność w aplikacji → Interakcje z aplikacją**
5. Dla każdego z tych typów:
   - Zbierane: **tak**. Udostępniane: **nie**.
   - Przetwarzane tymczasowo (efemerycznie): **tak** dla lokalizacji, **nie** dla pozostałych.
   - Wymagane czy opcjonalne: lokalizacja → **opcjonalne** (użytkownik może odmówić), pozostałe → **wymagane**.
   - Cel: lokalizacja → **Funkcje aplikacji**; pozostałe → **Analityka**.

## Krok 5. Strona w sklepie

**Rozwój → Strona w Google Play → Główna strona aplikacji w sklepie**: przepisz teksty z [`sklep/opis.md`](sklep/opis.md), wgraj ikonę i grafikę promocyjną.

**Zrzuty ekranu (min. 2, najlepiej 4–6):** zrób je na telefonie (zwykle przycisk zasilania + ciszej) z ekranów:
1. lista cmentarzy z mapą przeglądową,
2. mapa cmentarza z pinezkami,
3. karta grobu po dotknięciu pinezki (ze zdjęciem i przyciskiem „Prowadź”),
4. ekran szczegółów grobu (np. Kilar albo Górecki),
5. lista „Powstańcy śląscy”.

Zrzuty wgrywasz w sekcji **Zrzuty ekranu telefonu**.

**Ustawienia sklepu** (w tym samym menu): kategoria **Podróże i informacje lokalne**, e-mail kontaktowy galawoj@gmail.com.

## Krok 6. Test zamknięty: 12 testerów przez 14 dni

1. **Testowanie → Test zamknięty → Utwórz ścieżkę** (albo użyj gotowej „Closed testing – Alpha”).
2. **Testerzy:** utwórz listę e-maili i wpisz co najmniej **12 adresów Gmail** (rodzina, znajomi; najlepiej 15–20 na zapas). Muszą mieć telefony z Androidem.
3. **Kraje:** wybierz **Polska**.
4. **Utwórz wersję** → wgraj plik `KatowickieCmentarze-GooglePlay.aab` z GitHuba (krok 1).
   - Za pierwszym razem Google zapyta o **podpisywanie aplikacji przez Google Play**. Zaakceptuj domyślną opcję: Google przechowuje ostateczny klucz, a Ty tylko klucz przesyłania.
   - Informacje o wersji: np. „Pierwsza wersja testowa”.
5. **Sprawdź wersję → Rozpocznij wdrażanie**. Google sprawdza pierwszą wersję zwykle od kilku godzin do kilku dni.
6. Po akceptacji skopiuj **link dla testerów** (zakładka Testerzy) i wyślij go wszystkim. Każdy musi otworzyć link, kliknąć **„Zostań testerem”** i zainstalować aplikację ze sklepu.
7. Testerzy **nie mogą zrezygnować przez 14 dni**. Poproś ich, żeby od czasu do czasu otworzyli aplikację. Google patrzy też na to, czy aplikacja jest używana.

## Krok 7. Wniosek o dostęp do wersji produkcyjnej

Po 14 dniach na panelu pojawi się przycisk **„Poproś o dostęp do wersji produkcyjnej”**. Google zada kilka pytań. Odpowiadaj zwyczajnie i konkretnie, np.:

- jak znalazłeś testerów → rodzina i znajomi;
- co poprawiłeś po testach → np. zdjęcia, opisy, drobne poprawki;
- dla kogo jest aplikacja → mieszkańcy Katowic, osoby odwiedzające groby, pasjonaci historii Śląska;
- dlaczego jest gotowa → przetestowana na kilkunastu telefonach.

Odpowiedź przychodzi e-mailem, zwykle w ciągu 7 dni.

## Krok 8. Publikacja

**Produkcja → Utwórz wersję** → wybierz z biblioteki ten sam plik `.aab` (albo nowszy) → **Rozpocznij wdrażanie w wersji produkcyjnej**. Po sprawdzeniu przez Google aplikacja pojawi się w sklepie.

---

## Jak zaktualizować aplikację (nowa wersja)

**1. Pobierz nowy plik z GitHuba**
- Po wysłaniu zmian na GitHub odczekaj około 5 minut.
- Otwórz **https://github.com/galawoj/cmentarze/releases/latest**. W tytule powinien być nowy numer, np. „wersja 23”.
- Pobierz plik **`KatowickieCmentarze-GooglePlay.aab`**.

**2. Utwórz nową wersję w Play Console**
- Wejdź na **https://play.google.com/console** i wybierz aplikację „Katowickie cmentarze”.
- Z lewego menu wybierz ścieżkę:
  - teraz, w czasie testów: **Testowanie i publikowanie → Testowanie → Test zamknięty → Zarządzaj ścieżką** (Alpha);
  - po publikacji dla wszystkich: **Testowanie i publikowanie → Produkcja**.
- Kliknij **Utwórz nową wersję**.

**3. Wgraj plik**
- Przeciągnij pobrany plik `.aab` do pola **App bundle** albo kliknij **Prześlij**.
- Poprzednią wersję w sekcji **„Nieuwzględnione”** zostaw. **Nie klikaj „Uwzględnij”.** Nowa wersja ją zastępuje.
- Jeśli pojawi się błąd **„Kod wersji … jest już w użyciu”**, ten plik był już wgrany. Pobierz najnowszy z GitHuba albo kliknij **Dodaj z biblioteki** i wybierz najwyższy numer.

**4. Opisz zmiany**
- **Nazwa wersji:** zostaw podpowiedź, np. `23 (1.0.23)`.
- **Informacje o wersji:** wpisz krótko, co się zmieniło. Znaczniki `<pl-PL>` i `</pl-PL>` zostaw:
  ```
  <pl-PL>
  Nowe zdjęcia grobów. Drobne poprawki.
  </pl-PL>
  ```

**5. Opublikuj**
- Kliknij **Dalej**.
- Ostrzeżenie o **„symbolach na potrzeby debugowania”** zignoruj. Dotyczy gotowych bibliotek i nie blokuje publikacji.
- Kliknij **Zapisz i opublikuj** (albo **Rozpocznij wdrażanie**).
- Wejdź w **Przegląd publikowanych zmian** (w menu po lewej). Jeśli są tam zmiany do wysłania, kliknij **Wyślij zmiany do sprawdzenia**.

**6. Poczekaj**
- Google sprawdza każdą wersję. Zwykle trwa to od kilku godzin do 1–2 dni, a status widać w **Przeglądzie publikowanych zmian**.
- Po zatwierdzeniu telefony same zainstalują aktualizację, zwykle w ciągu doby (najczęściej w nocy, na Wi-Fi). Nie wyświetlą przy tym powiadomienia.
- Żeby zaktualizować od razu: **Sklep Play → Twoje zdjęcie (prawy górny róg) → Zarządzaj aplikacjami i urządzeniem → Dostępne aktualizacje → Aktualizuj**.
- Numer zainstalowanej wersji widać w stopce aplikacji, np. „1.0.23”.

## Dobrze wiedzieć

- **Mapy Google:** klucz Map jest ograniczony tylko do „Maps SDK for Android”, więc w wersji ze sklepu mapy będą działać bez zmian. Jeśli kiedyś dodasz w Google Cloud ograniczenie „Aplikacje na Androida”, wpisz tam nazwę pakietu `pl.katowickiecmentarze` i odcisk **SHA-1** z Play Console (**Testowanie i publikowanie → Integralność aplikacji → Podpisywanie aplikacji**). Inaczej mapy przestaną się wyświetlać.
- **Wersja ze sklepu i wersja z GitHuba** są podpisane różnymi kluczami. Na jednym telefonie nie da się zaktualizować jednej drugą. Przed instalacją ze sklepu odinstaluj wersję z GitHuba.
- Nazwa pakietu `pl.katowickiecmentarze` jest stała. Po pierwszym wgraniu nie da się jej zmienić.
