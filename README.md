# Finanse osobiste

Aplikacja na Androida do zarządzania finansami osobistymi: rejestrowanie przychodów i wydatków,
kategorie, budżety miesięczne, raporty z wykresami, eksport do CSV oraz kopia zapasowa w chmurze.

## Funkcje

- logowanie i rejestracja (e-mail + hasło, Firebase Authentication)
- dodawanie, edycja i usuwanie transakcji
- kategorie przychodów i wydatków (własne nazwy i kolory)
- budżety miesięczne dla kategorii z paskiem wykorzystania
- raporty: wykres kołowy wydatków i wykres słupkowy z 6 miesięcy
- wyszukiwanie, filtrowanie i sortowanie transakcji (typ, kategoria, miesiąc)
- eksport transakcji do pliku CSV
- kopia zapasowa i przywracanie danych z chmury (Cloud Firestore)
- jasny i ciemny motyw

## Technologie

| Obszar | Rozwiązanie |
|---|---|
| Język | Kotlin |
| Interfejs | Jetpack Compose, Material Design 3 |
| Architektura | MVVM (ekran -> ViewModel -> repozytorium -> baza) |
| Baza danych | Room (SQLite) |
| Asynchroniczność | Kotlin Coroutines, Flow |
| Nawigacja | Navigation Compose |
| Chmura | Firebase Authentication, Cloud Firestore |
| Ustawienia | SharedPreferences |
| Testy | JUnit 4, Compose UI Test |

## Struktura projektu

```
app/src/main/java/com/example/finanseapp/
├── data/local/        encje Room, DAO, baza danych
├── data/repository/   repozytoria (baza lokalna, Firebase, kopia zapasowa, ustawienia)
├── util/              walidacja, obliczenia raportów, filtrowanie, CSV, daty
├── viewmodel/         ViewModele poszczególnych ekranów
└── ui/                ekrany, komponenty, motyw, nawigacja
```

## Uruchomienie

1. Zainstaluj Android Studio (aktualna stabilna wersja).
2. Sklonuj repozytorium i otwórz folder projektu przez **File -> Open**.
3. Poczekaj na synchronizację Gradle i uruchom aplikację przyciskiem **Run** na emulatorze lub telefonie (Android 8.0 lub nowszy).

Plik `google-services.json` jest już w folderze `app/`, więc Firebase nie trzeba konfigurować.

### Firebase

W Firestore są ustawione takie reguły bezpieczeństwa:

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{userId}/{document=**} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
  }
}
```

Reguły sprawiają, że każdy zalogowany użytkownik ma dostęp wyłącznie do swoich danych.

## Testy

- testy jednostkowe: `./gradlew test` (albo prawy przycisk na folderze `app/src/test` -> Run)
- testy interfejsu: `./gradlew connectedAndroidTest` (wymaga uruchomionego emulatora lub telefonu)
