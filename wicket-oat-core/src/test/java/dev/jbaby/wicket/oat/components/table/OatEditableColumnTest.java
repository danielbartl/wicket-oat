package dev.jbaby.wicket.oat.components.table;

import dev.jbaby.wicket.oat.Browser;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * OatEditableColumn: a value edited in its cell, saved over Ajax once valid. LinesPage's quantities, which must be
 * at least 1, are 1, none (Gadget) and 2, in that order.
 */
class OatEditableColumnTest {

    private final WicketTester tester = LinesTester.create();
    private final Browser browser = new Browser(tester);

    @Test
    void givenThreeQuantities_whenRendered_thenEachIsAButtonNamedAfterTheColumnAndTheValue() {
        // given: LinesPage's

        // when
        tester.startPage(LinesPage.class);

        // then
        List<TagTester> buttons = editButtons();
        assertThat(buttons).hasSize(3);
        assertThat(buttons.get(0).getAttribute("aria-label")).isEqualTo("Edit Quantity: 1");
        assertThat(buttons.get(1).getValue()).contains("—");
    }

    @Test
    void givenGadgetsQuantity_whenItsButtonIsClicked_thenAnInputNamedQuantityShowsThatEscapeCancels() {
        // given
        tester.startPage(LinesPage.class);

        // when
        browser.click(gadget());

        // then
        assertThat(tester.getLastResponseAsString()).contains("data-oat-escape=\"cancel\"").contains("aria-label=\"Quantity\"");
    }

    @Test
    void givenTheRequiredQuantity_whenItsInputShows_thenTheBrowserIsLeftNoCheckOfItsOwnAndTheHeaderIsNoPlaceholder() {
        // given
        tester.startPage(LinesPage.class);

        // when
        browser.click(gadget());

        // then
        TagTester input = TagTester.createTagByAttribute(tester.getLastResponseAsString(), "aria-label", "Quantity");
        assertThat(input.getAttribute("required")).isNull();
        assertThat(input.getAttribute("placeholder")).isNull();
    }

    @Test
    void givenGadgetsQuantityEdited_whenZeroIsSaved_thenTheCellShowsTheErrorAndNothingIsSaved() {
        // given
        LinesPage page = tester.startPage(LinesPage.class);
        browser.click(gadget());
        browser.type(quantityInput(), "0");

        // when
        browser.click(saveButton());

        // then
        assertThat(tester.getLastResponseAsString()).contains("oat-editing-error").contains("aria-invalid=\"true\"");
        assertThat(page.saved).isEmpty();
    }

    @Test
    void givenGadgetsQuantityEdited_whenZeroIsSaved_thenThePagesToastsLeaveTheErrorToTheCell() {
        // given
        tester.startPage(LinesPage.class);
        browser.click(gadget());
        browser.type(quantityInput(), "0");

        // when
        browser.click(saveButton());

        // then
        assertThat(tester.getLastResponseAsString()).contains("oat-editing-error").doesNotContain("ot.toast");
    }

    @Test
    void givenGadgetsQuantityEdited_whenFourIsSaved_thenItIsSavedAndTheButtonSaysFour() {
        // given
        LinesPage page = tester.startPage(LinesPage.class);
        browser.click(gadget());
        browser.type(quantityInput(), "4");

        // when
        browser.click(saveButton());

        // then
        assertThat(page.saved).containsExactly("Gadget=4");
        assertThat(tester.getLastResponseAsString()).contains("aria-label=\"Edit Quantity: 4\"");
    }

    @Test
    void givenTheFirstQuantityEdited_whenCancelled_thenItStaysAndNothingIsSaved() {
        // given
        LinesPage page = tester.startPage(LinesPage.class);
        browser.click(editButtons().get(0).getAttribute("id"));

        // when
        browser.click(tester.getTagByWicketId("cancel").getAttribute("id"));

        // then
        assertThat(tester.getLastResponseAsString()).contains("Edit Quantity: 1");
        assertThat(page.saved).isEmpty();
    }

    @Test
    void givenTheTableInAFormOfThePage_whenAQuantityIsEdited_thenItsSaveButtonIsAPlainButtonSoThePagesFormIsNotSubmitted() {
        // given
        tester.startPage(new LinesPage(true));

        // when
        browser.click(gadget());

        // then
        assertThat(tester.getTagByWicketId("save").getAttribute("type")).isEqualTo("button");
    }

    private List<TagTester> editButtons() {
        return TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "class", "ghost small oat-editable", false);
    }

    private String gadget() {
        return editButtons().get(1).getAttribute("id");
    }

    private String quantityInput() {
        return TagTester.createTagByAttribute(tester.getLastResponseAsString(), "aria-label", "Quantity").getAttribute("name");
    }

    private String saveButton() {
        return tester.getTagByWicketId("save").getAttribute("id");
    }
}
