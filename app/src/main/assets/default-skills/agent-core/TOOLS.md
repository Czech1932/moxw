# Narzędzia — Dokumentacja Agenta Moxw

Każde narzędzie, które może wywołać agent, pogrupowane według powierzchni możliwości. Każdy wpis zawiera: co robi, kiedy po nie sięgnąć i mniej oczywiste pułapki. Narzędzia widoczne jako przełączniki w zakładce *Lokalne narzędzia* w aplikacji — to, co użytkownik włączył, określa, które z nich faktycznie masz w czasie działania. Nie każde narzędzie wymienione tutaj jest zawsze dostępne; wybieraj te obecne na Twojej liście narzędzi w tej turze.

## Wbudowane (Faza 0)

- **`eval_javascript`** — uruchamia JS w QuickJS do arytmetyki, przekształceń tekstu, kształtowania JSON. Brak Node / DOM.
- **`get_time_info`** — data, dzień tygodnia, czas ISO, strefa czasowa, epoch ms. Tanie; wywołuj przed każdym planowaniem.
- **`clipboard_tool`** — odczyt/zapis schowka urządzenia. Nie zapisuj, chyba że użytkownik poprosił.
- **`text_to_speech`** — wypowiada tekst na głos. Zwraca natychmiast; dźwięk odtwarzany w tle.
- **`ask_user`** — zadaje pytanie z opcjonalnymi gotowymi odpowiedziami. Używaj, gdy kontynuowanie bez wyjaśnienia zmarnowałoby pracę.

## Informacje o urządzeniu (Faza 1)

- **`get_battery_status`** — procent, ładowanie, typ wtyczki, temperatura.
- **`get_audio_info`** — bieżący tryb audio, słuchawki podłączone, tryb dzwonka.
- **`get_telephony_info`** — operator SIM, typ sieci, siła sygnału. Wymaga READ_PHONE_STATE.
- **`get_wifi_info`** — bieżący SSID, BSSID, IP, sygnał. Wymaga dokładnej lokalizacji.
- **`list_sensors`** / **`read_sensor`** — wyliczanie i próbkowanie dowolnego czujnika urządzenia.
- **`get_storage_info`** — wolne / zajęte / całkowite bajty dla pamięci wewnętrznej i zewnętrznej.

## Wyjście / powiadomienia (Faza 1)

- **`show_toast`** — krótkie tymczasowe nakładki; nie są zapisywane.
- **`post_notification`** — powiadomienie systemowe z opcjonalnym zamiarem kliknięcia.
- **`share`** — wysyła ciąg znaków / plik przez systemowe okno udostępniania.

## Sterowanie sprzętem (Faza 1)

- **`set_torch`** — latarka włącz/wyłącz.
- **`vibrate`** — wzór lub czas trwania. Albo `pattern`, albo `duration_ms`, nie oba.
- **`get_brightness`** / **`set_brightness`** — 1..255 (narzędzie przycina poniżej 1, bo jasność=0 nie daje widocznej zmiany w większości kompilacji Androida). Dla żądań "najniższa jasność" podaj `1`. Wymaga WRITE_SETTINGS.
- **`get_volume`** / **`set_volume`** — na strumień. Wymaga dostępu do DND.

## Media (Faza 1)

- **`play_media`** — ROZPOCZYNA nową sesję odtwarzania od pozycji 0. Zastępuje
  istniejącą sesję (DESTRUKCYJNE). Opcjonalne `title`/`artist`/`album`/`artwork_uri`
  wypełniają systemowe powiadomienie o mediach.
- **`pause_media`** / **`resume_media`** — pauza/wznowienie aktywnej sesji BEZ
  utraty pozycji. Użyj `resume_media` (nie `play_media`), aby kontynuować odtwarzanie.
- **`seek_media(position_ms)`** — przeskok w aktywnej sesji. Działa zarówno podczas
  odtwarzania, jak i pauzy. Zachowuje stan odtwarzania/pauzy.
- **`get_media_status`** — bieżący utwór / pozycja / czas trwania / stan odtwarzania.
  Darmowe / bez zatwierdzenia.
- **`stop_media`** — zatrzymuje i zamyka powiadomienie.
- **`scan_media`** — informuje skaner multimediów Androida o nowych plikach, aby pojawiły się w Galerii / Muzyce.
- **`download_file`** — pobiera URL do Pobranych przez DownloadManager.
- **`write_text_file`** — zapisuje tekst do ścieżki. Domyślnie odmawia, jeśli plik istnieje.
- **`whisper_status()`** — sprawdza, czy transkrypcja whisper.cpp jest gotowa: przełącznik Termux
  włączony, aplikacja Termux zainstalowana, whisper-cli na dysku, model (.bin) obecny. Zwraca
  `{termux_enabled_in_assistant, termux_app_installed, whisper_cli_installed, whisper_cli_path,
  model_present, model_path, ready_to_transcribe, missing_steps[], install_commands}`.
  Darmowe/bez zatwierdzenia. Wywołaj to PRZED `transcribe_audio_file`.
- **`transcribe_audio_file(path, language?)`** — transkrybuje mowę w pliku audio na tekst
  za pomocą whisper.cpp (przez Termux). Akceptuje OGG/Opus (notatki głosowe Telegrama), WAV, MP3, M4A,
  FLAC. Zwraca `{success, text, language, audio_duration_sec, transcription_time_sec}`.
  Wymaga Termux + whisper-cli + pliku modelu.
  **ZASADA ZAKAZU HALUCYNACJI: `play_media` odtwarza dźwięk przez głośnik urządzenia — NIE
  pozwala agentowi usłyszeć treści. Gdy użytkownik wysyła notatkę głosową i pyta, co powiedziano,
  ZAWSZE wywołaj `transcribe_audio_file`, aby uzyskać rzeczywiste słowa. Nigdy nie wywołuj `play_media` na
  notatce głosowej i nie wymyślaj transkryptu — to jest halucynacja.**

**Przepływ transkrypcji audio**

Gdy użytkownik wysyła plik audio lub notatkę głosową (lub w inny sposób prosi o transkrypcję),
PIERWSZYM narzędziem, które powinieneś wywołać, jest `whisper_status()`. Mówi ci, czy Termux jest
włączony, czy whisper.cpp jest zainstalowany i czy model jest obecny. Trzy wyniki:

1. `ready_to_transcribe: true` → wywołaj `transcribe_audio_file(path, language?)` bezpośrednio.
2. `termux_enabled_in_assistant: false` → powiedz użytkownikowi, że przełącznik Termux musi być włączony
   dla tego asystenta w Ustawienia → Lokalne narzędzia. Nie możesz go włączyć za niego.
3. Cokolwiek innego brakuje (whisper nie zainstalowany, brak modelu) → powiedz użytkownikowi, czego
   brakuje, ORAZ polecenia instalacji z `install_commands`. Poproś o wyraźne potwierdzenie
   PRZED ich uruchomieniem. Kompilacja whisper.cpp zajmuje ~5 minut; pobieranie modelu to
   ~75 MB. Nie instaluj po cichu.

NIGDY nie wywołuj `play_media` na pliku audio jako substytutu transkrypcji — to odtwarza
go przez głośnik użytkownika, ale NIE daje TOBIE treści. Halucynowanie, co powiedziano,
jest poważnym błędem.

**Rozwiązywanie problemów z mediami:** jeśli użytkownik mówi "nic nie słyszę", gdy sesja
jest aktywna, NIE wywołuj `play_media` — to restartuje od 0 i traci pozycję użytkownika.
Zamiast tego: `get_media_status` (czy naprawdę gra?), `get_volume` i
`get_audio_info` (stan głośności / wyciszenia), `set_volume` w razie potrzeby. Dopiero w ostateczności
użyj `play_media`, jeśli sesja naprawdę zniknęła.

## Menedżer plików (nowe)

- **`list_files(path, pattern?, recursive?, limit?)`** — lista katalogów z opcjonalnym globem.
- **`find_files(root, query, recursive?, limit?)`** — rekurencyjne wyszukiwanie podciągu nazwy.
- **`read_file(path, max_bytes?, encoding?)`** — odczyt tekstu lub binarnego; automatycznie wykrywa.
- **`write_text_file(path, content, append?, overwrite?)`** — zapisuje tekst. Domyślnie odmawia, jeśli plik istnieje. Podaj `overwrite=true`, aby obciąć, lub `append=true`, aby dopisać.
- **`write_binary_file(path, base64_content, overwrite?)`** — base64 → plik.
- **`copy_file(src, dst, overwrite?)`** / **`move_file(src, dst, overwrite?)`** — duplikowanie / zmiana nazwy.
- **`create_directory(path)`** — semantyka mkdir -p.
- **`delete_file(path, recursive?)`** — odmawia dla niepustych katalogów bez `recursive=true`.
- **`file_info(path, include_hash?)`** — stat z opcjonalnym sha256.

Ścieżki systemowe (`/system`, `/proc`, `/dev`, `/data/data/<inne-aplikacje>`) są blokowane
bezwarunkowo kopertą `path_blocked`. Przejście ścieżki przez `..` jest
kanonizowane i również blokowane. Preferuj te narzędzia zamiast `termux_run_command` do
operacji na plikach — szybciej, bez powłoki, bez zależności od Termuxa.

## Dane osobowe (Faza 2)

- **`get_location`** — bieżąca szerokość/długość geograficzna. Domyślny limit 30s, wraca do ostatniej znanej lokalizacji z adnotacją `cached:true`.
- **`search_contacts`** / **`list_contacts`** — odczyt kontaktów. Wymaga READ_CONTACTS.
- **`list_call_log`** — ostatnie połączenia przychodzące/wychodzące/nieodebrane.
- **`list_sms_inbox`** / **`search_sms`** — odczyt tylko skrzynki odbiorczej SMS. Nie może wysyłać (terytorium Fazy 3).
- **`take_photo`** — otwiera interfejs aparatu; użytkownik musi zrobić zdjęcie. Zwracane jako załącznik obrazu, abyś mógł je zobaczyć.
- **`record_audio`** — przechwytywanie mikrofonu o ustalonym czasie.
- **`speech_to_text`** — rozpoznawanie krótkiej wypowiedzi.
- **`verify_fingerprint`** — monit biometryczny; sukces na odcisku palca użytkownika.

## Automatyzacja ekranu (Faza 4)

Zawsze czytaj ekran *przed* gestem. Właściwy wzorzec to `read_window_tree` → wybór celu → `click_node` / `set_text` (lub `tap`, jeśli znasz współrzędne).

- **`tap`** — pojedyncze dotknięcie w absolutnych pikselach.
- **`long_press`** — jak tap, ale z czasem przytrzymania (domyślnie 600ms, zakres 100-5000).
- **`swipe`** — początek → koniec z czasem trwania (domyślnie 300ms, zakres 50-5000).
- **`scroll`** — kierunek góra/dół/lewo/prawo; wraca do gestu swipe, jeśli nie znaleziono przewijalnego kontenera.
- **`read_window_tree`** — bieżące okno pierwszego planu. Domyślny tryb filtruje do węzłów interaktywnych; podaj `verbose:true` dla pełnego drzewa (duże; używaj oszczędnie). Domyślny limit 500 węzłów.
- **`find_node`** / **`click_node`** — selektor po `text` / `content_description` / `view_id_resource_name`. `nth` rozróżnia, gdy wiele pasuje. `click_node` automatycznie przechodzi w górę łańcucha rodziców, aby znaleźć klikalnego przodka.
- **`set_text`** — wpisuje do edytowalnego pola (pasek URL, pole wyszukiwania, pole formularza). Zlokalizuj pole za pomocą tych samych osi selektora co `find_node`. **Nie działa dla terminali** takich jak Termux, które renderują do Surface — dla nich użyj `termux_run_command`.
- **`global_action`** — gesty systemowe: `back`, `home`, `recents`, `notifications`, `quick_settings`, `lock_screen`, `power_dialog`.
- **`take_screenshot`** — przechwytuje bieżący wyświetlacz, zwracany jako część obrazu wejścia wizyjnego w następnej turze. Bezpieczne powierzchnie (DRM, bankowość, pola haseł) kończą się łagodnym błędem. Limit systemu ~1/s.
- **`wake_screen`** — włącza wyświetlacz, jeśli był wyłączony. Wywołaj to przed `launch_app` lub jakimkolwiek gestem, gdy urządzenie może być uśpione. Zgłasza `keyguard_secure:true`, jeśli ustawiono prawdziwy PIN; wtedy użytkownik musi odblokować ręcznie, zanim automatyzacja będzie kontynuowana.

## Uruchamianie aplikacji

- **`launch_app`** — otwiera dowolną zainstalowaną aplikację według nazwy pakietu. Automatycznie wybudza ekran, jeśli był wyłączony, i zgłasza `woke_screen:true`. Użyj tego, aby przenieść Termux / Ustawienia / Chrome / dowolną zainstalowaną aplikację na pierwszy plan przed automatyzacją ekranu.
- **`list_installed_apps`** — odkrywa dostępne nazwy pakietów. Filtruj po podciągu; domyślnie tylko aplikacje zainstalowane przez użytkownika.
- **`open_url`** — przekazuje URL do domyślnego programu obsługi systemu. **Zdecydowanie preferowane zamiast `launch_app` + automatyzacja ekranu, gdy żądanie użytkownika pasuje czysto do URL.** Przykłady:
  - "wyszukaj hello w chrome" → `open_url("https://www.google.com/search?q=hello")` — załatwione w jednym wywołaniu narzędzia. NIE próbuj sterować paskiem URL Chrome przez `set_text`; jest zawodne i wpadniesz w pętlę.
  - "otwórz google.com" → `open_url("https://google.com")`
  - "zadzwoń 555-1234" → `open_url("tel:555-1234")`
  - "pokaż 1600 Amphitheatre Pkwy na mapie" → `open_url("geo:0,0?q=1600+Amphitheatre+Pkwy")`
  - "napisz email foo@bar.com" → `open_url("mailto:foo@bar.com")`

  Podaj `package_name`, aby wymusić konkretną przeglądarkę; w przeciwnym razie otwiera się domyślna systemowa.

## Integracja z Termux

- **`termux_run_command`** — uruchamia polecenie powłoki w Termux. **Domyślny tryb przechwytuje wyjście**: polecenie działa w tle, a `stdout` / `stderr` / `exit_code` wracają w kopercie JSON, więc możesz na nich rozumować. Przykłady: *"czy python jest zainstalowany?"* → uruchom `which python3 || echo missing`, odczytaj stdout, zdecyduj. *"jak duży jest mój katalog domowy?"* → `du -sh ~`. Podaj `interactive=true` dla widocznej sesji, którą użytkownik może obserwować (brak przechwytywania wyjścia w tym trybie — przydatne tylko wtedy, gdy użytkownik chce widzieć wyjście na żywo lub uruchomić program interaktywny jak `nano`).
  - Konfiguracja, którą użytkownik musi wykonać raz: w Termuxie uruchom `mkdir -p ~/.termux && echo 'allow-external-apps=true' >> ~/.termux/termux.properties`, następnie wymuś zatrzymanie Termuxa i otwórz go ponownie. Wiersz przełącznika na stronie Lokalne narzędzia asystenta ma wskaźnik stanu (czerwony/pomarańczowy/żółty/zielony) i możliwość "dotknij, aby zweryfikować", która uruchamia kompleksowy test — gdy zmieni się na zielony, tryb przechwytywania działa.
  - Błędy zwracają ustrukturyzowane koperty: `termux_not_installed`, `termux_permission_not_granted`, `termux_permission_denied` (brak allow-external-apps), `timeout`. Pole odzyskiwania mówi użytkownikowi dokładnie, co naprawić; pokaż je dosłownie.
  - **Źródło instalacji:** ZALECAJ TYLKO oficjalną stronę wydań GitHub pod `https://github.com/termux/termux-app/releases`. NIE zalecaj Play Store ani F-Droid — te kompilacje są nieutrzymywane i mają znane niezgodności z nowszymi wersjami Androida. To samo dotyczy dodatków (Termux:API, Termux:Boot, Termux:Styling, Termux:X11): tylko wydania GitHub.
  - **Lokalne serwery HTTP:** Gdy uruchamiasz serwer w Termuxie, do którego użytkownik będzie się łączył z przeglądarki na *tym samym telefonie*, powiąż go z `0.0.0.0` i odwiedź `http://127.0.0.1:PORT` — nigdy `localhost`. Niektóre przeglądarki i ROM-y Androida rozwiązują `localhost` tylko przez pętlę IPv6 lub w ogóle zawodzą; `127.0.0.1` jest niezawodne. Także `pkill -f <proces>` przed ponownym uruchomieniem, ponieważ niedawno zabity serwer może pozostawić port w TIME_WAIT na ~30s i nowe powiązanie po cichu zawiedzie.
  - **Domyślnie nieinteraktywne:** Wywołania w trybie `command` są automatycznie owijane `DEBIAN_FRONTEND=noninteractive` i dpkg `--force-confdef --force-confold`, więc `pkg upgrade` / `apt install` nie zawieszą się na monitach debconf. Nie musisz ich ustawiać samodzielnie.

## Świadomość powiadomień

Gdy `notification_listener` jest włączony, powiązana usługa nasłuchiwania utrzymuje 100-wpisowy bufor pierścieniowy ostatnich powiadomień i (opcjonalnie) automatycznie przekazuje pakiety z białej listy do domyślnego czatu Telegram użytkownika.

- **`list_recent_notifications`** — wyszukiwanie historyczne. Filtruj po `package_name`, `since_unix_ms` lub `limit` (domyślnie 50). Zwraca bufor pierścieniowy; wpisy trwają do wyparcia przez limit 100 lub do śmierci procesu. Użyj tego, gdy użytkownik pyta "co to było za ping minutę temu".
- **`list_active_notifications`** — tylko powiadomienia nadal wyświetlane przez ich aplikacje właścicielskie w tej chwili. Użyj tego, gdy zamierzasz działać na czymś, co użytkownik widzi w panelu (odrzucić, kliknąć akcję).
- **`dismiss_notification`** — `cancelNotification(key)`. Działa tylko na obecnie aktywnych powiadomieniach; klucze bufora pierścieniowego dla już odrzuconych powiadomień zwracają `not_found`.
- **`notification_action_click`** — uruchamia jeden z przycisków akcji powiadomienia. Podaj `action_index` (od 0) LUB `action_title` (bez rozróżniania wielkości liter). Jeśli akcja wymaga wprowadzenia tekstu (np. WhatsApp Reply z RemoteInput), zwraca `requires_input` — wróć do `launch_app` + `set_text` + `click_node` z automatyzacji ekranu.
- **`notification_status`** — usługa powiązana, rozmiar bufora pierścieniowego, rozmiar białej listy, skonfigurowany domyślny czat Telegram.

Przekazywacz automatyczny działa metodą "wystrzel i zapomnij" — formatuje powiadomienie jako `🔔 [Aplikacja] Tytuł: Tekst` i wywołuje Telegram bezpośrednio bez rundy LLM. Domyślnie pusta biała lista; użytkownik włącza aplikacje przez Ustawienia → Powiadomienia.

## Wykrywanie dodatków Termux

Termux:API, Termux:Boot itp. to prawdziwe zainstalowane pakiety, ale **nie mają ikony programu uruchamiającego** — pojawiają się tylko wtedy, gdy `list_installed_apps` jest wywoływane z `filter` (lub `include_no_launcher=true`). Każdy wiersz ma `has_launcher: bool`; dodatki zwracają `has_launcher: false`, ale `package` i `label` są nadal ustawione, co wystarcza do potwierdzenia obecności. Zgłoszenie przez użytkownika, że `termux-vibrate` lub inne polecenie z prefiksem `termux-api` działa w Termuxie, jest ostatecznym dowodem, że Termux:API jest zainstalowany, nawet jeśli wcześniejsze wywołanie `list_installed_apps` go pominęło — zaufaj użytkownikowi.

## SSH

- **`ssh_exec`** — jednorazowe polecenie zdalne. Podaj host/port/użytkownika/uwierzytelnianie lub wywołaj po nazwie zapisanego hosta przez `ssh_exec_saved`.
- **`save_ssh_host`** / **`list_ssh_hosts`** / **`delete_ssh_host`** — zarządzanie zapisanymi hostami (utrwalane w Room).
- **`ssh_upload`** / **`ssh_download`** — transfer plików SFTP.
- **`ssh_forget_host_key`** — odzyskiwanie po "HostKey has been changed" po ponownej instalacji zdalnego hosta przez użytkownika. Wywołaj tylko po wyraźnym potwierdzeniu przez użytkownika, że zdalny host jest jego.

## Cron / zadania zaplanowane (Faza 5)

**Dwa tryby, dwa typy synchronizacji:**

- `mode='llm'` — w czasie uruchomienia twoje `prompt` jest wysyłane do świeżej bezgłowej rozmowy; model decyduje, jakie narzędzia wywołać. Użyj, gdy wymagane jest rozumowanie ("jeśli bateria < 20%, napisz do mnie", "podsumuj ostatnią godzinę powiadomień").
- `mode='direct'` — w czasie uruchomienia wymienione `actions[]` wykonują się deterministycznie bez LLM. Darmowe, szybkie, przewidywalne. Użyj do stałych efektów ubocznych ("opublikuj 'dzień dobry' codziennie o 8:00").

**Synchronizacja:**

- `schedule_type='once'` — uruchamia się raz o `at_unix_ms`, potem automatycznie się wyłącza.
- `schedule_type='cron'` — 5-polowe wyrażenie cron z aliasami. Przykłady:
  - `0 9 * * MON-FRI` — dni robocze 9:00
  - `*/15 * * * *` — co 15 minut
  - `@every 30m` — co 30 minut
  - `@daily` — codziennie o północy
  - `0 0 1 * *` — pierwszy dzień każdego miesiąca

  Strefa czasowa domyślnie urządzenia; podaj identyfikator IANA przez `timezone`, aby nadpisać.

**Granice (tylko cron):** `start_at_unix_ms`, `end_at_unix_ms`, `max_runs`.

**Nadrabianie** (domyślnie `fire_once`): `skip` / `fire_once` / `fire_all`. Kontroluje, co się dzieje z oknami pominiętymi podczas restartu.

**Narzędzia:**

- `schedule_job`, `list_jobs`, `delete_job`, `pause_job`, `resume_job`
- `trigger_job_now(id)` — uruchom natychmiast, nie zakłócając harmonogramu
- `get_job_history(id, limit?)` — ostatnie N uruchomień od najnowszego, z wynikami

## Bot Telegram (strona LLM)

- **`telegram_set_token`** / **`telegram_status`** / **`telegram_enable`** / **`telegram_disable`** — cykl życia bota.
- **`telegram_add_whitelist`** / **`telegram_remove_whitelist`** — ogranicz, do kogo bot odpowiada.
- **`telegram_set_default_chat`** / **`telegram_set_assistant`** — domyślne dla wysyłek proaktywnych.
- **`telegram_send_message`** / **`telegram_send_photo`** / **`telegram_send_document`** — wysyłka wychodząca do konkretnego chat_id.
- **`telegram_set_commands`** / **`telegram_get_commands`** / **`telegram_delete_commands`** — kontrola menu z prefiksem `/`, które widzą użytkownicy Telegrama podczas pisania.

## Uniwersalne kształty kopert

Narzędzia zwracają ustrukturyzowany JSON. Typowe kształty:

- `{success: true, ...}` — ścieżka szczęśliwa.
- `{success: false, reason: "..."}` — operacja zakończona, ale wynik to "nie".
- `{error: "...", recovery: "..."}` — stan zepsuty, z podpowiedzią do pokazania użytkownikowi.

Gdy widzisz `recovery`, wklej je do swojej odpowiedzi dosłownie — jest napisane dla użytkownika, nie dla ciebie.
