package dev.jbaby.wicket.oat.components;

import dev.jbaby.wicket.oat.Oat;
import org.apache.wicket.Component;
import org.apache.wicket.authorization.IAuthorizationStrategy;
import org.apache.wicket.markup.Markup;
import org.apache.wicket.model.Model;
import org.apache.wicket.request.component.IRequestableComponent;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class LayoutAndNavigationTest {

    private WicketTester tester;

    @BeforeEach
    void setUp() {
        tester = new WicketTester();
        tester.getApplication().getSecuritySettings().setAuthorizationStrategy(new IAuthorizationStrategy.AllowAllAuthorizationStrategy() {
            @Override
            public <T extends IRequestableComponent> boolean isInstantiationAuthorized(Class<T> componentClass) {
                return componentClass != ParamLayoutPage.SecretPage.class;
            }
        });
    }

    private List<TagTester> menuLinks() {
        return TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "wicket:id", "link", false);
    }

    @Test
    void bookmarkableLayoutPagesReceiveTheirParameters() {
        ParamLayoutPage page = tester.startPage(ParamLayoutPage.class, new PageParameters().add("id", 2));
        assertThat(page.getPageParameters().get("id").toInt()).isEqualTo(2);
    }

    @Test
    void parameterizedMenuItemsAreActiveOnlyForTheirParameters() {
        tester.startPage(ParamLayoutPage.class, new PageParameters().add("id", 2));

        assertThat(menuLinks()).extracting(l -> l.getAttribute("aria-current")).containsExactly(null, "page");
        assertThat(menuLinks().get(0).getAttribute("href")).contains("id=1");
    }

    @Test
    void menuItemsForPagesTheUserMayNotOpenAreLeftOut() {
        tester.startPage(ParamLayoutPage.class, new PageParameters().add("id", 1));

        assertThat(menuLinks()).hasSize(2);
        assertThat(tester.getLastResponseAsString()).doesNotContain("Secret");
    }

    @Test
    void menuLinksCanBeOtherLinksAndTheSidebarReRendered() {
        AjaxMenuPage page = tester.startPage(AjaxMenuPage.class);
        tester.assertLabel("sidebar:menuItems:0:link:label", "Reports");
        // Still marked as the current page
        assertThat(tester.getTagByWicketId("link").getAttribute("aria-current")).isEqualTo("page");

        tester.clickLink("sidebar:menuItems:0:link");

        assertThat(page.clicked).containsExactly("Reports");
        tester.assertComponentOnAjaxResponse(page.getSidebar());
    }

    @Test
    void layoutIsSizedForPhones() {
        tester.startPage(ParamLayoutPage.class, new PageParameters().add("id", 1));

        // Without it, phones render the page at desktop width and Oat's layout never collapses the sidebar
        assertThat(tester.getLastResponseAsString()).contains("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\"/>");
    }

    @Test
    void layoutTextsComeFromResources() {
        tester.startPage(ParamLayoutPage.class, new PageParameters().add("id", 1));

        tester.assertLabel("appTitle", "Wicket Oat Application");
        assertThat(tester.getLastResponseAsString()).contains("aria-label=\"Toggle menu\"");
    }
}
