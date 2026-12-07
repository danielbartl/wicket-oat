package dev.jbaby.wicket.oat.components;

import dev.jbaby.wicket.oat.Oat;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** OatDropdown: a button that opens a menu in a popover. */
class OatDropdownTest {

    private final WicketTester tester = new WicketTester();
    private final List<String> clicked = new ArrayList<>();

    @Test
    void givenItemsFilledBySubclass_whenRendered_thenTheButtonOpensAMenuShowingThem() {
        // given
        OatDropdown<String> dropdown = new OatDropdown<>("dropdown", Model.of("Options"), Model.ofList(List.of("Profile", "Logout"))) {
            @Override
            protected void populateItem(ListItem<String> item) {
                item.add(new Label("label", item.getModelObject()));
            }
        };

        // when
        tester.startComponentInPage(dropdown);

        // then
        assertThat(tester.getTagByWicketId("trigger").getAttribute("popovertarget")).isEqualTo(tester.getTagByWicketId("menu").getAttribute("id"));
        assertThat(labels()).containsExactly("Profile", "Logout");
    }

    @Test
    void givenTheButtonsTextAsText_whenRendered_thenTheButtonShowsIt() {
        // given
        OatDropdown<String> dropdown = new OatDropdown<>("dropdown", "Options", Model.ofList(List.of("Profile"))) {
            @Override
            protected void populateItem(ListItem<String> item) {
                item.add(new Label("label", item.getModelObject()));
            }
        };

        // when
        tester.startComponentInPage(dropdown);

        // then
        assertThat(tester.getTagByWicketId("triggerLabel").getValue()).isEqualTo("Options");
    }

    @Test
    void givenTheButtonsTextAsAModelAndItemsFilledByALambda_whenRendered_thenTheButtonAndTheItemsShowThem() {
        // given
        OatDropdown<String> dropdown = Oat.Components.dropdown("dropdown", Model.of("Options"), Model.ofList(List.of("Profile", "Logout")),
                (item, value) -> item.add(new Label("label", value)));

        // when
        tester.startComponentInPage(dropdown);

        // then
        assertThat(tester.getTagByWicketId("triggerLabel").getValue()).isEqualTo("Options");
        assertThat(labels()).containsExactly("Profile", "Logout");
    }

    @Test
    void givenActionsWithAClickHandler_whenRendered_thenEachIsAMenuItemButtonWithItsLabel() {
        // given
        OatDropdown<String> dropdown = actions();

        // when
        tester.startComponentInPage(dropdown);

        // then
        assertThat(tester.getTagByWicketId("trigger").getAttribute("type")).isEqualTo("button");
        List<TagTester> items = TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "role", "menuitem", false);
        assertThat(items).allMatch(item -> "button".equals(item.getAttribute("type")));
        assertThat(labels()).containsExactly("Edit…", "Delete…");
    }

    @Test
    void givenActionsWithAClickHandler_whenOneIsClicked_thenTheHandlerGetsItAndTheMenuCloses() {
        // given
        tester.startComponentInPage(actions());

        // when
        tester.executeAjaxEvent("dropdown:menu:items:1", "click");

        // then
        assertThat(clicked).containsExactly("Delete");
        assertThat(tester.getLastResponseAsString()).contains("hidePopover()");
    }

    private OatDropdown<String> actions() {
        return Oat.Components.dropdown("dropdown", "Actions", Model.ofList(List.of("Edit", "Delete")),
                action -> action + "…", (target, action) -> clicked.add(action));
    }

    private List<String> labels() {
        return TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "wicket:id", "label", false).stream()
                .map(TagTester::getValue)
                .toList();
    }
}
