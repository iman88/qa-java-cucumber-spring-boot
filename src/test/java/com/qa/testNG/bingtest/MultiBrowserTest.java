package com.qa.testNG.bingtest;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.qa.TestNGTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.testng.annotations.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class MultiBrowserTest extends TestNGTest {

    @Autowired
    private Playwright playwright;

    // same switch as the rest of the suite: headless unless -Dbrowser.headless=false
    @Value("${browser.headless:true}")
    private boolean headless;

    @Test
    public void multiBrowserTest() {
        try (Browser chromium = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(headless));
             Browser firefox = playwright.firefox().launch(new BrowserType.LaunchOptions().setHeadless(headless))) {

            Page chromePage = chromium.newPage();
            Page firefoxPage = firefox.newPage();

            chromePage.navigate("https://www.bing.com");
            firefoxPage.navigate("https://www.yahoo.com");

            assertThat(chromePage.title()).containsIgnoringCase("bing");
            assertThat(firefoxPage.url()).containsIgnoringCase("yahoo");
        }
    }

}
