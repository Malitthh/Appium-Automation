# Appium Automation

A test framework for Swag Labs, the [Sauce Labs sample app](https://github.com/saucelabs/sample-app-mobile) for Android. It is a small shop: people log in, fill a cart and place an order on their phone. A phone adds risks that a website doesn't have, such as gestures, small screens, links that open the app and calls that interrupt it. These tests use the app on a real Android system and check the rules behind it.

You will practise planning tests from product risks, page objects for screens, scrolling and swiping, links into an app, known issues and code rules that a tool checks.

## What you need

The setup takes about an hour the first time, because the downloads are large. You need about 15 GB of free disk space.

| Tool | Check it with |
| --- | --- |
| [Java JDK 17 or newer](https://adoptium.net), with `JAVA_HOME` set | `java -version` |
| [Git](https://git-scm.com/downloads) | `git --version` |
| [Node.js 24](https://nodejs.org) | `node --version` |
| [Android Studio](https://developer.android.com/studio), for the emulator | `adb version` |
| [Appium 4](https://appium.io) with the UiAutomator2 driver | `appium driver list --installed` |

You don't need to install Maven. The Maven wrapper in this project downloads it. The app is in this project too, in `apps/`.

## Set up Android and Appium

1. **Install Android Studio** and start it once. The setup wizard installs the Android SDK.
2. **Tell the system where the SDK is.** Set the variable `ANDROID_HOME` and add its folder `platform-tools` to your `PATH`. Then open a new terminal.
   - Windows: `%LOCALAPPDATA%\Android\Sdk`
   - macOS: `~/Library/Android/sdk`
   - Linux: `~/Android/Sdk`
3. **Make an emulator.** In Android Studio, open More Actions > Virtual Device Manager and create a device: Pixel 5 with the system image API 30, x86_64. On a Mac with an Apple chip, take arm64-v8a. The tests on GitHub use the same device, and the app is too old for the newest Android versions.
4. **Install Appium:**

   ```powershell
   npm install --global appium@4.2.0
   appium driver install --source=npm appium-uiautomator2-driver@10.13.4
   appium driver doctor uiautomator2
   ```

   The doctor must not report a missing required part.

## Quick start

Start the emulator with the play button in the Virtual Device Manager and wait for its home screen. `adb devices` must show one line that ends with `device`. A phone with USB debugging works too.

Windows PowerShell:

```powershell
git clone https://github.com/Malitthh/Appium-Automation.git
cd Appium-Automation
.\mvnw.cmd verify
start target\report\index.html
```

macOS, Linux or Git Bash:

```bash
git clone https://github.com/Malitthh/Appium-Automation.git
cd Appium-Automation
./mvnw verify
```

Then open `target/report/index.html` in your browser.

The tests start and stop the Appium server themselves. On the emulator on GitHub they take about 5 and a half minutes. You should see:

```
Tests run: 28, Failures: 0, Errors: 0, Skipped: 6
BUILD SUCCESS
```

The 6 skipped tests are faults that the app has. They are listed as [known issues](docs/TEST-STRATEGY.md#known-issues).

No emulator yet? `.\mvnw.cmd verify -DskipTests` compiles everything and checks the code rules without one.

## Walk the product first

Do this by hand once. Then you know what the tests do, and why. Install the app with `adb install apps/Android.SauceLabs.Mobile.Sample.app.2.7.1.apk` and open it.

1. Press LOGIN with empty fields. Read the message.
2. Scroll down on the login screen and tap `standard_user`. The app fills in the login for you. Press LOGIN.
3. Tap the sort icon and choose "Price (low to high)". Scroll to the end. Is the order right?
4. Add the Bike Light and the Fleece Jacket. Look at the number on the cart icon.
5. Open the cart and swipe one product to the left. A bin appears. Leave the product in the cart.
6. Press CHECKOUT, fill in the form and continue. Add up the prices yourself, then the 8% tax. Look closely at the item total.
7. Press FINISH and read the thank-you text word by word.
8. Log out, log in as `problem_user` and tap the picture of the Backpack. Which product opens?

In step 6 you find known issue KI-2, in step 7 KI-4 and in step 8 KI-5.

## How it is laid out

```
apps/                          the app that we test
src/main/java/com/appium/      HOW to use the app
  pages/       one class per screen, and SwagLabsApp, which opens the app and follows links
  app/         AppSession connects to the phone, Screen taps, types, scrolls and swipes
  model/       small data types: Product, Customer, OrderTotals, Money, SortOrder
  config/      Config reads the settings
src/test/java/com/appium/      WHAT is right
  tests/       one class per risk, and BaseTest, which connects once per class
  data/        products, customers, the price rules, the risks
  report/      the HTML report and the known issues
config/checkstyle.xml          the code rules
docs/                          the test strategy and the code guide
```

A test calls a page, the page calls `Screen`, and `Screen` calls Appium. A test never sees a locator, and a page never decides what is right.

Every test starts the app with empty data, so you can run any test alone and in any order.

## Daily commands

On macOS and Linux, use `./mvnw` in place of `.\mvnw.cmd`.

| I want to | Command |
| --- | --- |
| Run everything that GitHub runs | `.\mvnw.cmd verify` |
| Run only the tests | `.\mvnw.cmd test` |
| Run the 3 smoke tests | `.\mvnw.cmd test "-Dgroups=smoke"` |
| Run the tests of one risk | `.\mvnw.cmd test "-Dgroups=R5-price"` |
| Run one class | `.\mvnw.cmd test "-Dtest=CartTest"` |
| Run one test | `.\mvnw.cmd test "-Dtest=CartTest#cartHoldsTheChosenProducts"` |
| Choose one of several phones | `.\mvnw.cmd test "-Ddevice=emulator-5554"` |
| Use an Appium server that runs already | `.\mvnw.cmd test "-Dappium.url=http://127.0.0.1:4723"` |
| Check only the code rules, no phone needed | `.\mvnw.cmd verify -DskipTests` |
| Fix the formatting | `.\mvnw.cmd spotless:apply` |

All settings are in [`config.properties`](src/main/resources/config.properties).

To find the id of something on the screen, use [Appium Inspector](https://appium.github.io/appium-inspector/). This app gives its parts an accessibility id that starts with `test-`.

## Write your first test

A mail from the shop has a link that opens the app with a filled cart. What if the link names a product twice? The customer should not pay for two. Add this test to [`CartTest.java`](src/test/java/com/appium/tests/CartTest.java), above the last `}`:

```java
    @Test(groups = Risk.CART, description = "A link that names a product twice puts it in the cart once")
    public void sameProductTwiceInALinkCountsOnce() {
        app().enter();

        var cart = app().openCartWith(List.of(BACKPACK, BACKPACK));

        assertThat(cart.header().cartCount()).isEqualTo(1);
    }
```

The three blocks are arrange, act and assert: prepare, do one thing, check. Run it:

```powershell
.\mvnw.cmd test "-Dtest=CartTest#sameProductTwiceInALinkCountsOnce"
```

Now make it fail on purpose: change the `1` to `2` and run it again. A test that you never saw fail proves nothing. Look at the report too: it has a picture of the screen. Then change it back, and run `.\mvnw.cmd verify`.

## Learning path

From easy to hard. Each one adds a check that isn't there yet.

1. **A new refused login.** Add `standard_user` with a space at the end to `refusedLogins()`. *Good looks like:* one new row, and you can say why this row is a different case from the others.
2. **An unknown product in a link.** Open the cart with the link `swaglabs://cart/99`. First decide what a customer should see, then write the test. *Good looks like:* the check is about the customer, not about an id on the screen.
3. **A new known issue.** Log in as `problem_user` and try to add the Bike Light. *Good looks like:* a test that says what should happen, marked `@KnownIssue("KI-7")`, with a bug report in the strategy that a developer could work from.
4. **Another gesture.** A product can be dragged into the cart by the handle next to its price. *Good looks like:* a new method in `Screen` that knows nothing about carts, and one in `HomePage` that knows nothing about pixels. Appium calls it [`mobile: dragGesture`](https://github.com/appium/appium-uiautomator2-driver/blob/master/docs/android-mobile-gestures.md).
5. **No network.** Turn on airplane mode and place an order. *Good looks like:* the phone is back online after the test, also when the test failed.
6. **A new risk.** The menu has a drawing screen, a QR scanner and the location. Which one could hurt a customer? *Good looks like:* a new row in the risk table first, then one or two tests that serve it.

## If something goes wrong

- **`The main Appium script does not exist`:** Appium isn't installed for all projects. Run the two install commands above.
- **`Neither ANDROID_HOME nor ANDROID_SDK_ROOT environment variable was exported`:** do step 2 of the setup, then open a new terminal.
- **`Could not find a connected Android device`:** start the emulator and check `adb devices`. If it says `offline`, wait a minute. If it says `unauthorized`, accept the question on the phone.
- **`Connection refused`:** you set `appium.url`, but no server runs there. Start one with `appium`, or leave the setting empty.
- **`INSTALL_FAILED`:** the emulator is too new for this app, or its disk is full. Use API 30, or choose Wipe Data in the Virtual Device Manager.
- **Timeouts:** a slow computer needs more time. Run with `"-Dtimeout.seconds=40"`.
- **Messages in another language:** the app follows the phone. Set the phone to English.
- **`KI-... looks fixed`:** a known fault is gone. Remove `@KnownIssue` from that test and the entry from the strategy.
- **`format violations`:** run `.\mvnw.cmd spotless:apply`.

This project tests Android only. The iOS version of the app needs a Mac with Xcode and other locators.

## Read more

- [Test strategy](docs/TEST-STRATEGY.md): the risks, the techniques and the known issues
- [Code guide](docs/CODE-GUIDE.md): the principles, the rules, and weak code made better
- [Appium documentation](https://appium.io/docs/en/latest/) and the [UiAutomator2 driver](https://github.com/appium/appium-uiautomator2-driver)
- [TestNG](https://testng.org), [AssertJ](https://assertj.github.io/doc/), [Checkstyle](https://checkstyle.org) and [Spotless](https://github.com/diffplug/spotless/tree/main/plugin-maven)

## Contributing

Pull requests are welcome. Please read [CONTRIBUTING.md](CONTRIBUTING.md) first. For a question or a problem, open an [issue](https://github.com/Malitthh/Appium-Automation/issues).
