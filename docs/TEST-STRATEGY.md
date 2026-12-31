# Test strategy

## Who uses the app

- **A new customer** wants to log in without trouble.
- **A customer on the bus** has one hand free, gets interrupted, and wants to continue where they stopped.
- **The next person on the same phone** must not see what the last one did.
- **The shop owner** sends links into the app, and wants every customer to pay the right amount.

## Risks

We test what would hurt these people. Every test names its risk as a TestNG group, so `-Dgroups=R5-price` runs the tests of one risk.

| Risk | What could go wrong | How bad | Test class | Tests |
| --- | --- | --- | --- | --- |
| R1-login | A customer can't get in, or a wrong login gets in | High: no login, no sale | `LoginTest` | 6 |
| R2-privacy | A link opens the shop without a login, or one customer sees the cart of another | High: private data | `PrivacyTest` | 2 |
| R3-catalogue | Wrong order, a missing product or a wrong price | Medium: the customer picks the wrong product | `CatalogueTest` | 5 |
| R4-cart | A product gets lost in a break, or a swipe doesn't remove it | High: the customer orders the wrong thing | `CartTest` | 3 |
| R5-price | The total or the tax is wrong | Very high: the customer pays the wrong amount | `PriceTest` | 4 |
| R6-order | An order can't be placed, or goes out without a name or an address | Very high: lost sale or lost parcel | `OrderTest` | 6 |
| R7-users | The app works for most people but not for some | Medium: hard to notice, those customers just leave | `UsersTest` | 2 |

The total is 28. A row of a data table counts as one test.

## Techniques, with an example from this repo

- **Equivalence classes.** `LoginTest.wrongLoginIsRefused` has one row for each kind of wrong login: locked user, wrong password, unknown user, no user name, no password. A second wrong password would find nothing new.
- **Decision table.** `OrderTest.missingDetailStopsTheCheckout` leaves out one of the three details at a time, and each one must give its own message.
- **State changes.** The cart goes from empty to filled to empty: by a swipe in `CartTest.productCanBeSwipedAway`, by an order in `OrderTest.customerPlacesAnOrder`.
- **Interruption.** `CartTest.cartSurvivesABreak` puts the app away and brings it back. This only exists on a phone.
- **An independent calculation.** `PriceRules` works out the tax and the total itself. If a test only added up numbers from the screen, a wrong price on the screen would pass.
- **A check on the whole list.** `CatalogueTest.productsAreSorted` scrolls to the end. It checks the order and also that no product went missing. On a phone, only what is on the screen can be read, so `Screen.readAll` collects the names while it scrolls.

## Test levels

These are all end-to-end tests, because we have only the finished app. They are the slowest kind there is. In your own app, test the price rules and the messages in unit tests, and keep only the main journeys for the phone.

One order journey walks through every screen. The other tests jump to the screen they need with a link such as `swaglabs://cart/0`, where 0 is the number of a product. This saves time, and a broken product list doesn't stop the price tests.

All 28 tests take about 5 and a half minutes on the emulator on GitHub, so about 12 seconds each. With the setup, a run there takes about 7 and a half minutes.

Each test starts the app with empty data. That is part of the 12 seconds. In return, a failed test can't take others down with it.

## What we don't test, and why

- **iOS:** the app exists for iOS, but it needs a Mac and other locators.
- **Many phones:** we run one screen size and one Android version. For a real product, take the most used phones of your customers and a device cloud.
- **Rotation:** the app is locked to upright.
- **The drawing screen, the QR scanner and the location:** they show what a phone can do, but no customer needs them to buy something.
- **Speed and battery:** they need a real phone. An emulator says nothing about them.
- **TalkBack:** worth a test by hand. The ids start with `test-`, and a screen reader would read them aloud.

## Known issues

The app has faults, some of them on purpose. The test says what should happen and has the mark `@KnownIssue`. While the fault is there, the test is reported as skipped. When the fault is fixed, the test fails and tells us to remove the mark. If the test breaks for another reason, such as a timeout, it fails as usual.

**KI-1: A link opens the shop without a login.** `PrivacyTest.linkNeedsALogin`
Install the app, don't log in, and open the link `swaglabs://cart/0`. Expected: the login screen. Actual: the cart opens, and an order can be placed from there.

**KI-2: The item total is not always a price.** `PriceTest.itemTotalIsAPrice`
Order the Bike Light and the Fleece Jacket. Expected: `$59.98`. Actual: `$59.980000000000004`. The app adds prices as floating point numbers.

**KI-3: An empty cart can be checked out.** `OrderTest.emptyCartCannotBeCheckedOut`
Open the empty cart. Expected: CHECKOUT can't be pressed. Actual: it can.

**KI-4: The thank-you text has a typing mistake.** `OrderTest.thankYouTextIsCorrect`
Place an order. Expected: "THANK YOU FOR YOUR ORDER". Actual: "THANK YOU FOR YOU ORDER".

**KI-5: problem_user opens the wrong product.** `UsersTest.problemUserOpensTheRightProduct`
Log in as `problem_user` and tap the Backpack. Expected: the Backpack opens. Actual: the Bike Light opens.

**KI-6: problem_user pays twice the price.** `UsersTest.problemUserPaysTheRightPrice`
Log in as `problem_user` and go to the overview with the Backpack. Expected: an item total of $29.99. Actual: $59.98, and the tax is doubled too.

## When are we done

A change can be merged when `mvnw verify` passes: no failed test, no code rule broken, and every skipped test is a known issue from the list above. The same command runs on GitHub for each pull request, on an emulator.
