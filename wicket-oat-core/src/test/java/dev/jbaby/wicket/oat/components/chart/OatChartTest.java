package dev.jbaby.wicket.oat.components.chart;

import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Arrays;

import static dev.jbaby.wicket.oat.components.chart.Month.JANUARY_TO_APRIL;
import static org.assertj.core.api.Assertions.assertThat;

/** What every Oat chart has: a data table with its values below it, and an axis of round numbers. */
class OatChartTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenAValueFormat_whenAChartRenders_thenItHasACollapsedDataTableWithTheValuesSoFormatted() {
        // given
        OatChart<Month> revenue = new OatColumnChart<>("columns", Model.ofList(JANUARY_TO_APRIL), Month::label, Month::revenue)
                .setValueFormat((value, locale) -> "€" + value);

        // when
        tester.startComponentInPage(revenue);

        // then
        assertThat(tester.getTagByWicketId("data").getName()).isEqualTo("details");
        assertThat(tester.getTagByWicketId("summary").getValue()).isEqualTo("Data");
        assertThat(TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "wicket:id", "text", false))
                .extracting(TagTester::getValue).contains("€1200", "€3000", "€2400");
    }

    @ParameterizedTest(name = "{0} to {1} -> {3}")
    @CsvSource({
            "0,   128400, 4, 0 50000 100000 150000",
            "0,   3000,   4, 0 1000 2000 3000",
            "-40, 90,     4, -50 0 50 100"
    })
    void givenTheLowestAndHighestValue_whenTheAxisIsDivided_thenItsTicksAreRoundNumbers(double min, double max, int intervals, String expected) {
        // given: the range of the chart's values, from the table above

        // when
        double[] ticks = OatChart.ticks(min, max, intervals);

        // then
        assertThat(ticks).containsExactly(Arrays.stream(expected.split(" ")).mapToDouble(Double::parseDouble).toArray());
    }
}
