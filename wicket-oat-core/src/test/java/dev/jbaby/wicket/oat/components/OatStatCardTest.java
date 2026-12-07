package dev.jbaby.wicket.oat.components;

import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

/** OatStatCard: a key figure in a card, with its change in percent colored by whether it is good news. */
class OatStatCardTest {

    private final WicketTester tester = new WicketTester();

    @BeforeEach
    void inEnglish() {
        tester.getSession().setLocale(Locale.US);
    }

    @Test
    void givenAFigureAChangeAndAHint_whenRendered_thenTheCardShowsThemFormattedForTheUser() {
        // given
        OatStatCard card = new OatStatCard("revenue", "Revenue", Model.of(48250))
                .setChange(Model.of(12.5))
                .setHint(Model.of("vs. last month"));

        // when
        tester.startComponentInPage(card, Markup.of("<article wicket:id='revenue'></article>"));

        // then
        assertThat(tester.getTagByWicketId("revenue").getAttribute("class")).isEqualTo("card oat-stat");
        assertThat(tester.getTagByWicketId("label").getValue()).isEqualTo("Revenue");
        assertThat(tester.getTagByWicketId("value").getValue()).isEqualTo("48,250");
        TagTester change = tester.getTagByWicketId("change");
        assertThat(change.getValue()).isEqualTo("+12.5%");
        assertThat(change.getAttribute("data-variant")).isEqualTo("success");
        assertThat(tester.getTagByWicketId("hint").getValue()).isEqualTo("vs. last month");
    }

    @ParameterizedTest(name = "{0}% with higher {1} -> {2} in {3}")
    @CsvSource({
            "-3.25, true,  -3.2%, danger",
            "8,     false, +8%,   danger",
            "-8,    false, -8%,   success",
            "0,     true,  0%,    secondary"
    })
    void givenAChangeAndWhetherHigherIsBetter_whenRendered_thenTheChangeIsColoredByWhetherItIsGoodNews(
            double percent, boolean higherIsBetter, String text, String variant) {
        // given
        OatStatCard card = new OatStatCard("s", "Costs", Model.of(1)).setChange(Model.of(percent), higherIsBetter);

        // when
        tester.startComponentInPage(card, Markup.of("<article wicket:id='s'></article>"));

        // then
        TagTester change = tester.getTagByWicketId("change");
        assertThat(change.getValue()).isEqualTo(text);
        assertThat(change.getAttribute("data-variant")).isEqualTo(variant);
    }

    @Test
    void givenAGermanUser_whenAChangeRenders_thenItIsFormattedInGerman() {
        // given
        tester.getSession().setLocale(Locale.GERMANY);
        OatStatCard card = new OatStatCard("s", "Costs", Model.of(1)).setChange(Model.of(12.5), true);

        // when
        tester.startComponentInPage(card, Markup.of("<article wicket:id='s'></article>"));

        // then
        assertThat(tester.getTagByWicketId("change").getValue()).isEqualTo("+12,5\u00a0%"); // a no-break space before the percent sign
    }

    @Test
    void givenNoChangeNorHintButContentOfItsOwn_whenRendered_thenThereIsNoFooterAndTheContentShows() {
        // given
        OatStatCard card = new OatStatCard("s", "Users", Model.of(7));
        card.add(new Label("extra", "Details"));

        // when
        tester.startComponentInPage(card, Markup.of("<article wicket:id='s'><a wicket:id='extra'></a></article>"));

        // then
        assertThat(tester.getTagByWicketId("footer")).isNull();
        assertThat(tester.getTagByWicketId("extra").getValue()).isEqualTo("Details");
    }

    @Test
    void givenATrend_whenRendered_thenTheCardShowsItAsASparkline() {
        // given
        OatStatCard orders = new OatStatCard("orders", "Orders", Model.of(8)).setTrend(Model.ofList(List.of(3, 5, 4, 8)));

        // when
        tester.startComponentInPage(orders, Markup.of("<article wicket:id='orders'></article>"));

        // then
        assertThat(tester.getLastResponseAsString()).contains("oat-sparkline");
    }

    @Test
    void givenNoTrend_whenRendered_thenThereIsNoSparkline() {
        // given
        OatStatCard orders = new OatStatCard("orders", "Orders", Model.of(8));

        // when
        tester.startComponentInPage(orders, Markup.of("<article wicket:id='orders'></article>"));

        // then
        assertThat(tester.getTagByWicketId("trend")).isNull();
    }
}
