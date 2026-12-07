package dev.jbaby.wicket.oat.components;

import org.apache.wicket.MarkupContainer;
import org.apache.wicket.MetaDataKey;
import org.apache.wicket.Session;
import org.apache.wicket.markup.IMarkupResourceStreamProvider;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.resource.IResourceStream;
import org.apache.wicket.util.resource.StringResourceStream;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * OatUserMenu: the signed-in user's avatar and name, opening a menu with their links and Sign out; while signed out,
 * a Sign in link. MenuPage's menu has the detail ada@example.com and the links Profile (with an icon) and Settings.
 */
class OatUserMenuTest {

    // What WicketTester\'s home page shows
    private static final String HOME_PAGE = "mock.home.page";

    /** The signed-in user's name, kept in the session as an application would. */
    static final MetaDataKey<String> USER = new MetaDataKey<>() {
    };

    private static final String SIGN_OUT = "user:dropdown:menu:signOut";

    private final WicketTester tester = new WicketTester();

    // --- Signed out ---

    @Test
    void givenNoOneSignedIn_whenRendered_thenItIsASignInLinkWithoutTheMenu() {
        // given: no user in the session

        // when
        tester.startPage(MenuPage.class);

        // then
        TagTester signIn = tester.getTagByWicketId("signIn");
        assertThat(signIn.getValue()).isEqualTo("Sign in");
        assertThat(signIn.getAttribute("class")).isEqualTo("button outline small");
        assertThat(tester.getTagByWicketId("dropdown")).isNull();
    }

    @Test
    void givenNoOneSignedIn_whenSignInIsClicked_thenTheSignInPageShows() {
        // given
        tester.startPage(MenuPage.class);

        // when
        tester.clickLink("user:signIn");

        // then
        assertThat(tester.getLastResponseAsString()).contains("<h1>Sign in</h1>");
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(classes = {SignInPage.class, ThemedSignInPage.class})
    void givenNoOneSignedIn_whenTheSignInPageOrOneBuiltOnItRenders_thenThereIsNoSignInLink(Class<? extends WebPage> signInPage) {
        // given: no user in the session

        // when
        tester.startPage(signInPage);

        // then
        assertThat(tester.getTagByWicketId("signIn")).isNull();
        assertThat(tester.getTagByWicketId("dropdown")).isNull();
    }

    @Test
    void givenNoSignInPageAndNoOneSignedIn_whenRendered_thenItShowsNothing() {
        // given
        OatUserMenu menu = new OatUserMenu("user", Model.of((String) null));

        // when
        tester.startComponentInPage(menu);

        // then
        assertThat(tester.getTagByWicketId("signIn")).isNull();
        assertThat(tester.getTagByWicketId("dropdown")).isNull();
    }

    // --- The button ---

    @Test
    void givenAdaSignedIn_whenRendered_thenTheButtonShowsHerInitialsAndNameInsteadOfTheSignInLink() {
        // given
        signIn("Ada Lovelace");

        // when
        tester.startPage(MenuPage.class);

        // then
        assertThat(value("initials")).isEqualTo("AL");
        assertThat(value("name")).isEqualTo("Ada Lovelace");
        assertThat(tester.getTagByWicketId("signIn")).isNull();
    }

    @Test
    void givenAdaSignedIn_whenRendered_thenTheButtonIsNamedByItsContentWithAccountForScreenReadersOnly() {
        // given
        signIn("Ada Lovelace");

        // when
        tester.startPage(MenuPage.class);

        // then
        assertThat(tester.getTagByWicketId("trigger").getAttribute("aria-label")).isNull();
        assertThat(value("before")).isEqualTo("Account: ");
        assertThat(value("after")).isEmpty();
    }

    @Test
    void givenAdaSignedIn_whenRendered_thenTheButtonOpensTheMenu() {
        // given
        signIn("Ada Lovelace");

        // when
        tester.startPage(MenuPage.class);

        // then
        TagTester trigger = tester.getTagByWicketId("trigger");
        TagTester menu = tester.getTagByWicketId("menu");
        assertThat(trigger.getAttribute("popovertarget")).isEqualTo(menu.getAttribute("id"));
        assertThat(trigger.getAttribute("aria-haspopup")).isEqualTo("menu");
        assertThat(trigger.getAttribute("aria-expanded")).isEqualTo("false");
        assertThat(menu.getAttribute("role")).isEqualTo("menu");
    }

    @Test
    void givenAPicture_whenRendered_thenItCoversTheInitialsAsADecorativeImage() {
        // given
        OatUserMenu menu = new OatUserMenu("user", Model.of("Ada Lovelace")).setPicture(Model.of("/ada.png"));

        // when
        tester.startComponentInPage(menu);

        // then
        TagTester img = tester.getTagByWicketId("img");
        assertThat(img.getAttribute("src")).isEqualTo("/ada.png");
        assertThat(img.getAttribute("alt")).isEmpty();
        assertThat(value("initials")).isEqualTo("AL");
    }

    @Test
    void givenSomeoneSignedInWithoutAName_whenRendered_thenTheButtonShowsAQuestionMarkAndNoName() {
        // given
        OatUserMenu menu = new OatUserMenu("user", Model.of((String) null)) {
            @Override
            protected boolean isSignedIn() {
                return true;
            }
        };

        // when
        tester.startComponentInPage(menu);

        // then
        assertThat(tester.getTagByWicketId("dropdown")).isNotNull();
        assertThat(value("before")).isEqualTo("Account: ");
        assertThat(value("initials")).isEqualTo("?");
        assertThat(tester.getTagByWicketId("trigger").getValue()).doesNotContain("null");
    }

    @Test
    void givenAPageRenderedWhileSignedOut_whenGraceSignsInAndItRendersAgain_thenTheButtonShowsHer() {
        // given
        tester.startPage(MenuPage.class);
        signIn("Grace Hopper");

        // when
        tester.startPage(tester.getLastRenderedPage());

        // then
        assertThat(value("name")).isEqualTo("Grace Hopper");
        assertThat(value("initials")).isEqualTo("GH");
    }

    // --- The menu ---

    @Test
    void givenAdaSignedIn_whenRendered_thenTheMenuShowsHerNameAndDetail() {
        // given
        signIn("Ada Lovelace");

        // when
        tester.startPage(ProfilePage.class);

        // then
        assertThat(value("menuName")).isEqualTo("Ada Lovelace");
        assertThat(value("detail")).isEqualTo("ada@example.com");
    }

    @Test
    void givenTwoLinks_whenRendered_thenTheMenuItemsAreTheLinksAndSignOutWithASeparatorBetween() {
        // given
        signIn("Ada Lovelace");

        // when
        tester.startPage(ProfilePage.class);

        // then
        assertThat(menuItems()).extracting(item -> item.getChild("wicket:id", "label").getValue()).containsExactly("Profile", "Settings", "Sign out");
        assertThat(tester.getTagByWicketId("linksEnd")).isNotNull();
    }

    @Test
    void givenTheProfilePageShown_whenRendered_thenTheProfileLinkIsTheCurrentPage() {
        // given
        signIn("Ada Lovelace");

        // when
        tester.startPage(ProfilePage.class);

        // then
        assertThat(menuItems()).extracting(item -> item.getAttribute("aria-current")).containsExactly("page", null, null);
    }

    @Test
    void givenALinkWithAnIconAndOneWithout_whenRendered_thenOnlyTheFirstHasAnIcon() {
        // given
        signIn("Ada Lovelace");

        // when
        tester.startPage(ProfilePage.class);

        // then
        assertThat(menuItems().get(0).getChild("wicket:id", "icon").getName()).isEqualTo("svg");
        assertThat(menuItems().get(1).getChild("wicket:id", "icon")).isNull();
    }

    @Test
    void givenNoLinksNorDetail_whenRendered_thenTheMenuHoldsTheNameAndSignOutAlone() {
        // given
        OatUserMenu menu = new OatUserMenu("user", Model.of("Ada Lovelace"));

        // when
        tester.startComponentInPage(menu);

        // then
        assertThat(tester.getTagByWicketId("detail")).isNull();
        assertThat(tester.getTagByWicketId("linksEnd")).isNull();
        assertThat(menuItems()).hasSize(1);
    }

    @Test
    void givenALinkWithAnIconOatDoesNotShip_whenTheIconIsSet_thenItIsRejectedRightAway() {
        // given
        OatUserMenu.MenuLink profile = new OatUserMenu("user", Model.of("Ada Lovelace")).addLink("Profile", MenuPage.class);

        // when
        Throwable thrown = catchThrowable(() -> profile.setIcon("no-such-icon"));

        // then
        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void givenAGermanUser_whenRendered_thenTheTextsAreInGerman() {
        // given
        tester.getSession().setLocale(Locale.GERMAN);

        // when
        tester.startComponentInPage(new OatUserMenu("user", Model.of("Ada Lovelace")));

        // then
        assertThat(value("before")).isEqualTo("Konto: ");
        assertThat(tester.getLastResponseAsString()).contains("Abmelden");
    }

    // --- Signing out ---

    @Test
    void givenAdaSignedIn_whenRendered_thenSignOutIsAFormThatPosts() {
        // given
        signIn("Ada Lovelace");

        // when
        tester.startPage(MenuPage.class);

        // then
        TagTester form = tester.getTagByWicketId("signOut");
        assertThat(form.getName()).isEqualTo("form");
        assertThat(form.getAttribute("method")).isEqualTo("post");
    }

    @Test
    void givenAdaSignedIn_whenSheSignsOut_thenTheSessionIsGoneAndTheHomePageShows() {
        // given
        signIn("Ada Lovelace");
        tester.startPage(MenuPage.class);

        // when
        tester.submitForm(SIGN_OUT);

        // then
        assertThat(tester.getLastResponseAsString()).contains(HOME_PAGE);
        assertThat(tester.getSession().getMetaData(USER)).isNull();
    }

    @Test
    void givenAdaSignedIn_whenSignOutIsPostedFromAnotherSite_thenItIsForbiddenAndSheStaysSignedIn() {
        // given: a form on another site posting here, the browser sending the session cookie along.
        // The header is in lower case, as WicketTester's request matches header names exactly, unlike a servlet container
        signIn("Ada Lovelace");
        tester.startPage(MenuPage.class);
        tester.getRequest().addHeader("sec-fetch-site", "cross-site");

        // when
        tester.submitForm(SIGN_OUT);

        // then
        assertThat(tester.getLastResponse().getStatus()).isEqualTo(403);
        assertThat(tester.getSession().getMetaData(USER)).isEqualTo("Ada Lovelace");
    }

    @Test
    void givenAdaSignedIn_whenSignOutIsPostedFromTheApplicationsOwnPage_thenSheIsSignedOut() {
        // given
        signIn("Ada Lovelace");
        tester.startPage(MenuPage.class);
        tester.getRequest().addHeader("sec-fetch-site", "same-origin");

        // when
        tester.submitForm(SIGN_OUT);

        // then
        assertThat(tester.getLastResponseAsString()).contains(HOME_PAGE);
        assertThat(tester.getSession().getMetaData(USER)).isNull();
    }

    @Test
    void givenAPageStillOpenAfterTheSessionExpired_whenSignOutIsPosted_thenTheHomePageShows() {
        // given: signed out meanwhile, so the stateless page is built again without the menu
        signIn("Ada Lovelace");
        tester.startPage(MenuPage.class);
        signIn(null);

        // when
        tester.submitForm(SIGN_OUT);

        // then
        assertThat(tester.getLastResponseAsString()).contains(HOME_PAGE);
    }

    @Test
    void givenAMenuThatSignsOutItsOwnWay_whenSignOutIsPosted_thenItsSignOutRunsAndThenWhatFollows() {
        // given
        StringBuilder calls = new StringBuilder();
        tester.startComponentInPage(new OatUserMenu("user", Model.of("Ada Lovelace")) {
            @Override
            protected void signOut() {
                calls.append("signOut ");
            }

            @Override
            protected void onSignedOut() {
                calls.append("onSignedOut");
            }
        });

        // when
        tester.submitForm(SIGN_OUT);

        // then
        assertThat(calls).hasToString("signOut onSignedOut");
    }

    // --- The page ---

    @Test
    void givenAdaSignedIn_whenAPageWithTheMenuRenders_thenThePageStaysStateless() {
        // given
        signIn("Ada Lovelace");

        // when
        MenuPage page = tester.startPage(MenuPage.class);

        // then
        assertThat(page.isPageStateless()).isTrue();
    }

    @Test
    void givenANameAndPictureThatCountTheirLoads_whenRendered_thenEachIsLoadedOnce() {
        // given
        AtomicInteger nameLoads = new AtomicInteger();
        AtomicInteger pictureLoads = new AtomicInteger();
        OatUserMenu menu = new OatUserMenu("user", () -> {
            nameLoads.incrementAndGet();
            return "Ada Lovelace";
        }).setPicture(() -> {
            pictureLoads.incrementAndGet();
            return "/ada.png";
        });

        // when
        tester.startComponentInPage(menu);

        // then
        assertThat(nameLoads).hasValue(1);
        assertThat(pictureLoads).hasValue(1);
    }

    private void signIn(String name) {
        tester.getSession().setMetaData(USER, name);
    }

    private String value(String wicketId) {
        return tester.getTagByWicketId(wicketId).getValue();
    }

    private List<TagTester> menuItems() {
        return TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "role", "menuitem", false);
    }

    /** A page with the user menu; stateless, as a public page or a sign-in page is. */
    public static class MenuPage extends WebPage implements IMarkupResourceStreamProvider {

        public MenuPage() {
            OatUserMenu user = new OatUserMenu("user", () -> Session.get().getMetaData(USER));
            user.setDetail(Model.of("ada@example.com"));
            user.addLink("Profile", ProfilePage.class).setIcon("user");
            user.addLink("Settings", MenuPage.class);
            user.setSignInPage(SignInPage.class);
            add(user);
        }

        @Override
        public IResourceStream getMarkupResourceStream(MarkupContainer container, Class<?> containerClass) {
            return new StringResourceStream("<html><body><div wicket:id='user'></div></body></html>");
        }
    }

    public static class SignInPage extends MenuPage {

        @Override
        public IResourceStream getMarkupResourceStream(MarkupContainer container, Class<?> containerClass) {
            return new StringResourceStream("<html><body><h1>Sign in</h1><div wicket:id='user'></div></body></html>");
        }
    }

    public static class ProfilePage extends MenuPage {
    }

    /** The application's own sign-in page, built on another one. */
    public static class ThemedSignInPage extends SignInPage {
    }
}
