package com.appium.tests;

import static com.appium.data.Products.BACKPACK;
import static org.assertj.core.api.Assertions.assertThat;

import com.appium.data.Risk;
import com.appium.report.KnownIssue;
import java.util.List;
import org.testng.annotations.Test;

public class PrivacyTest extends BaseTest {

    @Test(groups = Risk.PRIVACY, description = "The next customer on the same phone starts with an empty cart")
    public void nextCustomerDoesNotSeeTheCart() {
        var login = app().enter().add(BACKPACK.name()).header().logout();

        var nextCustomer = login.login("problem_user", "secret_sauce");

        assertThat(nextCustomer.header().cartCount()).isZero();
    }

    @KnownIssue("KI-1")
    @Test(groups = Risk.PRIVACY, description = "A link into the app doesn't open the shop without a login")
    public void linkNeedsALogin() {
        app().openFresh();

        assertThat(app().cartOpensByLink(List.of(BACKPACK))).isFalse();
    }
}
