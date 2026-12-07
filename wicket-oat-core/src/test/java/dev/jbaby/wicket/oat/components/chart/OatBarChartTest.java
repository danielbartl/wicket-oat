package dev.jbaby.wicket.oat.components.chart;

import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;

import static dev.jbaby.wicket.oat.components.chart.Month.JANUARY_TO_APRIL;
import static org.assertj.core.api.Assertions.assertThat;

/** OatBarChart: a horizontal bar per category, scaled to the largest value. */
class OatBarChartTest {

    private final WicketTester tester = new WicketTester();

    @BeforeEach
    void inEnglish() {
        tester.getSession().setLocale(Locale.US);
    }

    @Test
    void givenATitle_whenRendered_thenTheChartIsAFigureCaptionedByItAndAnImageNamedByIt() {
        // given
        OatChart<Month> revenue = revenue().setTitle("Revenue");

        // when
        tester.startComponentInPage(revenue);

        // then
        assertThat(tester.getLastResponseAsString()).contains("<figcaption").contains(">Revenue</figcaption>");
        TagTester plot = tester.getTagByWicketId("plot");
        assertThat(plot.getAttribute("role")).isEqualTo("img");
        assertThat(plot.getAttribute("aria-label")).isEqualTo("Revenue");
    }

    @Test
    void givenFourMonths_whenRendered_thenEachBarIsScaledToTheLargestValueAndTitledWithIt() {
        // given
        OatBarChart<Month> revenue = revenue();

        // when
        tester.startComponentInPage(revenue);

        // then
        assertThat(tester.getLastResponseAsString())
                .contains("width=\"100%\"><title>Feb: 3,000")
                .contains("width=\"40%\"><title>Jan: 1,200");
    }

    @Test
    void givenAMonthWithoutAValue_whenRendered_thenItsLabelShowsWithoutAValue() {
        // given
        OatBarChart<Month> revenue = revenue();

        // when
        tester.startComponentInPage(revenue);

        // then
        assertThat(values(TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "class", "oat-bar-value", false)))
                .containsExactly("1,200", "3,000", "", "2,400");
        assertThat(values(TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "wicket:id", "label", false)))
                .containsExactly("Jan", "Feb", "Mar", "Apr");
    }

    private static OatBarChart<Month> revenue() {
        return new OatBarChart<>("bars", Model.ofList(JANUARY_TO_APRIL), Month::label, Month::revenue);
    }

    private static List<String> values(List<TagTester> tags) {
        return tags.stream().map(TagTester::getValue).toList();
    }
}
