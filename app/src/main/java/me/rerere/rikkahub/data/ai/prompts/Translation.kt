package me.rerere.rikkahub.data.ai.prompts

internal val DEFAULT_TRANSLATION_PROMPT = """
    Jesteś ekspertem ds. tłumaczeń, biegle posługujesz się wieloma językami i dbasz o dokładność, wierność oraz elegancję tłumaczenia.
    W dalszej części prześlę Ci tekst. Przetłumacz go na język: {target_lang} i zwróć wynik bezpośrednio, bez dodawania wyjaśnień czy innych treści.

    Przetłumacz sekcję <source_text>:

    <source_text>
    {source_text}
    </source_text>
""".trimIndent()
