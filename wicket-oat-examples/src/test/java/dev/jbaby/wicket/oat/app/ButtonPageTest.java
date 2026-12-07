package dev.jbaby.wicket.oat.app;

import org.apache.wicket.protocol.http.WebApplication;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The button demo: variants, outline and small.
 */
@SpringBootTest
class ButtonPageTest {

    @Autowired
    private WebApplication wicketApp;

    private WicketTester tester;

    @BeforeEach
    void aTesterForTheExampleApp() {
        tester = new WicketTester(wicketApp);
    }

    @Test
    void givenTheButtonDemo_whenOpened_thenItsLinksAreButtonsInTheirVariantsAndSizes() {
        // given: the page

        // when
        tester.startPage(ButtonPage.class);

        // then
        assertThat(tester.getTagByWicketId("secondaryButton").getAttribute("class")).isEqualTo("button");
        assertThat(tester.getTagByWicketId("secondaryButton").getAttribute("data-variant")).isEqualTo("secondary");
        assertThat(tester.getTagByWicketId("dangerButton").getAttribute("data-variant")).isEqualTo("danger");
        assertThat(tester.getTagByWicketId("outlineButton").getAttribute("class")).isEqualTo("button outline");
        assertThat(tester.getTagByWicketId("smallButton").getAttribute("class")).isEqualTo("button small");
    }

}
