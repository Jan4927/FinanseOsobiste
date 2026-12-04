# Finanse osobiste

Dokumentacja projektu: aplikacja Android do zarządzania finansami osobistymi

Autorzy: Jan Kurczab 87869, Dominik Dul 88266

**Repozytorium:** https://github.com/Jan4927/FinanseOsobiste

## 1. Cel i zakres aplikacji

Aplikacja służy do kontroli domowego budżetu. Użytkownik zapisuje swoje przychody i wydatki, dzieli je na kategorie, ustawia miesięczne limity wydatków i na wykresach sprawdza na co wydaje najwięcej.

Co można zrobić w aplikacji:

- założyć konto i zalogować się (e-mail i hasło),
- dodawać, edytować i usuwać przychody oraz wydatki,
- tworzyć własne kategorie i ustawiać budżety na każdy miesiąc,
- oglądać raporty z wykresem kołowym i słupkowym,
- wyszukiwać, filtrować i sortować transakcje,
- wyeksportować transakcje do pliku CSV,
- zrobić kopię danych w chmurze i potem ją przywrócić.
- dane są zapisywane w telefonie, więc po zalogowaniu aplikacja działa też bez internetu. Internet jest potrzebny tylko do logowania i do kopii w chmurze.

## 2. Wymagania

### 2.1. Wymagania funkcjonalne

- **Rejestrowanie przychodów i wydatków** - Formularz transakcji: kwota, typ, kategoria, data i opis. Transakcję można potem edytować albo usunąć.
- **Kategorie transakcji** - Ekran „Kategorie”. Na start jest 10 kategorii, można dodać własne z nazwą i kolorem.
- **Budżety miesięczne** - Ekran „Budżety”: limit dla kategorii w danym miesiącu i pasek, ile już wydano. Po przekroczeniu jest ostrzeżenie na pulpicie.
- **Wykresy i raporty** - Ekran „Raporty”: podsumowanie miesiąca, wykres kołowy wydatków wg kategorii i wykres słupkowy z ostatnich 6 miesięcy.
- **Filtrowanie i wyszukiwanie** - Wyszukiwarka po opisie i kategorii, filtry (typ, kategoria, miesiąc) i sortowanie po dacie albo kwocie.
- **Eksport danych do CSV** - Eksport listy transakcji do pliku CSV w miejscu wybranym przez użytkownika.
- **Synchronizacja i kopie zapasowe** - Wysłanie danych do Cloud Firestore i przywrócenie ich, np. na innym telefonie po zalogowaniu.
- **Walidacja formularzy** - Sprawdzamy kwotę, kategorię, długość opisu, nazwę kategorii, e-mail i hasło. Błąd pokazuje się pod polem.
- **Kilka ekranów i nawigacja** - 8 ekranów: logowanie, pulpit, transakcje, formularz, budżety, raporty, ustawienia i kategorie. Dolny pasek z 5 zakładkami.
- **Trwałość danych i obsługa błędów** - Dane w bazie Room zostają po zamknięciu aplikacji. Przy błędach bazy, sieci albo logowania pojawia się komunikat.

### 2.2. Wymagania niefunkcjonalne

- **Material Design 3** - wszystkie elementy z Material 3, jest jasny i ciemny motyw.
- **Różne rozmiary ekranów** - listy i formularze się przewijają, więc działają na małych telefonach i przy otwartej klawiaturze.
- **Zmiana konfiguracji** - stan ekranów jest w ViewModelach, więc po obróceniu telefonu dane nie znikają.
- **Wydajność** - baza danych i sieć działają w korutynach, nie blokują głównego wątku.
- **Bezpieczeństwo** - do aplikacji trzeba się zalogować, a w chmurze każdy widzi tylko swoje dane.
- **Dostępność** - ikony i wykresy mają opisy dla czytnika ekranu, kolory mają dobry kontrast.

## 3. Architektura aplikacji

Aplikację zrobiliśmy w architekturze **MVVM**. Ekrany w Jetpack Compose tylko wyświetlają dane i przekazują kliknięcia do ViewModelu. ViewModel trzyma stan ekranu w StateFlow i woła repozytoria. Repozytoria zajmują się danymi: bazą Room, Firebase i ustawieniami.

![Architektura aplikacji](diagramy/architektura.png)

Kod jest podzielony na pakiety: **ui** (ekrany i nawigacja), **viewmodel**, **data** (baza i repozytoria) oraz **util** (walidacja, obliczenia do raportów, filtrowanie, eksport CSV).

## 4. Diagram przypadków użycia

![Diagram przypadków użycia](diagramy/przypadki_uzycia.png)

Użytkownik ma dostęp do wszystkich funkcji po zalogowaniu. Logowanie i kopia zapasowa korzystają z Firebase.

## 5. Baza danych

Dane są w lokalnej bazie **Room** (SQLite). Są trzy tabele: kategorie, transakcje i budżety.

![Diagram bazy danych](diagramy/baza_danych.png)

- Każda transakcja i każdy budżet należą do jednej kategorii.
- Nie da się usunąć kategorii, która ma transakcje (aplikacja wtedy pokazuje komunikat).
- Kategoria może mieć tylko jeden budżet w danym miesiącu.
- Kopia w chmurze jest w **Cloud Firestore**. Dane każdego użytkownika leżą osobno w ścieżce users/{id użytkownika}/... i tylko on ma do nich dostęp.

## 6. Zrzuty ekranu

| Logowanie | Pulpit | Lista transakcji | Formularz transakcji |
|---|---|---|---|
| ![Logowanie](screenshots/logowanie.png) | ![Pulpit](screenshots/pulpit.png) | ![Lista transakcji](screenshots/transakcje.png) | ![Formularz transakcji](screenshots/formularz.png) |

| Budżety | Raporty | Ustawienia | Kategorie |
|---|---|---|---|
| ![Budżety](screenshots/budzety.png) | ![Raporty](screenshots/raporty.png) | ![Ustawienia](screenshots/ustawienia.png) | ![Kategorie](screenshots/kategorie.png) |

## 7. Wykorzystane biblioteki i technologie

- **Kotlin 2.2** - język programowania
- **Jetpack Compose + Material 3** - interfejs użytkownika
- **ViewModel (Lifecycle)** - trzymanie stanu ekranów
- **Room 2.8 (SQLite)** - lokalna baza danych
- **Kotlin Coroutines i Flow** - operacje w tle, automatyczne odświeżanie list
- **Firebase Authentication** - rejestracja i logowanie
- **Cloud Firestore** - kopia zapasowa w chmurze
- **SharedPreferences** - ustawienia (motyw, data ostatniej kopii)
- **JUnit 4, Compose UI Test** - testy jednostkowe i testy interfejsu
- **Git i GitHub** - kontrola wersji

## 8. Instalacja i uruchomienie

1. Sklonować repozytorium: `git clone https://github.com/Jan4927/FinanseOsobiste.git`
2. Otworzyć folder w Android Studio (File > Open) i poczekać na synchronizację Gradle.
3. Wybrać emulator albo telefon z Androidem 8.0+ i kliknąć Run.
4. Przy pierwszym uruchomieniu założyć konto na ekranie logowania (potrzebny internet).
5. Plik konfiguracyjny Firebase (google-services.json) jest już w repozytorium, więc nic więcej nie trzeba ustawiać.

## 9. Testy

### 9.1. Testy jednostkowe

Testują logikę z pakietu util, bez telefonu. Uruchamia się je w Android Studio (prawy przycisk na folderze test > Run Tests) albo poleceniem `gradlew test`.

| Klasa | Testy | Co sprawdza |
|---|---|---|
| ValidatorsTest | 13 | poprawność kwoty, kategorii, opisu, e-maila i hasła |
| TransactionFilterTest | 8 | wyszukiwanie i filtry |
| ReportCalculatorTest | 6 | sumy, bilans, wydatki wg kategorii, budżety |
| CsvExporterTest | 6 | wygląd pliku CSV i znaki specjalne |
| DateUtilsTest | 6 | daty i miesiące, format kwot |
| TransactionSorterTest | 4 | sortowanie po dacie i kwocie |

### 9.2. Testy interfejsu

Uruchamiane na emulatorze (`gradlew connectedAndroidTest`).

| Klasa | Testy | Co sprawdza |
|---|---|---|
| TransactionFormTest | 4 | błędy pustego formularza, zła kwota, poprawny zapis, zmiana typu |
| LoginScreenTest | 4 | zły e-mail, za krótkie hasło, poprawne logowanie, błąd z serwera |

### 9.3. Testy ręczne

| Co sprawdziliśmy | Oczekiwany wynik | Wynik |
|---|---|---|
| Rejestracja nowego konta | przejście do pulpitu | OK |
| Dodanie wydatku i ponowne uruchomienie aplikacji | transakcja dalej jest na liście | OK |
| Obrót ekranu przy wypełnianiu formularza | wpisane dane nie znikają | OK |
| Przekroczenie budżetu | czerwony pasek i ostrzeżenie na pulpicie | OK |
| Eksport CSV i otwarcie w Excelu | poprawne kolumny i polskie znaki | OK |
| Kopia w chmurze, wylogowanie, ponowne logowanie | dane wracają z chmury | OK |
| Kopia w trybie samolotowym | komunikat o braku internetu | OK |
