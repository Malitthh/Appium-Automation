package com.appium.app;

import com.appium.config.Config;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.time.Duration;
import org.openqa.selenium.WebDriverException;

/** One connection to the phone, with the Appium server behind it. Close it to stop both. */
public final class AppSession implements AutoCloseable {

    public static final String PACKAGE = "com.swaglabsmobileapp";

    private static final String ACTIVITY = "com.swaglabsmobileapp.MainActivity";
    private static final Duration IDLE_LIMIT = Duration.ofMinutes(2);
    private static final Duration INSTALL_LIMIT = Duration.ofMinutes(3);

    private final AppiumDriverLocalService server;
    private final AndroidDriver driver;

    private AppSession(AppiumDriverLocalService server, AndroidDriver driver) {
        this.server = server;
        this.driver = driver;
    }

    public static AppSession start(Config config) {
        if (!config.appiumUrl().isEmpty()) {
            return new AppSession(null, new AndroidDriver(toUrl(config.appiumUrl()), options(config)));
        }
        AppiumDriverLocalService server =
                new AppiumServiceBuilder().usingAnyFreePort().build();
        server.start();
        try {
            return new AppSession(server, new AndroidDriver(server.getUrl(), options(config)));
        } catch (WebDriverException e) {
            // No session, so nobody will call close(). Without this, the server would keep running after the tests.
            server.stop();
            throw e;
        }
    }

    public AndroidDriver driver() {
        return driver;
    }

    @Override
    public void close() {
        driver.quit();
        if (server != null) {
            server.stop();
        }
    }

    private static UiAutomator2Options options(Config config) {
        // The launcher opens a splash screen that closes itself, and Appium would wait for it. So we name the real one.
        UiAutomator2Options options = new UiAutomator2Options()
                .setApp(config.app().toString())
                .setAppPackage(PACKAGE)
                .setAppActivity(ACTIVITY)
                .setNewCommandTimeout(IDLE_LIMIT)
                .setAndroidInstallTimeout(INSTALL_LIMIT)
                .setUiautomator2ServerLaunchTimeout(INSTALL_LIMIT)
                .setAdbExecTimeout(INSTALL_LIMIT);
        return config.device().isEmpty() ? options : options.setUdid(config.device());
    }

    private static URL toUrl(String address) {
        try {
            return URI.create(address).toURL();
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Setting appium.url is not an address: " + address, e);
        }
    }
}
