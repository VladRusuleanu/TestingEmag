package ro.emag.pages;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.time.Duration;
import java.util.List;

public class BasePage {

    protected WebDriver driver;
    protected WebDriverWait wait;

    // timeout general pentru WebDriverWait
    private static final int TIMEOUT_SECONDS = 15;

    // timeout pentru incarcare pagina
    private static final int PAGE_LOAD_SECONDS = 30;

    // locatii standard Chrome pe Windows
    private static final String[] CHROME_PATHS_WINDOWS = {
        "C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe",
        "C:\\Program Files (x86)\\Google\\Chrome\\Application\\chrome.exe",
        System.getenv("LOCALAPPDATA") != null
            ? System.getenv("LOCALAPPDATA") + "\\Google\\Chrome\\Application\\chrome.exe" : "",
        System.getenv("USERPROFILE") != null
            ? System.getenv("USERPROFILE") + "\\AppData\\Local\\Google\\Chrome\\Application\\chrome.exe" : "",
    };

    public BasePage() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();

        String chromeBinary = findChromeBinary();
        if (chromeBinary != null) {
            options.setBinary(chromeBinary);
        }

        options.addArguments(
            "--start-maximized",
            "--disable-notifications",
            "--disable-popup-blocking",
            "--lang=ro",
            "--remote-allow-origins=*",
            "--no-sandbox",
            "--disable-dev-shm-usage"
        );

        this.driver = new ChromeDriver(options);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(TIMEOUT_SECONDS));

        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(PAGE_LOAD_SECONDS));
    }

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(TIMEOUT_SECONDS));
    }

    private String findChromeBinary() {
        // variabila de mediu CHROME_BINARY (setata manual de utilizator)
        String envChrome = System.getenv("CHROME_BINARY");
        if (envChrome != null && new File(envChrome).exists()) {
            return envChrome;
        }

        // proprietate de sistem -Dchrome.binary (setata din build.gradle sau CLI)
        String propChrome = System.getProperty("chrome.binary");
        if (propChrome != null && new File(propChrome).exists()) {
            return propChrome;
        }

        // locatii standard Windows
        for (String path : CHROME_PATHS_WINDOWS) {
            if (path != null && !path.isEmpty() && new File(path).exists()) {
                return path;
            }
        }

        //pe Linux/macOS Chrome e in PATH. las Selenium sa il gaseasca singur
        return null;
    }

    public void navigateTo(String url) {
        driver.get(url);
    }

    public void waitForPageLoad() {
        wait.until(driver ->
            ((JavascriptExecutor) driver).executeScript("return document.readyState").equals("complete")
        );
        sleep(800); // JS async post-load
    }

    public void acceptCookiesIfPresent() {
        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(2));
            By cookieSelector = By.xpath(
                "//button[@id='accept-all-cookies' " +
                "or contains(@class,'js-accept') " +
                "or contains(translate(.,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'accept')]"
            );
            WebElement btn = shortWait.until(ExpectedConditions.presenceOfElementLocated(cookieSelector));
            if (btn.isDisplayed()) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
                System.out.println("[INFO] Cookies acceptate.");
            }
        } catch (Exception ignored) {
            // banner-ul nu a aparut. continui fara sa blochez testul
        }
    }

    public boolean isElementPresent(By locator) {
        return !driver.findElements(locator).isEmpty();
    }

    public void scrollToElement(WebElement el) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", el);
        sleep(300); // render dupa scroll
    }

    // util pt cand nu exista un event DOM asteptabil
    public void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }

    public void quit() {
        if (driver != null) driver.quit();
    }

    public WebDriver getDriver() { return driver; }
}
