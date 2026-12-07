package dev.jbaby.wicket.oat.components;

import org.apache.wicket.markup.Markup;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** OatMeter: a native meter, a value within a known range. */
class OatMeterTest {

    private static final String METER = "<meter wicket:id='meter'></meter>";

    private final WicketTester tester = new WicketTester();

    @Test
    void givenAValue_whenRendered_thenItIsAMeterElementWithThatValue() {
        // given
        OatMeter meter = new OatMeter("meter", 75);

        // when
        tester.startComponentInPage(meter, Markup.of(METER));

        // then
        TagTester tag = tester.getTagByWicketId("meter");
        assertThat(tag.getName()).isEqualTo("meter");
        assertThat(tag.getAttribute("value")).isEqualTo("75");
    }

    @Test
    void givenLowHighAndOptimum_whenRendered_thenTheMeterHasThem() {
        // given
        OatMeter meter = new OatMeter("meter", Model.of(5), Model.of(0), Model.of(10), Model.of(2), Model.of(8), Model.of(6));

        // when
        tester.startComponentInPage(meter, Markup.of(METER));

        // then
        TagTester tag = tester.getTagByWicketId("meter");
        assertThat(tag.getAttribute("low")).isEqualTo("2");
        assertThat(tag.getAttribute("high")).isEqualTo("8");
        assertThat(tag.getAttribute("optimum")).isEqualTo("6");
    }
}
