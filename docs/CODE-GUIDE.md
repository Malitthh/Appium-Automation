# Code guide

How the code in this repo is written, and why. The examples called "weak" come from the first version of this project.

## Principles, and where to see them

| Principle | In one sentence | See it in |
| --- | --- | --- |
| Single responsibility | A class has one reason to change. A page changes when the app changes, a test when the rule changes. | `CartPage` and `CartTest` |
| Don't repeat yourself | The cart icon and the menu are on every screen, so one class knows them. | `AppHeader` |
| Keep it simple | No base page and no factory for pages, because plain constructors do the job. | `pages/` |
| Build only what you need | `Screen` has the gestures that a test uses, and no others. | `Screen` |
| Composition over inheritance | A page has a `Screen`. It doesn't inherit from it. | `HomePage` |
| Pass things in | `SwagLabsApp` gets the driver and the settings. It never looks for them in a static field. | `SwagLabsApp`, `BaseTest` |
| Data doesn't change | Records can't be changed after they are made, so one test can't spoil the data of another. | `Product`, `OrderTotals` |
| Fail fast and say why | A wrong path to the app stops the run at once, with the full path in the message. | `Config` |
| Clean up what you start | If the phone doesn't answer, the Appium server is stopped before the error goes on. | `AppSession` |
| No magic numbers | The tax rate has a name and stands in one place. | `PriceRules` |
| Arrange, act, assert | A test prepares, does one thing, then checks. Empty lines show the parts. | `CartTest` |
| FIRST tests | Fast, independent, repeatable, self-checking, and written in time. Each test starts the app with empty data. | `SwagLabsApp.openFresh` |

## Weak code made better

### 1. A test must stand alone

Weak:

```java
public class ProductPageTest extends BaseTest {
    @Test
    public void testAddToCartAndOpenCart() {
        ProductPage productPage = new ProductPage(driver);
        productPage.scrollToAddToCartAndTap();
```

This test needs an open product screen, but nothing opens one. It hoped that another test had left the app there. Run alone, it fails.

Better, from `CartTest`:

```java
public void productCanBeSwipedAway() {
    app().enter();
    var cart = app().openCartWith(List.of(BACKPACK));
```

The test builds its own start, so it works alone and in any order.

### 2. Use the server that you started

Weak:

```java
service = new AppiumServiceBuilder().usingAnyFreePort().build();
service.start();
...
URL serverURL = new URL(ConfigReader.get("appiumServerURL"));
driver = new AndroidDriver(serverURL, options);
```

The server starts on any free port, but the driver calls port 4723 from the settings. It works only by luck.

Better, from `AppSession`:

```java
return new AppSession(server, new AndroidDriver(server.getUrl(), options(config)));
```

### 3. Don't hide an error

Weak:

```java
public boolean isLoginPageVisible() {
    try {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(usernameField)).isDisplayed();
    } catch (Exception e) {
        return false;
    }
}
```

`Exception` is everything: a crashed app, a lost phone, a wrong locator. All of them become "the login screen isn't there", and the test goes on.

Better, from `Screen`:

```java
} catch (TimeoutException e) {
    return false;
}
```

Only one exception means "it didn't show up". Every other one stops the test.

### 4. One test, one question, and a check that can fail

Weak:

```java
@Test(priority = 2)
public void testTapAllHomePageActions() {
    homePage.tapToggleIcon();
    homePage.tapFirstAddButton();
    homePage.tapFilterButton();
    Assert.assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.xpath(
            "//android.widget.FrameLayout[@resource-id='android:id/content']//android.view.ViewGroup[1]")))
            .isDisplayed());
    homePage.tapSortPriceLowToHigh();
```

Every Android screen has such a `FrameLayout`, so the check is always true. And nobody looks whether the list is sorted.

Better, from `CatalogueTest`:

```java
var names = app().enter().sortBy(order).productNames();

assertThat(names).map(Products::named).isSortedAccordingTo(expected).hasSameSizeAs(Products.ALL);
```

### 5. Find things by their name, not by their place

Weak:

```java
private final By addButtons2 = AppiumBy.xpath("(//android.widget.TextView[@text=\"+\"])[2]");
```

The second plus sign on the screen is another product after a sort, on a larger phone, or after a tap on the first one, which turns into a minus.

Better, from `HomePage`:

```java
public HomePage add(String product) {
    screen.tap(buttonOf(product, ADD));
```

The locator looks for the box with this product name and takes the button inside it.

## Comments

Good names come first. A comment is for what the code can't say: a reason, a trap, or a strange answer of the app.

- A comment has at most 2 lines of 120 characters. The header above a class may have 5.
- It says why, not what.
- No history, no names, no dates, no code in comments, no notes for later.

Weak: `// Start Appium server programmatically (optional)`. The code already says so.

Better, from `Screen`: `// The keyboard covers the lower half of the screen, and with it the next field or button.` Without this comment, somebody would delete those lines one day.

## Rules that the build checks

Run all of them with `.\mvnw.cmd verify`, or without the tests: `.\mvnw.cmd verify -DskipTests`. A broken rule stops the build.

| Rule | Checked by |
| --- | --- |
| The format of the code. Fix it with `.\mvnw.cmd spotless:apply` | Spotless |
| No line above 120 characters | Checkstyle |
| Comments: at most 2 lines, headers 5, no code in comments, no notes for later | Checkstyle |
| No `Thread.sleep`, no `printStackTrace`, no empty or too general `catch` | Checkstyle |
| Methods up to 30 lines, 5 parameters and 8 paths | Checkstyle |
| No unused imports or variables, no numbers without a name in the main code | Checkstyle |
| No compiler warnings | the compiler, with `-Xlint:all` |

The rules are in [`config/checkstyle.xml`](../config/checkstyle.xml). Try it: write a comment with three lines and run the check.
