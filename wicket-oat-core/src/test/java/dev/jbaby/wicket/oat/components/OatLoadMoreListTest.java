package dev.jbaby.wicket.oat.components;

import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.repeater.data.ListDataProvider;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/** OatLoadMoreList: a list shown in batches, each appended over Ajax by a Load more button, or as the user scrolls. */
class OatLoadMoreListTest {

    private final WicketTester tester = new WicketTester();

    @BeforeEach
    void inEnglish() {
        tester.getSession().setLocale(Locale.US);
    }

    @Test
    void givenFortyFiveItemsInBatchesOfTwenty_whenRendered_thenTheFirstTwentyShowWithAButtonSayingHowManyThereAre() {
        // given
        OatLoadMoreList<Integer> numbers = numbers(45);

        // when
        tester.startComponentInPage(numbers);

        // then
        assertThat(TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "role", "listitem", false)).hasSize(20);
        assertThat(tester.getLastResponseAsString()).contains("Load more (20 of 45)").doesNotContain("Item 21<");
    }

    @Test
    void givenTheFirstBatch_whenLoadMoreIsClicked_thenTheNextTwentyAreAppended() {
        // given
        tester.startComponentInPage(numbers(45));

        // when
        tester.clickLink("numbers:more");

        // then
        assertThat(tester.getLastResponseAsString())
                .contains("Item 21").contains("Item 40").doesNotContain(">Item 1<")
                .contains("appendChild(b)")
                .contains("Load more (40 of 45)");
    }

    @Test
    void givenTheSecondBatch_whenLoadMoreIsClicked_thenTheLastItemsShowAndTheButtonIsGone() {
        // given
        tester.startComponentInPage(numbers(45));
        tester.clickLink("numbers:more");

        // when
        tester.clickLink("numbers:more");

        // then
        assertThat(tester.getLastResponseAsString()).contains("Item 45");
        assertThat(tester.getTagByWicketId("more")).isNull();
    }

    @Test
    void givenFewerItemsThanABatch_whenRendered_thenThereIsNoLoadMoreButton() {
        // given
        OatLoadMoreList<Integer> numbers = numbers(5);

        // when
        tester.startComponentInPage(numbers);

        // then
        assertThat(tester.getTagByWicketId("more")).isNull();
    }

    @Test
    void givenLoadingOnScroll_whenRendered_thenTheButtonIsMarkedToLoadWhenScrolledIntoView() {
        // given
        OatLoadMoreList<Integer> numbers = numbers(30).setLoadOnScroll(true);

        // when
        tester.startComponentInPage(numbers);

        // then
        assertThat(tester.getTagByWicketId("more").getAttribute("data-oat-load-on-scroll")).isNotNull();
    }

    @Test
    void givenBatchesOfNone_whenTheListIsMade_thenItIsRejected() {
        // given
        ListDataProvider<Integer> one = new ListDataProvider<>(List.of(1));

        // when
        Throwable thrown = catchThrowable(() -> new OatLoadMoreList<>("x", one, 0, Label::new));

        // then
        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    /** "Item 1" to "Item count", 20 at a time. */
    private static OatLoadMoreList<Integer> numbers(int count) {
        List<Integer> items = IntStream.rangeClosed(1, count).boxed().toList();
        return new OatLoadMoreList<>("numbers", new ListDataProvider<>(items), 20, (id, number) -> new Label(id, () -> "Item " + number.getObject()));
    }
}
