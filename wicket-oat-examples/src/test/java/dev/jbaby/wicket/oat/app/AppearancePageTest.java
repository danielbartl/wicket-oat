package dev.jbaby.wicket.oat.app;

import org.apache.wicket.protocol.http.WebApplication;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The appearance page: switchers for the skin, the theme and the mode, buttons for a few combinations and for a
 * custom Ocean theme, cards pinned to light mode and to Harbor, and the app's compact density beside a part pinned to
 * the default one.
 */
@SpringBootTest
class AppearancePageTest {

    @Autowired
    private WebApplication wicketApp;

    private WicketTester tester;

    @BeforeEach
    void aTesterForTheExampleApp() {
        tester = new WicketTester(wicketApp);
    }

    @Test
    void givenAUserWithoutAChoice_whenThePageIsOpened_thenItIsOatsOwnLookInTheSystemsModeAndSaysSoInThePageAndTheTopBar() {
        // given: the app's defaults

        // when
        tester.startPage(AppearancePage.class);

        // then
        TagTester html = htmlTag();
        assertThat(html.getAttribute("data-skin")).isEqualTo("oat");
        assertThat(html.getAttribute("data-theme")).isEqualTo("default");
        assertThat(html.getAttribute("data-mode")).isEqualTo("system");
        assertThat(tester.getTagByWicketId("currentSkin").getValue()).isEqualTo("Oat (oat)");
        assertThat(tester.getTagByWicketId("currentTheme").getValue()).isEqualTo("Default (default)");
        assertThat(topBarsAppearance()).isEqualTo("Oat · ⚪ Default");
    }

    @Test
    void givenCardsPinnedToLightModeAndToHarbor_whenThePageIsOpened_thenTheyKeepThem() {
        // given: the page's pinned cards

        // when
        tester.startPage(AppearancePage.class);

        // then
        assertThat(tester.getTagByWicketId("lightCard").getAttribute("data-mode")).isEqualTo("light");
        assertThat(tester.getTagByWicketId("harborCard").getAttribute("data-theme")).isEqualTo("harbor");
        assertThat(tester.getLastResponseAsString()).contains("themes/harbor");
    }

    @Test
    void givenACompactApp_whenThePageIsOpened_thenThePageIsCompactWithOnePartPinnedToTheDefaultDensity() {
        // given: the app's compact density

        // when
        tester.startPage(AppearancePage.class);

        // then
        assertThat(htmlTag().getAttribute("data-density")).isEqualTo("compact");
        assertThat(tester.getTagByWicketId("defaultTable").getAttribute("data-density")).isEqualTo("default");
        assertThat(tester.getTagByWicketId("compactTable").getAttribute("data-density")).isEqualTo("compact");
    }

    @Test
    void givenThePage_whenLyraOnConsoleIsChosen_thenThePageIsLyraConsoleAndDarkAndTheTopBarSaysSo() {
        // given
        tester.startPage(AppearancePage.class);

        // when
        tester.clickLink("useLyra");

        // then
        TagTester html = htmlTag();
        assertThat(html.getAttribute("data-skin")).isEqualTo("lyra");
        assertThat(html.getAttribute("data-theme")).isEqualTo("console");
        assertThat(html.getAttribute("data-mode")).isEqualTo("dark");
        assertThat(topBarsAppearance()).isEqualTo("Lyra · ⌨️ Console");
    }

    @Test
    void givenThePage_whenTheCustomOceanThemeIsChosen_thenThePageIsInOceanButTheHarborCardStaysHarbor() {
        // given
        tester.startPage(AppearancePage.class);

        // when
        tester.clickLink("useOcean");

        // then
        assertThat(htmlTag().getAttribute("data-theme")).isEqualTo("ocean");
        assertThat(tester.getTagByWicketId("currentTheme").getValue()).isEqualTo("Ocean (ocean)");
        assertThat(tester.getTagByWicketId("harborCard").getAttribute("data-theme")).isEqualTo("harbor");
    }

    @Test
    void givenSeraOnPaperChosen_whenTheDefaultsAreChosenAgain_thenThePageIsOatsOwnLookAgain() {
        // given
        tester.startPage(AppearancePage.class);
        tester.clickLink("useSera");

        // when
        tester.clickLink("useDefault");

        // then
        TagTester html = htmlTag();
        assertThat(html.getAttribute("data-skin")).isEqualTo("oat");
        assertThat(html.getAttribute("data-theme")).isEqualTo("default");
        assertThat(html.getAttribute("data-mode")).isEqualTo("system");
    }

    private TagTester htmlTag() {
        return TagTester.createTagByName(tester.getLastResponseAsString(), "html");
    }

    /** The skin and theme the top bar's link shows. */
    private String topBarsAppearance() {
        return tester.getTagByWicketId("appearance").getChild("wicket:id", "link").getChild("wicket:id", "appearance").getValue();
    }
}
