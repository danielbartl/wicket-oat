package dev.jbaby.wicket.oat.components.chart;

import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.Serializable;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * OatDonutChart: the shares of a whole as a ring, with the total in its middle. The five largest parts show on their
 * own and the rest together as Other; the data table still lists every part.
 */
class OatDonutChartTest {

    private static final List<Region> SEVEN_REGIONS = List.of(new Region("North", 40), new Region("South", 25),
            new Region("East", 15), new Region("West", 10), new Region("Central", 5), new Region("Islands", 3), new Region("Overseas", 2));

    private final WicketTester tester = new WicketTester();

    @BeforeEach
    void inEnglish() {
        tester.getSession().setLocale(Locale.US);
    }

    @Test
    void givenSevenParts_whenRendered_thenTheFiveLargestShowWithTheirSharesAndTheRestAsOther() {
        // given
        OatDonutChart<Region> regions = donutOf(SEVEN_REGIONS);

        // when
        tester.startComponentInPage(regions);

        // then
        assertThat(values("class", "oat-donut-name")).containsExactly("North", "South", "East", "West", "Central", "Other");
        assertThat(values("wicket:id", "share")).containsExactly("40%", "25%", "15%", "10%", "5%", "5%");
    }

    @Test
    void givenSevenParts_whenRendered_thenTheRingHasSixSegmentsAroundTheTotal() {
        // given
        OatDonutChart<Region> regions = donutOf(SEVEN_REGIONS);

        // when
        tester.startComponentInPage(regions);

        // then
        assertThat(segments()).isEqualTo(6);
        assertThat(ring()).contains(">100</text>").contains("<title>Other: 5 (5%)</title>");
    }

    @Test
    void givenSevenParts_whenRendered_thenTheDataTableListsEveryPart() {
        // given
        OatDonutChart<Region> regions = donutOf(SEVEN_REGIONS);

        // when
        tester.startComponentInPage(regions);

        // then
        assertThat(TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "wicket:id", "category", false)).hasSize(7);
    }

    @Test
    void givenThreeEqualPartsOneAmongTheFiveLargest_whenRendered_thenEachIsCountedOnce() {
        // given
        OatDonutChart<Region> regions = donutOf(List.of(new Region("North", 50), new Region("South", 40), new Region("East", 30),
                new Region("West", 20), new Region("N/A", 10), new Region("N/A", 10), new Region("N/A", 10), new Region("Central", 5)));

        // when
        tester.startComponentInPage(regions);

        // then
        assertThat(values("class", "oat-donut-name")).containsExactly("North", "South", "East", "West", "N/A", "Other");
        assertThat(segments()).isEqualTo(6);
        assertThat(ring()).contains(">175</text>").contains("<title>Other: 25 (14.3%)</title>");
    }

    private static OatDonutChart<Region> donutOf(List<Region> regions) {
        return new OatDonutChart<>("regions", Model.ofList(regions), Region::name, Region::revenue);
    }

    private List<String> values(String attribute, String value) {
        return TagTester.createTagsByAttribute(tester.getLastResponseAsString(), attribute, value, false).stream()
                .map(TagTester::getValue)
                .toList();
    }

    private String ring() {
        return tester.getTagByWicketId("ring").getValue();
    }

    private int segments() {
        return ring().split(Pattern.quote("oat-donut-segment"), -1).length - 1;
    }

    record Region(String name, int revenue) implements Serializable {
    }
}
