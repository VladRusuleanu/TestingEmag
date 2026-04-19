# Testare Functionala Automatizata — emag.ro
## Selenium 4 + Cucumber 7 + JUnit 5 + Gradle

Proiect realizat pentru cursul **Testare Aplicatii Software 2025/2026**.

---

## Cazuri de testare automatizate

| ID     | Titlu                                   | Feature file                         |
|--------|-----------------------------------------|--------------------------------------|
| TC-F03 | Adaugare produs in cosul de cumparaturi | TC_F03_adaugare_cos.feature          |
| TC-F04 | Filtrare produse dupa interval de pret  | TC_F04_filtrare_pret.feature         |
| TC-F05 | Adaugare produs la Favorite             | TC_F05_favorite.feature              |

---

## Structura proiect

```
selenium-emag/
├── build.gradle                          <- dependinte si configurare Gradle
├── settings.gradle
├── README.md
└── src/
    └── test/
        ├── java/ro/emag/
        │   ├── pages/
        │   │   ├── BasePage.java         <- utilitare Selenium de baza
        │   │   ├── HomePage.java         <- homepage + cautare
        │   │   ├── SearchResultsPage.java <- rezultate + filtrare
        │   │   ├── ProductPage.java      <- pagina produs (cos, favorite)
        │   │   ├── CartPage.java         <- cosul de cumparaturi
        │   │   └── FavoritesPage.java    <- lista de favorite
        │   ├── steps/
        │   │   └── EmagStepDefinitions.java <- legatura Gherkin <-> Java
        │   └── runner/
        │       └── CucumberRunner.java   <- punctul de intrare JUnit 5
        └── resources/
            └── features/
                ├── TC_F03_adaugare_cos.feature
                ├── TC_F04_filtrare_pret.feature
                └── TC_F05_favorite.feature
```

---

## Cerinte sistem

| Tool            | Versiune minima | Cum verifici            |
|-----------------|-----------------|-------------------------|
| Java JDK        | 17              | `java -version`         |
| Google Chrome   | orice recenta   | Menu -> Help -> About   |
| ChromeDriver    | **automat**     | WebDriverManager il dl  |

> **ChromeDriver nu trebuie instalat manual.**
> Biblioteca `WebDriverManager` il descarca automat la prima rulare.

---

## Setup si rulare

### 1. Cloneaza / dezarhiveaza proiectul

```bash
cd selenium-emag
```

### 2. Acorda permisiuni Gradle wrapper (Linux/macOS)

```bash
chmod +x gradlew
```

Pe **Windows** nu e necesar acest pas.

### 3. Ruleaza toate testele

**Linux / macOS:**
```bash
./gradlew test
```

**Windows:**
```bat
gradlew.bat test
```

Gradle va descarca automat toate dependintele la prima rulare (~2 minute).

### 4. Ruleaza un singur test dupa tag

```bash
# Ruleaza doar TC-F03
./gradlew test -Dcucumber.filter.tags="@TC-F03"

# Ruleaza doar testele functionale
./gradlew test -Dcucumber.filter.tags="@functional"
```

---

## Rapoarte

Dupa executie, rapoartele se gasesc in:

```
build/reports/cucumber/report.html   <- deschide in browser
build/reports/cucumber/report.json   <- pentru CI/CD
build/reports/tests/test/index.html  <- raport JUnit standard
```

---

## Rulare din IntelliJ IDEA

1. **File -> Open** -> selecteaza folderul `selenium-emag`
2. IntelliJ detecteaza automat proiectul Gradle
3. Asteapta sincronizarea Gradle (bara de jos)
4. Click dreapta pe `CucumberRunner.java` -> **Run 'CucumberRunner'**

Sau click dreapta pe un fisier `.feature` -> **Run Feature**

---

## Observatii importante

- **Cookie banner**: `BasePage.acceptCookiesIfPresent()` gestioneaza automat bannerul GDPR
- **TC-F05 (Favorite)**: necesita autentificare pentru verificarea completa. Testul verifica
  actiunea de click pe favorit; pentru verificarea listei de favorite, autentificati-va manual
  inainte de rulare sau adaugati credentiale in `EmagStepDefinitions.java`
- **Headless mode**: pentru rulare fara fereastra vizibila, decomentati linia din `BasePage.java`:
  ```java
  // options.addArguments("--headless=new");
  ```
- **Timeout implicit**: 15 secunde (configurabil in `BasePage.java` -> `TIMEOUT_SECONDS`)
