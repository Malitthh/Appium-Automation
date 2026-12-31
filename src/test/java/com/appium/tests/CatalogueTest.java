package com.appium.tests;

import static com.appium.data.Products.BACKPACK;
import static org.assertj.core.api.Assertions.assertThat;

import com.appium.data.Products;
import com.appium.data.Risk;
import com.appium.model.Product;
import com.appium.model.SortOrder;
import java.util.Comparator;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class CatalogueTest extends BaseTest {

    @DataProvider
    public Object[][] sortOrders() {
        return new Object[][] {
            {SortOrder.NAME_A_TO_Z, Comparator.comparing(Product::name)},
            {SortOrder.NAME_Z_TO_A, Comparator.comparing(Product::name).reversed()},
            {SortOrder.PRICE_LOW_TO_HIGH, Comparator.comparing(Product::price)},
            {SortOrder.PRICE_HIGH_TO_LOW, Comparator.comparing(Product::price).reversed()}
        };
    }

    @Test(
            groups = Risk.CATALOGUE,
            dataProvider = "sortOrders",
            description = "The list follows the chosen order and still has every product")
    public void productsAreSorted(SortOrder order, Comparator<Product> expected) {
        var names = app().enter().sortBy(order).productNames();

        assertThat(names).map(Products::named).isSortedAccordingTo(expected).hasSameSizeAs(Products.ALL);
    }

    @Test(groups = Risk.CATALOGUE, description = "A product opens with its own name and the right price")
    public void productHasTheRightPrice() {
        var product = app().enter().open(BACKPACK.name());

        assertThat(product.name()).isEqualTo(BACKPACK.name());
        assertThat(product.price()).isEqualTo(BACKPACK.price());
    }
}
