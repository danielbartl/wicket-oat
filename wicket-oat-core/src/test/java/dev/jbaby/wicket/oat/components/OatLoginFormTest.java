package dev.jbaby.wicket.oat.components;

import dev.jbaby.wicket.oat.Oat;
import org.apache.wicket.MarkupContainer;
import org.apache.wicket.MetaDataKey;
import org.apache.wicket.RestartResponseAtInterceptPageException;
import org.apache.wicket.Session;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.markup.IMarkupResourceStreamProvider;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.util.resource.IResourceStream;
import org.apache.wicket.util.resource.StringResourceStream;
import org.apache.wicket.util.tester.FormTester;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * OatLoginForm: a username, a password and a Sign in button, signing in over Ajax. After signing in, the user
 * continues to the page they were going to, or to the home page, in a session with a new id.
 */
class OatLoginFormTest {

    private static final MetaDataKey<String> USER = new MetaDataKey<>() {
    };

    private final WicketTester tester = new WicketTester();

    @BeforeEach
    void inEnglish() {
        tester.getSession().setLocale(Locale.US);
    }

    @Test
    void givenALoginForm_whenRendered_thenItsInputsTellPasswordManagersWhatTheyAre() {
        // given
        LoginPage page = new LoginPage();

        // when
        tester.startPage(page);

        // then
        List<TagTester> inputs = tags("input");
        assertThat(inputs.get(0).getAttribute("autocomplete")).isEqualTo("username");
        assertThat(inputs.get(1).getAttribute("type")).isEqualTo("password");
        assertThat(inputs.get(1).getAttribute("autocomplete")).isEqualTo("current-password");
    }

    @Test
    void givenALoginForm_whenRendered_thenItHasASignInButtonButNoErrorRememberMeNorForgotLink() {
        // given
        LoginPage page = new LoginPage();

        // when
        tester.startPage(page);

        // then
        assertThat(tester.getLastResponseAsString()).contains(">Sign in</button>");
        assertThat(tester.getTagByWicketId("failed")).isNull();
        assertThat(tester.getTagByWicketId("rememberMe")).isNull();
        assertThat(tester.getTagByWicketId("forgot")).isNull();
    }

    @Test
    void givenAWrongPassword_whenSigningIn_thenItSaysSoWithoutDetailsAndClearsThePassword() {
        // given
        LoginPage page = tester.startPage(LoginPage.class);

        // when
        signIn("ada", "wrong");

        // then
        assertThat(page.attempts).containsExactly("ada/wrong/false");
        assertThat(page.signedIn).isFalse();
        TagTester failed = tester.getTagByWicketId("failed");
        assertThat(failed.getValue()).isEqualTo("Wrong username or password.");
        assertThat(failed.getAttribute("role")).isEqualTo("alert");
        assertThat(tags("input").get(1).getAttribute("value")).isNullOrEmpty();
    }

    @Test
    void givenTheRightPassword_whenSigningIn_thenOnSignedInRuns() {
        // given
        LoginPage page = tester.startPage(LoginPage.class);

        // when
        signIn("ada", "secret");

        // then
        assertThat(page.signedIn).isTrue();
    }

    @Test
    void givenAPageThatSentTheUserToSignIn_whenSigningIn_thenThatPageShows() {
        // given
        tester.startPage(MembersPage.class);

        // when
        signIn("ada", "secret");

        // then
        assertThat(tester.getLastResponseAsString()).contains("Members only");
    }

    @Test
    void givenNoPageToGoBackTo_whenSigningIn_thenTheHomePageShows() {
        // given
        tester.startPage(SignInPage.class);

        // when
        signIn("ada", "secret");

        // then
        assertThat(tester.getLastResponseAsString()).contains("mock.home.page"); // what WicketTester's home page shows
    }

    @Test
    void givenASession_whenSigningIn_thenItsIdChangesButItKeepsWhatSignInPutInIt() {
        // given: the HTTP session a servlet container would have; MockApplication's store creates none
        tester.getHttpSession().setTemporary(false);
        tester.startPage(SignInPage.class);
        String idBefore = tester.getHttpSession().getId();

        // when
        signIn("ada", "secret");

        // then
        assertThat(tester.getHttpSession().getId()).isNotEqualTo(idBefore);
        assertThat(tester.getSession().getMetaData(USER)).isEqualTo("ada");
    }

    @Test
    void givenNoUsernameNorPassword_whenSigningIn_thenNothingIsTriedAndTheFieldsShowTheirErrors() {
        // given
        LoginPage page = tester.startPage(LoginPage.class);

        // when
        signIn("", "");

        // then
        assertThat(page.attempts).isEmpty();
        assertThat(tester.getLastResponseAsString()).contains("data-field=\"error\"");
    }

    @Test
    void givenRememberMeAndAForgotPasswordLink_whenRendered_thenTheLinkShows() {
        // given
        LoginPage page = new LoginPage();
        page.login.setRememberMe(true).setForgotPasswordLink(LayoutAndNavigationTestPages.Home.class);

        // when
        tester.startPage(page);

        // then
        assertThat(tester.getTagByWicketId("forgot").getValue()).contains("Forgot your password?");
        assertThat(tester.getTagByWicketId("rememberMe")).isNotNull();
    }

    @Test
    void givenRememberMeTicked_whenSigningIn_thenSignInIsAskedToRememberTheUser() {
        // given
        LoginPage page = new LoginPage();
        page.login.setRememberMe(true);
        tester.startPage(page);
        tester.newFormTester("login:form").setValue("rememberMe:input", true);

        // when
        signIn("ada", "secret");

        // then
        assertThat(page.attempts).containsExactly("ada/secret/true");
    }

    @Test
    void givenAFormMadeWithACallback_whenSigningIn_thenTheCallbackDecides() {
        // given
        List<String> tried = new ArrayList<>();
        tester.startComponentInPage(Oat.Components.loginForm("login", (user, password) -> {
            tried.add(user + "/" + password);
            return false;
        }));

        // when
        signIn("ada", "secret");

        // then
        assertThat(tried).containsExactly("ada/secret");
        assertThat(tester.getTagByWicketId("failed").getValue()).isEqualTo("Wrong username or password.");
    }

    private void signIn(String username, String password) {
        FormTester form = tester.newFormTester("login:form", false);
        form.setValue("username:input", username);
        form.setValue("password:input", password);
        tester.executeAjaxEvent("login:form:signIn", "click");
    }

    private List<TagTester> tags(String wicketId) {
        return TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "wicket:id", wicketId, false);
    }

    public static class LoginPage extends WebPage implements IMarkupResourceStreamProvider {

        public final List<String> attempts = new ArrayList<>();
        public final OatLoginForm login;
        public boolean signedIn;

        public LoginPage() {
            login = new OatLoginForm("login") {
                @Override
                protected boolean signIn(String username, String password, boolean rememberMe) {
                    attempts.add(username + "/" + password + "/" + rememberMe);
                    return "ada".equals(username) && "secret".equals(password);
                }

                @Override
                protected void onSignedIn(AjaxRequestTarget target) {
                    signedIn = true;
                }
            };
            add(login);
        }

        @Override
        public IResourceStream getMarkupResourceStream(MarkupContainer container, Class<?> containerClass) {
            return new StringResourceStream("<html><body><div wicket:id='login'></div></body></html>");
        }
    }

    /** A login page keeping OatLoginForm's own onSignedIn; it remembers the user in the session. */
    public static class SignInPage extends WebPage implements IMarkupResourceStreamProvider {

        public SignInPage() {
            add(new OatLoginForm("login") {
                @Override
                protected boolean signIn(String username, String password, boolean rememberMe) {
                    Session.get().setMetaData(USER, username);
                    return true;
                }
            });
        }

        @Override
        public IResourceStream getMarkupResourceStream(MarkupContainer container, Class<?> containerClass) {
            return new StringResourceStream("<html><body><div wicket:id='login'></div></body></html>");
        }
    }

    /** A page for signed-in users only, sending everyone else to sign in first. */
    public static class MembersPage extends WebPage implements IMarkupResourceStreamProvider {

        public MembersPage() {
            if (Session.get().getMetaData(USER) == null) {
                throw new RestartResponseAtInterceptPageException(SignInPage.class);
            }
        }

        @Override
        public IResourceStream getMarkupResourceStream(MarkupContainer container, Class<?> containerClass) {
            return new StringResourceStream("<html><body>Members only</body></html>");
        }
    }
}
