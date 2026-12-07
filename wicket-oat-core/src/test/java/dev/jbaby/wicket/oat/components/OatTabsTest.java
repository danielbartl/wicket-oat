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
        tester.assertLabel("tabs:tablist:tabButtons:0:tabLabel", "Account");
        tester.assertLabel("tabs:tablist:tabButtons:1:tabLabel", "Password");
        tester.assertLabel("tabs:tabPanels:0:panelContent", "Content for Account");
        tester.assertLabel("tabs:tabPanels:1:panelContent", "Content for Password");
    }
}
