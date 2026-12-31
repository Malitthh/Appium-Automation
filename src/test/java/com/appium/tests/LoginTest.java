package com.appium.tests;

import static org.assertj.core.api.Assertions.assertThat;

import com.appium.data.Risk;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class LoginTest extends BaseTest {

    private static final String NO_MATCH = "Username and password do not match any user in this service.";

    @DataProvider
    public Object[][] refusedLogins() {
        return new Object[][] {
            {"locked_out_user", "secret_sauce", "Sorry, this user has been locked out."},
            {"standard_user", "wrong_password", NO_MATCH},
            {"unknown_user", "secret_sauce", NO_MATCH},
            {"", "secret_sauce", "Username is required"},
            {"standard_user", "", "Password is required"}
        };
    }

    @Test(
            groups = {Risk.LOGIN, "smoke"},
            description = "A customer with a valid login sees the products")
    public void customerLogsIn() {
        var home = app().enter();

        assertThat(home.productNames()).isNotEmpty();
    }

    @Test(
            groups = Risk.LOGIN,
            dataProvider = "refusedLogins",
            description = "A wrong login is refused, and the message says why")
    public void wrongLoginIsRefused(String username, String password, String expectedError) {
        var login = app().openFresh().submit(username, password);

        assertThat(login.error()).isEqualTo(expectedError);
    }
}
