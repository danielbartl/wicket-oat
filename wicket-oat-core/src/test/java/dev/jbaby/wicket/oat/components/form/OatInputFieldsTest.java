package dev.jbaby.wicket.oat.components.form;

import org.apache.wicket.Component;
import org.apache.wicket.model.Model;
import org.apache.wicket.model.util.ListModel;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

/** The fields that are an input of one of HTML's types, from color to week, showing its value. */
class OatInputFieldsTest {

    private final WicketTester tester = new WicketTester();

    static Stream<Arguments> fields() {
        return Stream.of(
                field("OatColorField", () -> new OatColorField("id", "Color", Model.of("#ff0000")), "color", "#ff0000"),
                field("OatDateField", () -> new OatDateField("id", "Date", Model.of(LocalDate.of(2023, 10, 27))), "date", "2023-10-27"),
                field("OatDateTimeLocalField", () -> new OatDateTimeLocalField("id", "DateTime", Model.of(LocalDateTime.of(2023, 10, 27, 10, 30))),
                        "datetime-local", "2023-10-27T10:30"),
                field("OatEmailField", () -> new OatEmailField("id", "Email", Model.of("test@example.com")), "email", "test@example.com"),
                field("OatFileUpload", () -> new OatFileUpload("id", "File", new ListModel<>()), "file", null),
                field("OatMonthField", () -> new OatMonthField("id", "Month", Model.of("2023-10")), "month", "2023-10"),
                field("OatNumberField", () -> new OatNumberField<>("id", "Number", Model.of(42)), "number", "42"),
                field("OatRangeField", () -> new OatRangeField<>("id", "Range", Model.of(10)).setMin(0).setMax(100), "range", "10"),
                field("OatSearchField", () -> new OatSearchField("id", "Search", Model.of("query")), "search", "query"),
                field("OatTelField", () -> new OatTelField("id", "Tel", Model.of("12345678")), "tel", "12345678"),
                field("OatTimeField", () -> new OatTimeField("id", "Time", Model.of(LocalTime.of(10, 30))), "time", "10:30"),
                field("OatUrlField", () -> new OatUrlField("id", "URL", Model.of("https://example.com")), "url", "https://example.com"),
                field("OatWeekField", () -> new OatWeekField("id", "Week", Model.of("2023-W43")), "week", "2023-W43"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("fields")
    void givenAFieldWithAValue_whenRendered_thenItIsAnInputOfItsTypeWithTheValue(String name, Supplier<Component> field, String type, String value) {
        // given: the field, its input's type and the value it shows, from the list above
        Component component = field.get();

        // when
        tester.startComponentInPage(component);

        // then
        TagTester input = tester.getTagByWicketId("input");
        assertThat(input.getAttribute("type")).isEqualTo(type);
        assertThat(input.getAttribute("value")).isEqualTo(value);
    }

    @Test
    void givenAPassword_whenRendered_thenItIsAPasswordInputThatDoesNotSendThePasswordBack() {
        // given
        OatPasswordField password = new OatPasswordField("id", "Password", Model.of("secret"));

        // when
        tester.startComponentInPage(password);

        // then
        TagTester input = tester.getTagByWicketId("input");
        assertThat(input.getAttribute("type")).isEqualTo("password");
        assertThat(input.getAttribute("value")).isEmpty();
    }

    private static Arguments field(String name, Supplier<Component> field, String type, String value) {
        return arguments(name, field, type, value);
    }
}
