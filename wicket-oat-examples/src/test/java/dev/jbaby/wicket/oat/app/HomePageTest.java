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
 * The home page: what installing Wicket Oat does, and a server time to refresh over Ajax.
 */
@SpringBootTest
class HomePageTest {

    /** An instant as Java prints it, such as 2026-12-07T15:41:19.288705599Z. */
    private static final String AN_INSTANT = "\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}(\\.\\d+)?Z";

    @Autowired
    private WebApplication wicketApp;

    private WicketTester tester;

    @BeforeEach
    void aTesterForTheExampleApp() {
        tester = new WicketTester(wicketApp);
    }

    @Test
    void givenTheHomePage_whenOpened_thenItSaysWicketIsRunningAndShowsTheServerTime() {
        // given: the page

        // when
        tester.startPage(HomePage.class);

        // then
        assertThat(tester.getTagByWicketId("message").getValue()).isEqualTo("Wicket is running!");
        assertThat(tester.getTagByWicketId("now").getValue()).matches(AN_INSTANT);
        assertThat(tester.getTagByWicketId("refreshTime").getValue()).isEqualTo("Refresh time (AJAX)");
    }

    @Test
    void givenTheHomePage_whenTheTimeIsRefreshed_thenTheResponseShowsTheServerTimeAgain() {
        // given
        tester.startPage(HomePage.class);

        // when
        tester.executeAjaxEvent("timeForm:refreshTime", "click");

        // then
        TagTester now = TagTester.createTagByAttribute(tester.getLastResponseAsString(), "wicket:id", "now");
        assertThat(now.getValue()).matches(AN_INSTANT);
    }

}
