package dev.jbaby.wicket.oat.components;

import dev.jbaby.wicket.oat.OatVariant;
import org.apache.wicket.markup.Markup;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

/** OatRadialProgress: progress as a ring that fills up, with its percentage in the middle. */
class OatRadialProgressTest {

    private final WicketTester tester = new WicketTester();

    @BeforeEach
    void inEnglish() {
        tester.getSession().setLocale(Locale.ENGLISH);
    }

    @Test
    void givenSeventyTwoPercent_whenRendered_thenItIsANamedProgressBarAt72Percent() {
        // given
        OatRadialProgress storage = new OatRadialProgress("progress", 72);

        // when
        start(storage);

        // then
        TagTester progress = tester.getTagByWicketId("progress");
        assertThat(progress.getAttribute("class")).isEqualTo("oat-radial-progress");
        assertThat(progress.getAttribute("role")).isEqualTo("progressbar");
        assertThat(progress.getAttribute("aria-label")).isEqualTo("Storage used");
        assertThat(progress.getAttribute("aria-valuemin")).isEqualTo("0");
        assertThat(progress.getAttribute("aria-valuemax")).isEqualTo("100");
        assertThat(progress.getAttribute("aria-valuenow")).isEqualTo("72");
        assertThat(progress.getAttribute("aria-valuetext")).isEqualTo("72%");
        assertThat(progress.getAttribute("id")).isNotBlank();
    }

    @Test
    void givenSeventyTwoPercent_whenRendered_thenThatShareOfTheRingIsFilledAndThePercentageShows() {
        // given
        OatRadialProgress storage = new OatRadialProgress("progress", 72);

        // when
        start(storage);

        // then
        assertThat(tester.getTagByWicketId("bar").getAttribute("stroke-dasharray")).isEqualTo("72 100");
        assertThat(tester.getTagByWicketId("text").getValue()).isEqualTo("72%");
    }

    @Test
    void givenThreeOfEight_whenRendered_thenItsShareIsFilledAndThePercentageRoundedDownSoItSays100OnlyOnceDone() {
        // given
        OatRadialProgress steps = new OatRadialProgress("progress", Model.of(3), Model.of(8));

        // when
        start(steps);

        // then
        TagTester progress = tester.getTagByWicketId("progress");
        assertThat(progress.getAttribute("aria-valuenow")).isEqualTo("3");
        assertThat(progress.getAttribute("aria-valuemax")).isEqualTo("8");
        assertThat(tester.getTagByWicketId("bar").getAttribute("stroke-dasharray")).isEqualTo("37.50 100");
        assertThat(tester.getTagByWicketId("text").getValue()).isEqualTo("37%");
    }

    @Test
    void givenNothingDone_whenRendered_thenTheRingIsEmptyAndSaysZeroPercent() {
        // given
        OatRadialProgress storage = new OatRadialProgress("progress", 0);

        // when
        start(storage);

        // then
        assertThat(tester.getTagByWicketId("bar")).isNull();
        assertThat(tester.getTagByWicketId("text").getValue()).isEqualTo("0%");
    }

    @Test
    void givenAnUnknownValue_whenRendered_thenTheRingIsEmptyWithoutAValue() {
        // given
        OatRadialProgress storage = new OatRadialProgress("progress", Model.of());

        // when
        start(storage);

        // then
        TagTester progress = tester.getTagByWicketId("progress");
        assertThat(tester.getTagByWicketId("bar")).isNull();
        assertThat(progress.getAttribute("aria-valuenow")).isNull();
        assertThat(progress.getAttribute("aria-valuetext")).isNull();
        assertThat(tester.getTagByWicketId("text").getValue()).isEmpty();
    }

    @Test
    void givenMoreThanTheMaximum_whenRendered_thenTheRingIsFull() {
        // given
        OatRadialProgress storage = new OatRadialProgress("progress", 130);

        // when
        start(storage);

        // then
        assertThat(tester.getTagByWicketId("bar").getAttribute("stroke-dasharray")).isEqualTo("100 100");
        assertThat(tester.getTagByWicketId("text").getValue()).isEqualTo("100%");
    }

    @Test
    void givenATextOfItsOwnAndTheDefaultVariant_whenRendered_thenTheTextShowsAndIsReadWithoutAVariant() {
        // given
        OatRadialProgress steps = new OatRadialProgress("progress", Model.of(3), Model.of(5))
                .setText(Model.of("3/5"))
                .setVariant(Model.of(OatVariant.DEFAULT));

        // when
        start(steps);

        // then
        assertThat(tester.getTagByWicketId("progress").getAttribute("data-variant")).isNull();
        assertThat(tester.getTagByWicketId("progress").getAttribute("aria-valuetext")).isEqualTo("3/5");
        assertThat(tester.getTagByWicketId("text").getValue()).isEqualTo("3/5");
    }

    @Test
    void givenTheDangerVariant_whenRendered_thenTheRingHasIt() {
        // given
        OatRadialProgress steps = new OatRadialProgress("progress", Model.of(3), Model.of(5)).setVariant(Model.of(OatVariant.DANGER));

        // when
        start(steps);

        // then
        assertThat(tester.getTagByWicketId("progress").getAttribute("data-variant")).isEqualTo("danger");
    }

    private void start(OatRadialProgress progress) {
        tester.startComponentInPage(progress, Markup.of("<div wicket:id='progress' aria-label='Storage used'></div>"));
    }
}
