package dev.jbaby.wicket.oat.components.chart;

import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static dev.jbaby.wicket.oat.components.chart.Month.JANUARY_TO_APRIL;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * OatColumnChart: a column per category on a value axis of round numbers. The highest and the last column are
 * labelled with their values, each inside the plot and clear of the other.
 */
class OatColumnChartTest {

    private final WicketTester tester = new WicketTester();

    @BeforeEach
    void inEnglish() {
        tester.getSession().setLocale(Locale.US);
    }

    @Test
    void givenFourMonths_whenRendered_thenOnlyTheHighestAndTheLastColumnAreLabelled() {
        // given
        OatColumnChart<Month> revenue = columnsOf(JANUARY_TO_APRIL);

        // when
        tester.startComponentInPage(revenue);

        // then
        assertThat(svg()).contains(">3,000</text>").contains(">2,400</text>").doesNotContain(">1,200</text>");
    }

    @Test
    void givenAMonthWithoutAValue_whenRendered_thenEachColumnIsTitledWithItsValueThatMonthsWithNone() {
        // given
        OatColumnChart<Month> revenue = columnsOf(JANUARY_TO_APRIL);

        // when
        tester.startComponentInPage(revenue);

        // then
        assertThat(svg()).contains("<title>Feb: 3,000</title>").contains("<title>Mar: </title>");
    }

    @Test
    void givenFourMonths_whenRendered_thenTheValueAxisHasAtLeastThreeTicks() {
        // given
        OatColumnChart<Month> revenue = columnsOf(JANUARY_TO_APRIL);

        // when
        tester.startComponentInPage(revenue);

        // then
        assertThat(TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "wicket:id", "yTick", false).size()).isGreaterThanOrEqualTo(3);
    }

    @Test
    void givenTheHighestColumnBesideTheLastAndAlmostAsHigh_whenRendered_thenTheHighestsLabelIsALineAboveTheLasts() {
        // given: side by side, the two labels would be on one line
        OatColumnChart<Month> revenue = columnsOf(List.of(
                new Month("Apr", 96_100, null), new Month("May", 101_700, null), new Month("Jun", 98_300, null)));

        // when
        tester.startComponentInPage(revenue);

        // then
        Map<String, Double> baselines = valueLabelBaselines();
        assertThat(baselines).containsOnlyKeys("101,700", "98,300");
        assertThat(baselines.get("98,300") - baselines.get("101,700")).as("a line apart").isGreaterThanOrEqualTo(14);
        assertThat(baselines.get("101,700")).as("inside the plot").isGreaterThanOrEqualTo(12);
    }

    @Test
    void givenTheHighestColumnReachingTheTopTick_whenRendered_thenTheAxisGoesAStepHigherToMakeRoomForItsLabel() {
        // given: 3,000 would be the top tick, and its label on the column
        OatColumnChart<Month> revenue = columnsOf(List.of(new Month("Jan", 1200, null), new Month("Feb", 3000, null)));

        // when
        tester.startComponentInPage(revenue);

        // then
        assertThat(tester.getLastResponseAsString()).contains(">4K</span>");
        assertThat(valueLabelBaselines().get("3,000")).as("inside the plot").isGreaterThanOrEqualTo(12);
    }

    private static OatColumnChart<Month> columnsOf(List<Month> months) {
        return new OatColumnChart<>("columns", Model.ofList(months), Month::label, Month::revenue);
    }

    private String svg() {
        return tester.getTagByWicketId("svg").getValue();
    }

    /** The value labels in the SVG, with the y of their baselines. */
    private Map<String, Double> valueLabelBaselines() {
        Map<String, Double> baselines = new HashMap<>();
        Matcher label = Pattern.compile("<text class=\"oat-chart-value\"[^>]* y=\"([\\d.-]+)\"[^>]*>([^<]*)</text>").matcher(svg());
        while (label.find()) {
            baselines.put(label.group(2), Double.parseDouble(label.group(1)));
        }
        return baselines;
    }
}
