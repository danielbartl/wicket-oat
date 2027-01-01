package dev.jbaby.wicket.oat.app.showcase;

import com.deque.html.axecore.playwright.AxeBuilder;
import com.deque.html.axecore.results.CheckedNode;
import com.deque.html.axecore.results.Rule;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.Cookie;
import com.microsoft.playwright.options.ForcedColors;
import com.microsoft.playwright.options.WaitForSelectorState;
import dev.jbaby.wicket.oat.OatSkin;
import dev.jbaby.wicket.oat.OatTheme;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.apache.wicket.protocol.http.WebApplication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The showcase page in a real browser: no accessibility violations axe-core can find, with
 * every built-in skin and every built-in theme in light and dark mode, and with each overlay,
 * row editor, toast and suggestion list open; a visible focus on every control, in every
 * skin, light, dark and with Windows' forced colors; and no errors
 * in the console, such as a style or script the strict Content Security Policy blocked. Also
 * what Oat's own script does with Wicket Oat's markup: dialogs, tabs and tag inputs. Run with {@code ./mvnw test -pl wicket-oat-examples -Pbrowser}.
 * Playwright downloads its Chromium the first time; {@code BROWSER_EXECUTABLE} points it at
 * another one instead.
 */
@Tag("browser")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ShowcaseBrowserTest {

    // WCAG 2.2 A and AA, as axe-core tags its rules
    private static final List<String> WCAG = List.of("wcag2a", "wcag2aa", "wcag21a", "wcag21aa", "wcag22aa");

    // Stops transitions, so a control's focus style is read when it's complete
    private static final String NO_TRANSITIONS = "*, *::before, *::after { transition: none !important; animation: none !important; }";

    // Each element's outline and box shadow, and its parent's, before anything has focus;
    // also those of its ::before and ::after, which some controls draw their ring on
    private static final String RECORD_RESTING = """
            () => {
                const look = el => [null, '::before', '::after'].map(pseudo => {
                    const style = getComputedStyle(el, pseudo);
                    return [style.outlineStyle, style.outlineWidth, style.outlineColor, style.boxShadow, style.borderColor].join(' ');
                }).join(' | ');
                window.oatResting = new Map([...document.querySelectorAll('*')].map(el => [el, look(el)]));
                window.oatLook = look;
                window.oatSeen = new Set();
            }""";

    // The focused element: "done" once focus is back where it started, "" if its focus is
    // visible on it or its parent, and otherwise a description of it
    private static final String CHECK_FOCUSED = """
            () => {
                const el = document.activeElement;
                if (!el || el === document.body || window.oatSeen.has(el)) {
                    return 'done';
                }
                window.oatSeen.add(el);
                const changed = target => target && window.oatResting.has(target)
                        && window.oatLook(target) !== window.oatResting.get(target);
                if (changed(el) || changed(el.parentElement)) {
                    return '';
                }
                const card = el.closest('[data-scenario]');
                return (card ? card.dataset.scenario + ': ' : '') + el.outerHTML.slice(0, 160);
            }""";

    private static Playwright playwright;
    private static Browser browser;

    @LocalServerPort
    private int port;

    @Autowired
    private WebApplication wicketApp;

    private BrowserContext context;

    @BeforeAll
    static void aChromium() {
        playwright = Playwright.create();
        BrowserType.LaunchOptions options = new BrowserType.LaunchOptions();
        String executable = System.getenv("BROWSER_EXECUTABLE");
        if (executable != null) {
            options.setExecutablePath(Path.of(executable));
        }
        browser = playwright.chromium().launch(options);
    }

    @AfterAll
    static void closeChromium() {
        playwright.close();
    }

    // The markup a deployed application sends: development mode keeps Wicket's own tags,
    // such as <wicket:panel> inside a <dl>, which no user's browser sees
    @BeforeEach
    void theMarkupADeployedApplicationSends() {
        wicketApp.getMarkupSettings().setStripWicketTags(true);
    }

    @AfterEach
    void closeThePageAndKeepWicketsTagsAgain() {
        if (context != null) {
            context.close();
        }
        wicketApp.getMarkupSettings().setStripWicketTags(false);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("looks")
    void givenABuiltInSkinOrTheme_whenTheShowcaseIsOpenedInItLightOrDark_thenAxeFindsNoWcagViolationsAndTheConsoleNoErrors(String look) {
        // given
        Page page = aPage(new Browser.NewContextOptions());
        List<String> errors = consoleErrorsOf(page);

        // when
        page.navigate(url(look));
        finishAnimations(page);

        // then
        assertThat(wcagViolationsOn(page)).as("axe-core's WCAG violations in " + look).isEmpty();
        assertThat(errors).as("console errors in " + look).isEmpty();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("focusLooks")
    void givenTheShowcaseInALook_whenEveryControlIsTabbedTo_thenEachShowsItsFocus(String look) {
        // given: the test's own style needs a policy that allows it
        Page page = aPage(new Browser.NewContextOptions().setBypassCSP(true));
        if (look.endsWith("forced colors")) {
            page.emulateMedia(new Page.EmulateMediaOptions().setForcedColors(ForcedColors.ACTIVE));
        }
        page.navigate(url(look.split(",")[0]));
        page.addStyleTag(new Page.AddStyleTagOptions().setContent(NO_TRANSITIONS));
        page.evaluate(RECORD_RESTING);

        // when
        Tabbing tabbing = tabThroughEveryControl(page);

        // then
        assertThat(tabbing.controls()).as("controls tabbed through").isPositive();
        assertThat(tabbing.withoutAVisibleFocus()).as("controls without a visible focus (" + look + ")").isEmpty();
    }

    @Test
    void givenThePageInLyraOnConsoleDark_whenTheAppearancePageIsOpened_thenTheCardPinnedToHarborHasHarborsLookInLyrasShapes() {
        // given
        Page page = aPage(new Browser.NewContextOptions());
        context.addCookies(List.of(
                new Cookie("oat-skin", "lyra").setUrl(origin()),
                new Cookie("oat-theme", "console").setUrl(origin()),
                new Cookie("oat-mode", "dark").setUrl(origin())));

        // when
        page.navigate(origin() + "/appearance");
        Locator harbor = page.locator(".card[data-theme=harbor]");
        Locator lightCard = page.locator(".card[data-mode=light]");

        // then: Console's font and rules stay outside the card, and Lyra's square corners inside it
        assertThat(lightCard.locator("button").evaluate("el => getComputedStyle(el).textTransform"))
                .as("a button in the page's own theme").isEqualTo("uppercase");
        assertThat(harbor.evaluate("el => getComputedStyle(el).fontFamily")).asString().doesNotContain("monospace");
        assertThat(harbor.locator("button").evaluate("el => getComputedStyle(el).textTransform")).isEqualTo("none");
        assertThat(harbor.evaluate("el => getComputedStyle(el).boxShadow")).asString().doesNotContain("0px 0px 0px 2px");
        assertThat(harbor.evaluate("el => getComputedStyle(el).borderTopLeftRadius")).isEqualTo("0px");
    }

    @ParameterizedTest(name = "{0}px wide")
    @ValueSource(ints = {1280, 390})
    void givenGraceSignedInAndAScreenThatWide_whenTheUserMenuIsShown_thenItsButtonIsNamedAfterHer(int width) {
        // given: on a phone only her picture shows, and her name is for screen readers
        Page page = aPage(new Browser.NewContextOptions().setViewportSize(width, 800));

        // when
        page.navigate(url("scenario=user-menu"));

        // then
        assertThat(page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions()
                .setName("Account: Grace Hopper").setExact(true)).count()).isEqualTo(1);
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"light", "dark"})
    void givenARowsDetailsShown_whenItsStockIsEdited_thenTheEditorHasTheFocusAndAxeFindsNoWcagViolations(String theme) {
        // given
        Page page = aPage(new Browser.NewContextOptions());
        page.navigate(url("scenario=row-details&mode=" + theme));
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Show details")).first().click();
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Hide details")).first().waitFor();

        // when
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Edit Stock: 12")).click();
        Locator editor = page.getByRole(AriaRole.SPINBUTTON).or(page.getByRole(AriaRole.TEXTBOX)).first();
        editor.waitFor();

        // then
        assertThat(editor.evaluate("el => el === document.activeElement")).as("the editor has the focus").isEqualTo(true);
        assertThat(wcagViolationsOn(page)).as("axe-core's WCAG violations with a row's details and editor open in " + theme).isEmpty();
    }

    @ParameterizedTest(name = "{1} in {0}")
    @MethodSource("overlays")
    void givenAnOverlaysTriggerFocused_whenEnterIsPressed_thenItOpensAndAxeFindsNoWcagViolationsAndTheConsoleNoErrors(
            String theme, String scenario, String trigger, String open) {
        // given
        Page page = aPage(new Browser.NewContextOptions());
        List<String> errors = consoleErrorsOf(page);
        page.navigate(url("scenario=" + scenario + "&mode=" + theme));
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(trigger).setExact(true)).focus();

        // when
        page.keyboard().press("Enter");
        page.locator(open).first().waitFor();
        // the opening animation finishes, so contrast is read at full opacity
        page.waitForTimeout(500);

        // then
        assertThat(wcagViolationsOn(page)).as("axe-core's WCAG violations with " + scenario + " open in " + theme).isEmpty();
        assertThat(errors).as("console errors").isEmpty();
    }

    @ParameterizedTest(name = "{1} in {0}")
    @MethodSource("overlays")
    void givenAnOverlayOpenedFromItsTrigger_whenEscapeIsPressed_thenItClosesAndTheFocusIsBackOnTheTrigger(
            String theme, String scenario, String trigger, String open) {
        // given
        Page page = aPage(new Browser.NewContextOptions());
        List<String> errors = consoleErrorsOf(page);
        page.navigate(url("scenario=" + scenario + "&mode=" + theme));
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(trigger).setExact(true)).focus();
        page.keyboard().press("Enter");
        page.locator(open).first().waitFor();

        // when
        page.keyboard().press("Escape");
        page.locator(open).first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));

        // then
        assertThat(page.evaluate("() => document.activeElement.textContent.trim()")).as("focus after Escape").isEqualTo(trigger);
        assertThat(errors).as("console errors").isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"light", "dark"})
    void givenTheToastsScenario_whenASuccessAndADangerToastAreShown_thenAxeFindsNoWcagViolationsInTheStack(String theme) {
        // given
        Page page = aPage(new Browser.NewContextOptions());
        page.navigate(url("scenario=toasts&mode=" + theme));

        // when
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Success toast")).click();
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Danger toast")).click();
        page.getByText("Something went wrong.").waitFor();
        // the stack is expanded, so every toast is read, at full opacity
        page.getByText("Something went wrong.").hover();
        page.waitForTimeout(800);

        // then
        assertThat(wcagViolationsOn(page)).as("axe-core's WCAG violations with toasts in " + theme).isEmpty();
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({"autocomplete, Customer", "multi-select, Notify"})
    void givenAFieldThatSuggests_whenItsPageIsOpened_thenItsListIsClosed(String scenario, String field) {
        // given
        Page page = aPage(new Browser.NewContextOptions());

        // when
        page.navigate(url("scenario=" + scenario));

        // then
        assertThat(page.getByRole(AriaRole.COMBOBOX, new Page.GetByRoleOptions().setName(field))
                .getAttribute("aria-expanded")).isEqualTo("false");
    }

    @ParameterizedTest(name = "{1} in {0}")
    @CsvSource({"light, autocomplete, Customer", "dark, autocomplete, Customer", "light, multi-select, Notify", "dark, multi-select, Notify"})
    void givenAFieldThatSuggests_whenAnRIsTyped_thenItsListOpensAndAxeFindsNoWcagViolations(
            String theme, String scenario, String field) {
        // given
        Page page = aPage(new Browser.NewContextOptions());
        page.navigate(url("scenario=" + scenario + "&mode=" + theme));
        Locator input = page.getByRole(AriaRole.COMBOBOX, new Page.GetByRoleOptions().setName(field));

        // when
        input.pressSequentially("r");
        page.getByRole(AriaRole.LISTBOX).waitFor();

        // then
        assertThat(input.getAttribute("aria-expanded")).isEqualTo("true");
        assertThat(wcagViolationsOn(page)).as("axe-core's WCAG violations with " + scenario + "'s list open in " + theme).isEmpty();
    }

    @Test
    void givenAnOpenDialogOnATouchScreen_whenTheUserTapsBesideIt_thenItCloses() {
        // given
        Page page = aPage(new Browser.NewContextOptions().setHasTouch(true));
        page.navigate(url("scenario=dialog"));
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Open dialog")).tap();
        Locator dialog = page.locator("dialog[open]");
        dialog.waitFor();
        finishAnimations(page);

        // when
        page.touchscreen().tap(5, 5);

        // then
        dialog.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));
    }

    @Test
    void givenTabs_whenEndAndThenHomeIsPressed_thenTheLastAndThenTheFirstTabIsSelected() {
        // given
        Page page = aPage(new Browser.NewContextOptions());
        page.navigate(url("scenario=tabs"));
        Locator selected = page.locator("[role=tab][aria-selected=true]");
        page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Account")).focus();

        // when
        page.keyboard().press("End");
        String afterEnd = selected.textContent().trim();
        page.keyboard().press("Home");
        String afterHome = selected.textContent().trim();

        // then
        assertThat(List.of(afterEnd, afterHome)).containsExactly("Password", "Account");
    }

    @Test
    void givenATagInput_whenATagIsAdded_thenTheFormSendsItsTagsOnce() {
        // given
        Page page = aPage(new Browser.NewContextOptions());
        page.navigate(origin() + "/form");
        Locator text = page.getByLabel("Oat Tags");

        // when
        text.fill("kiwi");
        text.press("Enter");

        // then
        assertThat(tagsTheFormSends(page)).isEqualTo("oatTags:input=apple,mango,kiwi");
    }

    @Test
    void givenATagAdded_whenTheFormIsReset_thenTheTagsShownAndSentAreTheOnesItWasLoadedWith() {
        // given
        Page page = aPage(new Browser.NewContextOptions());
        page.navigate(origin() + "/form");
        Locator text = page.getByLabel("Oat Tags");
        text.fill("kiwi");
        text.press("Enter");

        // when
        page.evaluate("() => document.querySelector('ot-taginput').closest('form').reset()");

        // then
        assertThat(page.evaluate("() => document.querySelector('ot-taginput').value.join()")).isEqualTo("apple,mango");
        assertThat(tagsTheFormSends(page)).isEqualTo("oatTags:input=apple,mango");
    }

    // Each skin with Oat's own colours, and each theme with Oat's own shapes, light and dark
    static Stream<String> looks() {
        return Stream.concat(
                OatSkin.builtIns().stream().map(skin -> "skin=" + skin.value()),
                OatTheme.builtIns().stream().filter(theme -> theme != OatTheme.DEFAULT).map(theme -> "theme=" + theme.value()))
                .flatMap(look -> Stream.of(look + "&mode=light", look + "&mode=dark"));
    }

    // Oat's own look light, dark and with forced colors, and each other skin
    static Stream<String> focusLooks() {
        return Stream.concat(Stream.of("mode=light", "mode=dark", "mode=light, forced colors"),
                OatSkin.builtIns().stream().filter(skin -> skin != OatSkin.OAT).map(skin -> "skin=" + skin.value() + "&mode=light"));
    }

    // Each overlay's trigger, and what shows once it opens
    static Stream<Arguments> overlays() {
        return Stream.of("light", "dark").flatMap(theme -> Stream.of(
                Arguments.of(theme, "dialog", "Open dialog", "dialog[open]"),
                Arguments.of(theme, "dropdown", "Options", "[popover]:popover-open"),
                Arguments.of(theme, "confirm-dialog", "Delete INV-1042", "dialog[open]"),
                Arguments.of(theme, "popover", "Quick note", "[popover]:popover-open"),
                Arguments.of(theme, "drawer", "Filters", "dialog[open]"),
                Arguments.of(theme, "crud", "New", "dialog[open]"),
                Arguments.of(theme, "row-details", "Columns", "[popover]:popover-open")));
    }

    // A page of its own, closed after the spec
    private Page aPage(Browser.NewContextOptions options) {
        context = browser.newContext(options);
        return context.newPage();
    }

    // The errors the page logs to the console or throws from now on
    private static List<String> consoleErrorsOf(Page page) {
        List<String> errors = new ArrayList<>();
        page.onConsoleMessage(message -> {
            if ("error".equals(message.type())) {
                errors.add(message.text());
            }
        });
        page.onPageError(errors::add);
        return errors;
    }

    // Presses Tab until the focus is back where it started, and collects the controls whose
    // focus isn't visible on them or their parent
    private static Tabbing tabThroughEveryControl(Page page) {
        List<String> invisible = new ArrayList<>();
        for (int controls = 0; controls < 500; controls++) {
            page.keyboard().press("Tab");
            String focused = (String) page.evaluate(CHECK_FOCUSED);
            if ("done".equals(focused)) {
                return new Tabbing(controls, invisible);
            }
            if (!focused.isEmpty()) {
                invisible.add(focused);
            }
        }
        return new Tabbing(500, invisible);
    }

    private static List<String> wcagViolationsOn(Page page) {
        return describe(new AxeBuilder(page).withTags(WCAG).analyze().getViolations());
    }

    // Waits for the animations that end, such as Oat's fade-in of a tab panel, so contrast
    // is read at full opacity; a spinner's never does
    private static void finishAnimations(Page page) {
        page.evaluate("""
                () => Promise.all(document.getAnimations()
                        .filter(animation => animation.effect?.getComputedTiming().endTime !== Infinity)
                        .map(animation => animation.finished.catch(() => null)))""");
    }

    // Everything in the form's data that holds a tag, as name=value
    private static String tagsTheFormSends(Page page) {
        return (String) page.evaluate("""
                () => [...new FormData(document.querySelector('ot-taginput').closest('form'))]
                        .filter(([, value]) => /apple|mango|kiwi/.test(value)).map(entry => entry.join('=')).join('&')""");
    }

    private String url(String query) {
        return origin() + "/showcase?" + query;
    }

    private String origin() {
        return "http://localhost:" + port;
    }

    private static List<String> describe(List<Rule> violations) {
        return violations.stream().map(rule -> rule.getId() + " (" + rule.getImpact() + "): " + rule.getHelp()
                + rule.getNodes().stream().map(ShowcaseBrowserTest::describe).collect(Collectors.joining()))
                .toList();
    }

    private static String describe(CheckedNode node) {
        return "\n    " + node.getTarget() + ": " + String.valueOf(node.getFailureSummary()).replace("\n", " ");
    }

    private record Tabbing(int controls, List<String> withoutAVisibleFocus) {
    }
}
