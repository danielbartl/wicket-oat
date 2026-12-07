package dev.jbaby.wicket.oat.behaviors;

import dev.jbaby.wicket.oat.OatVariant;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** AlertBehavior: any component as an Oat alert in a variant's color. */
class AlertBehaviorTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenASuccessAlert_whenRendered_thenTheTagIsAnAlertInTheSuccessVariant() {
        // given
        WebMarkupContainer message = new WebMarkupContainer("id");
        message.add(new AlertBehavior(OatVariant.SUCCESS));

        // when
        tester.startComponentInPage(message);

        // then
        TagTester tag = tester.getTagByWicketId("id");
        assertThat(tag.getAttribute("role")).isEqualTo("alert");
        assertThat(tag.getAttribute("data-variant")).isEqualTo("success");
    }
}
