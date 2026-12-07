package dev.jbaby.wicket.oat.app;

import org.apache.wicket.protocol.http.WebApplication;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

/** The reports page, in US English: Oat's charts, drawn without style attributes, which the CSP would block. */
@SpringBootTest
class ReportsPageTest {

    @Autowired
    private WebApplication wicketApp;

    private WicketTester tester;

    @BeforeEach
    void aTesterForTheExampleAppInUsEnglish() {
        tester = new WicketTester(wicketApp);
        tester.getSession().setLocale(Locale.US);
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"oat-column-chart", "oat-line-chart", "oat-bar-chart", "oat-donut-chart", "oat-sparkline"})
    void givenTheReports_whenOpened_thenTheyHaveEachKindOfChart(String chart) {
        // given: the page

        // when
        tester.startPage(ReportsPage.class);

        // then
        assertThat(tester.getLastResponseAsString()).contains(chart);
    }

    @Test
    void givenSevenRegions_whenTheRevenueByRegionIsDrawn_thenTheSeventhIsFoldedIntoOther() {
        // given: the demo's seven regions

        // when
        tester.startPage(ReportsPage.class);

        // then
        assertThat(tester.getLastResponseAsString()).contains(">Revenue by region</figcaption>").contains(">Other<");
    }

    @Test
    void givenTheCharts_whenDrawn_thenNothingHasAStyleAttribute() {
        // given: the page's charts

        // when
        tester.startPage(ReportsPage.class);

        // then
        assertThat(tester.getLastResponseAsString()).doesNotContain("style=");
    }
}
