package dev.jbaby.wicket.oat.components.table;

import dev.jbaby.wicket.oat.components.table.InvoiceTablePage.Invoice;
import org.apache.wicket.Component;
import org.apache.wicket.extensions.markup.html.repeater.data.grid.ICellPopulator;
import org.apache.wicket.markup.repeater.Item;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.time.temporal.TemporalAccessor;
import java.util.Locale;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.junit.jupiter.params.provider.Arguments.arguments;

/**
 * OatDateColumn: a date or time, written in the user's language in a style or pattern, of any java.time kind.
 * InvoiceTablePage's due dates are October 9, 2026 (INV-1), January 31, 2026 (INV-2) and none (INV-3).
 */
class OatDateColumnTest {

    private static final LocalDateTime LOCAL = LocalDateTime.of(2026, 10, 9, 15, 30);
    private static final ZonedDateTime VIENNA = LOCAL.atZone(ZoneId.of("Europe/Vienna"));
    private static final OffsetDateTime OFFSET = LOCAL.atOffset(ZoneOffset.ofHours(2));

    private final WicketTester tester = new WicketTester();

    @BeforeEach
    void inAmericanEnglish() {
        tester.getSession().setLocale(Locale.US);
    }

    @Test
    void givenAnAmericanUser_whenRendered_thenTheDatesAreWrittenTheAmericanWay() {
        // given: Locale.US

        // when
        tester.startPage(InvoiceTablePage.class);

        // then
        assertThat(tester.getLastResponseAsString()).contains("Oct 9, 2026");
    }

    @Test
    void givenAGermanUser_whenRendered_thenTheDatesAreWrittenTheGermanWay() {
        // given
        tester.getSession().setLocale(Locale.GERMANY);

        // when
        tester.startPage(InvoiceTablePage.class);

        // then
        assertThat(tester.getLastResponseAsString()).contains("09.10.2026");
    }

    static Stream<Arguments> values() {
        return Stream.of(
                arguments("a date and time without a zone, in the long styles: the time to the second, as it has no zone to show",
                        column().setStyle(FormatStyle.LONG, FormatStyle.LONG), LOCAL,
                        american(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.LONG, FormatStyle.MEDIUM), LOCAL)),
                arguments("a time without a zone, in the full time style: the time to the second",
                        column().setStyle(FormatStyle.MEDIUM, FormatStyle.FULL), LOCAL.toLocalTime(),
                        american(DateTimeFormatter.ofLocalizedTime(FormatStyle.MEDIUM), LOCAL.toLocalTime())),
                arguments("a date and time in Vienna, in the full time style: with the zone",
                        column().setStyle(FormatStyle.MEDIUM, FormatStyle.FULL), VIENNA,
                        american(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.FULL), VIENNA)),
                arguments("a time with an offset: a time of day, not a date",
                        column(), OFFSET.toOffsetTime(), american(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT), OFFSET.toOffsetTime())),
                arguments("a month, which has no style of its own: ISO",
                        column(), YearMonth.of(2026, 10), "2026-10"),
                arguments("a month in a pattern",
                        column().setPattern("MMMM yyyy"), YearMonth.of(2026, 10), "October 2026"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("values")
    void givenAValueOfAKindAndAStyle_whenItsCellRenders_thenItIsWrittenThatWay(String description, OatDateColumn<TemporalAccessor, String> column,
            TemporalAccessor value, String written) {
        // given: the column, the value and how it is written, from the list above

        // when
        String shown = cellOf(column, value);

        // then
        assertThat(shown).isEqualTo(written);
    }

    @Test
    void givenADateAndTimeWithAnOffsetInTheLongTimeStyle_whenItsCellRenders_thenItEndsWithTheOffset() {
        // given
        OatDateColumn<TemporalAccessor, String> column = column().setStyle(FormatStyle.MEDIUM, FormatStyle.LONG);

        // when
        String shown = cellOf(column, OFFSET);

        // then
        assertThat(shown).endsWith("+02:00");
    }

    @Test
    void givenADateColumn_whenAnInvalidPatternIsSet_thenItIsRejected() {
        // given
        OatDateColumn<Invoice, String> due = new OatDateColumn<>(Model.of("Due"), Invoice::due);

        // when
        Throwable thrown = catchThrowable(() -> due.setPattern("yyyy-MM-dd'"));

        // then
        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    /** Renders the cell the column makes for the value, and returns what it shows. */
    private String cellOf(OatDateColumn<TemporalAccessor, String> column, TemporalAccessor value) {
        Item<ICellPopulator<TemporalAccessor>> cell = new Item<>("cell", 0, null);
        column.populateItem(cell, "date", () -> value);
        Component content = cell.get("date");
        cell.remove(content);
        tester.startComponentInPage(content);
        return tester.getTagByWicketId("date").getValue();
    }

    private static OatDateColumn<TemporalAccessor, String> column() {
        return new OatDateColumn<>(Model.of("When"), value -> value);
    }

    private static String american(DateTimeFormatter formatter, TemporalAccessor value) {
        return formatter.withLocale(Locale.US).format(value);
    }
}
