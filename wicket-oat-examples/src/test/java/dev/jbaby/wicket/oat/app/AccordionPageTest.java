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
 * The accordion demo, with three items.
 */
@SpringBootTest
class AccordionPageTest {

    @Autowired
    private WebApplication wicketApp;

    private WicketTester tester;

    @BeforeEach
    void aTesterForTheExampleApp() {
        tester = new WicketTester(wicketApp);
    }

    @Test
    void givenTheAccordionDemo_whenOpened_thenItHasThreeItemsByTitle() {
        // given: the page

        // when
        tester.startPage(AccordionPage.class);

        // then
        assertThat(TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "wicket:id", "title", false)).extracting(TagTester::getValue)
                .containsExactly("Accordion Item 1", "Accordion Item 2", "Accordion Item 3");
    }

}
