package dev.jbaby.wicket.oat.components;

import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/** OatSplitLayout: two panes side by side or stacked, the first resizable with CSS alone. */
class OatSplitLayoutTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenAVerticalSplitAtThirtyPercent_whenRendered_thenClassesSetItWithoutInlineStyles() {
        // given
        OatSplitLayout split = new OatSplitLayout("split", id -> new Label(id, "List"), id -> new Label(id, "Message"))
                .setSplit(30)
                .setOrientation(OatSplitLayout.Orientation.VERTICAL);

        // when
        tester.startComponentInPage(split);

        // then
        assertThat(tester.getTagByWicketId("split").getAttribute("class")).isEqualTo("oat-split oat-split-vertical");
        assertThat(tester.getTagByWicketId("firstPane").getAttribute("class"))
                .isEqualTo("oat-split-pane oat-split-first oat-split-first-vertical oat-pane-v-30");
        assertThat(tester.getTagByWicketId("first").getValue()).isEqualTo("List");
        assertThat(tester.getLastResponseAsString()).doesNotContain("style=");
    }

    @ParameterizedTest(name = "{0}%")
    @ValueSource(ints = {10, 35, 90})
    void givenASplitThatIsNotATenthFromTwentyToEightyPercent_whenSet_thenItIsRejected(int percent) {
        // given
        OatSplitLayout split = new OatSplitLayout("s", Label::new, Label::new);

        // when
        Throwable thrown = catchThrowable(() -> split.setSplit(percent));

        // then
        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }
}
