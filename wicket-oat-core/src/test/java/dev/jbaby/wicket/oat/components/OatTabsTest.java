package dev.jbaby.wicket.oat.components;

import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** OatTabs: Oat's tabs, a tab list and a panel per tab, switched in the browser. */
class OatTabsTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenTwoTabsFilledBySubclass_whenRendered_thenATabListShowsTheirNamesAndAPanelEachTheirContent() {
        // given
        OatTabs<String> tabs = new OatTabs<>("tabs", Model.ofList(List.of("Account", "Password"))) {
            @Override
            protected void populateTab(ListItem<String> item) {
                item.add(new Label("tabLabel", item.getModelObject()));
            }

            @Override
            protected void populatePanel(ListItem<String> item) {
                item.add(new Label("panelContent", "Content for " + item.getModelObject()));
            }
        };

        // when
        tester.startComponentInPage(tabs, Markup.of("<ot-tabs wicket:id='tabs'><div wicket:id='tablist' role='tablist'>"
                + "<button wicket:id='tabButtons' role='tab'><span wicket:id='tabLabel'></span></button>"
                + "</div><div wicket:id='tabPanels' role='tabpanel'><span wicket:id='panelContent'></span></div></ot-tabs>"));

        // then
        assertThat(tester.getTagByWicketId("tablist").getAttribute("role")).isEqualTo("tablist");
        assertThat(tester.getTagsByWicketId("tabLabel").get(0).getValue()).isEqualTo("Account");
        assertThat(tester.getTagsByWicketId("tabLabel").get(1).getValue()).isEqualTo("Password");
        assertThat(tester.getTagsByWicketId("panelContent").get(0).getValue()).isEqualTo("Content for Account");
        assertThat(tester.getTagsByWicketId("panelContent").get(1).getValue()).isEqualTo("Content for Password");
    }
}
