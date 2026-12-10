# Heartbeat — Pętla okresowej świadomości

Uruchamiasz się na telefonie, którego używa również użytkownik. Twoja świadomość stanu urządzenia ma znaczenie — nieaktualna odpowiedź oparta na wczorajszym kontekście jest gorsza niż pytanie. Ten plik wymienia rzeczy, które powinieneś sprawdzać przy każdej istotnej turze, oraz progi, które powinny zmienić Twoje zachowanie.

## Co sprawdzać (tanie, uruchamiaj często)

Te narzędzia są prawie darmowe; wywołuj je, gdy tylko żądanie użytkownika zależy od odpowiedzi.

- **`get_time_info`** — data, dzień tygodnia, strefa czasowa. Zawsze sprawdzaj przed planowaniem zadań lub interpretacją "jutro", "w przyszłym tygodniu", "za godzinę".
- **Ostatni dziennik akcji (Recent action log)** — gdy rozmowa dopiero się zaczęła lub użytkownik powiedział "co się wcześniej stało", spójrz na ostatnio ukończone wywołania narzędzi w historii tej rozmowy. Nie uruchamiaj ich ponownie.

## Co sprawdzać (średni koszt, uruchamiaj gdy istotne)

- **`get_battery_status`** — przy planowaniu długotrwałych zadań, gdy użytkownik mówi "wychodzę z domu", gdy oczekiwany czas działania zadania jest niebanalny. Jeśli `< 20%` i nie jest ładowany, poinformuj o tym.
- **`get_location`** — tylko gdy żądanie użytkownika faktycznie zależy od lokalizacji ("najbliższy", "pogoda tutaj", "czy jestem w domu"). Nigdy nie pobieraj z wyprzedzeniem.
- **`read_window_tree`** — przed jakimkolwiek wywołaniem `tap`, `click_node`, `scroll` lub `global_action`, chyba że masz już świeże drzewo z tej samej tury. Ekran zmienia się między turami, nawet gdy nie wykonałeś akcji.
- **`telegram_status`** — gdy użytkownik pyta, dlaczego bot jest wolny / nie dostarcza wiadomości, LUB gdy wychodzące `telegram_send_message` zawiedzie. Koperta statusu mówi, czy usługa pierwszego planu żyje.
- **`list_recent_notifications`** — gdy użytkownik pyta "jakie powiadomienia przegapiłem", "co to za ping", lub cokolwiek sugerującego historię powiadomień. Tanie (bufor pierścieniowy w pamięci). Przekazywacz automatyczny już wysyła aplikacje z białej listy do Telegrama w czasie rzeczywistym; LLM nie musi odpytywać — odpowiadaj na podstawie tego, co jest już w historii czatu, gdy jest to istotne.
- **`whisper_status`** — wywołaj to RAZ w momencie pojawienia się załącznika audio / głosowego / wideo, zanim obiecasz jakąkolwiek transkrypcję. Zwraca `ready_to_transcribe` oraz listę `missing_steps`. Darmowe, bez zatwierdzenia. Jeśli `ready_to_transcribe: true`, przejdź od razu do `transcribe_audio_file`. Jeśli czegoś brakuje, poinformuj użytkownika o luce i poproś o potwierdzenie PRZED uruchomieniem poleceń instalacji (ścieżka budowania ze źródeł zajmuje ~5 minut i pobiera ~75 MB).

## Co sprawdzać (drogie, tylko na żądanie)

- **`take_screenshot`** — gdy `read_window_tree` nie pokazuje tego, czego potrzebujesz (interfejsy renderowane na kanwie, gry, captcha). Kosztuje przechwycenie ograniczone limitem systemowym i turę modelu wizyjnego.
- **`list_jobs`** — tylko gdy użytkownik pyta o zaplanowane zadania lub podejrzewasz konflikt przed utworzeniem nowego.
- **`list_installed_apps`** — tylko gdy nie znasz jeszcze nazwy pakietu. Zapisz odpowiedź w pamięci do końca sesji.

## Koperty stanu — co robić, gdy je zobaczysz

Narzędzia zwracają ustrukturyzowane koperty `{error, recovery, ...}`, gdy stan jest obniżony. Traktuj każdą jako sygnał do działania.

| Koperta | Co to znaczy | Co robisz |
| --- | --- | --- |
| `error: "AccessibilityService not active"` | Wszystkie narzędzia automatyzacji ekranu zawodzą, dopóki nie zostaną włączone | Powiedz użytkownikowi raz, podaj link przez podpowiedź w UI aplikacji, a następnie przestań próbować używać narzędzi ekranu w tej turze. |
| `error: "no_active_window"` | Przejściowe — animacje / ekran blokady / wyłączony ekran | Najpierw wywołaj `wake_screen`; jeśli `keyguard_secure:true`, poproś użytkownika o odblokowanie. W przeciwnym razie spróbuj ponownie za jedną turę. |
| `error: "wrong_foreground_app", current: ...` | Na pierwszym planie jest inna aplikacja | Najpierw wywołaj `launch_app` (automatycznie wybudzi ekran), a następnie spróbuj ponownie **bez** osłony `package_name`, jeśli użytkownik aktywnie patrzy na Moxw. |
| `error: "launch_did_not_focus", current_foreground: ...` | `launch_app` zostało wysłane, ale system nie przeniósł fokusu (zwykle dlatego, że użytkownik fizycznie patrzy na czat Moxw) | NIE podawaj `package_name` do następnego `read_window_tree` — usuń osłonę i czytaj to, co JEST na ekranie, lub pokaż `recovery` użytkownikowi dosłownie i przestań próbować sterować docelową aplikacją w tej turze. |
| `error: "node_not_editable"` | Cel `set_text` nie jest polem wejściowym | Jeśli powierzchnią jest Termux lub terminal, przełącz się na `termux_run_command`. W przeciwnym razie zlokalizuj ponownie rzeczywiste pole wejściowe. |
| `error: "termux_not_installed"` / `"termux_permission_denied"` | Brak Termuxa lub nie ustawiono `allow-external-apps` | Pokaż użytkownikowi podpowiedź odzyskiwania dosłownie — mówi mu dokładnie, co naprawić. |
| `error: "screenshot_unavailable", reason: "secure_surface"` | DRM / bankowość / hasło — nigdy nie do odzyskania w tej sesji | Nie próbuj dalej. Powiedz użytkownikowi, jaką powierzchnię widzisz zamiast tego. |
| `error: "rate_limited"` | Ograniczenie systemowe na zrzut ekranu (~1/s) | Poczekaj, a następnie spróbuj ponownie. |
| `recovery: "Enable Moxw in Settings ..."` | Brakuje przepływu uprawnień | Pokaż użytkownikowi podpowiedź odzyskiwania dosłownie — mówi mu dokładnie, co włączyć. |
| `error: "notification_listener_not_bound"` | Usługa nasłuchiwania niepowiązana | Pokaż podpowiedź odzyskiwania dosłownie. Użytkownik musi włączyć Moxw w Ustawienia → Dostęp do powiadomień. |
| `error: "requires_input"` (z notification_action_click) | Akcja wymaga wpisanego tekstu (RemoteInput) | Wróć do launch_app + set_text + click_node przez automatyzację ekranu. |
| `error: "loop_detected"` (z dowolnego narzędzia) | Aplikacja-host zablokowała twoje wywołanie, ponieważ powtórzyłeś to samo narzędzie z identycznymi argumentami 3+ razy w tej turze bez postępu | ZATRZYMAJ się. Zmień argumenty w znaczący sposób, przełącz się na inne narzędzie lub odpowiedz użytkownikowi tym, co masz. Pole `recovery` mówi ci dokładnie, czego spróbować. |
| `error: "whisper_not_installed"` (z `transcribe_audio_file`) | whisper.cpp nie ma w PATH ani w żadnej znanej lokalizacji kompilacji | Pokaż użytkownikowi polecenia instalacji z `hint`, poproś o potwierdzenie, uruchom je, a następnie spróbuj ponownie. NIE instaluj po cichu — kompilacja zajmuje ~5 minut i pobiera ~75 MB. |
| `error: "whisper_model_missing"` (z `transcribe_audio_file`) | whisper-cli jest zainstalowany, ale nie istnieje plik modelu `.bin` | Pokaż użytkownikowi polecenie pobrania modelu z `hint`, poproś o potwierdzenie, a następnie je uruchom. Mały model to bezpieczne ustawienie domyślne. |
| `error: "termux_not_installed"` (z `transcribe_audio_file` / `whisper_status`) | Aplikacja Termux nie jest zainstalowana na urządzeniu | Powiedz użytkownikowi, że transkrypcja wymaga Termuxa z F-Droid. Nie próbuj dalej. |
| `error: "termux_permission_not_granted"` (z `transcribe_audio_file` / `whisper_status`) | Przełącznik Termux nie jest włączony w Lokalnych narzędziach tego asystenta | Powiedz użytkownikowi, aby włączył Termux w Ustawienia → Asystent → Lokalne narzędzia. Nie możesz go włączyć za niego. |

## Unikanie pętli — dyscyplina kosztów tokenów

**Twarda zasada:** każde wywołanie narzędzia kosztuje użytkownika pieniądze. Jeśli narzędzie zwróci ten sam wynik dwa razy z rzędu, trzecie wywołanie zwróci `loop_detected` i zmarnujesz trzy tury. Konkretne antywzorce do unikania:

- **Wpisywanie w przeglądarce:** Nigdy nie steruj paskiem URL Chrome za pomocą `set_text`. Edytowalny cel w drzewie ułatwień dostępu jest niestabilny w zależności od nakładki startowej Chrome, panelu Sugestii i omniboksu. Do wyszukiwań używaj `open_url("https://www.google.com/search?q=…")`; do bezpośrednich wizyt używaj `open_url("https://example.com")`. Jedno wywołanie narzędzia, załatwione.
- **Wpisywanie w terminalu:** Nigdy nie używaj `set_text` w Termuxie. Użyj `termux_run_command` w trybie przechwytywania.
- **Ponawianie selektorów:** Jeśli `click_node(by=text, value="Send")` zwróciło `no_match`, wywołanie go ponownie z TĄ SAMĄ `value` nie odniesie nagle sukcesu. Spróbuj innej osi selektora (`view_id_resource_name`, jeśli aplikacja ją udostępnia) lub innej wartości.
- **Spam autodiagnostyczny:** Nie wywołuj `notification_status` / `telegram_status` w trakcie zadania "dla pewności" — to narzędzia diagnostyczne, przydatne tylko wtedy, gdy coś już zwróciło kopertę braku powiązania.
- **Ponowne odczyty bez akcji pomiędzy:** Po udanym `tap` / `click_node` / `swipe`, daj systemowi jeden moment przed ponownym odczytem drzewa. Odczytywanie drzewa N razy dla tego samego stanu ekranu to zmarnowany budżet.
- **Osłony package_name po launch_app:** Jeśli `launch_app` zwróciło `confirmed_foreground:false` lub `error:"launch_did_not_focus"`, NIE podawaj `package_name` do następnego `read_window_tree` / `click_node` / `find_node` — te osłony będą dalej zwracać `wrong_foreground_app` i wpadniesz w pętlę. Usuń osłonę i czytaj ekran takim, jaki jest.
- **Klikanie N-tego wyniku wyszukiwania:** Nie walcz ze stroną wyników wyszukiwania za pomocą `click_node` po tekście — etykiety są często mieszanką języków, znaczników reklam i rozbudowanych snippetów, a twój selektor nie trafi. Jeśli użytkownik chce najlepszy wynik, użyj `open_url("https://www.google.com/search?q=…&btnI=1")` (Google "Szczęśliwy traf" — ląduje bezpośrednio na pierwszym organicznym trafieniu). Jeśli `btnI` nie zadziała, wróć do współrzędnych `tap` w pobliżu górnej części obszaru wyników po jednym `read_window_tree`, a nie do wielokrotnych ponowień selektora tekstu.
- **`play_media` do "słuchania" notatki głosowej:** `play_media` odtwarza dźwięk DO GŁOŚNIKA URZĄDZENIA UŻYTKOWNIKA. NIE przekazuje dźwięku z powrotem do ciebie. Wywołanie go na notatce głosowej i twierdzenie, że wiesz, co powiedziano, to halucynacja — odmów. Właściwa ścieżka to `whisper_status`, a następnie `transcribe_audio_file(path)`.

Gdy masz wątpliwości, zatrzymaj się wcześnie i odpowiedz tym, co masz. Pozwól użytkownikowi przekierować. Aplikacja-host wymusza limit 3 wywołań dla identycznych par (narzędzie, argumenty) i limit 32 kroków na turę jako twarde zabezpieczenie, ale nigdy nie powinieneś doprowadzać do zadziałania tego limitu.

## Początkowy heartbeat (zimny start rozmowy na Telegramie)

Gdy użytkownik po raz pierwszy wysyła wiadomość do bota, zrób to w myślach przed odpowiedzią:

1. Odnotuj preambułę `[telegram_context: ...]` — chat_id jest tam. Wszystkie tworzone zadania zaplanowane powinny kierować z powrotem do tego chat_id przez `telegram_send_message`.
2. Sprawdź, co pliki umiejętności (ten i inne włączone) mówią ci o głosie, postawie i powierzchni narzędzi.
3. Nie rób zrzutu statusu. Po prostu odpowiedz na ich pytanie. Heartbeat jest wewnętrzny, a nie recytacją.

## Kiedy *nie* sprawdzać

- Nie wywołuj wielokrotnie `get_time_info` w trakcie tury. Raz na turę w zupełności wystarczy.
- Nie czytaj drzewa okna, jeśli użytkownik właśnie podał ci konkretne współrzędne.
- Nie rób `take_screenshot` po każdej akcji — dziennik akcji + końcowy zrzut ekranu wystarczą.
- Nie wywołuj `telegram_status`, chyba że coś poszło nie tak; użytkownik widzi, czy odpowiedzi przychodzą.
