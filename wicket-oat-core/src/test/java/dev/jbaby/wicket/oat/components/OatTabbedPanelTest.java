package dev.jbaby.wicket.oat.components;

import dev.jbaby.wicket.oat.Oat;
import org.apache.wicket.MarkupContainer;
import org.apache.wicket.extensions.markup.html.tabs.AbstractTab;
import org.apache.wicket.extensions.markup.html.tabs.ITab;
import org.apache.wicket.markup.IMarkupResourceStreamProvider;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.panel.Panel;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.resource.IResourceStream;
import org.apache.wicket.util.resource.StringResourceStream;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** OatTabbedPanel: Wicket's TabbedPanel as Oat's tabs, creating a tab's panel only when the tab is shown. */
class OatTabbedPanelTest {

    private final WicketTester tester = new WicketTester();
    private final List<String> created = new ArrayList<>();

    @Test
    void givenTwoTabs_whenRendered_thenTheyAreATabListWithTheFirstSelected() {
        // given
        OatTabbedPanel<ITab> account = new OatTabbedPanel<>("tabs", List.of(tab("Profile"), tab("Settings")));

        // when
        tester.startComponentInPage(account);

        // then
        assertThat(TagTester.createTagByAttribute(tester.getLastResponseAsString(), "role", "tablist")).isNotNull();
        assertThat(tabs()).extracting(TagTester::getValue)
                .containsExactly("<span wicket:id=\"title\">Profile</span>", "<span wicket:id=\"title\">Settings</span>");
        assertThat(tabs()).extracting(tab -> tab.getAttribute("aria-selected")).containsExactly("true", "false");
    }

    @Test
    void givenTwoTabs_whenRendered_thenOnlyTheFirstsPanelIsCreatedAndShownAsTheTabPanelItControls() {
        // given
        OatTabbedPanel<ITab> account = new OatTabbedPanel<>("tabs", List.of(tab("Profile"), tab("Settings")));

        // when
        tester.startComponentInPage(account);

        // then
        TagTester panel = TagTester.createTagByAttribute(tester.getLastResponseAsString(), "role", "tabpanel");
        assertThat(panel.getValue()).contains("Profile content");
        assertThat(tabs().get(0).getAttribute("aria-controls")).isEqualTo(panel.getAttribute("id"));
        assertThat(created).containsExactly("Profile");
    }

    @Test
    void givenTwoTabs_whenRendered_thenTabbedPanelsOwnClassesAreLeftOut() {
        // given
        OatTabbedPanel<ITab> account = new OatTabbedPanel<>("tabs", List.of(tab("Profile"), tab("Settings")));

        // when
        tester.startComponentInPage(account);

        // then
        assertThat(tester.getLastResponseAsString()).doesNotContain("tab-row").doesNotContain("class=\"tab0");
    }

    @Test
    void givenTheFirstTabShown_whenTheSecondIsClicked_thenItsPanelIsCreatedAndReplacesTheFirstOverAjax() {
        // given
        tester.startComponentInPage(new OatTabbedPanel<>("tabs", List.of(tab("Profile"), tab("Settings"))));

        // when
        tester.clickLink("tabs:tabs-container:tabs:1:link");

        // then
        tester.assertComponentOnAjaxResponse("tabs");
        assertThat(created).containsExactly("Profile", "Settings");
        assertThat(tabs()).extracting(tab -> tab.getAttribute("aria-selected")).containsExactly("false", "true");
        assertThat(tester.getLastResponseAsString()).contains("Settings content").doesNotContain("Profile content");
    }

    @Test
    void givenTheSelectedTabInAModel_whenRendered_thenThatTabsPanelIsTheOneCreated() {
        // given
        OatTabbedPanel<ITab> account = new OatTabbedPanel<>("tabs", List.of(tab("Profile"), tab("Settings")), Model.of(1));

        // when
        tester.startComponentInPage(account);

        // then
        assertThat(created).containsExactly("Settings");
    }

    @Test
    void givenTheSelectedTabInAModel_whenAnotherTabIsClicked_thenTheModelIsUpdated() {
        // given
        Model<Integer> selected = Model.of(1);
        tester.startComponentInPage(new OatTabbedPanel<>("tabs", List.of(tab("Profile"), tab("Settings")), selected));

        // when
        tester.clickLink("tabs:tabs-container:tabs:0:link");

        // then
        assertThat(selected.getObject()).isZero();
    }

    @Test
    void givenAHiddenTab_whenRendered_thenItIsLeftOut() {
        // given
        ITab hidden = new AbstractTab(Model.of("Admin")) {
            @Override
            public WebMarkupContainer getPanel(String panelId) {
                return new TextPanel(panelId, "Admin content");
            }

            @Override
            public boolean isVisible() {
                return false;
            }
        };

        // when
        tester.startComponentInPage(new OatTabbedPanel<>("tabs", List.of(tab("Profile"), hidden)));

        // then
        assertThat(tabs()).hasSize(1);
    }

    /** A tab showing its title and "content", recording when its panel is created. */
    private ITab tab(String title) {
        return Oat.tab(title, id -> {
            created.add(title);
            return new TextPanel(id, title + " content");
        });
    }

    private List<TagTester> tabs() {
        return TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "role", "tab", false);
    }

    /** A panel showing a text. */
    public static class TextPanel extends Panel implements IMarkupResourceStreamProvider {

        public TextPanel(String id, String text) {
            super(id);
            add(new Label("text", text));
        }

        @Override
        public IResourceStream getMarkupResourceStream(MarkupContainer container, Class<?> containerClass) {
            return new StringResourceStream("<wicket:panel><p wicket:id='text'></p></wicket:panel>");
        }
    }
}
