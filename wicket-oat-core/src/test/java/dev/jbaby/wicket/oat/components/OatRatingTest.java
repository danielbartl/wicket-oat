package dev.jbaby.wicket.oat.components;

import org.apache.wicket.markup.Markup;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/** OatRating: a rating as stars, rounded to half a star, read out as "4.5 out of 5 stars". */
class OatRatingTest {

    private final WicketTester tester = new WicketTester();

    @BeforeEach
    void inEnglish() {
        tester.getSession().setLocale(Locale.ENGLISH);
    }

    @Test
    void givenARating_whenRendered_thenItIsAnImageOfStars() {
        // given
        OatRating score = new OatRating("score", 4.3);

        // when
        start(score);

        // then
        TagTester rating = tester.getTagByWicketId("score");
        assertThat(rating.getAttribute("class")).isEqualTo("oat-rating");
        assertThat(rating.getAttribute("role")).isEqualTo("img");
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource(delimiter = '|', textBlock = """
            4.3 | 4.5 out of 5 stars | full full full full half
            3   | 3 out of 5 stars   | full full full empty empty
            7   | 5 out of 5 stars   | full full full full full
            -1  | 0 out of 5 stars   | empty empty empty empty empty
            """)
    void givenARating_whenRendered_thenItIsRoundedToHalfAStarWithinTheStars(double value, String readAs, String stars) {
        // given: the rating, how it is read and its stars, from the table above
        OatRating score = new OatRating("score", value);

        // when
        start(score);

        // then
        assertThat(tester.getTagByWicketId("score").getAttribute("aria-label")).isEqualTo(readAs);
        assertThat(fills()).containsExactly(stars.split(" "));
    }

    @Test
    void givenNoRating_whenRendered_thenAllStarsAreEmptyAndItIsReadAsNotRatedYet() {
        // given
        OatRating score = new OatRating("score", Model.of());

        // when
        start(score);

        // then
        assertThat(tester.getTagByWicketId("score").getAttribute("aria-label")).isEqualTo("Not rated yet");
        assertThat(fills()).containsOnly("empty").hasSize(5);
    }

    @Test
    void givenTenStars_whenRendered_thenTheRatingIsOutOfTen() {
        // given
        OatRating score = new OatRating("score", 7.5).setMax(10);

        // when
        start(score);

        // then
        assertThat(fills()).hasSize(10).containsSequence("full", "half", "empty");
        assertThat(tester.getTagByWicketId("score").getAttribute("aria-label")).isEqualTo("7.5 out of 10 stars");
    }

    @Test
    void givenNoStars_whenSetAsTheMaximum_thenItIsRejected() {
        // given
        OatRating score = new OatRating("score", 1);

        // when
        Throwable thrown = catchThrowable(() -> score.setMax(0));

        // then
        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void givenAGermanUser_whenRendered_thenTheRatingIsReadInGerman() {
        // given
        tester.getSession().setLocale(Locale.GERMAN);

        // when
        start(new OatRating("score", 3.5));

        // then
        assertThat(tester.getTagByWicketId("score").getAttribute("aria-label")).isEqualTo("3,5 von 5 Sternen");
    }

    private void start(OatRating rating) {
        tester.startComponentInPage(rating, Markup.of("<span wicket:id='score'></span>"));
    }

    /** Each star's fill: full, half or empty. */
    private List<String> fills() {
        return Pattern.compile("data-fill=\"(\\w+)\"").matcher(tester.getLastResponseAsString()).results()
                .map(match -> match.group(1)).toList();
    }
}
