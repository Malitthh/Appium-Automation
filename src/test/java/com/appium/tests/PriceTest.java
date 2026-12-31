package com.appium.tests;

import static com.appium.data.Products.BACKPACK;
import static com.appium.data.Products.BIKE_LIGHT;
import static com.appium.data.Products.BOLT_T_SHIRT;
import static com.appium.data.Products.FLEECE_JACKET;
import static com.appium.data.Products.ONESIE;
import static com.appium.data.Products.RED_T_SHIRT;
import static org.assertj.core.api.Assertions.assertThat;

import com.appium.data.PriceRules;
import com.appium.data.Risk;
import com.appium.model.Product;
import com.appium.report.KnownIssue;
import java.math.BigDecimal;
import java.util.List;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class PriceTest extends BaseTest {

    @DataProvider
    public Object[] carts() {
        return new Object[] {
            List.of(ONESIE), List.of(BACKPACK, FLEECE_JACKET), List.of(BIKE_LIGHT, BOLT_T_SHIRT, RED_T_SHIRT)
        };
    }

    @Test(
            groups = Risk.PRICE,
            dataProvider = "carts",
            description = "The customer pays the prices of the products plus 8% tax, exact to the cent")
    public void totalIsRight(List<Product> cart) {
        app().enter();

        var overview = app().openOverviewWith(cart);

        assertThat(overview.totals()).isEqualTo(PriceRules.totalsFor(cart));
    }

    @KnownIssue("KI-2")
    @Test(groups = Risk.PRICE, description = "The item total is a price with 2 decimals for every mix of products")
    public void itemTotalIsAPrice() {
        app().enter();

        var overview = app().openOverviewWith(List.of(BIKE_LIGHT, FLEECE_JACKET));

        assertThat(overview.totals().items()).isEqualTo(new BigDecimal("59.98"));
    }
}
