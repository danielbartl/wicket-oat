package dev.jbaby.wicket.oat.components;

import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * OatSteps: the steps of a process as a named list, those before the current one done and those after it to come.
 * With an action, the steps done can be selected.
 */
class OatStepsTest {

    private static final List<String> ORDER = List.of("Ordered", "Paid", "Shipped", "Delivered");

    private final WicketTester tester = new WicketTester();

    @BeforeEach
    void inEnglish() {
        tester.getSession().setLocale(Locale.ENGLISH);
    }

    @Test
    void givenFourSteps_whenRendered_thenTheyAreAnOrderedListNamedStepsWithTheirTitles() {
        // given
        OatSteps order = new OatSteps("steps", ORDER, Model.of(2));

        // when
        tester.startComponentInPage(order);

        // then
        TagTester list = tester.getTagByWicketId("list");
        assertThat(list.getName()).isEqualTo("ol");
        assertThat(list.getAttribute("class")).isEqualTo("unstyled oat-steps");
        assertThat(list.getAttribute("aria-label")).isEqualTo("Steps");
        assertThat(tags("title")).extracting(TagTester::getValue).containsExactlyElementsOf(ORDER);
    }

    @Test
    void givenTheThirdStepCurrent_whenRendered_thenTheOnesBeforeAreDoneAndTheOnesAfterToCome() {
        // given
        OatSteps order = new OatSteps("steps", ORDER, Model.of(2));

        // when
        tester.startComponentInPage(order);

        // then
        assertThat(states()).containsExactly("done", "done", "current", "upcoming");
        assertThat(tags("items")).extracting(step -> step.getAttribute("aria-current")).containsExactly(null, null, "step", null);
    }

    @Test
    void givenNoAction_whenRendered_thenNoStepIsALink() {
        // given
        OatSteps order = new OatSteps("steps", ORDER, Model.of(2));

        // when
        tester.startComponentInPage(order);

        // then
        assertThat(tags("link")).allMatch(link -> link.getAttribute("href") == null);
    }

    @Test
    void givenACurrentStepPastTheLast_whenRendered_thenAllAreDone() {
        // given
        OatSteps order = new OatSteps("steps", ORDER, Model.of(4));

        // when
        tester.startComponentInPage(order);

        // then
        assertThat(states()).containsOnly("done");
    }

    @Test
    void givenNoCurrentStep_whenRendered_thenAllAreToCome() {
        // given
        OatSteps order = new OatSteps("steps", ORDER, Model.of());

        // when
        tester.startComponentInPage(order);

        // then
        assertThat(states()).containsOnly("upcoming");
    }

    @Test
    void givenAnAction_whenRendered_thenOnlyTheStepsDoneAreLinks() {
        // given
        OatSteps order = new OatSteps("steps", ORDER, Model.of(2)).setOnSelect((target, index) -> { });

        // when
        tester.startComponentInPage(order);

        // then
        assertThat(tags("link")).extracting(link -> link.getAttribute("href") != null).containsExactly(true, true, false, false);
    }

    @Test
    void givenAnAction_whenAStepDoneIsClicked_thenTheActionGetsItsIndex() {
        // given
        List<Integer> selected = new ArrayList<>();
        tester.startComponentInPage(new OatSteps("steps", ORDER, Model.of(2)).setOnSelect((target, index) -> selected.add(index)));

        // when
        tester.clickLink("steps:list:items:1:link");

        // then
        assertThat(selected).containsExactly(1);
    }

    @Test
    void givenTitlesThatCountTheirLoads_whenRendered_thenTheyAreLoadedOnce() {
        // given
        AtomicInteger loads = new AtomicInteger();
        OatSteps order = new OatSteps("steps", () -> {
            loads.incrementAndGet();
            return ORDER;
        }, Model.of(1));

        // when
        tester.startComponentInPage(order);

        // then
        assertThat(tags("items")).hasSize(4);
        assertThat(loads).hasValue(1);
    }

    @Test
    void givenSteps_whenRendered_thenTheyHaveAnIdSoAnAjaxRequestCanUpdateThem() {
        // given
        OatSteps order = new OatSteps("steps", ORDER, Model.of(1));

        // when
        tester.startComponentInPage(order);

        // then
        assertThat(tester.getTagByWicketId("steps").getAttribute("id")).isNotBlank();
    }

    @Test
    void givenNoTitles_whenRendered_thenThereAreNoSteps() {
        // given
        OatSteps none = new OatSteps("steps", () -> null, Model.of(0));

        // when
        tester.startComponentInPage(none);

        // then
        assertThat(tags("items")).isEmpty();
    }

    @Test
    void givenAName_whenRendered_thenTheListHasIt() {
        // given
        OatSteps order = new OatSteps("steps", ORDER, Model.of(0)).setLabel(Model.of("Order status"));

        // when
        tester.startComponentInPage(order);

        // then
        assertThat(tester.getTagByWicketId("list").getAttribute("aria-label")).isEqualTo("Order status");
    }

    private List<TagTester> tags(String wicketId) {
        return TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "wicket:id", wicketId, false);
    }

    private List<String> states() {
        return tags("items").stream().map(step -> step.getAttribute("data-state")).toList();
    }
}
