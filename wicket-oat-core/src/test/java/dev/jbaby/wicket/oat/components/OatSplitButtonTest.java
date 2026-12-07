package dev.jbaby.wicket.oat.components;

import dev.jbaby.wicket.oat.OatVariant;
import dev.jbaby.wicket.oat.behaviors.ButtonBehavior;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

/** OatSplitButton: a main action, with a menu of more actions beside it. */
class OatSplitButtonTest {

    private final WicketTester tester = new WicketTester();
    private final List<String> clicked = new ArrayList<>();

    @BeforeEach
    void inEnglish() {
        tester.getSession().setLocale(Locale.US);
    }

    @Test
    void givenASmallSecondaryButton_whenRendered_thenTheMainActionAndTheMenuButtonHaveItsLook() {
        // given
        OatSplitButton save = saveWithTwoMoreActions();

        // when
        tester.startComponentInPage(save);

        // then
        TagTester primary = tester.getTagByWicketId("primary");
        assertThat(primary.getValue()).isEqualTo("Save");
        assertThat(primary.getAttribute("data-variant")).isEqualTo("secondary");
        TagTester trigger = tester.getTagByWicketId("trigger");
        assertThat(trigger.getAttribute("data-variant")).isEqualTo("secondary");
        assertThat(trigger.getAttribute("class")).isEqualTo("small");
        assertThat(trigger.getAttribute("aria-label")).isEqualTo("More actions");
    }

    @Test
    void givenTwoMoreActionsOneOfThemDangerous_whenRendered_thenTheyAreMenuItemsTheDangerousOneInDanger() {
        // given
        OatSplitButton save = saveWithTwoMoreActions();

        // when
        tester.startComponentInPage(save);

        // then
        List<TagTester> items = TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "role", "menuitem", false);
        assertThat(items).hasSize(2);
        assertThat(items.get(1).getAttribute("data-variant")).isEqualTo("danger");
    }

    @Test
    void givenASplitButton_whenTheMainActionIsClicked_thenItRuns() {
        // given
        tester.startComponentInPage(saveWithTwoMoreActions());

        // when
        tester.executeAjaxEvent("save:primary", "click");

        // then
        assertThat(clicked).containsExactly("save");
    }

    @Test
    void givenASplitButton_whenAMenuEntryIsClicked_thenItRunsAndTheMenuCloses() {
        // given
        tester.startComponentInPage(saveWithTwoMoreActions());

        // when
        tester.executeAjaxEvent("save:menu:menu:items:1", "click");

        // then
        assertThat(clicked).containsExactly("discard");
        assertThat(tester.getLastResponseAsString()).contains("hidePopover()");
    }

    private OatSplitButton saveWithTwoMoreActions() {
        OatSplitButton save = new OatSplitButton("save", "Save", target -> clicked.add("save"))
                .setVariant(OatVariant.SECONDARY)
                .setSize(ButtonBehavior.Size.SMALL);
        save.addAction("Save as draft", target -> clicked.add("draft"));
        save.addAction("Discard", target -> clicked.add("discard")).setVariant(OatVariant.DANGER);
        return save;
    }
}
