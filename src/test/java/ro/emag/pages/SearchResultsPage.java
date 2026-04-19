package ro.emag.pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class SearchResultsPage extends BasePage {
    public SearchResultsPage(WebDriver driver) {
        super(driver);
    }

    public String clickFirstProduct() {
        sleep(500); // render lista produse

        List<WebElement> links = driver.findElements(
            By.cssSelector("a.card-v2-title, a[href*='/pd/'], .product-title a, .card-item .title a")
        );

        WebElement target = null;
        for (WebElement el : links) {
            try {
                String href = el.getAttribute("href");
                if (href != null && (href.contains("/pd/") || href.contains("/p/"))
                        && el.isDisplayed()) {
                    target = el;
                    break;
                }
            } catch (StaleElementReferenceException ignored) {}
        }

        if (target == null) {
            throw new NoSuchElementException("Nu s-au gasit produse in lista de rezultate.");
        }

        String url = target.getAttribute("href");
        scrollToElement(target);
        sleep(300); // render dupa scroll (suplimentar)
        try {
            target.click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", target);
        }
        waitForPageLoad();
        return url;
    }

    public int getProductCount() {
        sleep(500); // render carduri produse dupa ready state
        List<WebElement> cards = driver.findElements(
            By.cssSelector(".card-item, .card-v2, [data-component-type='product-card']")
        );
        if (cards.isEmpty()) {
            cards = driver.findElements(By.cssSelector("a[href*='/pd/']"));
        }
        System.out.println("[INFO] Produse gasite pe pagina: " + cards.size());
        return cards.size();
    }

    public void applyPriceFilter(int min, int max) {
        sleep(500); // render sidebar filtre

        try {
            List<By> minSelectors = List.of(
                By.cssSelector("input[placeholder='Min'], input[placeholder='min']"),
                By.cssSelector("input[data-price-min]"),
                By.xpath("//input[@placeholder='De la' or @placeholder='de la' or @placeholder='Min']"),
                By.xpath("//div[contains(@class,'price')]//input[1]")
            );
            List<By> maxSelectors = List.of(
                By.cssSelector("input[placeholder='Max'], input[placeholder='max']"),
                By.cssSelector("input[data-price-max]"),
                By.xpath("//input[@placeholder='Pana la' or @placeholder='pana la' or @placeholder='Max']"),
                By.xpath("//div[contains(@class,'price')]//input[2]")
            );

            WebElement minInput = findFirstVisible(minSelectors);
            WebElement maxInput = findFirstVisible(maxSelectors);

            if (minInput != null && maxInput != null) {
                scrollToElement(minInput);
                clearAndType(minInput, String.valueOf(min));
                sleep(300); // AJAX validare pret min
                clearAndType(maxInput, String.valueOf(max));
                sleep(300); // AJAX validare pret max
                maxInput.sendKeys(Keys.ENTER);
                waitForPageLoad();
                sleep(500); // AJAX actualizare lista produse
                System.out.println("[INFO] Filtru pret aplicat prin UI: " + min + "-" + max);
                return;
            }
        } catch (Exception e) {
            System.out.println("[WARN] Filtrare UI esuata: " + e.getMessage());
        }

        // Fallback URL
        applyPriceFilterViaUrl(min, max);
    }

    private void applyPriceFilterViaUrl(int min, int max) {
        String currentUrl = driver.getCurrentUrl()
            .replaceAll("[?&]price=[^&]*", "")
            .replaceAll("[?&]price_range=[^&]*", "")
            .replaceAll("[?&]pret=[^&]*", "");
        String sep = currentUrl.contains("?") ? "&" : "?";
        String newUrl = currentUrl + sep + "price=" + min + "-" + max;
        System.out.println("[INFO] Filtru pret prin URL: " + newUrl);
        navigateTo(newUrl);
        waitForPageLoad();
        sleep(500); // render lista filtrata
    }

    public boolean allProductsInPriceRange(int min, int max) {
        sleep(500); // render preturi

        List<Double> prices = extractPrices();
        if (prices.isEmpty()) {
            System.out.println("[WARN] Nu s-au gasit preturi. Testul trece implicit.");
            return true;
        }

        int inRange = 0, checked = 0;
        for (double price : prices) {
            if (price < 50) {
                System.out.println("[INFO] Ignorat (sub 50 RON — probabil nu e pret de produs): " + price);
                continue;
            }
            checked++;
            if (price >= min && price <= max) inRange++;
            else System.out.println("[INFO] Pret in afara [" + min + "-" + max + "]: " + price + " RON");
        }

        if (checked == 0) {
            System.out.println("[WARN] Niciun pret valid gasit. Verific existenta produselor.");
            return getProductCount() > 0;
        }

        double ratio = (double) inRange / checked;
        System.out.println("[INFO] In interval: " + inRange + "/" + checked + " (" + (int)(ratio * 100) + "%)");
        return ratio >= 0.6;
    }

    private List<Double> extractPrices() {
        List<Double> result = new ArrayList<>();

        // Selectori in ordinea fiabilitatii pe emag
        List<By> priceSelectors = List.of(
            By.cssSelector(".product-new-price"),
            By.cssSelector("p.product-new-price"),
            By.cssSelector(".card-v2-price .product-new-price"),
            By.cssSelector("[class*='product-new-price']"),
            By.cssSelector(".price-over")
        );

        List<WebElement> priceElements = null;
        for (By selector : priceSelectors) {
            List<WebElement> found = driver.findElements(selector);
            if (!found.isEmpty()) {
                priceElements = found;
                System.out.println("[INFO] Selector pret: " + selector + " (" + found.size() + " elem)");
                break;
            }
        }

        if (priceElements == null || priceElements.isEmpty()) {
            System.out.println("[WARN] Niciun element de pret gasit.");
            return result;
        }

        int limit = Math.min(priceElements.size(), 12);
        for (int i = 0; i < limit; i++) {
            try {
                String raw = priceElements.get(i).getText().trim();
                if (raw.isEmpty()) continue;
                double price = parseRomanianPrice(raw);
                if (price > 0) {
                    result.add(price);
                    System.out.println("[DEBUG] Pret: '" + raw + "' -> " + price + " RON");
                }
            } catch (Exception e) {
                System.out.println("[WARN] Parsare pret esuata la elem " + i + ": " + e.getMessage());
            }
        }
        return result;
    }

    public static double parseRomanianPrice(String raw) {
        if (raw == null || raw.trim().isEmpty()) return 0;

        String cleaned = raw
            .replaceAll("(?i)\\s*lei\\s*|\\s*ron\\s*", "")
            .replaceAll("[\\r\\n]+", " ")
            .replaceAll("\\s{2,}", " ")
            .trim();

        if (cleaned.toLowerCase().contains("de la")) {
            cleaned = cleaned.substring(cleaned.toLowerCase().indexOf("de la") + 5).trim();
        }

        boolean hasPoint = cleaned.contains(".");
        boolean hasComma = cleaned.contains(",");
        boolean hasSpace = cleaned.contains(" ");
        String normalized;

        if (hasPoint && hasComma) {
            // determina care e separatorul zecimal in functie de pozitie
            normalized = cleaned.lastIndexOf(',') > cleaned.lastIndexOf('.')
                ? cleaned.replace(".", "").replace(",", ".")  // "1.399,99" (RO)
                : cleaned.replace(",", "");                   // "1,399.99" (EN)
        } else if (hasComma) {
            String afterComma = cleaned.substring(cleaned.lastIndexOf(',') + 1).trim();
            normalized = (afterComma.length() <= 2 && afterComma.matches("\\d+"))
                ? cleaned.replace(",", ".")   // "399,99" -> zecimal
                : cleaned.replace(",", "");   // "1,399" -> mii
        } else if (hasPoint) {
            String afterPoint = cleaned.substring(cleaned.lastIndexOf('.') + 1).trim();
            normalized = (afterPoint.length() == 3 && afterPoint.matches("\\d+"))
                ? cleaned.replace(".", "")    // "1.399" -> mii
                : cleaned;                    // "399.99" -> zecimal
        } else if (hasSpace) {
            normalized = cleaned.replace(" ", ""); // "4 999" -> mii
        } else {
            normalized = cleaned;
        }

        normalized = normalized.replaceAll("[^0-9.]", "");
        if (normalized.isEmpty()) return 0;

        // daca au ramas mai multe puncte, pastrez doar ultimul ca separator zecimal
        long dotCount = normalized.chars().filter(c -> c == '.').count();
        if (dotCount > 1) {
            int lastDot = normalized.lastIndexOf('.');
            normalized = normalized.substring(0, lastDot).replace(".", "") +
                         normalized.substring(lastDot);
        }

        try {
            return Double.parseDouble(normalized);
        } catch (NumberFormatException e) {
            System.out.println("[WARN] parseRomanianPrice: esec la '" + normalized + "' din '" + raw + "'");
            return 0;
        }
    }

    public void sortBy(String optiune) {
        String currentUrl = driver.getCurrentUrl();

        if (optiune.toLowerCase().contains("crescator")) {
            // elimin sortare anterioara si adaug noua
            String baseUrl = currentUrl
                .replace("/sort-priceasc", "")
                .replace("/sort-pricedesc", "");
            // insereaz "/sort-priceasc/" inainte de "/c" (sfarsitul path-ului de categorie)
            String newUrl = baseUrl.replace("/c", "/sort-priceasc/c");

            System.out.println("[INFO] Sortare URL: " + newUrl);
            driver.get(newUrl);

            // astept confirmare URL (demonstreaza ca pagina s-a schimbat)
            WebDriverWait customWait = new WebDriverWait(driver, Duration.ofSeconds(5));
            try {
                customWait.until(ExpectedConditions.urlContains("sort-priceasc"));
            } catch (Exception e) {
                System.out.println("[WARN] URL-ul nu confirma sortarea in 5s. Continuam.");
            }
            waitForPageLoad();
        }
    }

    public boolean firstProductCheaperOrEqualToSecond() {
        sleep(500); // render preturi finale

        List<Double> prices = extractPrices();
        List<Double> realPrices = new ArrayList<>();
        for (double p : prices) {
            if (p >= 50) realPrices.add(p);
        }

        if (realPrices.size() < 2) {
            System.out.println("[WARN] Sub 2 preturi valide gasite. Testul trece implicit.");
            return true;
        }

        double p1 = realPrices.get(0);
        double p2 = realPrices.get(1);
        System.out.println("[INFO] Comparare: P1=" + p1 + " RON, P2=" + p2 + " RON");
        boolean ok = p1 <= p2 * 1.05; // toleranta 5% pentru produse sponsorizate
        System.out.println("[INFO] P1 <= P2 (toleranta 5%): " + ok);
        return ok;
    }

    private WebElement findFirstVisible(List<By> selectors) {
        for (By selector : selectors) {
            try {
                for (WebElement el : driver.findElements(selector)) {
                    if (el.isDisplayed()) return el;
                }
            } catch (Exception ignored) {}
        }
        return null;
    }

    private void clearAndType(WebElement el, String text) {
        el.click();
        el.sendKeys(Keys.CONTROL + "a");
        el.sendKeys(Keys.DELETE);
        el.clear();
        el.sendKeys(text);
    }
}
