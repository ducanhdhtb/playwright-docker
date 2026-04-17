package com.example;

import com.microsoft.playwright.*;
import org.testng.Assert;
import org.testng.annotations.*;

public class SimplePlaywrightTest {
    Playwright playwright;
    Browser browser;

    @BeforeClass
    public void setUp() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(true));
    }

    @Test
    public void verifyPageTitle() {
        Page page = browser.newPage();
        page.navigate("https://playwright.dev/");
        System.out.println("Page title: " + page.title());
        Assert.assertTrue(page.title().contains("Playwright"));
    }

    @AfterClass
    public void tearDown() {
        browser.close();
        playwright.close();
    }
}
