package ro.emag.pages;

import org.openqa.selenium.*;

import java.util.List;

public class HomePage extends BasePage {

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public void searchFor(String term) {
        acceptCookiesIfPresent();

        WebElement searchInput = null;
        List<By> searchSelectors = List.of(
            By.cssSelector("input[type='search']"),
            By.cssSelector("input[name='search_term']"),
            By.cssSelector(".header input[type='text']"),
            By.xpath("//input[@placeholder and (contains(@placeholder,'cauta') " +
                     "or contains(@placeholder,'Cauta') or contains(@placeholder,'earch'))]"),
            By.cssSelector("input.search-input"),
            By.cssSelector("#search_term")
        );

        for (By selector : searchSelectors) {
            List<WebElement> found = driver.findElements(selector);
            if (!found.isEmpty() && found.get(0).isDisplayed()) {
                searchInput = found.get(0);
                break;
            }
        }

        if (searchInput == null) {
            throw new NoSuchElementException(
                "Bara de cautare nu a fost gasita. Verificati ca pagina emag.ro s-a incarcat."
            );
        }

        scrollToElement(searchInput);
        searchInput.clear();
        searchInput.sendKeys(term);
        sleep(500); // autocomplete emag (evita redirect gresit)
        searchInput.sendKeys(Keys.ENTER);
        waitForPageLoad();
    }

    // navigheaza direct la o pagina de categorie
    public void navigateToCategory(String categoryUrl) {
        navigateTo(categoryUrl);
        waitForPageLoad();
        acceptCookiesIfPresent();
    }
}
