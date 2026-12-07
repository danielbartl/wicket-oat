package dev.jbaby.wicket.oat.components;

import dev.jbaby.wicket.oat.OatVariant;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** OatBadge: a short label in Oat's badge style, tinted by its variant. */
class OatBadgeTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenATextAndAVariant_whenRendered_thenItIsABadgeOfThatVariantShowingTheText() {
        // given
        OatBadge badge = new OatBadge("badge", Model.of("New"), OatVariant.SUCCESS);

        // when
        tester.startComponentInPage(badge);

        // then
        TagTester tag = tester.getTagByWicketId("badge");
        assertThat(tag.getAttribute("class")).contains("badge");
        assertThat(tag.getAttribute("data-variant")).isEqualTo("success");
        assertThat(tester.getTagByWicketId("badge").getValue()).isEqualTo("New");
    }

    @Test
    void givenAnOutlineBadge_whenRendered_thenItHasOatsOutlineClassAndKeepsItsVariant() {
        // given
        OatBadge badge = new OatBadge("badge", Model.of("New"), OatVariant.SECONDARY);
        badge.setOutline(true);

        // when
        tester.startComponentInPage(badge);

        // then
        TagTester tag = tester.getTagByWicketId("badge");
        assertThat(tag.getAttribute("class")).contains("outline");
        assertThat(tag.getAttribute("data-variant")).isEqualTo("secondary");
    }
}
