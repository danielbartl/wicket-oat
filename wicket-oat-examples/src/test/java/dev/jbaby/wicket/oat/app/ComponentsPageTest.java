package dev.jbaby.wicket.oat.app;

import org.apache.wicket.protocol.http.WebApplication;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The components demo, in English, as the rating's text and numbers follow the locale: a tooltip, toasts,
 * avatars, an order's steps, indicators, a team list, a rating and radial progress.
 */
@SpringBootTest
class ComponentsPageTest {

    @Autowired
    private WebApplication wicketApp;

    private WicketTester tester;

    @BeforeEach
    void aTesterForTheExampleAppInEnglish() {
        tester = new WicketTester(wicketApp);
        tester.getSession().setLocale(Locale.ENGLISH);
    }

    @Test
    void givenTheTooltipButton_whenOpened_thenItsTipIsItsTitle() {
        // given: the page

        // when
        tester.startPage(ComponentsPage.class);

        // then
        assertThat(tester.getTagByWicketId("tooltipButton").getAttribute("title")).isEqualTo("This is an Oat Tooltip!");
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', textBlock = """
            successToast | ot.toast("Operation successful!", "Great!", {variant: "success"})
            errorToast   | ot.toast("Something went wrong.", "Error", {variant: "danger"})
            """)
    void givenAToastButton_whenClicked_thenTheResponseShowsItsToast(String button, String toast) {
        // given
        tester.startPage(ComponentsPage.class);

        // when
        tester.clickLink(button);

        // then
        assertThat(tester.getLastResponseAsString()).contains(toast);
    }

    @Test
    void givenTheAvatars_whenOpened_thenTheyShowInitialsAPhotoAndALargePhotoWithInitialsBehind() {
        // given: the page

        // when
        tester.startPage(ComponentsPage.class);

        // then
        List<TagTester> avatars = TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "data-variant", "avatar", false);
        assertThat(avatars.get(0).getChild("wicket:id", "initials").getValue()).isEqualTo("JD");
        assertThat(avatars.get(0).getChild("wicket:id", "img")).isNull();
        assertThat(avatars.get(1).getChild("wicket:id", "img")).isNotNull();
        assertThat(avatars.get(1).getChild("wicket:id", "initials")).isNull();
        assertThat(avatars.get(2).getAttribute("class")).isEqualTo("large");
        assertThat(avatars.get(2).getChild("wicket:id", "initials").getValue()).isEqualTo("AS");
    }

    @Test
    void givenAnOrderThatWasShipped_whenTheDemoIsOpened_thenItsStepsShowOrderedAndPaidDoneAndShippedCurrent() {
        // given: the demo's order

        // when
        tester.startPage(ComponentsPage.class);

        // then
        TagTester steps = tester.getTagByWicketId("orderSteps").getChild("wicket:id", "list");
        assertThat(steps.getAttribute("aria-label")).isEqualTo("Order status");
        assertThat(states(steps)).containsExactly("done", "done", "current", "upcoming");
    }

    @Test
    void givenAnOrderThatWasShipped_whenMovedToTheNextStage_thenItsStepsShowItDelivered() {
        // given
        tester.startPage(ComponentsPage.class);

        // when
        tester.clickLink("nextStage");

        // then
        TagTester steps = TagTester.createTagByAttribute(tester.getLastResponseAsString(), "wicket:id", "list");
        assertThat(states(steps)).containsExactly("done", "done", "done", "current");
    }

    @Test
    void givenThreeUnreadMessages_whenTheDemoIsOpened_thenTheInboxButtonHasADangerBadgeOfThreeInItsTopCorner() {
        // given: the demo's inbox

        // when
        tester.startPage(ComponentsPage.class);

        // then
        TagTester badge = tester.getTagByWicketId("inbox").getChild("wicket:id", "item");
        assertThat(badge.getValue()).isEqualTo("3");
        assertThat(badge.getAttribute("data-variant")).isEqualTo("danger");
        assertThat(badge.getAttribute("data-corner")).isEqualTo("top-end");
    }

    @Test
    void givenTheTeamList_whenOpened_thenItShowsMiraNovak() {
        // given: the demo's team

        // when
        tester.startPage(ComponentsPage.class);

        // then
        assertThat(tester.getLastResponseAsString()).contains("<strong wicket:id=\"title\">Mira Novak</strong>");
    }

    @Test
    void givenAProductRatedFourAndAHalf_whenTheDemoIsOpened_thenItsRatingSaysSoInEnglish() {
        // given: Oat Granola

        // when
        tester.startPage(ComponentsPage.class);

        // then
        assertThat(tester.getTagByWicketId("productRating").getAttribute("aria-label")).isEqualTo("4.5 out of 5 stars");
    }

    @Test
    void givenAProfileThreeOfFiveFilledIn_whenTheDemoIsOpened_thenItsProgressSaysThreeOfFive() {
        // given: the demo's profile

        // when
        tester.startPage(ComponentsPage.class);

        // then
        assertThat(tester.getTagByWicketId("profile").getAttribute("aria-valuetext")).isEqualTo("3/5");
    }

    @Test
    void givenAnUploadAtSixtyPercent_whenMoreIsUploaded_thenItsProgressShowsEighty() {
        // given
        tester.startPage(ComponentsPage.class);

        // when
        tester.clickLink("uploadMore");

        // then
        TagTester upload = TagTester.createTagByAttribute(tester.getLastResponseAsString(), "wicket:id", "upload");
        assertThat(upload.getAttribute("aria-valuenow")).isEqualTo("80");
    }

    private static List<String> states(TagTester steps) {
        return TagTester.createTagsByAttribute(steps.getMarkup(), "wicket:id", "items", false).stream()
                .map(step -> step.getAttribute("data-state")).toList();
    }
}
