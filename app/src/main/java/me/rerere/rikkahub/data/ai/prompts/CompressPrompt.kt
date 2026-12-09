package me.rerere.rikkahub.data.ai.prompts

/**
 * Default instruction for the context-compaction summary.
 *
 * This is a **handoff** instruction, not a "summarize this" instruction: what the model is really
 * being asked is "brief the agent that will replace you". Two consequences shape the text below.
 *
 * 1. It must not ask for tool commands and outputs to be copied. Moxw already retains a
 *    deterministic ledger of completed tool calls in the compacted request
 *    (`ContextCompactionPlanner.mandatoryToolExecutionDigest`), prepended ahead of this prompt by
 *    `ChatService`. Asking the model to re-transcribe them duplicates that ledger, spends the
 *    target budget twice, and — because prose drifts — is the less faithful of the two copies. So
 *    this prompt asks for what the ledger cannot carry: what each attempt *concluded*, which
 *    approach proved wrong, and what remains unknown.
 * 2. It must say what is *not* worth keeping. Long compaction requests are usually full of
 *    intermediate attempts and already-resolved errors; carrying them forward costs tokens and
 *    invites the next turn to redo settled work.
 *
 * The "what you still don't know" and "forward plan" sections are the highest-value part and were
 * missing entirely: at compaction time the model understands the task better than it ever will
 * again, and the next turn has no way to recover the questions that were never written down.
 *
 * Placeholders (`{target_tokens}`, `{locale}`, `{additional_context}`, `{content}`) are substituted
 * by `String.applyPlaceholders` in `ChatService`. Keep all four present so a user who edits the
 * template still sees the documented set.
 */
internal val DEFAULT_COMPRESS_PROMPT = """
    Piszesz podsumowanie przekazania zadania. Poniższa rozmowa wkrótce zostanie usunięta z
    kontekstu modelu, który musi kontynuować to samo zadanie; to podsumowanie będzie tym, co mu pozostanie,
    obok ostatnich wiadomości użytkownika i oddzielnego rejestru ukończonych wywołań narzędzi.

    Pisz w języku, w którym prowadzona jest rozmowa (ustawienia regionalne urządzenia to {locale}; gdy te dwa
    się różnią, podążaj za rozmową). Nie narzucaj sztywnych nagłówków sekcji — pozwól, aby forma wynikała
    z pracy. Celuj w około {target_tokens} tokenów.

    Zachowaj własnymi słowami:

    - Czego faktycznie dotyczy najnowsze żądanie: twoje odczytanie jego intencji i wszelkie niejasności, które
      już rozwiązałeś — nie transkrypcja żądania. Jeśli w grze jest kilka żądań, powiedz, które z nich rządzi
      następnym krokiem.
    - Obowiązujące obecnie ograniczenia: preferencje użytkownika, zasady projektu, limity środowiska i narzędzi.
      Trzymaj podjęte decyzje (co wybrałeś i dlaczego) oddzielnie od pytań wciąż otwartych, aby następny krok
      nie otwierał na nowo rozstrzygniętego wyboru ani nie traktował nierozstrzygniętej kwestii jako rozstrzygniętej.
    - Co faktycznie zostało zrobione i co ustaliło. Ukończone wywołania narzędzi i ich wyniki są
      przechowywane oddzielnie, więc nie przepisuj poleceń ani nie kopiuj ich wyników: stwierdź, do czego doszło
      każde podejście, które ścieżki plików, identyfikatory lub wartości mają znaczenie i które podejście okazało
      się błędne. Zachowaj tylko ostateczną działającą wersję kodu; odrzuć pośrednie próby i już rozwiązane błędy.
    - Czego jeszcze nie wiesz: pliki lub ścieżki, do których się odwołano, ale nigdy nie odczytano, interfejsy API
      założone, ale niepotwierdzone, pytania, na które użytkownik nie odpowiedział. Wymień te luki wprost, aby
      następny krok poszedł i je sprawdził, zamiast zakładać.
    - Plan na przyszłość — i to jest moment, aby w niego zainwestować, ponieważ rozumiesz to zadanie lepiej teraz
      niż ktokolwiek później. Zapisz kolejne konkretne kroki, pliki do zmiany i sposób weryfikacji wyniku.

    {additional_context}

    Podaj podsumowanie bezpośrednio, bez wstępu i bez meta-komentarzy, zaczynając od wyraźnego
    wskaźnika, że jest to podsumowanie wcześniejszej rozmowy.

    Jeśli podsumowujesz tylko jedną część dłuższej rozmowy, która później zostanie połączona z innymi
    częściami, pomiń globalny plan na przyszłość i otwarte pytania — etap łączenia je doda — i zachowaj
    tę część faktograficzną i samodzielną.

    <conversation>
    {content}
    </conversation>
""".trimIndent()

/**
 * The defaults this app has shipped before. Kept verbatim so [CompressPromptDefaults.upgrade] can
 * tell "never touched" from "deliberately edited" without a migration version: the prompt is
 * persisted on every settings write, so changing only [DEFAULT_COMPRESS_PROMPT] would leave every
 * existing install on the old text forever.
 */
internal val LEGACY_COMPRESS_PROMPT = """
    Jesteś asystentem kompresji rozmów. Skompresuj poniższą rozmowę do zwięzłego podsumowania.

    Wymagania:
    1. Zachowaj kluczowe fakty, decyzje i ważny kontekst potrzebny do kontynuowania rozmowy
    2. Utrzymaj podsumowanie w tym samym języku, co oryginalna rozmowa
    3. Celuj w około {target_tokens} tokenów
    4. Podaj podsumowanie bezpośrednio, bez wyjaśnień i meta-komentarzy
    5. Sformatuj podsumowanie jako informację kontekstową, która może być użyta do kontynuowania rozmowy
    6. Użyj języka: {locale}
    7. Zacznij wynik od wyraźnego wskaźnika, że jest to podsumowanie (np. „[Podsumowanie poprzedniej rozmowy]” lub odpowiednik w języku docelowym)
    8. Zachowaj ukończone wywołania narzędzi i ich wyniki. Uwzględnij nazwy narzędzi, istotne argumenty,
       faktyczne wyniki lub błędy oraz ważne ścieżki plików, adresy URL, identyfikatory i zmiany stanu. Nie
       zastępuj ich niejasnym stwierdzeniem, że użyto narzędzi.

    {additional_context}

    <conversation>
    {content}
    </conversation>
""".trimIndent()

/**
 * Same contract as `DefaultAssistantPrompt`: an untouched (or blank) built-in prompt upgrades, a
 * user-edited one is left exactly as written. Whitespace-insensitive, so an install that merely
 * reformatted the shipped text still upgrades.
 */
internal object CompressPromptDefaults {

    private val SHIPPED: List<String> = listOf(LEGACY_COMPRESS_PROMPT)

    fun isUntouched(prompt: String): Boolean {
        if (prompt.isBlank()) return true
        val normalized = normalize(prompt)
        return SHIPPED.any { normalize(it) == normalized }
    }

    fun upgrade(prompt: String): String = if (isUntouched(prompt)) DEFAULT_COMPRESS_PROMPT else prompt

    private fun normalize(text: String): String = text.replace(Regex("\\s+"), " ").trim()
}
