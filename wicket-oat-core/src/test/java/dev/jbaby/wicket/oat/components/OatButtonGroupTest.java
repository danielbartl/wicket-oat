package dev.jbaby.wicket.oat.components;

import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** OatButtonGroup: buttons joined into one bar, as a list of items in a menu. */
class OatButtonGroupTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenTwoButtons_whenRendered_thenTheyAreItemsOfAMenuInOatsButtonsStyle() {
        // given
        OatButtonGroup<String> group = new OatButtonGroup<String>("group", Model.ofList(List.of("Left", "Right"))) {
            @Override
            protected void populateItem(ListItem<String> item) {
                item.add(new Label("button", item.getModelObject()));
            }
        };

        // when
        tester.startComponentInPage(group, Markup.of(
                "<menu wicket:id='group'><li wicket:id='items'><button wicket:id='button'></button></li></menu>"));

        // then
        TagTester menu = tester.getTagByWicketId("group");
        assertThat(menu.getName()).isEqualTo("menu");
        assertThat(menu.getAttribute("class")).contains("buttons");
        assertThat(tester.getTagByWicketId("items").getName()).isEqualTo("li");
        assertThat(tester.getTagsByWicketId("button").get(0).getValue()).isEqualTo("Left");
    }

    @Test
    void givenTwoButtons_whenRendered_thenTheMenuHasNoRoleSoItsItemsStayAList() {
        // given
        OatButtonGroup<String> group = new OatButtonGroup<String>("group", Model.ofList(List.of("Left", "Right"))) {
            @Override
            protected void populateItem(ListItem<String> item) {
                item.add(new Label("button", item.getModelObject()));
            }
        };

        // when
        tester.startComponentInPage(group, Markup.of(
                "<menu wicket:id='group'><li wicket:id='items'><button wicket:id='button'></button></li></menu>"));

        // then
        assertThat(tester.getTagByWicketId("group").getAttribute("role")).isNull();
    }
}
