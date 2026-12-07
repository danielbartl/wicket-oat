package dev.jbaby.wicket.oat.components.form;

import org.apache.wicket.Component;
import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.FormTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Locale;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

/**
 * OatDateField, OatTimeField and OatDateTimeLocalField: the browser's own pickers, which show dates and times in the
 * user's language but send and take them as ISO values.
 */
class OatDateAndTimeFieldsTest {

    private final WicketTester tester = new WicketTester();

    @BeforeEach
    void inAmericanEnglish() {
        tester.getSession().setLocale(Locale.US);
    }

    static Stream<Arguments> isoValues() {
        return Stream.of(
                arguments("OatDateField", (Supplier<Component>) () -> new OatDateField("id", "Date", Model.of(LocalDate.of(2023, 10, 27))), "2023-10-27"),
                arguments("OatTimeField", (Supplier<Component>) () -> new OatTimeField("id", "Time", Model.of(LocalTime.of(10, 30))), "10:30"),
                arguments("OatDateTimeLocalField",
                        (Supplier<Component>) () -> new OatDateTimeLocalField("id", "DateTime", Model.of(LocalDateTime.of(2023, 10, 27, 10, 30))),
                        "2023-10-27T10:30"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isoValues")
    void givenAnAmericanUser_whenADateOrTimeRenders_thenItsValueIsInIsoFormat(String name, Supplier<Component> field, String iso) {
        // given: the field and its ISO value, from the list above
        Component component = field.get();

        // when
        tester.startComponentInPage(component);

        // then
        assertThat(tester.getTagByWicketId("input").getAttribute("value")).isEqualTo(iso);
    }

    static Stream<Arguments> nanoseconds() {
        return Stream.of(
                arguments("OatTimeField", (Supplier<Component>) () -> new OatTimeField("id", "Time", Model.of(LocalTime.of(10, 30, 15, 123_456_789))),
                        "10:30:15.123"),
                arguments("OatDateTimeLocalField", (Supplier<Component>) () -> new OatDateTimeLocalField("id", "DateTime",
                        Model.of(LocalDateTime.of(2023, 10, 27, 10, 30, 15, 123_456_789))), "2023-10-27T10:30:15.123"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("nanoseconds")
    void givenATimeWithNanoseconds_whenRendered_thenItIsCutToMillisecondsWhichIsTheMostHtmlAllows(String name, Supplier<Component> field,
            String value) {
        // given: the field and the value it shows, from the list above
        Component component = field.get();

        // when
        tester.startComponentInPage(component);

        // then
        assertThat(tester.getTagByWicketId("input").getAttribute("value")).isEqualTo(value);
    }

    @Test
    void givenAnAmericanUser_whenTheBrowserSubmitsIsoValues_thenTheDateTimeAndDateTimeAreSetFromThem() {
        // given
        Model<LocalDate> date = Model.of(LocalDate.of(2023, 10, 27));
        Model<LocalTime> time = Model.of(LocalTime.of(10, 30));
        Model<LocalDateTime> dateTime = Model.of(LocalDateTime.of(2023, 10, 27, 10, 30));
        Form<Void> form = new Form<>("form");
        form.add(new OatDateField("date", "Date", date), new OatTimeField("time", "Time", time), new OatDateTimeLocalField("dateTime", "DateTime", dateTime));
        tester.startComponentInPage(form, Markup.of(
                "<form wicket:id='form'><div wicket:id='date'></div><div wicket:id='time'></div><div wicket:id='dateTime'></div></form>"));
        FormTester formTester = tester.newFormTester("form");
        formTester.setValue("date:input", "2026-12-24");
        formTester.setValue("time:input", "14:05");
        formTester.setValue("dateTime:input", "2026-12-24T14:05:30");

        // when
        formTester.submit();

        // then
        assertThat(date.getObject()).isEqualTo(LocalDate.of(2026, 12, 24));
        assertThat(time.getObject()).isEqualTo(LocalTime.of(14, 5));
        assertThat(dateTime.getObject()).isEqualTo(LocalDateTime.of(2026, 12, 24, 14, 5, 30));
    }
}
