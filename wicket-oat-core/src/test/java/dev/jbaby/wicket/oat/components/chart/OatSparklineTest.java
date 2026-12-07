package dev.jbaby.wicket.oat.components.chart;

import org.apache.wicket.markup.Markup;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** OatSparkline: a small line without axes, showing a trend beside a figure. */
class OatSparklineTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenFourValues_whenRendered_thenItIsADecorativeLineEndingInADotAtTheRight() {
        // given
        OatSparkline trend = new OatSparkline("trend", Model.ofList(List.of(3, 5, 4, 8)));

        // when
        tester.startComponentInPage(trend, Markup.of("<span wicket:id='trend'></span>"));

        // then
        TagTester sparkline = tester.getTagByWicketId("trend");
        assertThat(sparkline.getAttribute("aria-hidden")).isEqualTo("true");
        assertThat(sparkline.getValue()).contains("<polyline").contains("<circle class=\"oat-dot-1\" cx=\"100.00%\"");
    }
}
