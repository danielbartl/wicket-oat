package dev.jbaby.wicket.oat.app;

import org.apache.wicket.protocol.http.WebApplication;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The card demo: Project Alpha with a Save button.
 */
@SpringBootTest
class CardPageTest {

    @Autowired
    private WebApplication wicketApp;

    private WicketTester tester;

    @BeforeEach
    void aTesterForTheExampleApp() {
        tester = new WicketTester(wicketApp);
    }

    @Test
    void givenTheCardDemo_whenOpened_thenItShowsACardWithTitleDescriptionAndASaveButton() {
        // given: the page

        // when
        tester.startPage(CardPage.class);

        // then
        assertThat(tester.getTagByWicketId("simpleCard").getAttribute("class")).isEqualTo("card");
        assertThat(tester.getTagByWicketId("title").getValue()).isEqualTo("Project Alpha");
        assertThat(tester.getTagByWicketId("description").getValue()).isEqualTo("A groundbreaking initiative to redefine UI development.");
        assertThat(tester.getTagByWicketId("save").getAttribute("class")).isEqualTo("button");
    }

}
