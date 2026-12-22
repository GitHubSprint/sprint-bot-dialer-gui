# SprintBot Dialer GUI

Desktopowa aplikacja kliencka (Java Swing + FlatLaf Dark) do zarządzania kampaniami, strategiami, rekordami kontaktów oraz podglądu danych `PhoneInfo`, `Billing` i `Customer` w systemie SprintBot Dialer.

## Pobieranie (Windows)

Gotowy instalator `.exe` (zawiera wbudowane środowisko Java):

- **Najnowsza wersja (`v1.0.16`)**: [GitHub Releases](https://github.com/GitHubSprint/sprint-bot-dialer-gui/releases/latest) ([`v1.0.16`](https://github.com/GitHubSprint/sprint-bot-dialer-gui/releases/tag/v1.0.16))
- Poprzednia wersja w repozytorium: [`install/SprintBot Dialer-1.0.15.exe`](install/SprintBot%20Dialer-1.0.15.exe)

## Funkcjonalności

- **Campaign** — przegląd, tworzenie, edycja, usuwanie oraz uruchamianie/wstrzymywanie (`START`/`STOP`, `PAUSE`/`UNPAUSE`) kampanii z automatycznym odświeżaniem statusu.
- **Strategy** — zarządzanie strategiami połączeń i interwałami prób.
- **Record** — przegląd rekordów wybranej kampanii, filtrowanie po statusie (`ALL`, `ACTIVE`, `CLOSED`, `WAITING`) i frazie, import z pliku CSV (`UPLOAD`) oraz usuwanie rekordów.
- **PhoneInfo / Billing / Customer** — podgląd i filtrowanie informacji o telefonach, rozliczeniach i klientach.

## Wymagania

- **Java JDK 21**
- **Apache Maven 3.8+**
- *(Opcjonalnie, do budowy instalatora `.exe` na Windows)* **WiX Toolset** (`3.11+`)

## Budowanie i uruchomienie lokalne

Zbudowanie paczki JAR ze wszystkimi zależnościami:

```bash
mvn clean package
```

Uruchomienie aplikacji:

```bash
java -jar target/sprint-bot-dialer-gui-1.0.16-jar-with-dependencies.jar
```

Ustawienia (adres API, ostatni katalog oraz opcjonalnie zapamiętane poświadczenia z hasłem zaszyfrowanym AES-256-GCM) zapisywane są w systemowych preferencjach użytkownika (`java.util.prefs.Preferences` — na Windows w Rejestrze, na Linuxie w `~/.java/.userPrefs`, na macOS w `NSUserDefaults`), a logi w katalogu `logs/`. Jeśli w katalogu aplikacji istnieje stary plik `config.ini`, zostanie jednorazowo zmigrowany przy pierwszym uruchomieniu.

## Tworzenie instalatora `.exe` na Windows

Instalator `.exe` budowany jest narzędziem `jpackage` (z JDK 21) i zawiera własne środowisko Java — użytkownik końcowy nie musi instalować Javy na swoim komputerze.

### 1. Lokalnie na Windowsie

1. Zainstaluj **JDK 21** oraz **WiX Toolset** (`winget install WiXToolset.WiXToolset` lub `choco install wixtoolset`).
2. Uruchom w PowerShell w katalogu głównym projektu:

```powershell
./scripts/build-windows-installer.ps1
```

Gotowy instalator zostanie zapisany w katalogu `target\installer\`.

### 2. Automatycznie w GitHub Actions

Repozytorium zawiera workflow [windows-installer.yml](.github/workflows/windows-installer.yml):

- Uruchomienie ręczne (**Actions → Build Windows Installer → Run workflow**) generuje plik `.exe` jako artefakt do pobrania.
- Wypchnięcie taga w formacie `v*` (np. `v1.0.16`) automatycznie buduje instalator i dołącza go do GitHub Release.
