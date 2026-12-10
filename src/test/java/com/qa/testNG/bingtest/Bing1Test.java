package com.qa.testNG.bingtest;

import com.qa.TestNGTest;
import com.qa.kelvin.annotation.LazyAutowired;
import com.qa.kelvin.service.ScreenshotService;
import com.qa.page.bing.BingPage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.IOException;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class Bing1Test extends TestNGTest {

    @LazyAutowired
    private BingPage bingPage;

    @LazyAutowired
    private ScreenshotService screenshotService;


    @Test
    public void bingTest() throws IOException {
        this.bingPage.goTo();
        this.bingPage.clickAcceptAllButton();
        Assert.assertTrue(this.bingPage.isAt());
        this.bingPage.getSearchComponent().search("spring boot");
        assertThat(this.bingPage.getSearchResult().isAt()).isTrue();
        assertThat(this.bingPage.getSearchResult().getCount()).isGreaterThan(1);
        this.screenshotService.takeScreenShot();
        this.bingPage.close();
    }

}
