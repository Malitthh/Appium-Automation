package com.appium.tests;

import static com.appium.data.Products.BACKPACK;
import static org.assertj.core.api.Assertions.assertThat;

import com.appium.data.PriceRules;
import com.appium.data.Risk;
import com.appium.report.KnownIssue;
import java.util.List;
import org.testng.annotations.Test;

/** The app has a user with faults on purpose. A real shop has such customers too, and they often just leave. */
public class UsersTest extends BaseTest {

    @KnownIssue("KI-5")
    @Test(groups = Risk.USERS, description = "problem_user opens the product that they tapped")
    public void problemUserOpensTheRightProduct() {
        var product = app().enterAs("problem_user").open(BACKPACK.name());

        assertThat(product.name()).isEqualTo(BACKPACK.name());
    }

    @KnownIssue("KI-6")
    @Test(groups = Risk.USERS, description = "problem_user pays the same price as everybody else")
    public void problemUserPaysTheRightPrice() {
        app().enterAs("problem_user");

        var overview = app().openOverviewWith(List.of(BACKPACK));

        assertThat(overview.totals()).isEqualTo(PriceRules.totalsFor(List.of(BACKPACK)));
    }
}
