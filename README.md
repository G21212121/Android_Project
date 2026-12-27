# BoulderingApp

Aplikacja mobilna na Androida do rejestrowania treningów wspinaczkowych, zarządzania planami treningowymi, śledzenia progresu oraz analizy wyników — zbudowana w **Kotlinie** i **Jetpack Compose** zgodnie z architekturą **MVVM + Clean Architecture**.

---

## Główne funkcjonalności

- **Ekran główny (`Home`)**
  - Szybkie przejście do aktywnego treningu (`Go to workout`) lub uruchomienie nowej sesji (`Start your workout`).
  - Licznik serii tygodni (**Weeks Streak**) oraz interaktywny kalendarz treningów prezentujący najwyższy osiągnięty stopień w danym dniu.
- **Aktywny trening (`Current Training`)**
  - Timer czasu trwania sesji w czasie rzeczywistym.
  - Obsługa trzech rodzajów sekcji: **Bouldering**, **Ćwiczenia siłowe / rozgrzewka (`Exercise`)** oraz **Chwytotablica (`Hangboard`)**.
  - Zwijane i rozwijane karty wpisów z szybką edycją parametrów, serii, powtórzeń, czasu i obciążenia.
  - Interaktywny wybór ręki oraz palców na schemacie dłoni (`HandFingerPicker`), rodzaju chwytu, szerokości krawądki (mm) i kąta nachylenia.
  - Kołowy selektor stopni w skali Fontainebleau (`?`, `1`–`9A`) oraz licznik prób i typ przejścia (`Flash`, `Top`, `Attempt`).
  - System tagów dla tras boulderowych — predefiniowane kategorie (`Attempt`, `Type`, `Style`, `Holds`) oraz własne tagi użytkownika (`Custom`).
  - Przypinanie notatek (przenoszonych do szablonów planów) oraz dołączanie zdjęć i wideo z aparatu lub galerii.
  - Ekran podsumowania sesji (`FinishTrainingDialog`) z automatycznie liczonymi statystykami (`TrainingSummary`).
- **Plany treningowe (`Plans`)**
  - Tworzenie, edycja i usuwanie szablonów planów treningowych (np. `Plan A`) oraz uruchamianie nowej sesji na ich podstawie.
  - Zachowywanie przypiętych notatek przy tworzeniu sesji z planu oraz zapisywanie struktury ukończonego treningu jako nowego szablonu.
- **Historia treningów (`History Trainings`)**
  - Przegląd zakończonych sesji treningowych wraz z datami, czasem trwania oraz szczegółami sekcji i przejść.
- **Profil i statystyki (`Profile`)**
  - Edycja nazwy użytkownika oraz avatara, zmiana adresu e-mail i hasła.
  - Badge z najwyższym stopniem, statystyki `Top` / `Flash` filtrowane według okresu (`Total`, `Last week`, `Last month`, `Last year`).
  - Przewijana **Grade Pyramid** obejmująca pełny zakres stopni `1`–`9A` (domyślnie wyśrodkowana na `4C`–`6B+`).
  - Kalendarz aktywności współdzielony z ekranem głównym.
- **Uwierzytelnianie i konto (`Auth`)**
  - Ekrany startowy, logowania, rejestracji, odzyskiwania i resetu hasła z walidacją formularzy oraz banerami potwierdzenia akcji.
- **Motywy i animowane tło (`Settings`)**
  - Przełączanie motywu **ciemnego / jasnego** (`BoulderingAppTheme`).
  - Animowane tło renderowane przez shader **AGSL (`groovy_waves.agsl`)** na Androidzie 13+ (API 33+) oraz odpowiadający mu 1:1 shader **OpenGL ES 2.0 / GLSL (`groovy_waves_gl.frag` na `TextureView`)** na Androidzie 8.0–12 (API 26–32), z regulacją liczby klatek (`Off`, `30 FPS`, `60 FPS`, `120 FPS`) oraz automatycznym zatrzymywaniem na nieaktywnych ekranach i w trakcie aktywnego treningu.

---

## Architektura

Projekt korzysta z podziału na warstwy **UI / Domain / Data** oraz wzorca **MVVM** z wstrzykiwaniem zależności (**Hilt**):

```mermaid
flowchart LR
    UI["UI (Jetpack Compose)"] --> VM["ViewModel (StateFlow)"]
    VM --> REPO["Domain (Interfejsy Repository i modele)"]
    REPO --> LOCAL["Lokalna baza SQLite (Room)"]
    REPO --> REMOTE["Backend REST API (Retrofit / OkHttp)"]
    REMOTE --> ANALYSIS["Moduł analizy treningów"]
```

### Struktura pakietów (`app/src/main/java/com/boulderingapp`)

```text
com.boulderingapp
├── BoulderingApp.kt          # Klasa aplikacji (Hilt)
├── MainActivity.kt           # Punkt wejścia i główny layout z dolną nawigacją
├── data/
│   ├── local/
│   │   ├── dao/              # Interfejsy DAO dla SQLite (Room)
│   │   └── entity/           # Encje tabel bazy SQLite
│   ├── remote/
│   │   └── dto/              # Modele DTO odpowiedzi z REST API i analizy backendowej
│   └── repository/           # Implementacje repozytoriów (synchronizacja lokalna + zdalna)
├── di/
│   └── RepositoryModule.kt   # Wiązania zależności Hilt
├── domain/
│   ├── model/                # Modele domenowe (TrainingSession, TrainingPlan, ClimbGrade, BoulderRoute, Hangboard...)
│   └── repository/           # Kontrakty repozytoriów (Auth, Home, Profile, Training, TrainingPlan)
├── navigation/
│   ├── NavGraph.kt
│   └── Screen.kt             # Trasy ekranów aplikacji
├── ui/
│   ├── components/           # Wspólne komponenty (AppBackground, GroovyWavesGlView, AppBottomNavBar, WorkoutCalendar...)
│   ├── screens/
│   │   ├── auth/             # Starting, Login, Register, ForgotPassword, ResetPassword
│   │   ├── home/             # Ekran główny
│   │   ├── profile/          # Profil, edycja profilu, ustawienia, zmiana e-maila i hasła
│   │   └── training/
│   │       ├── current/      # Aktywny trening
│   │       ├── history/      # Historia treningów
│   │       ├── plans/        # Plany i start treningu
│   │       └── shared/       # Wspólne karty, komponenty, dialogi i mutacje stanu
│   └── theme/                # Kolory, typografia i konfiguracja motywu
└── utils/
    └── ValidationUtils.kt    # Walidacja danych logowania, rejestracji i zmiany e-maila/hasła
```

---

## Baza danych (SQLite) i backend

### Lokalna baza danych — SQLite (Room)

Po stronie urządzenia dane zapisywane są w lokalnej bazie **SQLite** zarządzanej przez bibliotekę **Room** (`2.6.1`), co zapewnia szybki dostęp do danych i działanie w trybie **offline-first**:

- sesje treningowe (aktywne i zakończone) wraz z czasem trwania i sekcjami,
- szablony planów treningowych (`TrainingPlan`) oraz przypięte notatki,
- drogi boulderowe (`BoulderRoute`), stopnie, typy przejść, próby, tagi (`storageKey`) i odniesienia do multimediów,
- ćwiczenia siłowe oraz na chwytotablicy (`Exercise`, `HangboardExercise`) wraz z seriami,
- dane profilu użytkownika oraz indeks dat treningów do kalendarza i serii tygodni.

### Backend REST API i analiza treningów

Komunikacja ze zdalnym backendem realizowana jest poprzez **Retrofit (`2.11.0`)** i **OkHttp (`4.12.0`)**. Backend odpowiada za:

- uwierzytelnianie i zarządzanie kontem użytkownika (logowanie, rejestracja, reset hasła, zmiana e-maila i hasła),
- przechowywanie oraz synchronizację danych treningowych, planów i profilu między urządzeniami,
- **analizę treningów**, obejmującą m.in.:
  - agregację statystyk okresowych (`Total`, `Last week`, `Last month`, `Last year`),
  - wyznaczanie rozkładu stopni dla **Grade Pyramid** oraz najwyższego i średniego poziomu (np. średnia z top 8 przejść),
  - analizę skuteczności przejść (`Flash` vs `Top`, liczba prób na drogę),
  - podsumowania objętości treningowej (serie, powtórzenia, tonaż w kg, łączny czas ćwiczeń i zwisów na chwytotablicy),
  - śledzenie regularności treningowej i serii tygodni (**Weeks Streak**).

---

## Stack technologiczny

| Warstwa | Technologia |
| --- | --- |
| Język | Kotlin `2.0.21` (JVM 17) |
| UI | Jetpack Compose (BOM `2024.11.00`), Material 3, Material Icons Extended |
| Nawigacja | Navigation Compose `2.8.4` |
| Architektura / stan | MVVM, Clean Architecture, Kotlin Coroutines `1.9.0`, `StateFlow` |
| DI | Hilt `2.52` + KSP `2.0.21-1.0.27` |
| Lokalna baza danych | SQLite (Room `2.6.1`: runtime, ktx, compiler) |
| Sieć / API | Retrofit `2.11.0`, Gson Converter, OkHttp `4.12.0` + Logging Interceptor |
| Serializacja | `kotlinx-serialization-json` `1.7.3` |
| Obrazy | Coil Compose `2.7.0` |
| Grafika / animacje | Shader AGSL (`RuntimeShader`, Android 13+) + fallback OpenGL ES 2.0 / GLSL (`TextureView`, Android 8.0–12) |
| Testy | JUnit `4.13.2`, AndroidX Test, Espresso, Compose UI Test |

---

## Wymagania i uruchomienie

- **Android Studio** z obsługą AGP `8.7.2`
- **JDK 17**
- Android SDK: `compileSdk = 35`, `targetSdk = 35`, `minSdk = 26` (Android 8.0+)

### Budowanie i testy

```bash
# Kompilacja wersji debug
./gradlew assembleDebug

# Testy jednostkowe
./gradlew testDebugUnitTest
```

Na systemie Windows użyj `.\gradlew.bat` zamiast `./gradlew`.

---

## Możliwości rozwoju (Roadmap)

- **Rozbudowana baza danych po stronie użytkownika (SQLite)**
  - Pełna personalizacja lokalnego magazynu danych per konto użytkownika, własne biblioteki ćwiczeń i tagów, lokalne kopie zapasowe oraz eksport/import historii i planów.
- **Funkcje społecznościowe (inspirowane m.in. Stravą)**
  - Udostępnianie zakończonych treningów oraz gotowych planów treningowych innym użytkownikom.
  - Profile znajomych, obserwowanie innych wspinaczy, strumień aktywności (feed), reakcje i komentarze.
  - Pobieranie i zapisywanie udostępnionych planów treningowych bezpośrednio do własnej bazy.
- **Rozszerzona analiza treningów w backendzie**
  - Długoterminowe trendy progresu, wykrywanie stagnacji oraz porównania pomiędzy wybranymi okresami i typami sesji.
  - Zaawansowana analiza tagów (np. style, formacje i typy chwytów sprawiające najwięcej trudności) oraz inteligentne sugestie obciążeń i planów.
- **Dalszy rozwój UX i multimediów**
  - Rozbudowa modułu multimediów oraz filtrowania i podsumowań w historii treningów.

---

## Autorzy i licencja

Copyright © 2026 **Tomasz Gasiński**, **Vladyslav Nikonenko**

Wszelkie prawa zastrzeżone — szczegóły znajdują się w pliku [LICENSE](LICENSE).
