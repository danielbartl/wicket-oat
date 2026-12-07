package dev.jbaby.wicket.oat.components.chart;

import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Locale;
import java.util.regex.Pattern;

import static dev.jbaby.wicket.oat.components.chart.Month.JANUARY_TO_APRIL;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * OatLineChart: up to three series as lines, broken where a value is missing. With more than one series there is
 * a legend; a single series gets an area below it and its last value.
 */
class OatLineChartTest {

    private final WicketTester tester = new WicketTester();

    @BeforeEach
    void inEnglish() {
        tester.getSession().setLocale(Locale.US);
    }

    @Test
    void givenTwoSeriesTheFirstMissingAValue_whenRendered_thenTheFirstIsDrawnInTwoRunsAndTheSecondInOne() {
        // given
        OatLineChart<Month> revenue = thisYearAndLast();

        // when
        tester.startComponentInPage(revenue);

        // then
        assertThat(count("<polyline class=\"oat-stroke-1\"")).isEqualTo(2);
        assertThat(count("<polyline class=\"oat-stroke-2\"")).isEqualTo(1);
    }

    @Test
    void givenTwoSeries_whenRendered_thenTheLinesKeepTheirWidthAreTitledWithTheirValuesAndHaveNoArea() {
        // given
        OatLineChart<Month> revenue = thisYearAndLast();

        // when
        tester.startComponentInPage(revenue);

        // then
        assertThat(svg()).contains("vector-effect=\"non-scaling-stroke\"").contains("2026: 3,000").doesNotContain("oat-area-");
    }

    @Test
    void givenTwoSeriesAndACategoryHeader_whenRendered_thenThereIsALegendAndTheDataTableHasTheHeader() {
        // given
        OatLineChart<Month> revenue = thisYearAndLast();
        revenue.setCategoryHeader(Model.of("Month"));

        // when
        tester.startComponentInPage(revenue);

        // then
        assertThat(TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "wicket:id", "legend", false)).hasSize(2);
        assertThat(tester.getTagByWicketId("categoryHeader").getValue()).isEqualTo("Month");
    }

    @Test
    void givenThreeSeries_whenAFourthIsAdded_thenItIsRejected() {
        // given
        OatLineChart<Month> revenue = thisYearAndLast().addSeries("2024", Month::lastYear);

        // when
        Throwable thrown = catchThrowable(() -> revenue.addSeries("2023", Month::lastYear));

        // then
        assertThat(thrown).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void givenOneSeries_whenRendered_thenItHasAnAreaAndItsLastValueButNoLegend() {
        // given
        OatLineChart<Month> lastYear = new OatLineChart<>("lines", Model.ofList(JANUARY_TO_APRIL), Month::label).addSeries("2025", Month::lastYear);

        // when
        tester.startComponentInPage(lastYear);

        // then
        assertThat(svg()).contains("<polygon class=\"oat-area-1\"").contains(">2,600</text>");
        assertThat(TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "wicket:id", "legend", false)).isEmpty();
    }

    private static OatLineChart<Month> thisYearAndLast() {
        return new OatLineChart<>("lines", Model.ofList(JANUARY_TO_APRIL), Month::label)
                .addSeries("2026", Month::revenue)
                .addSeries("2025", Month::lastYear);
    }

    private String svg() {
        return tester.getTagByWicketId("svg").getValue();
    }

    private int count(String text) {
        return svg().split(Pattern.quote(text), -1).length - 1;
    }
}
