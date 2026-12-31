package com.appium.app;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import java.time.Duration;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** The few things a person does on a phone screen: look, tap, type, scroll and swipe. */
public final class Screen {

    private static final int MOST_SCROLLS = 10;
    private static final double SCROLL_PART = 0.6;
    private static final double SWIPE_PART = 0.75;
    private static final int QUARTER = 4;

    private final AndroidDriver driver;
    private final WebDriverWait wait;

    public Screen(AndroidDriver driver, Duration timeout) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, timeout);
    }

    /**
     * Finds something inside one screen of the app. The app keeps the screens you came from in memory, and an id
     * such as "test-Price" is on several of them.
     */
    public static By inside(String screen, String path) {
        return By.xpath("//*[@content-desc='" + screen + "']" + path);
    }

    public static By id(String accessibilityId) {
        return AppiumBy.accessibilityId(accessibilityId);
    }

    public static By text(String exactText) {
        return By.xpath("//*[@text='" + exactText + "']");
    }

    public WebElement waitFor(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public void waitUntilGone(By locator) {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    /** True when it shows up before the time is over. For a question to which "no" can be the right answer. */
    public boolean appears(By locator) {
        try {
            waitFor(locator);
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public List<WebElement> all(By locator) {
        return driver.findElements(locator);
    }

    public void tap(By locator) {
        scrollTo(locator).click();
    }

    public void type(By locator, String text) {
        if (text.isEmpty()) {
            return;
        }
        scrollTo(locator).sendKeys(text);
        // The keyboard covers the lower half of the screen, and with it the next field or button.
        if (driver.isKeyboardShown()) {
            driver.hideKeyboard();
        }
    }

    public String textOf(By locator) {
        return scrollTo(locator).getText();
    }

    /** Scrolls down until the element is on the screen. Android doesn't report what lies below the edge. */
    public WebElement scrollTo(By locator) {
        boolean more = true;
        for (int scrolls = 0; more && scrolls < MOST_SCROLLS; scrolls++) {
            List<WebElement> found = all(locator);
            if (!found.isEmpty()) {
                return found.get(0);
            }
            more = scrollDown();
        }
        return all(locator).stream()
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Not found on the whole page: " + locator));
    }

    /** Reads a list that is longer than the screen, from top to bottom. Each text counts once. */
    public List<String> readAll(By locator) {
        Set<String> texts = new LinkedHashSet<>();
        boolean more = true;
        for (int scrolls = 0; more && scrolls < MOST_SCROLLS; scrolls++) {
            all(locator).forEach(element -> texts.add(element.getText()));
            more = scrollDown();
        }
        all(locator).forEach(element -> texts.add(element.getText()));
        return List.copyOf(texts);
    }

    public void swipeLeft(By locator) {
        Rectangle area = scrollTo(locator).getRect();
        gesture("mobile: swipeGesture", area, "left", SWIPE_PART);
    }

    /** Returns false when the end of the page is reached. */
    private boolean scrollDown() {
        Dimension phone = driver.manage().window().getSize();
        Rectangle middle = new Rectangle(
                phone.getWidth() / QUARTER, phone.getHeight() / QUARTER, phone.getHeight() / 2, phone.getWidth() / 2);
        return Boolean.TRUE.equals(gesture("mobile: scrollGesture", middle, "down", SCROLL_PART));
    }

    private Object gesture(String name, Rectangle area, String direction, double part) {
        return driver.executeScript(
                name,
                Map.of(
                        "left", area.getX(),
                        "top", area.getY(),
                        "width", area.getWidth(),
                        "height", area.getHeight(),
                        "direction", direction,
                        "percent", part));
    }
}
