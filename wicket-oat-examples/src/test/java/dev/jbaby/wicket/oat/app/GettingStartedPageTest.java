package dev.jbaby.wicket.oat.app;

import org.apache.wicket.protocol.http.WebApplication;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The getting started page, with a button to try.
 */
@SpringBootTest
class GettingStartedPageTest {

    @Autowired
    private WebApplication wicketApp;

    private WicketTester tester;

    @BeforeEach
    void aTesterForTheExampleApp() {
        tester = new WicketTester(wicketApp);
    }

    @Test
    void givenTheGettingStartedPage_whenOpened_thenItHasTheButtonToTry() {
        // given: the page

        // when
        tester.startPage(GettingStartedPage.class);

        // then
        TagTester demoButton = tester.getTagByWicketId("demoButton");
        assertThat(demoButton.getAttribute("class")).isEqualTo("button");
        assertThat(demoButton.getValue()).isEqualTo("Try Me!");
    }

}
