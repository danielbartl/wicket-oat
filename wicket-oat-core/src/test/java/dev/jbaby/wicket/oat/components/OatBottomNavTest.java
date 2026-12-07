package dev.jbaby.wicket.oat.components;

import dev.jbaby.wicket.oat.components.BottomNavItem.Icon;
import org.apache.wicket.Page;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.markup.html.AjaxLink;
import org.apache.wicket.authorization.IAuthorizationStrategy;
import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.link.AbstractLink;
import org.apache.wicket.model.Model;
import org.apache.wicket.request.component.IRequestableComponent;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * OatBottomNav: a mobile app's tab bar, each tab a link to a page with an icon and a label, the current page's tab
 * marked, and optionally a round primary button in it and badges on the tabs.
 * MobileTestPage's bar has Today, Add absence (the primary button), Team (also current on Member) and Secret.
 */
class OatBottomNavTest {

    private static final String NAV = "<nav wicket:id='nav'></nav>";
    private static final String SVG = "<svg viewBox=\"0 0 24 24\" fill=\"none\" stroke=\"currentColor\"><path d=\"M5 12h14\"/></svg>";

    private final WicketTester tester = new WicketTester();

    @BeforeEach
    void theUserMayNotOpenTheSecretPage() {
        tester.getApplication().getSecuritySettings().setAuthorizationStrategy(new IAuthorizationStrategy.AllowAllAuthorizationStrategy() {
            @Override
            public <T extends IRequestableComponent> boolean isInstantiationAuthorized(Class<T> componentClass) {
                return componentClass != MobileTestPage.Secret.class;
            }
        });
    }

    // --- Tabs ---

    @Test
    void givenThreeTabs_whenRendered_thenTheyAreLinksWithTheirLabelsInAListInANav() {
        // given
        OatBottomNav nav = new OatBottomNav("nav", List.of(tab("Today", MobileTestPage.Today.class), tab("Team", MobileTestPage.Team.class),
                tab("Member", MobileTestPage.Member.class)));

        // when
        tester.startComponentInPage(nav, Markup.of(NAV));

        // then
        TagTester bar = tester.getTagByWicketId("nav");
        assertThat(bar.getName()).isEqualTo("nav");
        assertThat(bar.getAttribute("class")).isEqualTo("oat-bottom-nav");
        assertThat(tester.getLastResponseAsString()).contains("<ul>", "<li wicket:id=\"items\">");
        assertThat(links()).hasSize(3).allMatch(link -> "a".equals(link.getName()));
        assertThat(tags("label")).extracting(TagTester::getValue).containsExactly("Today", "Team", "Member");
    }

    @Test
    void givenTabsForPages_whenRendered_thenEachLinksToItsPageWithItsParameters() {
        // given
        OatBottomNav nav = new OatBottomNav("nav", List.of(tab("Today", MobileTestPage.Today.class),
                BottomNavItem.of("Member 7", MobileTestPage.Member.class, new PageParameters().add("id", 7)).withIcon(Icon.named("user"))));

        // when
        tester.startComponentInPage(nav, Markup.of(NAV));

        // then
        assertThat(links()).extracting(link -> link.getAttribute("href")).satisfiesExactly(
                href -> assertThat(href).endsWith("MobileTestPage$Today"),
                href -> assertThat(href).endsWith("MobileTestPage$Member?id=7"));
    }

    @Test
    void givenATabForAPageTheUserMayNotOpen_whenRendered_thenItIsLeftOut() {
        // given: MobileTestPage's Secret tab

        // when
        tester.startPage(MobileTestPage.Today.class);

        // then
        assertThat(links()).hasSize(3);
        assertThat(tester.getLastResponseAsString()).doesNotContain("Secret");
    }

    // --- The current tab ---

    @Test
    void givenTheTodayPage_whenRendered_thenTheTodayTabIsTheCurrentPage() {
        // given: MobileTestPage's bar

        // when
        tester.startPage(MobileTestPage.Today.class);

        // then
        assertThat(currents()).containsExactly("page", null, null);
    }

    @Test
    void givenTabsForOnePageWithDifferentParameters_whenThePageRendersWithTheSecondsParameters_thenOnlyTheSecondIsCurrent() {
        // given: Project 1 and Project 2, both for the Project page

        // when
        tester.startPage(MobileTestPage.Project.class, new PageParameters().add("id", 2));

        // then
        assertThat(currents()).containsExactly(null, "page");
    }

    @Test
    void givenATabWithARuleIncludingAnotherPage_whenThatPageRenders_thenTheTabIsCurrent() {
        // given: the Team tab, whose rule includes the Member page

        // when
        tester.startPage(MobileTestPage.Member.class);

        // then: Today, Add absence, Team
        assertThat(currents()).containsExactly(null, null, "page");
    }

    // --- The primary button ---

    @Test
    void givenAPrimaryItem_whenRendered_thenItIsARoundButtonNamedOnlyForScreenReaders() {
        // given: MobileTestPage's Add absence

        // when
        tester.startPage(MobileTestPage.Today.class);

        // then
        TagTester add = links().get(1);
        assertThat(add.getAttribute("class")).isEqualTo("button oat-fab");
        assertThat(add.getAttribute("aria-label")).isEqualTo("Add absence");
        assertThat(add.getValue()).doesNotContain("wicket:id=\"label\"").doesNotContain("Add absence");
    }

    @Test
    void givenAPrimaryItem_whenRendered_thenTheOtherTabsArePlainLinksWithAVisibleLabel() {
        // given: MobileTestPage's Add absence

        // when
        tester.startPage(MobileTestPage.Today.class);

        // then
        TagTester today = links().get(0);
        assertThat(today.getAttribute("class")).isNull();
        assertThat(today.getAttribute("aria-label")).isNull();
        assertThat(today.getValue()).contains(">Today<");
    }

    @Test
    void givenAPrimaryItem_whenItsPageRenders_thenNoTabIsCurrent() {
        // given: MobileTestPage's Add absence

        // when
        tester.startPage(MobileTestPage.Add.class);

        // then
        assertThat(currents()).containsOnlyNulls();
    }

    @Test
    void givenAPrimaryItemWithoutAnIcon_whenRendered_thenItFailsAsTheButtonNeedsOne() {
        // given
        OatBottomNav nav = new OatBottomNav("nav", List.of(BottomNavItem.of("Add", MobileTestPage.Add.class).asPrimary()));

        // when
        Throwable thrown = catchThrowable(() -> tester.startComponentInPage(nav, Markup.of(NAV)));

        // then
        assertThat(thrown).hasStackTraceContaining("needs one");
    }

    // --- Badges and icons ---

    @Test
    void givenBadgesOfThreeNothingAndZero_whenRendered_thenOnlyTheThreeShows() {
        // given
        OatBottomNav nav = new OatBottomNav("nav", List.of(
                tab("Inbox", MobileTestPage.Today.class).withBadge(() -> 3),
                tab("Team", MobileTestPage.Team.class).withBadge(() -> null),
                tab("Member", MobileTestPage.Member.class).withBadge(Model.of(0)),
                tab("Add", MobileTestPage.Add.class)));

        // when
        tester.startComponentInPage(nav, Markup.of(NAV));

        // then
        assertThat(withClass("badge")).extracting(TagTester::getValue).containsExactly("3");
    }

    @Test
    void givenASpriteSymbolAnInlineSvgAnOatIconAndNoIcon_whenRendered_thenTheThreeIconsAreDrawnHiddenFromScreenReaders() {
        // given
        OatBottomNav nav = new OatBottomNav("nav", List.of(
                BottomNavItem.of("Today", MobileTestPage.Today.class).withIcon(Icon.sprite("calendar")),
                BottomNavItem.of("Team", MobileTestPage.Team.class).withIcon(Icon.svg(SVG)),
                BottomNavItem.of("Member", MobileTestPage.Member.class).withIcon(Icon.named("user")),
                BottomNavItem.of("Add", MobileTestPage.Add.class)));

        // when
        tester.startComponentInPage(nav, Markup.of(NAV));

        // then: the inline svg is the app's own markup, so it isn't escaped
        List<TagTester> icons = withClass("oat-bottom-nav-icon");
        assertThat(icons).hasSize(3).allMatch(icon -> "true".equals(icon.getAttribute("aria-hidden")));
        assertThat(icons.get(0).getValue()).isEqualTo("<svg aria-hidden=\"true\" focusable=\"false\"><use href=\"#calendar\"/></svg>");
        assertThat(icons.get(1).getValue()).isEqualTo(SVG);
        assertThat(icons.get(2).getValue()).startsWith("<svg class=\"oat-icon\"").contains("stroke=\"currentColor\"");
    }

    @Test
    void givenASpriteIdWithMarkupInIt_whenRendered_thenItIsEscaped() {
        // given
        OatBottomNav nav = new OatBottomNav("nav", List.of(BottomNavItem.of("Today", MobileTestPage.Today.class).withIcon(Icon.sprite("a\"><script>"))));

        // when
        tester.startComponentInPage(nav, Markup.of(NAV));

        // then
        assertThat(tester.getLastResponseAsString()).contains("href=\"#a&quot;&gt;&lt;script&gt;\"").doesNotContain("<script>");
    }

    @Test
    void givenAnIconNameOatDoesNotShip_whenAnIconIsMadeOfIt_thenItIsRejected() {
        // given
        String name = "no-such-icon";

        // when
        Throwable thrown = catchThrowable(() -> Icon.named(name));

        // then
        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    // --- The bar ---

    @Test
    void givenNoName_whenRendered_thenTheNavIsNamedMain() {
        // given
        OatBottomNav nav = new OatBottomNav("nav", List.of(tab("Today", MobileTestPage.Today.class)));

        // when
        tester.startComponentInPage(nav, Markup.of(NAV));

        // then
        assertThat(tester.getTagByWicketId("nav").getAttribute("aria-label")).isEqualTo("Main");
    }

    @Test
    void givenNoNameAndAGermanUser_whenRendered_thenTheNavIsNamedInGerman() {
        // given
        tester.getSession().setLocale(Locale.GERMANY);
        OatBottomNav nav = new OatBottomNav("nav", List.of(tab("Today", MobileTestPage.Today.class)));

        // when
        tester.startComponentInPage(nav, Markup.of(NAV));

        // then
        assertThat(tester.getTagByWicketId("nav").getAttribute("aria-label")).isEqualTo("Hauptmenü");
    }

    @Test
    void givenANameSetInJava_whenRendered_thenTheNavHasIt() {
        // given
        OatBottomNav nav = new OatBottomNav("nav", List.of(tab("Today", MobileTestPage.Today.class))).setLabel("Sections");

        // when
        tester.startComponentInPage(nav, Markup.of(NAV));

        // then
        assertThat(tester.getTagByWicketId("nav").getAttribute("aria-label")).isEqualTo("Sections");
    }

    @Test
    void givenANameInTheMarkup_whenRendered_thenTheNavKeepsIt() {
        // given
        OatBottomNav nav = new OatBottomNav("nav", List.of(tab("Today", MobileTestPage.Today.class)));

        // when
        tester.startComponentInPage(nav, Markup.of("<nav wicket:id='nav' aria-label='Time off'></nav>"));

        // then
        assertThat(tester.getTagByWicketId("nav").getAttribute("aria-label")).isEqualTo("Time off");
    }

    @Test
    void givenABar_whenRendered_thenItIsLeftToTheCssToHideItOnWideScreens() {
        // given
        OatBottomNav nav = new OatBottomNav("nav", List.of(tab("Today", MobileTestPage.Today.class)));

        // when
        tester.startComponentInPage(nav, Markup.of(NAV));

        // then
        assertThat(tester.getTagByWicketId("nav").hasAttribute("data-always-visible")).isFalse();
    }

    @Test
    void givenABarAlwaysVisible_whenRendered_thenItIsMarkedToStayVisibleOnWideScreens() {
        // given
        OatBottomNav nav = new OatBottomNav("nav", List.of(tab("Today", MobileTestPage.Today.class))).setAlwaysVisible(true);

        // when
        tester.startComponentInPage(nav, Markup.of(NAV));

        // then
        assertThat(tester.getTagByWicketId("nav").hasAttribute("data-always-visible")).isTrue();
    }

    @Test
    void givenABarWithAjaxLinksOfItsOwn_whenATabIsClicked_thenItsActionRuns() {
        // given
        List<String> clicked = new ArrayList<>();
        tester.startComponentInPage(new OatBottomNav("nav", List.of(tab("Today", MobileTestPage.Today.class))) {
            @Override
            protected AbstractLink newLink(String id, BottomNavItem item) {
                return new AjaxLink<Void>(id) {
                    @Override
                    public void onClick(AjaxRequestTarget target) {
                        clicked.add(item.label().getObject());
                    }
                };
            }
        }, Markup.of(NAV));

        // when
        tester.clickLink("nav:items:0:link");

        // then
        assertThat(clicked).containsExactly("Today");
    }

    // --- Items ---

    @Test
    void givenAnItemMadeWithParameters_whenTheParametersAreChanged_thenTheItemKeepsItsOwn() {
        // given
        PageParameters parameters = new PageParameters().add("id", 1);
        BottomNavItem item = BottomNavItem.of("Project", MobileTestPage.Today.class, parameters);

        // when
        parameters.set("id", 2);

        // then
        assertThat(item.parameters().get("id").toInt()).isEqualTo(1);
    }

    @Test
    void givenAnItemWithParameters_whenTheParametersItGivesAreChanged_thenTheItemKeepsItsOwn() {
        // given
        BottomNavItem item = BottomNavItem.of("Project", MobileTestPage.Today.class, new PageParameters().add("id", 1));

        // when
        item.parameters().set("id", 3);

        // then
        assertThat(item.parameters().get("id").toInt()).isEqualTo(1);
    }

    @Test
    void givenAnItem_whenMadePrimary_thenThePrimaryItemIsANewOneAndTheItemStaysAsItWas() {
        // given
        BottomNavItem item = BottomNavItem.of("Add", MobileTestPage.Add.class);

        // when
        BottomNavItem primary = item.asPrimary();

        // then
        assertThat(primary.primary()).isTrue();
        assertThat(item.primary()).isFalse();
    }

    private static BottomNavItem tab(String label, Class<? extends Page> page) {
        return BottomNavItem.of(label, page).withIcon(Icon.named("calendar"));
    }

    private List<TagTester> tags(String wicketId) {
        return TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "wicket:id", wicketId, false);
    }

    private List<TagTester> links() {
        return tags("link");
    }

    private List<String> currents() {
        return links().stream().map(link -> link.getAttribute("aria-current")).toList();
    }

    private List<TagTester> withClass(String cssClass) {
        return TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "class", cssClass, false);
    }
}
