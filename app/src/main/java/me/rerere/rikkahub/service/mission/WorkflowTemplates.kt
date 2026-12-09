package me.rerere.rikkahub.service.mission

/**
 * Built-in workflow documents for the workbench.
 *
 * A mission is only as good as its playbook. Shipping an empty `workflows/` folder forced every
 * user to invent the same six documents, so the app seeds a small library of real ones the first
 * time a mission workspace is created. They are ordinary Markdown files: the user can edit,
 * rename or delete them, and the launcher treats an edit as the new truth on the next round.
 *
 * Conventions shared by every template:
 * - The six sections match [MissionWorkflowDocs.template] so the editor and the model see the
 *   same shape.
 * - Steps are ordered and each one names an observable result, because a step that cannot be
 *   checked is a step the model will skip.
 * - The acceptance section is written as checkboxes so it can be copied into the mission's
 *   acceptance criteria.
 * - The last section always resolves conflict in favour of the mission goal.
 */
object WorkflowTemplates {

    data class Template(
        /** Stable id, also the default file stem. */
        val id: String,
        /** Short name shown in the workflow library. */
        val name: String,
        /** Grouping label in the library. */
        val category: String,
        /** One-line description for the list row. */
        val summary: String,
        /** Full Markdown body written to `workflows/<id>.md`. */
        val body: String,
    ) {
        /** File name the template is seeded under. */
        val fileName: String get() = "$id.md"
    }

    val ALL: List<Template> = listOf(
        Template(
            id = "coding",
            name = "Implementacja kodu",
            category = "Programowanie",
            summary = "Od wymagań do działającego kodu: najpierw przeczytaj bazę kodu, potem wdrażaj małymi krokami, na końcu zweryfikuj ścieżkę użytkownika.",
            body = """
# Implementacja kodu

## Cel
Zamień wymagania w działający, łatwy w utrzymaniu kod i zweryfikuj go na rzeczywistej ścieżce.

## Dane wejściowe
- Wymagania i kryteria akceptacji (cel tego zadania)
- Lokalizacja bazy kodu, stack technologiczny, polecenia kompilacji/testów
- Niezmienialne moduły, wymagania dotyczące kompatybilności, termin

## Kroki
1. Czytaj kod: Zlokalizuj powiązane moduły, istniejące implementacje, wywołujących i testy; najpierw powtórz obecne zachowanie, zanim zaczniesz działać.
2. Określ plan: Wypisz minimalne niezbędne zmiany, jasno określ zakres wpływu; oznacz niepewne założenia.
3. Wdrażaj małymi krokami: Na każdym kroku zmieniaj tylko jeden aspekt, zachowaj spójność ze stylem projektu, nie wykonuj niepowiązanych refaktoryzacji.
4. Testuj samodzielnie: Uruchom istniejące kompilacje, testy jednostkowe, lint lub skrypt minimalnej reprodukcji; w przypadku niepowodzenia najpierw przeczytaj błąd, a następnie popraw.
5. Regresja: Sprawdź, czy zmiany wpływają na sąsiednie funkcje, szczególnie na gałęzie błędów i puste dane.
6. Dostarcz: Podaj zmienione pliki, wyjaśnienie kluczowych zmian (diff), polecenia weryfikacyjne i wyniki.

## Rezultaty
- Zmiany w kodzie (z podaniem ścieżek plików)
- Niezbędne testy lub przypadki użycia
- Opis zmian w `docs/` lub na osi czasu zadania: co zostało zmienione, dlaczego i jak zweryfikowano

## Akceptacja
- [ ] Każdy punkt akceptacji z wymagań ma odpowiadające mu zachowanie
- [ ] Polecenia kompilacji/testów zostały faktycznie uruchomione, a wyniki zapisane
- [ ] Brak niewyjaśnionych destrukcyjnych zmian lub niepowiązanych plików
- [ ] Znane ograniczenia i pozostałe ryzyka zostały opisane

## Uwagi
- Nie przepisuj modułu bez wcześniejszego przeczytania kodu.
- Nie twierdź, że nieuruchomione testy zakończyły się sukcesem.
- W przypadku konfliktu między procesem a celem zadania, priorytet ma cel zadania, co należy wyjaśnić na osi czasu.
""".trimIndent(),
        ),
        Template(
            id = "bugfix",
            name = "Usuwanie błędów",
            category = "Programowanie",
            summary = "Najpierw odtwórz, potem napraw: ustal minimalną reprodukcję, znajdź główną przyczynę, udowodnij, że problem nie występuje ponownie.",
            body = """
# Usuwanie błędów

## Cel
Znajdź główną przyczynę błędu i napraw go, jednocześnie udowadniając, że poprawka jest skuteczna i nie wprowadza nowych regresji.

## Dane wejściowe
- Objawy, komunikaty błędów, kroki do reprodukcji, częstotliwość występowania
- Powiązane logi, wersja, informacje o urządzeniu/środowisku
- Oczekiwane zachowanie i wpływ na działalność

## Kroki
1. Reprodukcja: Stabilnie odtwórz błąd za pomocą minimalnych kroków; jeśli nie możesz go odtworzyć, najpierw dodaj logi lub zawęź warunki.
2. Lokalizacja: Śledź łańcuch wywołań od miejsca błędu na zewnątrz, rozróżnij „warunek wyzwalający” i „główną przyczynę”, nie zatrzymuj się na pierwszej podejrzanej linii.
3. Hipoteza i weryfikacja: Weryfikuj jedną hipotezę na raz, zapisuj dowody (logi, punkty przerwania, eksperymenty).
4. Poprawka: Dokonaj minimalnej poprawki głównej przyczyny; w razie potrzeby dodaj zabezpieczenia, ale nie ukrywaj problemu poprzez ignorowanie wyjątków.
5. Regresja: Dodaj test lub powtarzalne sprawdzenie obejmujące ten błąd, uruchom powiązany zestaw testów.
6. Retrospekcja: Opisz główną przyczynę, zakres wpływu, punkty poprawki i środki zapobiegawcze na przyszłość.

## Rezultaty
- Poprawka (diff) i wyjaśnienie
- Kroki minimalnej reprodukcji (niepowodzenie przed poprawką, sukces po poprawce)
- Test regresyjny lub skrypt sprawdzający

## Akceptacja
- [ ] Oryginalne kroki reprodukcji kończą się sukcesem po poprawce
- [ ] Główna przyczyna jest poparta dowodami, a nie tylko stwierdzeniem „naprawiono i działa”
- [ ] Powiązane testy przechodzą, nieuruchomione części zostały wyjaśnione
- [ ] Zakres wpływu i sposób wycofania zmian zostały zapisane

## Uwagi
- Nie zmieniaj kodu na ślepo bez reprodukcji.
- Nie rozszerzaj poprawki jednego błędu na zakrojoną na szeroką skalę refaktoryzację.
- W przypadku konfliktu między procesem a celem zadania, priorytet ma cel zadania, co należy wyjaśnić na osi czasu.
""".trimIndent(),
        ),
        Template(
            id = "visual",
            name = "Twórczość wizualna",
            category = "Sztuka",
            summary = "Od moodboardu do gotowego zestawu: najpierw określ język wizualny, potem generuj, selekcjonuj, ujednolicaj i dostarczaj.",
            body = """
# Twórczość wizualna

## Cel
Stwórz spójny stylistycznie, gotowy do użycia zestaw prac wizualnych (ilustracje, plakaty, postacie, koncepcje interfejsu itp.).

## Dane wejściowe
- Przeznaczenie, rozmiar/proporcje, format dostawy
- Temat, emocje, odbiorcy, elementy, które muszą się pojawić
- Obrazy referencyjne lub słowa kluczowe stylu; elementy zabronione

## Kroki
1. Określ kierunek: Opisz język wizualny za pomocą 3-5 słów kluczowych (kompozycja, oświetlenie, materiał, kolor, faktura).
2. Stwórz próbki: Najpierw wygeneruj szkice o niskiej rozdzielczości lub 2-3 kierunki, porównaj, a następnie zainwestuj w dopracowanie.
3. Finalizacja: Ustal kompozycję i paletę kolorów, zapisz możliwe do ponownego użycia prompty/parametry/źródła materiałów.
4. Zestaw: Rozszerz o wymagane rozmiary i warianty w tym samym języku wizualnym, zachowując spójność postaci, źródła światła i palety kolorów.
5. Sprawdzenie: Powiększ i sprawdź dłonie, tekst, krawędzie, powtarzające się tekstury i inne typowe wady; w razie potrzeby wykonaj lokalny retusz.
6. Dostarcz: Wyeksportuj w docelowym formacie, dołącz pliki źródłowe, prompty i informacje o licencjach/materiałach.

## Rezultaty
- Gotowe obrazy (w uzgodnionym rozmiarze i formacie)
- Pliki źródłowe/projektowe
- Lista promptów, parametrów i materiałów referencyjnych

## Akceptacja
- [ ] Temat i wymagane elementy są kompletne, elementy zabronione nie występują
- [ ] Zestaw prac ma spójny styl
- [ ] Brak rozmycia, literówek i oczywistych błędów strukturalnych w docelowym rozmiarze
- [ ] Format dostawy i nazewnictwo są zgodne z ustaleniami

## Uwagi
- Nie używaj bezpośrednio materiałów chronionych prawem autorskim o nieznanym pochodzeniu.
- Nie traktuj szkiców o niskiej rozdzielczości jako ostatecznej dostawy.
- W przypadku konfliktu między procesem a celem zadania, priorytet ma cel zadania, co należy wyjaśnić na osi czasu.
""".trimIndent(),
        ),
        Template(
            id = "writing",
            name = "Twórczość literacka",
            category = "Literatura",
            summary = "Od pomysłu do gotowego tekstu: najpierw postacie i konflikt, potem sceny, na końcu ujednolicenie tonu i rytmu.",
            body = """
# Twórczość literacka

## Cel
Ukończ dzieło literackie o spójnym tonie, wiarygodnych postaciach i wyraźnym rozwoju (opowiadanie, rozdział, scenariusz itp.).

## Dane wejściowe
- Gatunek, długość, docelowy czytelnik, scena publikacji
- Temat i ton emocjonalny; treści, które muszą się pojawić/zostać zakazane
- Istniejące ustawienia, biografie postaci, poprzednie teksty (jeśli istnieją)

## Kroki
1. Zbuduj szkielet: Historia w jednym zdaniu (kto czego chce, co stoi na przeszkodzie, jaka jest cena).
2. Określ postacie: Pragnienia, lęki, sposób mówienia głównych bohaterów; postaci drugoplanowe zachowaj tylko w funkcji popychania fabuły.
3. Ułóż sceny: Dla każdej sceny jasno określ „stan wejściowy → konflikt → zmiana → stan wyjściowy”, usuń sceny, które niczego nie zmieniają.
4. Napisz pierwszy szkic: Napisz całą scenę za jednym razem, nie poleruj wielokrotnie początku na etapie szkicu.
5. Redakcja: Sprawdź spójność punktu widzenia, spójność osi czasu, zgodność dialogów z postaciami, czy zakończenie spełnia obietnicę początku.
6. Czytanie na głos: Przeczytaj całość, usuń powtórne wyjaśnienia i nagromadzenie przymiotników, sprawdź rytm.

## Rezultaty
- Gotowy tekst (Markdown lub uzgodniony format)
- Biografie postaci/ustawienia
- Opis poprawek: co zostało zmienione i dlaczego

## Akceptacja
- [ ] Problem postawiony na początku zostaje rozwiązany w zakończeniu
- [ ] Główne postacie mają rozpoznawalne pragnienia i zmiany
- [ ] Punkt widzenia, czas i osoba są spójne
- [ ] Długość i format są zgodne z ustaleniami

## Uwagi
- Nie używaj podsumowania zamiast sceny, nie używaj wyjaśnienia zamiast działania.
- Nie naśladuj unikalnego stylu żyjących autorów w stopniu umożliwiającym ich rozpoznanie.
- W przypadku konfliktu między procesem a celem zadania, priorytet ma cel zadania, co należy wyjaśnić na osi czasu.
""".trimIndent(),
        ),
        Template(
            id = "research",
            name = "Analiza i badania",
            category = "Badania",
            summary = "Najpierw zadaj właściwe pytania, potem znajdź źródła pierwotne, zweryfikuj krzyżowo i wyciągnij wykonalne wnioski.",
            body = """
# Analiza i badania

## Cel
Odpowiedz na jasno określone pytanie decyzyjne, poprzyj wnioski wiarygodnymi źródłami i przedstaw wykonalne zalecenia.

## Dane wejściowe
- Pytanie decyzyjne i scenariusz użycia
- Zakres czasowy, geograficzny, przedmiotowy
- Istniejące materiały, źródła, które należy wykluczyć

## Kroki
1. Podziel problem: Podziel duży problem na 3-6 weryfikowalnych podproblemów, jasno określ, jakie dowody są potrzebne dla każdego z nich.
2. Znajdź źródła: Preferuj źródła pierwotne (oficjalna dokumentacja, surowe dane, oświadczenia stron), zapisuj daty publikacji.
3. Weryfikacja krzyżowa: Kluczowe liczby powinny mieć co najmniej dwa niezależne źródła; w przypadku konfliktu wyjaśnij różnice i powody wyboru.
4. Zbuduj strukturę: Zorganizuj dowody według podproblemów, rozróżnij fakty, wnioski i hipotezy.
5. Wyciągnij wnioski: Przedstaw zalecane rozwiązanie, warunki zastosowania, główne ryzyka i niewskazane działania.
6. Dokumentuj: Zachowaj linki, daty dostępu, kluczowe fragmenty, aby ułatwić weryfikację.

## Rezultaty
- Raport z badań (wnioski na początku, z dowodami)
- Lista źródeł (link + data + ocena wiarygodności)
- Wykonalne zalecenia i kolejne kroki

## Akceptacja
- [ ] Każdy wniosek można prześledzić do źródła lub procesu obliczeniowego
- [ ] Kluczowe liczby zostały zweryfikowane krzyżowo
- [ ] Fakty, wnioski i hipotezy są wyraźnie oznaczone
- [ ] Raport odpowiada na pierwotne pytanie decyzyjne

## Uwagi
- Nie traktuj streszczeń wyszukiwania jako oryginalnego tekstu, nie cytuj linków, których nie można otworzyć.
- Nie ukrywaj dowodów sprzecznych z wnioskami.
- W przypadku konfliktu między procesem a celem zadania, priorytet ma cel zadania, co należy wyjaśnić na osi czasu.
""".trimIndent(),
        ),
        Template(
            id = "media",
            name = "Wideo i audio",
            category = "Produkcja treści",
            summary = "Od scenariusza do gotowego filmu: najpierw rytm i scenorys, potem lektor/muzyka, renderowanie, sprawdzanie i dostawa.",
            body = """
# Produkcja wideo i audio

## Cel
Stwórz dzieło wideo lub audio o kompletnym rytmie, zsynchronizowanym dźwiękiem i obrazem, gotowe do publikacji.

## Dane wejściowe
- Platforma, czas trwania, format obrazu, format dostawy
- Temat, odbiorcy, informacje, które muszą się pojawić
- Materiały, lektor/muzyka, wymagania dotyczące napisów

## Kroki
1. Napisz scenariusz: Napisz scenorys lub akapity według schematu „haczyk → rozwinięcie → zwrot → zakończenie”, oznacz czas trwania każdej sekcji.
2. Przygotuj materiały: Utwórz osobne katalogi dla obrazu, lektora, muzyki i efektów dźwiękowych, zapisuj źródła i licencje.
3. Zgrubny montaż: Najpierw złóż strukturę według scenariusza, upewnij się, że informacje są kompletne, a następnie zajmij się rytmem.
4. Dopracowanie: Ujednolić głośność, napisy, przejścia, kolory; sprawdź synchronizację dźwięku i obrazu oraz czarne klatki.
5. Eksport: Eksportuj zgodnie z wymaganiami platformy, sprawdź rozdzielczość, bitrate, głośność, pierwszą i ostatnią klatkę.
6. Dostarcz: Dołącz scenariusz, listę materiałów, pliki projektowe i gotowy film.

## Rezultaty
- Gotowy film (uzgodniony format i rozdzielczość)
- Scenariusz/scenorys
- Lista materiałów i licencji

## Akceptacja
- [ ] Czas trwania, format obrazu i format są zgodne z wymaganiami platformy
- [ ] Dźwięk i obraz są zsynchronizowane, brak przesterowań, czarnych klatek, literówek
- [ ] Napisy są zgodne z wypowiedzią
- [ ] Źródła materiałów są identyfikowalne

## Uwagi
- Nie używaj nieautoryzowanej muzyki, czcionek i materiałów wideo.
- Nie publikuj bez sprawdzenia głośności.
- W przypadku konfliktu między procesem a celem zadania, priorytet ma cel zadania, co należy wyjaśnić na osi czasu.
""".trimIndent(),
        ),
        Template(
            id = "automation",
            name = "Operacje i automatyzacja",
            category = "Automatyzacja operacji",
            summary = "Zamień powtarzalne procesy w zaplanowane, sprawdzalne zadania automatyczne z możliwością przywrócenia po awarii.",
            body = """
# Operacje i automatyzacja

## Cel
Zamień powtarzalny proces w stabilne, obserwowalne zadanie automatyczne z możliwością przywrócenia po awarii.

## Dane wejściowe
- Warunki wyzwalające (czas, zdarzenie, ręczne)
- Dane wejściowe i cele wyjściowe
- Sposób postępowania w przypadku awarii i obiekty powiadomień

## Kroki
1. Narysuj proces: Zapisz obecny stan jako kroki, oznacz punkty decyzji manualnych, zależności zewnętrzne i punkty awarii.
2. Określ granice: Jasno określ, co robi zadanie automatyczne, a czego nie robi; osobno oznacz kroki wymagające potwierdzenia przez człowieka.
3. Najpierw uruchom ręcznie: Wykonaj proces ręcznie na prawdziwych danych, zapisz czas i wyniki każdego kroku.
4. Automatyzacja: Przekształć w skrypt/narzędzie, dodaj walidację danych wejściowych, idempotencję, limity czasu i limity ponownych prób.
5. Dodaj obserwowalność: Zapisuj status, czas trwania i lokalizację produktów każdego uruchomienia; w przypadku awarii powinno być widać, na którym etapie utknęło.
6. Uruchomienie testowe: Uruchom 2-3 razy z rzędu, obejmując puste dane, powtórne wyzwolenia i awarie zewnętrzne.
7. Dostarcz: Instrukcja uruchamiania, sposób wycofania zmian, punkt wejścia do konserwacji.

## Rezultaty
- Skrypt/konfiguracja zadania automatyzacji
- Logi uruchomień i katalog produktów
- Podręcznik operacyjny (jak wstrzymać, uruchomić ponownie, wycofać zmiany)

## Akceptacja
- [ ] Wyniki wielu kolejnych uruchomień są spójne (idempotencja)
- [ ] Awarie zewnętrzne mają jasne komunikaty o błędach i ścieżki odzyskiwania
- [ ] Kluczowe kroki mają logi do sprawdzenia
- [ ] Punkty wymagające potwierdzenia manualnego nie są po cichu pomijane

## Uwagi
- Nie modyfikuj masowo danych produkcyjnych bez kopii zapasowej.
- Nie ustawiaj nieograniczonych ponownych prób ani nieskończonych pętli.
- W przypadku konfliktu między procesem a celem zadania, priorytet ma cel zadania, co należy wyjaśnić na osi czasu.
""".trimIndent(),
        ),
    )

    /** Lookup by id or Chinese/English name, case-insensitive. Null when unknown. */
    fun find(key: String): Template? {
        val normalized = key.trim().removeSuffix(".md")
        if (normalized.isBlank()) return null
        return ALL.firstOrNull { template ->
            template.id.equals(normalized, ignoreCase = true) ||
                template.name.equals(normalized, ignoreCase = true)
        }
    }

    /** `id.md` for every template, in declaration order. */
    fun fileNames(): List<String> = ALL.map { it.fileName }
}
