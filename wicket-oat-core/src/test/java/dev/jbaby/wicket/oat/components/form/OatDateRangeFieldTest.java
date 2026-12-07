package dev.jbaby.wicket.oat.components.form;

import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.FormTester;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

/** OatDateRangeField: a period as two date inputs, from and to, either of which may be left open. */
class OatDateRangeFieldTest {

    private static final LocalDate NEW_YEAR = LocalDate.of(2026, 1, 1);
    private static final LocalDate END_OF_MARCH = LocalDate.of(2026, 3, 31);

    private final WicketTester tester = new WicketTester();

    @BeforeEach
    void inEnglish() {
        tester.getSession().setLocale(Locale.US);
    }

    @Test
    void givenARange_whenRendered_thenItIsALegendAndTwoNamedDateInputsShowingItsEnds() {
        // given
        OatDateRangeField period = new OatDateRangeField("period", "Period", Model.of(new DateRange(NEW_YEAR, END_OF_MARCH)));

        // when
        startInAForm(period);

        // then
        assertThat(tester.getTagByWicketId("label").getName()).isEqualTo("legend");
        TagTester from = tester.getTagByWicketId("from");
        TagTester to = tester.getTagByWicketId("to");
        assertThat(from.getAttribute("type")).isEqualTo("date");
        assertThat(from.getAttribute("value")).isEqualTo("2026-01-01");
        assertThat(from.getAttribute("aria-label")).isEqualTo("From");
        assertThat(to.getAttribute("value")).isEqualTo("2026-03-31");
        assertThat(to.getAttribute("aria-label")).isEqualTo("To");
        assertThat(from.getAttribute("aria-describedby")).isEqualTo(tester.getTagByWicketId("feedback").getAttribute("id"));
    }

    @Test
    void givenBothEnds_whenSubmitted_thenTheModelIsThatRange() {
        // given
        IModel<DateRange> model = new Model<>();
        FormTester form = startInAForm(new OatDateRangeField("period", "Period", model));
        form.setValue("period:input:from", "2026-01-01");
        form.setValue("period:input:to", "2026-03-31");

        // when
        form.submit();

        // then
        assertThat(model.getObject()).isEqualTo(new DateRange(NEW_YEAR, END_OF_MARCH));
    }

    @Test
    void givenOnlyAStart_whenSubmitted_thenTheModelIsARangeOpenAtTheEnd() {
        // given
        IModel<DateRange> model = new Model<>();
        FormTester form = startInAForm(new OatDateRangeField("period", "Period", model));
        form.setValue("period:input:from", "2026-02-01");
        form.setValue("period:input:to", "");

        // when
        form.submit();

        // then
        assertThat(model.getObject()).isEqualTo(new DateRange(LocalDate.of(2026, 2, 1), null));
    }

    @Test
    void givenARangeShownAndBothEndsCleared_whenSubmitted_thenTheModelIsEmpty() {
        // given
        IModel<DateRange> model = Model.of(new DateRange(NEW_YEAR, END_OF_MARCH));
        FormTester form = startInAForm(new OatDateRangeField("period", "Period", model));
        form.setValue("period:input:from", "");
        form.setValue("period:input:to", "");

        // when
        form.submit();

        // then
        assertThat(model.getObject()).isNull();
    }

    @Test
    void givenAnEndBeforeItsStart_whenSubmitted_thenItIsRejectedAndTheModelIsLeftAsItWas() {
        // given
        IModel<DateRange> model = new Model<>();
        FormTester form = startInAForm(new OatDateRangeField("period", "Period", model));
        form.setValue("period:input:from", "2026-03-01");
        form.setValue("period:input:to", "2026-02-01");

        // when
        form.submit();

        // then
        assertThat(model.getObject()).isNull();
        assertThat(tester.getTagByWicketId("feedback").getValue()).isEqualTo("The end of &#039;Period&#039; must not be before its start.");
        assertThat(tester.getTagByWicketId("from").getAttribute("aria-invalid")).isEqualTo("true");
    }

    @Test
    void givenARequiredRange_whenRendered_thenItsWrapperIsNotMarkedAsADivWithoutARoleCantBeRequired() {
        // given
        OatDateRangeField period = new OatDateRangeField("period", "Period", new Model<>()).setRequired(true);

        // when
        startInAForm(period);

        // then
        TagTester wrapper = tester.getTagByWicketId("input");
        assertThat(wrapper.getAttribute("aria-required")).isNull();
        assertThat(wrapper.getAttribute("aria-invalid")).isNull();
        assertThat(wrapper.getAttribute("aria-describedby")).isNull();
    }

    @ParameterizedTest
    @ValueSource(strings = {"from", "to"})
    void givenARequiredRange_whenRendered_thenEachDateInputIsMarkedRequiredAndValid(String end) {
        // given
        OatDateRangeField period = new OatDateRangeField("period", "Period", new Model<>()).setRequired(true);

        // when
        startInAForm(period);

        // then
        assertThat(tester.getTagByWicketId(end).getAttribute("aria-required")).isEqualTo("true");
        assertThat(tester.getTagByWicketId(end).getAttribute("aria-invalid")).isEqualTo("false");
    }

    @Test
    void givenARequiredRangeWithOnlyAStart_whenSubmitted_thenItIsRejectedAsRequired() {
        // given
        IModel<DateRange> model = new Model<>();
        FormTester form = startInAForm(new OatDateRangeField("period", "Period", model).setRequired(true));
        form.setValue("period:input:from", "2026-03-01");

        // when
        form.submit();

        // then
        assertThat(model.getObject()).isNull();
        assertThat(tester.getTagByWicketId("feedback").getValue()).isEqualTo("&#039;Period&#039; is required.");
        assertThat(tester.getTagByWicketId("from").getAttribute("aria-invalid")).isEqualTo("true");
    }

    private FormTester startInAForm(OatDateRangeField field) {
        Form<Void> form = new Form<>("form");
        form.add(field);
        tester.startComponentInPage(form, Markup.of("<form wicket:id='form'><div wicket:id='period'></div></form>"));
        return tester.newFormTester("form");
    }
}
