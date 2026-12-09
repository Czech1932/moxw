package me.rerere.rikkahub.data.ai.prompts

/**
 * Co biblioteka plików pyta model wizyjny podczas indeksowania obrazu.
 *
 * Celowo nie jest to [DEFAULT_OCR_PROMPT], mimo że ten sam model odpowiada na oba. Tamten służy do przekazania modelowi czatu *tekstu* zawartego w obrazie przesłanym przez użytkownika („Wyodrębnij cały widoczny tekst…”). Ten jest wywoływany raz na plik, bez kontekstu rozmowy, aby wygenerować coś, co później będzie można *znaleźć* — dlatego prosi o słowa, których szukałby człowiek, oraz o język, w którym by szukał.
 *
 * Domyślnie po chińsku, w przeciwieństwie do promptów odziedziczonych z upstreamu: produkt jest chińsko-centryczny, indeks jest przeszukiwany w języku, w którym pisze jego właściciel, a opis w złym języku to taki, który model osadzania musi przetłumaczyć, zanim cokolwiek dopasuje. Identyfikatory, kody błędów i nazwy plików są proszone dosłownie, ponieważ to właśnie te tokeny wyszukiwanie dopasowuje dokładnie.
 */
val DEFAULT_LIBRARY_IMAGE_PROMPT =
    """
    Opisz ten obraz w jednym akapicie, aby można go było później wyszukać.

    Wyjaśnij, czym jest i co się w nim znajduje, używając słów, których ktoś mógłby użyć do jego znalezienia:
    - Czym jest (zrzut ekranu, zdjęcie, wykres, schemat blokowy, skan, kod, ekran błędu itp.);
    - Do jakiej aplikacji, strony internetowej, projektu lub pliku należy;
    - Ważny tekst na obrazie: tytuły, komunikaty o błędach, nazwy funkcji lub klas, nazwy zmiennych, nazwy plików, przyciski i etykiety w interfejsie;
    - Temat, scena lub godne uwagi obiekty na obrazie.

    Bądź konkretny i bezpośredni. Kody błędów, nazwy funkcji, klasy, nazwy plików i inne identyfikatory przepisuj dosłownie, nie tłumacz ich ani nie zmieniaj.
    Zwróć tylko sam opis: nie witaj się, nie wyjaśniaj, co robisz, nie dodawaj komentarzy ani uprzejmości.
    """.trimIndent()
