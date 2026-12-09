package me.rerere.rikkahub.data.ai.prompts

internal val DEFAULT_SUGGESTION_PROMPT = """
    Otrzymasz treść czatu w bloku `<content>`, zawierającą rozmowy między Użytkownikiem a asystentem AI.
    Musisz wcielić się w rolę **Użytkownika** i odpowiedzieć asystentowi, generując 3–5 odpowiednich i kontekstowo trafnych odpowiedzi, które pomogą asystentowi ulepszyć jego odpowiedzi.

    Zasady:
    1. Odpowiedz bezpośrednio sugestiami, nie dodawaj żadnego formatowania, oddzielaj sugestie znakami nowej linii, nie używaj formatowania listy markdown.
    2. Użyj języka: {locale}.
    3. Upewnij się, że każda sugestia jest poprawna.
    4. Każda sugestia nie powinna przekraczać 10 znaków.
    5. Naśladuj poprzedni styl konwersacji użytkownika.
    6. Działaj jako Użytkownik, a nie jako Asystent!

    <content>
    {content}
    </content>
""".trimIndent()
