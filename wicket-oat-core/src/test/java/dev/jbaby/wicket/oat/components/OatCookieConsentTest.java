package dev.jbaby.wicket.oat.components;

import jakarta.servlet.http.Cookie;
import org.apache.wicket.mock.MockApplication;
import org.apache.wicket.protocol.http.mock.MockServletContext;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

/** OatCookieConsent: asks whether the user accepts cookies, until they answer; the answer is kept in a cookie. */
class OatCookieConsentTest {

    private WicketTester tester = new WicketTester();

    @BeforeEach
    void inEnglish() {
        tester.getSession().setLocale(Locale.US);
    }

    @AfterEach
    void tearDown() {
        tester.destroy();
    }

    @Test
    void givenNoAnswerYet_whenRendered_thenItAsksWithAcceptAndOnlyNecessary() {
        // given
        OatCookieConsent cookies = new OatCookieConsent("cookies");

        // when
        tester.startComponentInPage(cookies);

        // then
        assertThat(tester.getLastResponseAsString()).contains("We use cookies").contains(">Accept<").contains(">Only necessary<");
        assertThat(OatCookieConsent.isAnswered()).isFalse();
    }

    @Test
    void givenTheQuestion_whenAccepted_thenOnAnswerIsToldSo() {
        // given
        List<Boolean> answers = new ArrayList<>();
        tester.startComponentInPage(new OatCookieConsent("cookies").setOnAnswer(answers::add));

        // when
        tester.clickLink("cookies:accept");

        // then
        assertThat(answers).containsExactly(true);
    }

    @Test
    void givenTheQuestion_whenAccepted_thenAYearLongHttpOnlyLaxCookieKeepsTheAnswer() {
        // given
        tester.startComponentInPage(new OatCookieConsent("cookies"));

        // when
        tester.clickLink("cookies:accept");

        // then
        Cookie cookie = consentCookie();
        assertThat(cookie.getValue()).isEqualTo("accepted");
        assertThat(cookie.getMaxAge()).isEqualTo(365 * 24 * 3600);
        assertThat(cookie.isHttpOnly()).isTrue();
        assertThat(cookie.getAttribute("SameSite")).isEqualTo("Lax");
    }

    @Test
    void givenAServlet5ContainerWhoseCookiesHaveNoAttributes_whenAccepted_thenTheCookieKeepsTheAnswerWithoutSameSite() {
        // given: Tomcat 10.0 or Jetty 11
        tester.destroy();
        MockApplication application = new MockApplication();
        tester = new WicketTester(application, new MockServletContext(application, null) {
            @Override
            public int getMajorVersion() {
                return 5;
            }

            @Override
            public int getEffectiveMajorVersion() {
                return 5;
            }
        });
        tester.startComponentInPage(new OatCookieConsent("cookies"));

        // when
        tester.clickLink("cookies:accept");

        // then
        Cookie cookie = consentCookie();
        assertThat(cookie.getValue()).isEqualTo("accepted");
        assertThat(cookie.getAttribute("SameSite")).isNull();
    }

    @Test
    void givenAnAnswerInTheCookie_whenRendered_thenNothingShowsAndTheAnswerIsKnown() {
        // given
        tester.getRequest().addCookie(new Cookie(OatCookieConsent.COOKIE, "necessary"));

        // when
        tester.startComponentInPage(new OatCookieConsent("cookies"));

        // then
        assertThat(tester.getLastResponseAsString()).doesNotContain("We use cookies");
        assertThat(OatCookieConsent.isAnswered()).isTrue();
        assertThat(OatCookieConsent.isAccepted()).isFalse();
    }

    private Cookie consentCookie() {
        return tester.getLastResponse().getCookies().stream()
                .filter(cookie -> OatCookieConsent.COOKIE.equals(cookie.getName()))
                .findFirst()
                .orElseThrow();
    }
}
