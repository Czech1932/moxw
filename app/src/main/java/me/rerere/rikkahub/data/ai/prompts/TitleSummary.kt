package me.rerere.rikkahub.data.ai.prompts

internal val DEFAULT_TITLE_PROMPT = """
    Otrzymasz treść dialogu w bloku `<content>`.
    Musisz podsumować rozmowę między użytkownikiem a asystentem w formie krótkiego tytułu.
    1. Język tytułu powinien być zgodny z głównym językiem użytkownika
    2. Nie używaj znaków interpunkcyjnych ani innych symboli specjalnych
    3. Odpowiedz bezpośrednio tytułem
    4. Podsumuj w języku: {locale}
    5. Tytuł nie powinien przekraczać 10 znaków

    <content>
    {content}
    </content>
""".trimIndent()
