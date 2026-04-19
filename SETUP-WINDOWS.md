# Setup Windows — Rezolvare probleme

## Problema 1: gradlew.bat nu e recunoscut in PowerShell

In PowerShell trebuie prefixul `.\`:

```powershell
.\gradlew.bat test
```

Sau deschide **Command Prompt** (cmd.exe, nu PowerShell) si scrie:
```cmd
gradlew.bat test
```

Daca primesti eroarea "gradle-wrapper.jar not found", instaleaza Gradle global:
1. Descarca de la: https://gradle.org/releases/ (versiunea 8.7, binary-only)
2. Dezarhiveaza in `C:\gradle`
3. Adauga `C:\gradle\bin` la variabila PATH
4. Ruleaza din terminal: `gradle test` (fara gradlew.bat)

---

## Problema 2: cannot find Chrome binary

Eroarea `cannot find Chrome binary` inseamna ca Selenium nu gaseste Chrome.

### Pasul 1: Verifica unde e instalat Chrome

Deschide File Explorer si verifica daca exista:
- `C:\Program Files\Google\Chrome\Application\chrome.exe`
- `C:\Program Files (x86)\Google\Chrome\Application\chrome.exe`
- `%LOCALAPPDATA%\Google\Chrome\Application\chrome.exe`
  (adica `C:\Users\NUMELE_TAU\AppData\Local\Google\Chrome\Application\chrome.exe`)

### Pasul 2a: Daca Chrome e instalat, ruleaza cu calea explicita

**PowerShell:**
```powershell
.\gradlew.bat test "-Dchrome.binary=C:\Program Files\Google\Chrome\Application\chrome.exe"
```

**CMD:**
```cmd
gradlew.bat test -Dchrome.binary="C:\Program Files\Google\Chrome\Application\chrome.exe"
```

Inlocuieste calea cu cea reala de pe sistemul tau.

### Pasul 2b: Daca Chrome NU e instalat

Instaleaza Google Chrome de la: https://www.google.com/chrome

### Pasul 3: Alternativ — seteaza manual in cod

Deschide `src/test/java/ro/emag/pages/BasePage.java` si adauga dupa linia `WebDriverManager.chromedriver().setup();`:

```java
options.setBinary("C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe");
```

(cu calea reala de pe sistemul tau, backslash-urile duble sunt necesare in Java)

---

## Rulare din IntelliJ IDEA (alternativa la terminal)

1. File -> Open -> selecteaza folderul `selenium-emag`
2. Asteapta sincronizarea Gradle (bara de jos, cateva minute)
3. In bara laterala, du-te la: `src/test/java/ro/emag/runner/CucumberRunner.java`
4. Click dreapta pe fisier -> **Run 'CucumberRunner'**

IntelliJ gaseste Chrome automat in majoritatea cazurilor.

---

## Verificare rapida

Deschide CMD si ruleaza:
```cmd
where chrome
```
Daca returneaza o cale, Chrome e in PATH. Daca nu, cauta manual ca la Pasul 1.
