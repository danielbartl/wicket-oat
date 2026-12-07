package dev.jbaby.wicket.oat.components.form;

import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.FormTester;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Locale;

import static dev.jbaby.wicket.oat.components.form.DecimalFields.typedInto;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * OatMoneyField: an amount in a currency, written and read in the user's language, with the currency's symbol
 * where the language puts it and as many decimals as the currency has.
 */
class OatMoneyFieldTest {

    private static final Currency EUR = Currency.getInstance("EUR");
    private static final Currency USD = Currency.getInstance("USD");
    private static final Currency JPY = Currency.getInstance("JPY");

    private final WicketTester tester = new WicketTester();

    // --- Showing an amount ---

    @Test
    void givenEurosForAGermanUser_whenRendered_thenTheAmountIsWrittenTheGermanWayWithTheSymbolAfterIt() {
        // given
        tester.getSession().setLocale(Locale.GERMANY);
        OatMoneyField price = new OatMoneyField("id", "Price", Model.of(new BigDecimal("1234.5"))).setCurrency(EUR);

        // when
        tester.startComponentInPage(price);

        // then
        assertThat(tester.getTagByWicketId("input").getAttribute("value")).isEqualTo("1.234,50");
        assertThat(tester.getTagByWicketId("prefix")).isNull();
        assertThat(tester.getTagByWicketId("suffix").getValue()).isEqualTo("€");
    }

    @Test
    void givenAnAmount_whenRendered_thenItIsATextInputWithADecimalKeyboard() {
        // given
        tester.getSession().setLocale(Locale.GERMANY);
        OatMoneyField price = new OatMoneyField("id", "Price", Model.of(new BigDecimal("1234.5"))).setCurrency(EUR);

        // when
        tester.startComponentInPage(price);

        // then
        TagTester input = tester.getTagByWicketId("input");
        assertThat(input.getAttribute("type")).isEqualTo("text");
        assertThat(input.getAttribute("inputmode")).isEqualTo("decimal");
    }

    @Test
    void givenDollarsForAnAmericanUser_whenRendered_thenTheAmountIsWrittenTheAmericanWayWithTheSymbolBeforeIt() {
        // given
        tester.getSession().setLocale(Locale.US);
        OatMoneyField price = new OatMoneyField("id", "Price", Model.of(new BigDecimal("1234.5"))).setCurrency(USD);

        // when
        tester.startComponentInPage(price);

        // then
        assertThat(tester.getTagByWicketId("input").getAttribute("value")).isEqualTo("1,234.50");
        assertThat(tester.getTagByWicketId("prefix").getValue()).isEqualTo("$");
        assertThat(tester.getTagByWicketId("suffix")).isNull();
    }

    @Test
    void givenYen_whenRendered_thenTheAmountHasNoDecimalsAsTheYenHasNone() {
        // given
        tester.getSession().setLocale(Locale.US);
        OatMoneyField price = new OatMoneyField("id", "Price", Model.of(new BigDecimal("1234"))).setCurrency(JPY);

        // when
        tester.startComponentInPage(price);

        // then
        assertThat(tester.getTagByWicketId("input").getAttribute("value")).isEqualTo("1,234");
    }

    @Test
    void givenNoCurrency_whenRendered_thenTheAmountHasTwoDecimalsAndNoSymbol() {
        // given
        tester.getSession().setLocale(Locale.US);
        OatMoneyField price = new OatMoneyField("id", "Price", Model.of(new BigDecimal("3")));

        // when
        tester.startComponentInPage(price);

        // then
        assertThat(tester.getTagByWicketId("input").getAttribute("value")).isEqualTo("3.00");
        assertThat(tester.getLastResponseAsString()).doesNotContain("<fieldset");
    }

    @Test
    void givenAPrefixOfItsOwn_whenRendered_thenItShowsInsteadOfTheSymbol() {
        // given
        tester.getSession().setLocale(Locale.US);
        OatMoneyField price = new OatMoneyField("id", "Price", Model.of(BigDecimal.ONE)).setCurrency(USD).setPrefix("USD");

        // when
        tester.startComponentInPage(price);

        // then
        assertThat(tester.getTagByWicketId("prefix").getValue()).isEqualTo("USD");
    }

    @Test
    void givenALabel_whenRendered_thenItShows() {
        // given
        OatMoneyField price = new OatMoneyField("id", "Price", Model.of(BigDecimal.ONE));

        // when
        tester.startComponentInPage(price);

        // then
        assertThat(tester.getTagByWicketId("label").getValue()).isEqualTo("Price");
    }

    // --- Taking an amount ---

    @ParameterizedTest(name = "{0} {1}: \"{2}\" -> {3}")
    @CsvSource(delimiter = '|', textBlock = """
            de-DE | EUR | 1.234,56   | 1234.56
            en-US | USD | 1,234.56   | 1234.56
            de-DE | EUR | 12,50 €    | 12.50
            en-US | USD | $12.50     | 12.50
            en-US | USD | 12.50 USD  | 12.50
            de-DE | EUR | 12,345     | 12.34
            de-DE | EUR | 12         | 12.00
            en-US | JPY | 1,234.5    | 1234
            """)
    void givenAnAmountTyped_whenSubmitted_thenItIsReadInTheUsersLanguageWithOrWithoutTheSymbolAndRoundedHalfEvenToTheCurrency(
            String language, String currency, String typed, BigDecimal amount) {
        // given: the user's language, the currency, what is typed and the amount it is, from the table above
        tester.getSession().setLocale(Locale.forLanguageTag(language));
        Model<BigDecimal> price = Model.of(new BigDecimal("999"));
        FormTester form = typedInto(tester, new OatMoneyField("price", "Price", price).setCurrency(Currency.getInstance(currency)), typed);

        // when
        form.submit();

        // then
        assertThat(price.getObject()).isEqualTo(amount);
        assertThat(tester.getTagByWicketId("feedback").getValue()).isBlank();
    }

    @Test
    void givenOnlySpacesTyped_whenSubmitted_thenThereIsNoAmount() {
        // given
        tester.getSession().setLocale(Locale.US);
        Model<BigDecimal> price = Model.of(new BigDecimal("999"));
        FormTester form = typedInto(tester, new OatMoneyField("price", "Price", price).setCurrency(USD), "  ");

        // when
        form.submit();

        // then
        assertThat(price.getObject()).isNull();
    }

    @Test
    void givenSomethingNotAnAmountTyped_whenSubmitted_thenTheFieldSaysSoAndTheAmountStaysAsItWas() {
        // given
        tester.getSession().setLocale(Locale.US);
        Model<BigDecimal> price = Model.of(BigDecimal.ONE);
        FormTester form = typedInto(tester, new OatMoneyField("price", "Price", price).setCurrency(USD), "abc");

        // when
        form.submit();

        // then
        assertThat(price.getObject()).isEqualTo(BigDecimal.ONE);
        assertThat(tester.getTagByWicketId("container").getAttribute("data-field")).isEqualTo("error");
        assertThat(tester.getTagByWicketId("feedback").getValue()).isEqualTo("The value of &#039;Price&#039; is not a valid amount.");
    }

    // --- Its range ---

    @ParameterizedTest(name = "\"{0}\"")
    @ValueSource(strings = {"-5", "100.01"})
    void givenARangeFromZeroToAHundred_whenAnAmountOutsideIsSubmitted_thenTheFieldIsInErrorAndTheAmountStaysAsItWas(String typed) {
        // given
        Model<BigDecimal> price = Model.of(BigDecimal.ONE);
        FormTester form = typedInto(tester, zeroToAHundred(price), typed);

        // when
        form.submit();

        // then
        assertThat(tester.getTagByWicketId("container").getAttribute("data-field")).isEqualTo("error");
        assertThat(price.getObject()).isEqualTo(BigDecimal.ONE);
    }

    @Test
    void givenARangeFromZeroToAHundred_whenAHundredIsSubmitted_thenItIsTheAmount() {
        // given
        Model<BigDecimal> price = Model.of(BigDecimal.ONE);
        FormTester form = typedInto(tester, zeroToAHundred(price), "100");

        // when
        form.submit();

        // then
        assertThat(tester.getTagByWicketId("container").getAttribute("data-field")).isEmpty();
        assertThat(price.getObject()).isEqualTo(new BigDecimal("100.00"));
    }

    @Test
    void givenAMinimumOfOneSetAgainToZero_whenAHalfIsSubmitted_thenItIsTheAmountAsTheNewMinimumReplacedTheOld() {
        // given
        Model<BigDecimal> price = Model.of(BigDecimal.ONE);
        OatMoneyField field = new OatMoneyField("price", "Price", price).setCurrency(USD).setMin(BigDecimal.ONE).setMin(BigDecimal.ZERO);
        FormTester form = typedInto(tester, field, "0.50");

        // when
        form.submit();

        // then
        assertThat(price.getObject()).isEqualTo(new BigDecimal("0.50"));
    }

    @Test
    void givenARangeRemovedAgain_whenAnAmountOutsideItIsSubmitted_thenItIsTheAmount() {
        // given
        Model<BigDecimal> price = Model.of(BigDecimal.ONE);
        FormTester form = typedInto(tester, zeroToAHundred(price).setMin(null).setMax(null), "-5");

        // when
        form.submit();

        // then
        assertThat(price.getObject()).isEqualTo(new BigDecimal("-5.00"));
    }

    private static OatMoneyField zeroToAHundred(Model<BigDecimal> price) {
        return new OatMoneyField("price", "Price", price).setCurrency(USD).setMin(BigDecimal.ZERO).setMax(new BigDecimal("100"));
    }
}
