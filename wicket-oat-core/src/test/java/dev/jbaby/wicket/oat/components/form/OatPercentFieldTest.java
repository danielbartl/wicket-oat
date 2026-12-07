package dev.jbaby.wicket.oat.components.form;

import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.FormTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.util.Locale;

import static dev.jbaby.wicket.oat.components.form.DecimalFields.typedInto;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/** OatPercentField: a percentage, written and read in the user's language, with a % after it. */
class OatPercentFieldTest {

    private final WicketTester tester = new WicketTester();

    @BeforeEach
    void inGerman() {
        tester.getSession().setLocale(Locale.GERMANY);
    }

    @ParameterizedTest(name = "{0} -> \"{1}\"")
    @CsvSource({"19, 19", "7.5, '7,5'"})
    void givenAPercentage_whenRendered_thenItShowsOnlyTheDecimalsItHasWithAPercentSignAfterIt(BigDecimal percentage, String shown) {
        // given
        OatPercentField tax = new OatPercentField("id", "Tax", Model.of(percentage));

        // when
        tester.startComponentInPage(tax);

        // then
        assertThat(tester.getTagByWicketId("input").getAttribute("value")).isEqualTo(shown);
        assertThat(tester.getTagByWicketId("suffix").getValue()).isEqualTo("%");
    }

    @Test
    void givenAPercentageTypedWithItsSign_whenSubmitted_thenItIsReadInTheUsersLanguage() {
        // given
        Model<BigDecimal> tax = new Model<>();
        FormTester form = typedInto(tester, new OatPercentField("tax", "Tax", tax), "7,5 %");

        // when
        form.submit();

        // then
        assertThat(tax.getObject()).isEqualTo(new BigDecimal("7.5"));
    }

    @Test
    void givenOneDecimal_whenAPercentageWithTwoIsSubmitted_thenItIsRoundedHalfEvenToOne() {
        // given
        Model<BigDecimal> tax = new Model<>();
        FormTester form = typedInto(tester, new OatPercentField("tax", "Tax", tax).setFractionDigits(1), "7,25");

        // when
        form.submit();

        // then
        assertThat(tax.getObject()).isEqualTo(new BigDecimal("7.2"));
    }

    @Test
    void givenAPercentField_whenANegativeNumberOfDecimalsIsSet_thenItIsRejected() {
        // given
        OatPercentField tax = new OatPercentField("tax");

        // when
        Throwable thrown = catchThrowable(() -> tax.setFractionDigits(-1));

        // then
        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void givenALabelAndAHint_whenRendered_thenBothShow() {
        // given
        OatPercentField tax = new OatPercentField("id", Model.of("Tax"), Model.of(BigDecimal.ONE), Model.of("Hint"));

        // when
        tester.startComponentInPage(tax);

        // then
        assertThat(tester.getTagByWicketId("label").getValue()).isEqualTo("Tax");
        assertThat(tester.getTagByWicketId("feedback").getValue()).isEqualTo("Hint");
    }
}
