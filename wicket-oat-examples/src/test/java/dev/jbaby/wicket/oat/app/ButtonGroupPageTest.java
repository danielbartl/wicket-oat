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
 * The button group demo: Left, Center and Right as one group.
 */
@SpringBootTest
class ButtonGroupPageTest {

    @Autowired
    private WebApplication wicketApp;

    private WicketTester tester;

    @BeforeEach
    void aTesterForTheExampleApp() {
        tester = new WicketTester(wicketApp);
    }

    @Test
    void givenTheButtonGroupDemo_whenOpened_thenItIsAMenuOfButtonsWithEachInAListItemAsOatsCssNeeds() {
        // given: the page

        // when
        tester.startPage(ButtonGroupPage.class);

        // then
        TagTester group = tester.getTagByWicketId("group");
        assertThat(group.getName()).isEqualTo("menu");
        assertThat(group.getAttribute("class")).isEqualTo("buttons");
        assertThat(group.getAttribute("role")).isNull();
        assertThat(TagTester.createTagsByAttribute(group.getMarkup(), "wicket:id", "items", false)).extracting(TagTester::getName).containsExactly("li", "li", "li");
        assertThat(TagTester.createTagsByAttribute(group.getMarkup(), "wicket:id", "button", false)).extracting(button -> button.getAttribute("class")).containsExactly("outline", "outline", "outline");
        assertThat(TagTester.createTagsByAttribute(group.getMarkup(), "wicket:id", "label", false)).extracting(TagTester::getValue).containsExactly("Left", "Center", "Right");
    }

}
