package dev.jbaby.wicket.oat.app;

import dev.jbaby.wicket.oat.Browser;
import org.apache.wicket.protocol.http.WebApplication;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The inbox demo, in US English: 64 messages, 20 at a time with more loaded on scroll, each opened by a click or
 * handled from its context menu (Open, Mark as unread, Delete); and a cookie notice.
 */
@SpringBootTest
class InboxPageTest {

    /** The context menu's third entry. */
    private static final int DELETE = 2;

    @Autowired
    private WebApplication wicketApp;

    private WicketTester tester;

    @BeforeEach
    void aTesterForTheExampleAppInUsEnglish() {
        tester = new WicketTester(wicketApp);
        tester.getSession().setLocale(Locale.US);
    }

    @Test
    void givenSixtyFourMessages_whenTheInboxIsOpened_thenItListsTwentyAndLoadsMoreOnScroll() {
        // given: the demo's messages

        // when
        tester.startPage(InboxPage.class);

        // then
        assertThat(rows()).hasSize(20);
        assertThat(tester.getTagByWicketId("more").getChild("wicket:id", "label").getValue()).isEqualTo("Load more (20 of 64)");
        assertThat(tester.getTagByWicketId("more").getAttribute("data-oat-load-on-scroll")).isEmpty();
    }

    @Test
    void givenTheInbox_whenOpened_thenEachMessageHasAContextMenuOpenMarkAsUnreadAndDelete() {
        // given: the page

        // when
        tester.startPage(InboxPage.class);

        // then
        assertThat(rows().get(0).getAttribute("data-oat-context-menu"))
                .isEqualTo("[{\"label\":\"Open\"},{\"label\":\"Mark as unread\"},{\"label\":\"Delete\",\"variant\":\"danger\"}]");
    }

    @Test
    void givenTheInbox_whenOpened_thenItShowsTheCookieNotice() {
        // given: a visitor who hasn't answered it

        // when
        tester.startPage(InboxPage.class);

        // then
        assertThat(tester.getLastResponseAsString()).contains("We use cookies to make this site work");
    }

    @Test
    void givenTheInbox_whenTheFirstMessageIsClicked_thenItIsShown() {
        // given
        tester.startPage(InboxPage.class);

        // when
        new Browser(tester).click(rows().get(0).getAttribute("id"));

        // then
        assertThat(tester.getLastResponseAsString()).contains("this is message 1 of the demo inbox.");
    }

    @Test
    void givenTwentyMessagesListed_whenMoreAreLoaded_thenFortyAreListed() {
        // given
        tester.startPage(InboxPage.class);

        // when
        tester.clickLink("inbox:firstPane:first:more");

        // then
        assertThat(tester.getLastResponseAsString()).contains("Load more (40 of 64)");
    }

    @Test
    void givenTheFirstMessageShown_whenItIsDeletedFromItsContextMenu_thenSixtyThreeAreLeftAndNoneIsShown() {
        // given
        tester.startPage(InboxPage.class);
        new Browser(tester).click(rows().get(0).getAttribute("id"));

        // when
        new Browser(tester).chooseFromContextMenu(rows().get(0).getAttribute("id"), DELETE);

        // then
        assertThat(tester.getLastResponseAsString())
                .contains("Choose a message to read it.")
                .contains("Load more (20 of 63)");
    }

    private List<TagTester> rows() {
        return TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "wicket:id", "open", false);
    }
}
