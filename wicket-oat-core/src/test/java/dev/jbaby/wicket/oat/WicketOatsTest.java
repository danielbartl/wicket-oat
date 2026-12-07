package dev.jbaby.wicket.oat;

import org.apache.wicket.mock.MockApplication;
import org.apache.wicket.request.Url;
import org.apache.wicket.request.resource.UrlResourceReference;
import org.apache.wicket.settings.RequestCycleSettings;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * WicketOats.install: Wicket Oat in an application, its stylesheets and scripts on every page, within Wicket's
 * strict Content Security Policy. The application here keeps that policy on, as WebApplication does by default.
 */
class WicketOatsTest {

    private final WicketTester tester = new WicketTester(new MockApplication() {
        @Override
        protected void init() {
            super.init();
            // MockApplication turns the policy off for tests; this restores WebApplication's default
            getCspSettings().blocking().strict();
            WicketOats.install(this);
            // One pass, so the policy's header is on the page's response rather than on a redirect
            getRequestCycleSettings().setRenderStrategy(RequestCycleSettings.RenderStrategy.ONE_PASS_RENDER);
        }
    });

    @Test
    void givenWicketsStrictPolicy_whenAPageRenders_thenThePolicyStaysStrictAndOnlyAllowsDataImagesToo() {
        // given: the application above

        // when
        tester.startPage(LayoutTestPage.class);

        // then
        assertThat(tester.getLastResponse().getHeader("Content-Security-Policy"))
                .contains("script-src 'strict-dynamic' 'nonce-")
                .contains("style-src 'nonce-")
                .contains("img-src 'self' data:")
                .doesNotContain("unsafe-inline")
                .doesNotContain("unsafe-eval");
    }

    @Test
    void givenAnApplicationThatTurnedThePolicyOff_whenAPageRenders_thenThereIsNoPolicyNotEvenOneForDataImages() {
        // given: a policy of img-src data: alone would block every other image
        WicketTester withoutPolicy = new WicketTester(new MockApplication() {
            @Override
            protected void init() {
                super.init();
                WicketOats.install(this);
                getRequestCycleSettings().setRenderStrategy(RequestCycleSettings.RenderStrategy.ONE_PASS_RENDER);
            }
        });

        // when
        withoutPolicy.startPage(LayoutTestPage.class);

        // then
        assertThat(withoutPolicy.getLastResponse().getHeader("Content-Security-Policy")).isNull();
        withoutPolicy.destroy();
    }

    @Test
    void givenTheStrictPolicy_whenTheLayoutBreadcrumbAndThemeSwitcherRender_thenNothingHasAnInlineStyleThePolicyWouldBlock() {
        // given: the policy allows only styles with a nonce, which a style attribute can't have

        // when
        tester.startPage(LayoutTestPage.class);

        // then
        assertThat(tester.getLastResponseAsString())
                .contains("oat-app-main").contains("oat-breadcrumb").contains("title=\"Midnight\"")
                .doesNotContain("style=");
    }

    @Test
    void givenWicketOatInstalled_whenAPageRenders_thenItHasTheLibrarysStylesheet() {
        // given: the application above

        // when
        tester.startPage(LayoutTestPage.class);

        // then
        assertThat(tester.getLastResponseAsString()).contains("wicket-oat.css");
    }

    @Test
    void givenOatsScriptReplacedByACdns_whenAPageRenders_thenItLoadsTheCdnsScriptAndStillThePackagedCss() {
        // given
        tester.getApplication().addResourceReplacement(WicketOats.OAT_JS,
                new UrlResourceReference(Url.parse("https://cdn.example.com/oat.min.js")));

        // when
        tester.startPage(LayoutTestPage.class);

        // then
        assertThat(tester.getLastResponseAsString())
                .contains("https://cdn.example.com/oat.min.js")
                .doesNotContainPattern("OatAppLayout/oat\\.min[^\"]*\\.js")
                .containsPattern("OatAppLayout/oat\\.min[^\"]*\\.css");
    }

    @Test
    void givenAddingOatsResourcesTurnedOff_whenAPageRenders_thenItHasNeitherOatsCssNorItsScript() {
        // given
        OatSettings.get(tester.getApplication()).setAddResources(false);

        // when
        tester.startPage(LayoutTestPage.class);

        // then
        assertThat(tester.getLastResponseAsString()).doesNotContain("oat.min.css").doesNotContain("oat.min.js");
    }
}
