package dev.jbaby.wicket.oat.behaviors;

import dev.jbaby.wicket.oat.Oat;
import dev.jbaby.wicket.oat.OatVariant;
import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** ButtonBehavior: any link or button as an Oat button in a variant's color. */
class ButtonBehaviorTest {

    private static final String LINK = "<a wicket:id=\"id\">Save</a>";

    private final WicketTester tester = new WicketTester();

    @Test
    void givenASecondaryButtonOnALink_whenRendered_thenTheLinkIsAButtonInTheSecondaryVariant() {
        // given
        WebMarkupContainer link = new WebMarkupContainer("id");
        link.add(new ButtonBehavior(OatVariant.SECONDARY));

        // when
        tester.startComponentInPage(link, Markup.of(LINK));

        // then
        TagTester tag = tester.getTagByWicketId("id");
        assertThat(tag.getAttribute("class")).contains("button");
        assertThat(tag.getAttribute("data-variant")).isEqualTo("secondary");
    }

    @Test
    void givenADangerButtonFromOatBehaviors_whenRendered_thenTheLinkIsInTheDangerVariant() {
        // given
        WebMarkupContainer link = new WebMarkupContainer("id");
        link.add(Oat.Behaviors.button(OatVariant.DANGER));

        // when
        tester.startComponentInPage(link, Markup.of(LINK));

        // then
        assertThat(tester.getTagByWicketId("id").getAttribute("data-variant")).isEqualTo("danger");
    }
}
