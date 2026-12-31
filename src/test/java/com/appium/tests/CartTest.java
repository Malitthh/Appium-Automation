package com.appium.tests;

import static com.appium.data.Products.BACKPACK;
import static com.appium.data.Products.BIKE_LIGHT;
import static org.assertj.core.api.Assertions.assertThat;

import com.appium.data.Risk;
import java.time.Duration;
import java.util.List;
import org.testng.annotations.Test;

public class CartTest extends BaseTest {

    private static final Duration A_SHORT_BREAK = Duration.ofSeconds(3);

    @Test(
            groups = {Risk.CART, "smoke"},
            description = "The cart holds the chosen products, and the icon counts them")
    public void cartHoldsTheChosenProducts() {
        var home = app().enter();

        home.add(BACKPACK.name()).add(BIKE_LIGHT.name());

        assertThat(home.header().cartCount()).isEqualTo(2);
        assertThat(home.header().openCart().productNames()).containsExactly(BACKPACK.name(), BIKE_LIGHT.name());
    }

    @Test(groups = Risk.CART, description = "A product is removed with a swipe to the left")
    public void productCanBeSwipedAway() {
        app().enter();
        var cart = app().openCartWith(List.of(BACKPACK));

        cart.swipeAway(BACKPACK.name());

        assertThat(cart.header().cartCount()).isZero();
    }

    @Test(groups = Risk.CART, description = "The cart is still there after a short break in another app")
    public void cartSurvivesABreak() {
        var home = app().enter().add(BACKPACK.name());

        app().sendToBackground(A_SHORT_BREAK);

        assertThat(home.header().openCart().productNames()).containsExactly(BACKPACK.name());
    }
}
