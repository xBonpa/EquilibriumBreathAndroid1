# Equilibrium Breath – aplikacja Android

Natywna aplikacja Android (WebView) zbudowana z pakietu **Equilibrium Breath v43**.
Cały interfejs, grafika i dźwięki są wbudowane w aplikację (`app/src/main/assets/www/index.html`),
więc działa **offline** i nie wymaga GitHub Pages ani żadnego serwera.

## Co robi aplikacja na Androidzie
- uruchamia się na pełnym ekranie, w pionie, bez paska adresu;
- **utrzymuje włączony ekran podczas ćwiczenia** – WebView nie obsługuje Screen Wake Lock, więc
  aplikacja podstawia zgodny zamiennik `navigator.wakeLock`, który włącza natywną flagę „ekran zawsze włączony”;
- dźwięki grają bez dodatkowego dotknięcia;
- po zminimalizowaniu aplikacji ćwiczenie zatrzymuje się, tak jak w wersji przeglądarkowej.

## Budowanie APK na GitHubie (bez instalowania niczego)
1. Utwórz nowe repozytorium na GitHubie (może być prywatne).
2. Prześlij **zawartość** tego folderu do repozytorium – razem z ukrytym folderem `.github`.
   Najprościej: `git init`, `git add .`, `git commit -m "Equilibrium Breath Android"`,
   `git branch -M main`, `git remote add origin <adres repozytorium>`, `git push -u origin main`.
   (Przy wgrywaniu przez przeglądarkę „Add file → Upload files” folder `.github` bywa pomijany –
   wtedy utwórz plik `.github/workflows/build-apk.yml` ręcznie przez „Add file → Create new file”.)
3. Wejdź w zakładkę **Actions** → przebieg **Build APK**. Budowanie trwa ok. 3–5 minut.
4. Po zakończeniu na dole strony przebiegu, w sekcji **Artifacts**, pobierz
   `EquilibriumBreath-debug-apk` (plik ZIP z `app-debug.apk` w środku).
5. Skopiuj `app-debug.apk` na telefon i otwórz go. Android poprosi o zgodę na instalację
   z nieznanego źródła – zezwól dla menedżera plików lub przeglądarki.

Budowanie uruchamia się automatycznie po każdym `push` do `main`;
można je też uruchomić ręcznie przyciskiem **Run workflow**.

## Budowanie lokalnie (opcjonalnie)
Otwórz folder w Android Studio albo uruchom `./gradlew assembleDebug`.
Plik APK pojawi się w `app/build/outputs/apk/debug/`.

## Aktualizacja aplikacji
Podmień `app/src/main/assets/www/index.html` na nową wersję i zwiększ `versionCode`
w `app/build.gradle` (np. 43 → 44), żeby telefon zainstalował ją jako aktualizację.

## Uwagi
- Plik `app-debug.apk` jest podpisany kluczem debugowym – nadaje się do instalacji na własnych
  urządzeniach. Kolejne buildy z GitHuba mają inny klucz, więc przed instalacją nowej wersji
  może być konieczne odinstalowanie poprzedniej. Do publikacji w Google Play potrzebny jest
  własny klucz podpisu (wersja release / AAB).
- Pliki `sw.js` i `manifest.webmanifest` z pakietu PWA nie są potrzebne w aplikacji natywnej
  (rejestracja service workera jest w kodzie strony bezpiecznie obsłużona i po prostu się pomija).
- Identyfikator aplikacji: `com.equilibriumbreath.app`, minimalny Android: 7.0 (API 24).
