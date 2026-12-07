package dev.jbaby.wicket.oat.components;

import dev.jbaby.wicket.oat.OatVariant;
import org.apache.wicket.AttributeModifier;
import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * OatStatus and OatIndicator: a status as a colored dot, and a badge or a status dot on a corner of what it marks,
 * such as an unread count on an Inbox link or a presence dot on an avatar.
 */
class OatIndicatorTest {

    private static final String INBOX = "<span wicket:id='inbox'><a wicket:id='link'></a></span>";
    private static final String PRESENCE = "<span wicket:id='presence'><div wicket:id='avatar'></div></span>";

    private final WicketTester tester = new WicketTester();

    // --- Status ---

    @Test
    void givenAStatusWithALabel_whenRendered_thenItIsAnEmptyDotNamedForScreenReaders() {
        // given
        OatStatus online = new OatStatus("status", OatVariant.SUCCESS, "Online");

        // when
        tester.startComponentInPage(online, Markup.of("<span wicket:id='status'/>"));

        // then
        TagTester dot = tester.getTagByWicketId("status");
        assertThat(dot.getAttribute("class")).isEqualTo("oat-status");
        assertThat(dot.getAttribute("data-variant")).isEqualTo("success");
        assertThat(dot.getAttribute("role")).isEqualTo("img");
        assertThat(dot.getAttribute("aria-label")).isEqualTo("Online");
        assertThat(dot.getValue()).isEmpty();
    }

    @Test
    void givenAStatusWithoutALabel_whenRendered_thenItIsHiddenFromScreenReadersLeavingItToTheTextBesideIt() {
        // given
        OatStatus status = new OatStatus("status", Model.of(OatVariant.DEFAULT), null);

        // when
        tester.startComponentInPage(status, Markup.of("<span wicket:id='status'></span>"));

        // then
        TagTester dot = tester.getTagByWicketId("status");
        assertThat(dot.getAttribute("data-variant")).isNull();
        assertThat(dot.getAttribute("role")).isNull();
        assertThat(dot.getAttribute("aria-hidden")).isEqualTo("true");
    }

    @Test
    void givenAStatusOnADiv_whenRendered_thenItIsAStatusDotAsOnASpan() {
        // given: as in OatList's parts, which are divs
        OatStatus online = new OatStatus("status", OatVariant.SUCCESS, "Online");

        // when
        tester.startComponentInPage(online, Markup.of("<div wicket:id='status'></div>"));

        // then
        assertThat(tester.getTagByWicketId("status").getAttribute("class")).isEqualTo("oat-status");
    }

    // --- Indicator ---

    @Test
    void givenAnUnreadCountInDanger_whenRendered_thenItIsABadgeOnTheTopEndCornerOfTheLink() {
        // given
        OatIndicator inbox = inbox(Model.of(3)).setVariant(OatVariant.DANGER);

        // when
        tester.startComponentInPage(inbox, Markup.of(INBOX));

        // then: the corner is on the badge, as in development mode Wicket's tags stand between it and the wrapper
        TagTester wrapper = tester.getTagByWicketId("inbox");
        assertThat(wrapper.getAttribute("class")).isEqualTo("oat-indicator");
        assertThat(wrapper.getAttribute("id")).isNotBlank();
        TagTester badge = tester.getTagByWicketId("item");
        assertThat(badge.getAttribute("class")).isEqualTo("badge oat-indicator-item");
        assertThat(badge.getAttribute("data-corner")).isEqualTo("top-end");
        assertThat(badge.getAttribute("data-variant")).isEqualTo("danger");
        assertThat(badge.getValue()).isEqualTo("3");
    }

    @Test
    void givenAnUnreadCount_whenRendered_thenTheLinkComesFirstSoScreenReadersReadInboxThree() {
        // given
        OatIndicator inbox = inbox(Model.of(3));

        // when
        tester.startComponentInPage(inbox, Markup.of(INBOX));

        // then
        String html = tester.getLastResponseAsString();
        assertThat(html.indexOf(">Inbox<")).isLessThan(html.indexOf(">3<"));
    }

    @Test
    void givenNothingUnread_whenRendered_thenThereIsNoBadge() {
        // given
        OatIndicator inbox = inbox(Model.of(0));

        // when
        tester.startComponentInPage(inbox, Markup.of(INBOX));

        // then
        assertThat(tester.getTagByWicketId("item")).isNull();
    }

    @Test
    void givenALinkDescribedByTheBadge_whenRendered_thenItPointsToTheBadgesId() {
        // given
        OatIndicator inbox = new OatIndicator("inbox", Model.of(3));
        inbox.add(new Label("link", "Inbox").add(AttributeModifier.replace("aria-describedby", () -> inbox.getItem().getMarkupId())));

        // when
        tester.startComponentInPage(inbox, Markup.of(INBOX));

        // then
        String badgeId = tester.getTagByWicketId("item").getAttribute("id");
        assertThat(badgeId).isNotBlank();
        assertThat(tester.getTagByWicketId("link").getAttribute("aria-describedby")).isEqualTo(badgeId);
    }

    @Test
    void givenAWord_whenRendered_thenTheBadgeShowsItWithoutAVariant() {
        // given
        OatIndicator reports = new OatIndicator("feature", Model.of("New"));
        reports.add(new Label("link", "Reports"));

        // when
        tester.startComponentInPage(reports, Markup.of("<span wicket:id='feature'><a wicket:id='link'></a></span>"));

        // then
        assertThat(tester.getTagByWicketId("item").getValue()).isEqualTo("New");
        assertThat(tester.getTagByWicketId("item").getAttribute("data-variant")).isNull();
    }

    @Test
    void givenAPresenceOnAnAvatar_whenRendered_thenItIsANamedStatusDotOnTheBottomEndCorner() {
        // given
        OatIndicator presence = presence();

        // when
        tester.startComponentInPage(presence, Markup.of(PRESENCE));

        // then
        TagTester dot = tester.getTagByWicketId("item");
        assertThat(dot.getAttribute("class")).isEqualTo("oat-status oat-indicator-item");
        assertThat(dot.getAttribute("data-corner")).isEqualTo("bottom-end");
        assertThat(dot.getAttribute("aria-label")).isEqualTo("Away");
    }

    @Test
    void givenAPresenceOnTheTopStartCorner_whenRendered_thenTheDotIsThere() {
        // given
        OatIndicator presence = presence().setCorner(OatIndicator.Corner.TOP_START);

        // when
        tester.startComponentInPage(presence, Markup.of(PRESENCE));

        // then
        assertThat(tester.getTagByWicketId("item").getAttribute("data-corner")).isEqualTo("top-start");
    }

    @Test
    void givenAStatusIndicator_whenGivenAVariantOfItsOwn_thenItIsRejectedAsTheDotsVariantIsTheColor() {
        // given
        OatIndicator presence = OatIndicator.status("presence", Model.of(OatVariant.SUCCESS), Model.of("Online"));

        // when
        Throwable thrown = catchThrowable(() -> presence.setVariant(OatVariant.DANGER));

        // then
        assertThat(thrown).isInstanceOf(IllegalStateException.class);
    }

    private static OatIndicator inbox(Model<Integer> unread) {
        OatIndicator inbox = new OatIndicator("inbox", unread);
        inbox.add(new Label("link", "Inbox"));
        return inbox;
    }

    private static OatIndicator presence() {
        OatIndicator presence = OatIndicator.status("presence", Model.of(OatVariant.SECONDARY), Model.of("Away"));
        presence.add(new OatAvatar("avatar", "AL"));
        return presence;
    }
}
