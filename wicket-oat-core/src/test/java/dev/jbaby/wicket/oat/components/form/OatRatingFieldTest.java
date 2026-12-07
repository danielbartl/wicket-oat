package dev.jbaby.wicket.oat.components.form;

import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.FormTester;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/** OatRatingField: a rating chosen by clicking a star, the stars being radio buttons named for screen readers. */
class OatRatingFieldTest {

    private final WicketTester tester = new WicketTester();

    @BeforeEach
    void inEnglish() {
        tester.getSession().setLocale(Locale.ENGLISH);
    }

    @Test
    void givenARatingField_whenRendered_thenItIsAGroupOfFiveRadioButtonsUnderItsQuestion() {
        // given
        OatRatingField rating = new OatRatingField("rating", "How did we do?", Model.of());

        // when
        startInForm(rating);

        // then
        assertThat(tester.getTagByWicketId("label").getName()).isEqualTo("legend");
        assertThat(tester.getTagByWicketId("label").getValue()).isEqualTo("How did we do?");
        assertThat(tester.getTagByWicketId("input").getAttribute("class")).isEqualTo("oat-rating-input");
        assertThat(tags("input")).extracting(input -> input.getAttribute("type")).containsOnly("radio");
        assertThat(tags("input")).extracting(input -> input.getAttribute("value")).containsExactly("1", "2", "3", "4", "5");
    }

    @Test
    void givenNoRating_whenRendered_thenNoStarIsChecked() {
        // given
        OatRatingField rating = new OatRatingField("rating", "How did we do?", Model.of());

        // when
        startInForm(rating);

        // then
        assertThat(tags("input")).allMatch(input -> input.getAttribute("checked") == null);
    }

    @Test
    void givenARatingField_whenRendered_thenEachStarIsNamedByALabelForItsRadioButton() {
        // given
        OatRatingField rating = new OatRatingField("rating", "How did we do?", Model.of());

        // when
        startInForm(rating);

        // then
        assertThat(tags("label")).extracting(TagTester::getValue).containsExactly("1 star", "2 stars", "3 stars", "4 stars", "5 stars");
        assertThat(tags("label").get(2).getAttribute("for")).isEqualTo(tags("input").get(2).getAttribute("id"));
    }

    @Test
    void givenNoRating_whenTheFourthStarIsChosenAndSubmitted_thenTheRatingIsFour() {
        // given
        Model<Integer> rating = Model.of();
        FormTester form = startInForm(new OatRatingField("rating", "Rating", rating));
        form.setValue("rating:input", "4");

        // when
        form.submit();

        // then
        assertThat(rating.getObject()).isEqualTo(4);
    }

    @Test
    void givenNoRating_whenTheFourthStarIsChosenAndSubmitted_thenTheFormShowsItChecked() {
        // given
        FormTester form = startInForm(new OatRatingField("rating", "Rating", Model.of()));
        form.setValue("rating:input", "4");

        // when
        form.submit();

        // then
        assertThat(tags("input")).extracting(input -> input.getAttribute("checked")).containsExactly(null, null, null, "checked", null);
    }

    @Test
    void givenARequiredRating_whenSubmittedWithoutAStar_thenTheFieldShowsTheErrorAndTheRatingStaysEmpty() {
        // given
        Model<Integer> rating = Model.of();
        FormTester form = startInForm(new OatRatingField("rating", "Rating", rating).setRequired(true));

        // when
        form.submit();

        // then
        assertThat(rating.getObject()).isNull();
        assertThat(tester.getTagByWicketId("container").getAttribute("data-field")).isEqualTo("error");
        assertThat(tester.getTagByWicketId("feedback").getValue()).isEqualTo("&#039;Rating&#039; is required.");
    }

    @Test
    void givenTenStarsAndARatingOfSeven_whenRendered_thenThereAreTenStarsWithTheSeventhChecked() {
        // given
        OatRatingField rating = new OatRatingField("rating", "Rating", Model.of(7)).setMax(10);

        // when
        startInForm(rating);

        // then
        assertThat(tags("input")).hasSize(10);
        assertThat(tags("input").get(6).getAttribute("checked")).isEqualTo("checked");
    }

    @ParameterizedTest(name = "{0} stars")
    @ValueSource(ints = {0, 11})
    void givenARatingField_whenNoStarsOrMoreThanTenAreSet_thenTheyAreRejected(int max) {
        // given
        OatRatingField rating = new OatRatingField("rating");

        // when
        Throwable thrown = catchThrowable(() -> rating.setMax(max));

        // then
        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void givenAGermanUser_whenRendered_thenTheStarsAreNamedInGerman() {
        // given
        tester.getSession().setLocale(Locale.GERMAN);

        // when
        startInForm(new OatRatingField("rating", "Bewertung", Model.of()));

        // then
        assertThat(tags("label")).extracting(TagTester::getValue).startsWith("1 Stern", "2 Sterne");
    }

    private FormTester startInForm(OatRatingField field) {
        Form<Void> form = new Form<>("form");
        form.add(field);
        tester.startComponentInPage(form, Markup.of("<form wicket:id='form'><div wicket:id='rating'></div></form>"));
        return tester.newFormTester("form");
    }

    private List<TagTester> tags(String name) {
        return TagTester.createTags(tester.getLastResponseAsString(), tag -> tag.getName().equals(name), false);
    }
}
