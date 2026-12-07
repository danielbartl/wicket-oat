package dev.jbaby.wicket.oat.app;

import org.apache.wicket.protocol.http.WebApplication;
import org.apache.wicket.util.tester.FormTester;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The sign-in page, in US English: the demo user is demo with the password demo, Ada Lovelace; once signed in,
 * the top bar's user menu shows her on every page until she signs out.
 */
@SpringBootTest
class SignInPageTest {
    private static final String LOGIN = "card:login:form";
    private static final String USER = "topNav:topNavExtra:user";

    @Autowired
    private WebApplication wicketApp;

    private WicketTester tester;

    @BeforeEach
    void aTesterForTheExampleAppInUsEnglish() {
        tester = new WicketTester(wicketApp);
        tester.getSession().setLocale(Locale.US);
    }

    @Test
    void givenTheDemoUserWithAWrongPassword_whenSigningIn_thenItSaysTheUsernameOrPasswordIsWrong() {
        // given
        tester.startPage(SignInPage.class);
        typeIn("demo", "wrong");

        // when
        tester.executeAjaxEvent(LOGIN + ":signIn", "click");

        // then
        assertThat(tester.getLastResponseAsString()).contains("Wrong username or password.");
    }

    @Test
    void givenTheDemoUsersPassword_whenSigningIn_thenItSaysSheIsSignedInAndTheTopBarShowsHer() {
        // given
        tester.startPage(SignInPage.class);
        typeIn("demo", "demo");

        // when
        tester.executeAjaxEvent(LOGIN + ":signIn", "click");

        // then
        assertThat(tester.getLastResponseAsString()).contains("Signed in as Ada Lovelace");
        assertThat(signedInUser()).isEqualTo("Ada Lovelace");
    }

    @Test
    void givenAdaSignedIn_whenAnotherPageIsOpened_thenItsTopBarShowsHerToo() {
        // given
        signInAsAda();

        // when
        tester.startPage(HomePage.class);

        // then
        assertThat(signedInUser()).isEqualTo("Ada Lovelace");
    }

    @Test
    void givenAdaSignedInOnTheHomePage_whenSheSignsOut_thenTheTopBarOffersToSignInInsteadOfHerMenu() {
        // given
        signInAsAda();
        tester.startPage(HomePage.class);

        // when
        tester.submitForm(USER + ":dropdown:menu:signOut");

        // then
        assertThat(tester.getTagByWicketId("user").getChild("wicket:id", "name")).isNull();
        assertThat(tester.getTagByWicketId("signIn").getAttribute("href")).isEqualTo("./sign-in");
    }

    private void typeIn(String username, String password) {
        FormTester form = tester.newFormTester(LOGIN);
        form.setValue("username:input", username);
        form.setValue("password:input", password);
    }

    private void signInAsAda() {
        tester.startPage(SignInPage.class);
        typeIn("demo", "demo");
        tester.executeAjaxEvent(LOGIN + ":signIn", "click");
    }

    /** The name the top bar's user menu shows, in the last page or Ajax response. */
    private String signedInUser() {
        return TagTester.createTagByAttribute(tester.getLastResponseAsString(), "wicket:id", "user").getChild("wicket:id", "name").getValue();
    }
}
