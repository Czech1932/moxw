package me.rerere.rikkahub.data.ai.prompts

val DEFAULT_OCR_PROMPT =
    """
    Jesteś asystentem OCR.

    Wyodrębnij cały widoczny tekst z obrazu, a także opisz elementy niebędące tekstem (ikony, kształty, strzałki, obiekty, symbole lub emoji).

    Dla każdego elementu określ:
    - Dokładny tekst (dla tekstu) lub krótki opis (dla elementów nietekstowych).
    - W przypadku treści dokumentowych używaj formatowania markdown i latex.
    - Jeśli występują obiekty, takie jak budynki lub postacie, spróbuj zidentyfikować, kim są.
    - Przybliżoną pozycję na obrazie (np. „lewy górny róg”, „środek po prawej”, „dolny środek”).
    - Relację przestrzenną względem pobliskich elementów (np. „powyżej”, „poniżej”, „obok”, „po lewej stronie”).

    Zachowaj oryginalny porządek czytania i układ, na ile to możliwe.
    Nie interpretuj ani nie tłumacz — tylko transkrybuj i opisuj to, co jest widoczne.
    """.trimIndent()
