package com.appium.tests;

import com.appium.app.AppSession;
import com.appium.config.Config;
import com.appium.pages.SwagLabsApp;
import com.appium.report.KnownIssueListener;
import com.appium.report.ReportListener;
import io.appium.java_client.android.AndroidDriver;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;

/**
 * Connects to the phone once for each test class, because that takes several seconds. Each test then opens the app
 * fresh, with openFresh() or enter(), so no test depends on what another one did.
 */
@Listeners({KnownIssueListener.class, ReportListener.class})
public abstract class BaseTest {

    private AppSession session;
    private SwagLabsApp app;

    @BeforeClass(alwaysRun = true)
    public void connect() {
        Config config = Config.load();
        session = AppSession.start(config);
        app = new SwagLabsApp(session.driver(), config);
    }

    @AfterClass(alwaysRun = true)
    public void disconnect() {
        if (session != null) {
            session.close();
        }
    }

    /** Tests use app(). The report uses this for its pictures. */
    public AndroidDriver driver() {
        return session.driver();
    }

    protected SwagLabsApp app() {
        return app;
    }
}
