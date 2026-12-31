package com.appium.tests;

import static com.appium.data.Customers.NIMAL;
import static com.appium.data.Products.BACKPACK;
import static org.assertj.core.api.Assertions.assertThat;

import com.appium.data.Risk;
import com.appium.model.Customer;
import com.appium.report.KnownIssue;
import java.util.List;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class OrderTest extends BaseTest {

    @DataProvider
    public Object[][] incompleteCustomers() {
        return new Object[][] {
            {new Customer("", "Perera", "10250"), "First Name is required"},
            {new Customer("Nimal", "", "10250"), "Last Name is required"},
            {new Customer("Nimal", "Perera", ""), "Postal Code is required"}
        };
    }

    @Test(
            groups = {Risk.ORDER, "smoke"},
            description = "A customer goes from the login to a placed order, and the cart is empty afterwards")
    public void customerPlacesAnOrder() {
        var cart = app().enter().add(BACKPACK.name()).header().openCart();

        var complete = cart.checkOut().continueAs(NIMAL).finish();

        assertThat(complete.title()).startsWith("THANK YOU");
        assertThat(complete.header().cartCount()).isZero();
    }

    @Test(
            groups = Risk.ORDER,
            dataProvider = "incompleteCustomers",
            description = "The checkout names the detail that is missing")
    public void missingDetailStopsTheCheckout(Customer customer, String expectedError) {
        app().enter();
        var details = app().openCartWith(List.of(BACKPACK)).checkOut();

        details.submit(customer);

        assertThat(details.error()).isEqualTo(expectedError);
    }

    @KnownIssue("KI-3")
    @Test(groups = Risk.ORDER, description = "An empty cart can't be checked out")
    public void emptyCartCannotBeCheckedOut() {
        var cart = app().enter().header().openCart();

        assertThat(cart.canCheckOut()).isFalse();
    }

    @KnownIssue("KI-4")
    @Test(groups = Risk.ORDER, description = "The thank-you text has no typing mistake")
    public void thankYouTextIsCorrect() {
        app().enter();

        var complete = app().openOverviewWith(List.of(BACKPACK)).finish();

        assertThat(complete.title()).isEqualTo("THANK YOU FOR YOUR ORDER");
    }
}
