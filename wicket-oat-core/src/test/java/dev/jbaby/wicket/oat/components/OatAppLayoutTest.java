package dev.jbaby.wicket.oat.components;

import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** OatAppLayout: the page frame of an application, with a top bar, a sidebar menu and the page's content. */
class OatAppLayoutTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenNoTitleOfItsOwn_whenRendered_thenTheTopBarShowsTheDefaultTitle() {
        // given
        LayoutWithAHomeLink page = new LayoutWithAHomeLink();

        // when
        tester.startPage(page);

        // then
        tester.assertLabel("appTitle", "Wicket Oat Application");
    }

    @Test
    void givenALayout_whenRendered_thenTheTopBarIsAHeaderMarkedAsOatsTopNav() {
        // given
        LayoutWithAHomeLink page = new LayoutWithAHomeLink();

        // when
        tester.startPage(page);

        // then
        TagTester topNav = tester.getTagByWicketId("topNav");
        assertThat(topNav.getName()).isEqualTo("header");
        assertThat(topNav.hasAttribute("data-topnav")).isTrue();
    }

    public static class LayoutWithAHomeLink extends OatAppLayout {
        @Override
        protected IModel<List<MenuItem>> sidebarMenuItemsModel() {
            return Model.ofList(List.of(new MenuItem("Home", LayoutWithAHomeLink.class)));
        }
    }
}
