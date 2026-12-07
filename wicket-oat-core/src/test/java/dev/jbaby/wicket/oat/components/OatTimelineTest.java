package dev.jbaby.wicket.oat.components;

import dev.jbaby.wicket.oat.OatVariant;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

/** OatTimeline: events in order, each with a title, and optionally a time, a description and a variant. */
class OatTimelineTest {

    private static final List<Event> HISTORY = List.of(
            new Event("Invoice sent", LocalDateTime.of(2026, 10, 1, 9, 30), "By Jordan", null),
            new Event("Payment received", LocalDateTime.of(2026, 10, 9, 14, 5), null, OatVariant.SUCCESS),
            new Event("Note", null, "  ", null));

    private final WicketTester tester = new WicketTester();

    @BeforeEach
    void inEnglish() {
        tester.getSession().setLocale(Locale.US);
    }

    @Test
    void givenThreeEvents_whenRendered_thenTheirTitlesShowInOrder() {
        // given
        OatTimeline<Event> history = timelineOf(HISTORY);

        // when
        tester.startComponentInPage(history);

        // then
        assertThat(tags("title")).extracting(TagTester::getValue).containsExactly("Invoice sent", "Payment received", "Note");
    }

    @Test
    void givenTwoEventsWithATime_whenRendered_thenEachHasATimeElementFormattedForTheUser() {
        // given
        OatTimeline<Event> history = timelineOf(HISTORY);

        // when
        tester.startComponentInPage(history);

        // then: JDK 20+ formats "9:30 AM" with a narrow no-break space, JDK 17 with a space
        List<TagTester> times = tags("time");
        assertThat(times).hasSize(2);
        assertThat(times.get(0).getName()).isEqualTo("time");
        assertThat(times.get(0).getAttribute("datetime")).isEqualTo("2026-10-01T09:30");
        assertThat(times.get(0).getValue().replace(' ', ' ')).isEqualTo("Oct 1, 2026, 9:30 AM");
    }

    @Test
    void givenADescriptionAMissingOneAndABlankOne_whenRendered_thenOnlyTheFirstShows() {
        // given
        OatTimeline<Event> history = timelineOf(HISTORY);

        // when
        tester.startComponentInPage(history);

        // then
        assertThat(tags("description")).extracting(TagTester::getValue).containsExactly("By Jordan");
    }

    @Test
    void givenOneEventWithAVariant_whenRendered_thenOnlyThatEventHasIt() {
        // given
        OatTimeline<Event> history = timelineOf(HISTORY);

        // when
        tester.startComponentInPage(history);

        // then
        assertThat(tags("events")).extracting(event -> event.getAttribute("data-variant")).containsExactly(null, "success", null);
    }

    private static OatTimeline<Event> timelineOf(List<Event> events) {
        return new OatTimeline<>("history", Model.ofList(events), Event::title, Event::at)
                .setDescription(Event::details)
                .setVariant(Event::variant);
    }

    private List<TagTester> tags(String wicketId) {
        return TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "wicket:id", wicketId, false);
    }

    record Event(String title, LocalDateTime at, String details, OatVariant variant) implements Serializable {
    }
}
