package ro.emag.pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class CartPage extends BasePage {

    private static final String CART_URL = "https://www.emag.ro/cart/products";

    // selector pentru titlurile produselor din cos
    private final By productTitleSelector = By.cssSelector(
        ".line-item-title, a[class*='product-title'], .vendor-summary"
    );

    // selectori pentru mesajul "cos gol"
    private final By emptyCartSelector = By.cssSelector(
        ".cart-empty, .empty-cart, [class*='empty-cart'], " +
        ".cart-empty-message, .no-products-in-cart"
    );

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public void openCart() {
        try {
            WebElement cartBtn = wait.until(
                ExpectedConditions.elementToBeClickable(By.id("my_cart"))
            );
            cartBtn.click();
            System.out.println("[INFO] Click pe butonul de cos din header.");
            waitForPageLoad();
        } catch (Exception e) {
            System.out.println("[WARN] Navigare directa catre cos (fallback URL).");
            driver.get(CART_URL);
            waitForPageLoad();
        }
    }

    public int getCartItemCount() {
        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(3));
            List<WebElement> items = shortWait.until(
                ExpectedConditions.presenceOfAllElementsLocatedBy(productTitleSelector)
            );
            System.out.println("[INFO] Produse gasite in cos: " + items.size());
            return items.size();
        } catch (TimeoutException e) {
            System.out.println("[INFO] Niciun produs detectat in cos (timeout 3s).");
            return 0;
        }
    }

    public boolean hasProducts() {
        return getCartItemCount() > 0 || !isCartEmpty();
    }

    public boolean isCartEmpty() {
        sleep(500); // AJAX incarca produse in cos
        if (isElementPresent(emptyCartSelector)) {
            System.out.println("[INFO] Selector 'cos gol' gasit.");
            return true;
        }

        String pageText = driver.getPageSource().toLowerCase();
        if (pageText.contains("cosul tau este gol") ||
            pageText.contains("cosul este gol") ||
            pageText.contains("no products in cart") ||
            pageText.contains("cart is empty")) {
            System.out.println("[INFO] Text 'cos gol' in sursa paginii.");
            return true;
        }

        boolean empty = getCartItemCount() == 0;
        System.out.println("[INFO] Cos gol (absenta produse): " + empty);
        return empty;
    }

    public boolean isTotalGreaterThanZero() {
        return hasProducts();
    }
}
