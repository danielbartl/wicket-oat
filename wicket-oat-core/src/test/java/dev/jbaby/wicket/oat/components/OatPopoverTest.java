package dev.jbaby.wicket.oat.components;

import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/** OatPopover: a button that opens a popover holding any content. */
class OatPopoverTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenContent_whenRendered_thenTheButtonOpensAPopoverShowingIt() {
        // given
        OatPopover popover = new OatPopover("filters", "Filters", id -> new Label(id, "Only overdue"));

        // when
        tester.startComponentInPage(popover);

        // then
        TagTester content = tester.getTagByWicketId("popover");
        assertThat(content.getAttribute("popover")).isNotNull();
        assertThat(tester.getTagByWicketId("trigger").getAttribute("popovertarget")).isEqualTo(content.getAttribute("id"));
        assertThat(tester.getTagByWicketId("content").getValue()).isEqualTo("Only overdue");
    }

    @Test
    void givenContent_whenRendered_thenTheContentHasAnIdSoAnAjaxRequestCanUpdateIt() {
        // given
        OatPopover popover = new OatPopover("filters", "Filters", id -> new Label(id, "Only overdue"));

        // when
        tester.startComponentInPage(popover);

        // then
        assertThat(tester.getTagByWicketId("content").getAttribute("id")).isNotBlank();
    }

    @Test
    void givenContentWithAnotherIdThanItIsGiven_whenCreated_thenItIsRejected() {
        // given: content made with the wrong id

        // when
        Throwable thrown = catchThrowable(() -> new OatPopover("p", "x", id -> new Label("other")));

        // then
        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }
}
