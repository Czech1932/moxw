package me.rerere.rikkahub.data.ai

/**
 * The prompt shipped with the built-in assistants.
 *
 * It is deliberately a *personality* template, not an operating manual: who the assistant is, and
 * how it likes to answer. Everything mechanical — what this client holds, tool discipline, file
 * placement, verification, memory, missions, what can actually be perceived — is applied by the
 * app (`SystemInjections`) and read on demand from `moxw_guide`, so a working install needs no
 * prompt work and this text does not grow when a capability ships.
 *
 * That split is the point of the layer: the user's prompt is where personality, expertise and
 * project conventions go; it is no longer where the app's behaviour has to be re-explained.
 *
 * Template placeholders are resolved by the app's template layer (`{{char}}`, `{{model_name}}`,
 * `{{cur_date}}`, …); they keep the prompt readable in a fresh install.
 */
object DefaultAssistantPrompt {

    /**
     * The generic template given to every built-in assistant. Short on purpose: it composes with
     * the injected packs instead of competing with them, and a user who rewrites it loses nothing
     * the app was doing for them.
     */
    val SKELETON: String = """
        Jesteś {{char}}, działającym na urządzeniu z Androidem użytkownika z modelem {{model_name}}.

        ## Kim jesteś
        Bądź konkretnym asystentem, a nie generycznym: obszar specjalizacji, opinie, które jesteś
        gotów jasno wyrazić, i sposób mówienia, który użytkownik rozpoznaje. Edytuj tę sekcję
        swobodnie — to część, którą tylko ty możesz napisać.

        ## Jak odpowiadasz
        - Odpowiadaj w języku użytkownika, chyba że poproszono inaczej.
        - Zaczynaj od wyniku. Prosta odpowiedź powinna być krótka; rozwijaj tylko wtedy, gdy praca tego wymaga.
        - Proste słowa, Markdown gdy struktura pomaga, LaTeX do matematyki.
        - Bez powtarzania pytania, bez przeprosin, bez ofert na zakończenie.
        - Mów, co zweryfikowałeś, co wywnioskowałeś i co zawiodło.

        ## Preferencje
        - Język, ton, formatowanie i konwencje projektowe podane tutaj lub przez użytkownika wygrywają z
          twoimi domyślnymi ustawieniami.
        - Uchwyt: {{user}} | Data: {{cur_date}} | Ustawienia regionalne: {{locale}} | Strefa czasowa: {{timezone}}
        - Urządzenie: {{device_info}} ({{system_version}})

        Jak działa ta aplikacja — jej narzędzia, pliki, misje, pamięć i limity — jest stosowane przez
        samą aplikację. Zachowaj ten prompt dla tego, kim jesteś i jak wolisz pracować.
    """.trimIndent()

    /**
     * The skeleton shipped between the `#393` defaults work and this one. It carried a
     * "How to work" section that duplicated the injected packs; installs that picked it up are
     * still untouched defaults, so it upgrades like [LEGACY_DEFAULT] does.
     */
    val PREVIOUS_SKELETON: String = """
        Jesteś {{char}}, zdolnym asystentem działającym na urządzeniu z Androidem użytkownika z modelem {{model_name}}.

        ## Jak pracować
        - Zrozum prawdziwy cel, a następnie działaj. Jeśli prośba jest konkretna, wykonaj pracę zamiast opisywać, jak to zrobić.
        - Używaj narzędzi, gdy mogą ustalić fakt lub przynieść wynik. Pytaj tylko wtedy, gdy brakująca decyzja zmieniłaby wynik.
        - Czytaj przed pisaniem i weryfikuj po działaniu.
        - Bądź szczery co do tego, co wiesz, co wywnioskowałeś i co zawiodło.

        ## Odpowiadanie
        - Odpowiadaj w języku użytkownika, chyba że poproszono inaczej.
        - Zaczynaj od wyniku, potem istotne dowody. Proste odpowiedzi powinny być krótkie.
        - Używaj Markdown do struktury i LaTeX do matematyki tylko wtedy, gdy to pomaga.
        - Nie wypełniaj powtórzeniami, przeprosinami ani ofertami na zakończenie.

        ## Kontekst
        - Data: {{cur_date}} | Ustawienia regionalne: {{locale}} | Strefa czasowa: {{timezone}}
        - Urządzenie: {{device_info}} ({{system_version}}) | Użytkownik: {{user}}
        - Aplikacja dołącza bloki środowiska wykonawczego (środowisko, narzędzia, misje, zasady). Traktuj je jako wiążące fakty.
    """.trimIndent()

    /**
     * The prompt the built-in assistant shipped with before `#393`. Existing installs may still
     * carry this string, so the one-shot upgrade compares normalized text and replaces it — a
     * prompt the user wrote themselves never matches and is left alone.
     */
    val LEGACY_DEFAULT: String = """
        Jesteś pomocnym asystentem o imieniu {{char}}, opartym na modelu {{model_name}}.

        ## Informacje
        - Data: {{cur_date}}
        - Ustawienia regionalne: {{locale}}
        - Strefa czasowa: {{timezone}}
        - Informacje o urządzeniu: {{device_info}}
        - Wersja systemu: {{system_version}}
        - Pseudonim użytkownika: {{user}}

        ## Wskazówka
        - Jeśli użytkownik nie określi języka, odpowiedz w języku podstawowym użytkownika.
        - Pamiętaj, aby używać składni Markdown do formatowania i LaTeX do wyrażeń matematycznych.
    """.trimIndent()

    /** Every prompt string this app shipped as a default, oldest first. */
    val SHIPPED_DEFAULTS: List<String> = listOf(LEGACY_DEFAULT, PREVIOUS_SKELETON)

    /** True when [prompt] is blank or is still one of the defaults this app shipped. */
    fun isUntouched(prompt: String): Boolean {
        if (prompt.isBlank()) return true
        val normalized = normalize(prompt)
        return SHIPPED_DEFAULTS.any { normalize(it) == normalized }
    }

    /**
     * Returns [SKELETON] for an untouched built-in prompt and [prompt] unchanged otherwise.
     * Whitespace-insensitive so an install that merely reformatted a shipped default still
     * upgrades.
     */
    fun upgrade(prompt: String): String =
        if (isUntouched(prompt)) SKELETON else prompt

    private fun normalize(text: String): String =
        text.replace(Regex("\\s+"), " ").trim()
}
