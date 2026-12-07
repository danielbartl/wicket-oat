package dev.jbaby.wicket.oat.components;

import dev.jbaby.wicket.oat.LayoutTestPage;
import org.apache.wicket.authorization.IAuthorizationStrategy;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.request.component.IRequestableComponent;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * OatAppLayout: the page frame of an application, with a top bar, a sidebar menu and the page's content. The menu
 * marks the current page, leaves out the pages the user may not open, and can group its links and show badges.
 */
class OatAppLayoutTest {

    private final WicketTester tester = new WicketTester();

    @BeforeEach
    void theUserMayNotOpenTheSecretPage() {
        MenuGroupsPage.unread = 3;
        tester.getApplication().getSecuritySettings().setAuthorizationStrategy(new IAuthorizationStrategy.AllowAllAuthorizationStrategy() {
            @Override
            public <T extends IRequestableComponent> boolean isInstantiationAuthorized(Class<T> componentClass) {
                return componentClass != ParamLayoutPage.SecretPage.class;
            }
        });
    }

    // --- The frame ---

    @Test
    void givenNoTitleOfItsOwn_whenRendered_thenTheTopBarShowsTheDefaultTitle() {
        // given
        LayoutWithAHomeLink page = new LayoutWithAHomeLink();

        // when
        tester.startPage(page);

        // then
        assertThat(tester.getTagByWicketId("appTitle").getValue()).isEqualTo("Wicket Oat Application");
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

    @Test
    void givenALayout_whenRendered_thenTheMenuToggleIsNamedFromTheResources() {
        // given
        LayoutWithAHomeLink page = new LayoutWithAHomeLink();

        // when
        tester.startPage(page);

        // then
        assertThat(tester.getLastResponseAsString()).contains("aria-label=\"Toggle menu\"");
    }

    @Test
    void givenALayout_whenRendered_thenPhonesShowItAtTheirWidthSoTheSidebarCollapses() {
        // given
        LayoutWithAHomeLink page = new LayoutWithAHomeLink();

        // when
        tester.startPage(page);

        // then
        assertThat(tester.getLastResponseAsString()).contains("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\"/>");
    }

    @Test
    void givenAnAustrianUser_whenALayoutPageRenders_thenThePagesLanguageIsAustrianGerman() {
        // given
        tester.getSession().setLocale(Locale.forLanguageTag("de-AT"));

        // when
        tester.startPage(LayoutTestPage.class);

        // then
        assertThat(TagTester.createTagByName(tester.getLastResponseAsString(), "html").getAttribute("lang")).isEqualTo("de-AT");
    }

    @Test
    void givenAGermanUser_whenALayoutPageRenders_thenItsFirstLinkSkipsToTheMainContentInGerman() {
        // given
        tester.getSession().setLocale(Locale.GERMANY);

        // when
        tester.startPage(LayoutTestPage.class);

        // then: before the navigation, so it is the first stop for Tab
        String html = tester.getLastResponseAsString();
        TagTester skip = TagTester.createTagByAttribute(html, "class", "oat-skip-link");
        assertThat(skip.getAttribute("href")).isEqualTo("#oat-main");
        assertThat(skip.getValue().replaceAll("<[^>]+>", "")).isEqualTo("Zum Inhalt springen");
        assertThat(TagTester.createTagByName(html, "main").getAttribute("id")).isEqualTo("oat-main");
        assertThat(html.indexOf("oat-skip-link")).isLessThan(html.indexOf("data-topnav"));
    }

    @Test
    void givenABookmarkableLayoutPage_whenOpenedWithParameters_thenThePageHasThem() {
        // given
        PageParameters project2 = new PageParameters().add("id", 2);

        // when
        ParamLayoutPage page = tester.startPage(ParamLayoutPage.class, project2);

        // then
        assertThat(page.getPageParameters().get("id").toInt()).isEqualTo(2);
    }

    // --- The menu ---

    @Test
    void givenMenuItemsForOnePageWithDifferentParameters_whenOneOfThemIsShown_thenOnlyItsItemIsTheCurrentPage() {
        // given
        PageParameters project2 = new PageParameters().add("id", 2);

        // when
        tester.startPage(ParamLayoutPage.class, project2);

        // then
        assertThat(tags("link")).extracting(link -> link.getAttribute("aria-current")).containsExactly(null, "page");
    }

    @Test
    void givenMenuItemsWithParameters_whenRendered_thenEachLinksToItsPageWithItsParameters() {
        // given
        PageParameters project2 = new PageParameters().add("id", 2);

        // when
        tester.startPage(ParamLayoutPage.class, project2);

        // then
        assertThat(tags("link").get(0).getAttribute("href")).contains("id=1");
    }

    @Test
    void givenAMenuItemForAPageTheUserMayNotOpen_whenRendered_thenItIsLeftOut() {
        // given
        PageParameters project1 = new PageParameters().add("id", 1);

        // when
        tester.startPage(ParamLayoutPage.class, project1);

        // then
        assertThat(tags("link")).hasSize(2);
        assertThat(tester.getLastResponseAsString()).doesNotContain("Secret");
    }

    @Test
    void givenMenuLinksThatAreAjaxLinks_whenRendered_thenTheyShowTheirLabelAndTheCurrentPageIsMarked() {
        // given
        AjaxMenuPage page = new AjaxMenuPage();

        // when
        tester.startPage(page);

        // then
        assertThat(tester.getTagByWicketId("label").getValue()).isEqualTo("Reports");
        assertThat(tester.getTagByWicketId("link").getAttribute("aria-current")).isEqualTo("page");
    }

    @Test
    void givenMenuLinksThatAreAjaxLinks_whenOneIsClicked_thenItsActionRunsAndCanRenderTheSidebarAgain() {
        // given
        AjaxMenuPage page = tester.startPage(AjaxMenuPage.class);

        // when
        tester.clickLink("sidebar:menuItems:0:link");

        // then
        assertThat(page.clicked).containsExactly("Reports");
        assertThat(tester.getTagByWicketId("sidebar")).as("the sidebar, rendered again").isNotNull();
    }

    // --- Groups and badges ---

    @Test
    void givenAGroupOfLinks_whenNoneOfItsPagesIsShown_thenItIsAClosedCollapsibleSection() {
        // given
        PageParameters home = new PageParameters().add("id", 1);

        // when
        tester.startPage(MenuGroupsPage.class, home);

        // then
        TagTester sales = tags("menuGroup").get(0);
        assertThat(sales.getName()).isEqualTo("details");
        assertThat(sales.getAttribute("open")).isNull();
        assertThat(tester.getLastResponseAsString()).contains("<summary wicket:id=\"label\">Sales</summary>");
        assertThat(tags("link")).hasSize(3);
    }

    @Test
    void givenAGroupWithOnlyPagesTheUserMayNotOpen_whenRendered_thenTheGroupIsLeftOut() {
        // given
        PageParameters home = new PageParameters().add("id", 1);

        // when
        tester.startPage(MenuGroupsPage.class, home);

        // then
        assertThat(tags("menuGroup")).hasSize(1);
        assertThat(tester.getLastResponseAsString()).doesNotContain("Admin").doesNotContain("Secret");
    }

    @Test
    void givenAGroupOfLinks_whenOneOfItsPagesIsShown_thenItIsOpenAndThatLinkIsTheCurrentPage() {
        // given
        PageParameters invoices = new PageParameters().add("id", 3);

        // when
        tester.startPage(MenuGroupsPage.class, invoices);

        // then
        assertThat(tags("menuGroup").get(0).getAttribute("open")).isEqualTo("open");
        assertThat(tags("link")).extracting(link -> link.getAttribute("aria-current")).containsExactly(null, null, "page");
    }

    @Test
    void givenACountAndATextAsBadges_whenRendered_thenBothShowAsOatBadges() {
        // given
        MenuGroupsPage.unread = 3;

        // when
        tester.startPage(MenuGroupsPage.class, new PageParameters().add("id", 1));

        // then
        assertThat(tags("menuBadge")).extracting(TagTester::getValue).containsExactly("3", "New");
        assertThat(tags("menuBadge")).allMatch(badge -> "badge".equals(badge.getAttribute("class")));
    }

    @Test
    void givenABadgeCountingZero_whenRendered_thenItIsLeftOut() {
        // given
        MenuGroupsPage.unread = 0;

        // when
        tester.startPage(MenuGroupsPage.class, new PageParameters().add("id", 1));

        // then
        assertThat(tags("menuBadge")).extracting(TagTester::getValue).containsExactly("New");
    }

    private List<TagTester> tags(String wicketId) {
        return TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "wicket:id", wicketId, false);
    }

    public static class LayoutWithAHomeLink extends OatAppLayout {
        @Override
        protected IModel<List<MenuItem>> sidebarMenuItemsModel() {
            return Model.ofList(List.of(new MenuItem("Home", LayoutWithAHomeLink.class)));
        }
    }
}
