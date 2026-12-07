package dev.jbaby.wicket.oat.behaviors;

import dev.jbaby.wicket.oat.OatVariant;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** BadgeBehavior: any component as an Oat badge in a variant's color, filled or outlined. */
class BadgeBehaviorTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenADangerBadge_whenRendered_thenTheTagIsABadgeInTheDangerVariant() {
        // given
        Label label = new Label("id", "New");
        label.add(new BadgeBehavior(OatVariant.DANGER));

        // when
        tester.startComponentInPage(label);

        // then
        TagTester tag = tester.getTagByWicketId("id");
        assertThat(tag.getAttribute("class")).contains("badge");
        assertThat(tag.getAttribute("data-variant")).isEqualTo("danger");
    }

    @Test
    void givenAnOutlinedSecondaryBadge_whenRendered_thenTheTagIsOutlinedInTheSecondaryVariant() {
        // given
        Label label = new Label("id", "New");
        label.add(new BadgeBehavior(OatVariant.SECONDARY).setOutline(true));

        // when
        tester.startComponentInPage(label);

        // then
        TagTester tag = tester.getTagByWicketId("id");
        assertThat(tag.getAttribute("class")).contains("outline");
        assertThat(tag.getAttribute("data-variant")).isEqualTo("secondary");
    }
}
