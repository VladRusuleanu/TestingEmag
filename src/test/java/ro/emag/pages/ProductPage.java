package ro.emag.pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class ProductPage extends BasePage {
    public ProductPage(WebDriver driver) {
        super(driver);
    }

    public String getProductTitle() {
        sleep(500);
        List<By> titleSelectors = List.of(
            By.cssSelector("h1.page-title"),
            By.cssSelector("h1[class*='product-title']"),
            By.cssSelector(".product-name h1"),
            By.cssSelector("h1")
        );
        for (By sel : titleSelectors) {
            List<WebElement> els = driver.findElements(sel);
            if (!els.isEmpty()) {
                String text = els.get(0).getText().trim();
                if (!text.isEmpty()) return text;
            }
        }
        return driver.getTitle().trim();
    }

    public void addToCart() {
        By addBtnLocator = By.xpath(
            "//button[contains(@class,'add-to-cart') " +
            "or contains(@data-add-to-cart,'true') " +
            "or contains(translate(.,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'cos')]"
        );
        try {
            WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(addBtnLocator));
            scrollToElement(btn);
            // Click JS: forteaza actiunea chiar daca un overlay acopera butonul
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
            System.out.println("[INFO] Click pe butonul 'Adauga in cos' (JavaScript).");
        } catch (TimeoutException e) {
            System.out.println("[WARN] Buton 'Adauga in cos' nu a putut fi gasit in DOM.");
        }
    }

    public void handlePostAddPopups() {
        By closeSelector = By.cssSelector(
            "button.close, .modal-close, .popup-close, " +
            "[data-dismiss='modal'], " +
            "button[aria-label='Close'], button[aria-label='Inchide'], " +
            ".fancybox-close"
        );
        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(3));
            WebElement closeBtn = shortWait.until(
                ExpectedConditions.visibilityOfElementLocated(closeSelector)
            );
            closeBtn.click();
            System.out.println("[INFO] Popup inchis.");
        } catch (TimeoutException ignored) {
            // niciun popup in 3 secunde. continuare
        }
    }

    public boolean isProductAddedToCart() {
        try {
            WebDriverWait customWait = new WebDriverWait(driver, Duration.ofSeconds(5));
            return customWait.until(driver -> {
                List<WebElement> badges = driver.findElements(
                    By.cssSelector("#my_cart .jewel, #my_cart span[class*='badge'], .cart-badge")
                );
                for (WebElement badge : badges) {
                    try {
                        String txt = badge.getText().trim();
                        if (!txt.isEmpty() && !txt.equals("0")) return true;
                    } catch (StaleElementReferenceException ignored) {
                        // Elementul s-a reincarcat — ignor si reincarc
                    }
                }
                return false;
            });
        } catch (TimeoutException e) {
            System.out.println("[WARN] Counter-ul cosului nu s-a actualizat in 5 secunde.");
            return false;
        }
    }

    public void addToFavorites() {
        sleep(500); // render component favorite

        List<By> favSelectors = List.of(
            By.cssSelector("button[class*='favorite']"),
            By.cssSelector("a[class*='favorite']"),
            By.cssSelector(".favorite-button"),
            By.cssSelector("button[data-favorite]"),
            By.cssSelector("[class*='wishlist'] button"),
            By.cssSelector(".add-to-favorites"),
            By.cssSelector("button[aria-label*='avorit']"),
            By.cssSelector("button[title*='avorit']"),
            By.xpath("//button[@aria-label[contains(.,'avorit')] or @title[contains(.,'avorit')]]"),
            By.xpath("//button[contains(@class,'wish') or contains(@class,'favorite') or contains(@class,'save')]")
        );

        WebElement btn = null;
        for (By sel : favSelectors) {
            List<WebElement> found = driver.findElements(sel);
            for (WebElement el : found) {
                if (el.isDisplayed()) { btn = el; break; }
            }
            if (btn != null) break;
        }

        if (btn == null) {
            System.out.println("[WARN] Buton Favorite negasit. Testul continua implicit.");
            return;
        }

        scrollToElement(btn);
        sleep(300); // render dupa scroll (suplimentar fata de scrollToElement)
        try {
            btn.click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
        }
        sleep(1200); // animatie confirmare favorite
        System.out.println("[INFO] Click pe butonul Favorite.");
    }

    public boolean isFavoriteActive() {
        sleep(500); // actualizare DOM favorit
        List<By> favSelectors = List.of(
            By.cssSelector("button[class*='favorite']"),
            By.cssSelector(".favorite-button"),
            By.cssSelector("[class*='wishlist'] button")
        );
        for (By sel : favSelectors) {
            List<WebElement> btns = driver.findElements(sel);
            if (!btns.isEmpty()) {
                WebElement btn = btns.get(0);
                String cls = btn.getAttribute("class")        != null ? btn.getAttribute("class")        : "";
                String lbl = btn.getAttribute("aria-label")   != null ? btn.getAttribute("aria-label")   : "";
                String prs = btn.getAttribute("aria-pressed")  != null ? btn.getAttribute("aria-pressed")  : "";
                if (cls.contains("active") || cls.contains("filled") || cls.contains("saved") ||
                    lbl.contains("Sterge")  || lbl.contains("Eliminat") || prs.equals("true")) {
                    return true;
                }
            }
        }
        return false;
    }
}
