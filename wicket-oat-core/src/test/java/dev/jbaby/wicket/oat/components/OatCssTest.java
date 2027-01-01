package dev.jbaby.wicket.oat.components;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/** The parts of Wicket Oat's CSS that depend on the vendored oat.min.css, and the built-in themes. */
class OatCssTest {

    private static final Pattern DECLARATION = Pattern.compile("(--[a-z0-9-]+)\\s*:\\s*([^;}]+)");

    /** The tokens a theme sets: the palette and the shadows (the corners come from --oat-radius). */
    private static final Pattern THEME_TOKEN = Pattern.compile(
            "--(background|foreground|card|primary|secondary|muted|faint|accent|danger|success|warning|border|input|ring)(-foreground)?"
                    + "|--shadow-[a-z]+");

    private static final String DEFAULT_THEME = ":where([data-theme]) {";

    private static final List<String> THEMES = List.of("harbor", "paper", "console");

    private static final List<String> SKINS = List.of("vega", "lyra", "nova", "maia", "mira", "luma", "rhea", "sera", "sketch", "siva");

    @Test
    void givenOatsDefaultThemeTokens_whenTheDefaultThemeIsRead_thenItRedeclaresEachOfThem() throws IOException {
        // given
        Map<String, String> oatsTokens = new LinkedHashMap<>();
        oatsDefaults().forEach((token, value) -> {
            if (THEME_TOKEN.matcher(token).matches()) {
                oatsTokens.put(token, value);
            }
        });

        // when
        Map<String, String> redeclared = new LinkedHashMap<>(defaultTheme());
        redeclared.keySet().removeIf(token -> !THEME_TOKEN.matcher(token).matches());

        // then
        assertThat(oatsTokens).as("Oat's theme tokens").containsKeys("--primary", "--shadow-large");
        assertThat(redeclared).as("themes.css, " + DEFAULT_THEME).isEqualTo(oatsTokens);
    }

    @Test
    void givenOatsFontAndRadius_whenTheDefaultThemeIsRead_thenItResetsThem() throws IOException {
        // given
        Map<String, String> oats = oatsDefaults();

        // when
        Map<String, String> defaultTheme = defaultTheme();

        // then: the radius of large parts, from which the others follow
        assertThat(defaultTheme).containsEntry("--font-sans", oats.get("--font-sans"))
                .containsEntry("--oat-radius", oats.get("--radius-large"));
    }

    @Test
    void givenTheBuiltInThemes_whenTheDefaultThemeIsRead_thenItGivesEveryVariableTheySetOatsValue() throws IOException {
        // given: what the themes set, which a part pinned to one of them must not take from the page's
        Set<String> setByThemes = new TreeSet<>();
        for (String theme : THEMES) {
            setByThemes.addAll(declarations(read("themes/" + theme + ".css")).keySet());
        }

        // when
        Map<String, String> defaultTheme = defaultTheme();

        // then: Oat's values, and wicket-oat.css's own tint
        assertThat(setByThemes).contains("--font-sans", "--danger", "--oat-status-tint");
        assertThat(defaultTheme.keySet()).containsAll(setByThemes);
        assertThat(defaultTheme).containsEntry("--oat-status-tint", "initial");
    }

    @Test
    void givenConsolesOwnRules_whenRead_thenEachStopsAtAPartPinnedToAnotherTheme() throws IOException {
        // given
        String css = read("themes/console.css").replaceAll("(?s)/\\*.*?\\*/", "");

        // when
        List<String> rules = Pattern.compile("([^{}]+)\\{").matcher(css).results()
                .map(match -> match.group(1).trim())
                .filter(selector -> !selector.equals("[data-theme=\"console\"]"))
                .toList();

        // then
        assertThat(rules).hasSize(4).allSatisfy(selector -> assertThat(selector).endsWith(
                ":where(:not([data-theme]:not([data-theme=\"console\"]), [data-theme]:not([data-theme=\"console\"]) *))"));
    }

    @Test
    void givenTheBuiltInSkins_whenTheirStylesheetsAreRead_thenEachSetsItsVariablesAgainOnPartsPinnedToATheme() throws IOException {
        for (String skin : SKINS) {
            // given
            String css = read("skins/" + skin + ".css");

            // when
            boolean onPinnedParts = css.contains("[data-skin=\"" + skin + "\"],\n[data-skin=\"" + skin + "\"] [data-theme] {");

            // then: a part pinned to a theme keeps the page's skin, its corners and its font
            assertThat(onPinnedParts).as(skin).isTrue();
        }
    }

    @Test
    void givenSivasColours_whenItsStylesheetIsRead_thenOnlyTheDefaultThemeTakesThem() throws IOException {
        // given
        String css = read("skins/siva.css").replaceAll("(?s)/\\*.*?\\*/", "");

        // when: the rules that set a colour a theme sets, too
        List<String> selectors = Pattern.compile("([^{}]+)\\{([^{}]*)\\}").matcher(css).results()
                .filter(rule -> declarations(rule.group(2)).keySet().stream().anyMatch(token -> THEME_TOKEN.matcher(token).matches()))
                .flatMap(rule -> Stream.of(rule.group(1).trim().split(",\n")))
                .toList();

        // then
        assertThat(selectors).isNotEmpty().allSatisfy(selector -> assertThat(selector).contains("[data-theme=\"default\"]"));
    }

    @Test
    void givenThePrintRule_whenRead_thenItMakesEveryModeLight() throws IOException {
        // given
        String themes = read("themes.css");

        // when
        String printRule = printRule(themes);

        // then
        assertThat(printRule).contains(":root").contains("[data-mode]").contains("color-scheme: light;");
    }

    @Test
    void givenTheBuiltInThemes_whenTheirStylesheetsAreRead_thenEachColourHasALightAndADarkValue() throws IOException {
        for (String theme : THEMES) {
            // given
            String css = read("themes/" + theme + ".css");

            // when
            Map<String, String> tokens = declarations(css.substring(css.indexOf("[data-theme=\"" + theme + "\"] {")));

            // then: a colour is light-dark(), or mixed from colours that are
            assertThat(tokens).as(theme).containsKeys("--background", "--foreground", "--primary", "--border");
            tokens.forEach((token, value) -> {
                if (THEME_TOKEN.matcher(token).matches()) {
                    assertThat(value).as(theme + " " + token).matches("light-dark\\(.+\\)|color-mix\\(.+\\)");
                }
            });
        }
    }

    @Test
    void givenTheBuiltInThemes_whenTheirStylesheetsAreRead_thenEveryRuleIsScopedToItsOwnTheme() throws IOException {
        for (String theme : THEMES) {
            // given
            String css = read("themes/" + theme + ".css").replaceAll("(?s)/\\*.*?\\*/", "");

            // when
            List<String> selectors = Pattern.compile("([^{}]+)\\{").matcher(css).results()
                    .flatMap(match -> selectorsIn(match.group(1)))
                    .map(String::trim)
                    .toList();

            // then
            assertThat(selectors).as(theme).isNotEmpty()
                    .allSatisfy(selector -> assertThat(selector).startsWith("[data-theme=\"" + theme + "\"]"));
        }
    }

    @Test
    void givenOatsLayerOrder_whenWicketOatCssIsRead_thenItDeclaresThatOrderBeforeUsingALayer() throws IOException {
        // given
        String oatsOrder = firstLayerStatement("oat.min.css", "@layer ([a-z, ]+);");

        // when
        String firstLayer = firstLayerStatement("wicket-oat.css", "@layer ([a-z, ]+)[;{]");

        // then: a statement, not a block, naming the same layers
        assertThat(firstLayer).endsWith(";");
        assertThat(layerNames(firstLayer)).isEqualTo(layerNames(oatsOrder));
    }

    @Test
    void givenTheBuiltInSkins_whenTheirStylesheetsAreRead_thenEveryRuleIsScopedToItsOwnSkin() throws IOException {
        for (String skin : SKINS) {
            // given
            String css = read("skins/" + skin + ".css").replaceAll("(?s)/\\*.*?\\*/", "").replaceAll("(?s)@font-face\\s*\\{.*?}", "");

            // when
            List<String> selectors = Pattern.compile("([^{};]+)\\{").matcher(css).results()
                    .map(match -> match.group(1).trim())
                    .filter(selector -> !selector.startsWith("@layer"))
                    .flatMap(OatCssTest::selectorsIn)
                    .map(String::trim)
                    .toList();

            // then: the skin's variables on its own element, its rules only inside it
            assertThat(selectors).as(skin).contains("[data-skin=\"" + skin + "\"]")
                    .allSatisfy(selector -> assertThat(selector).matches("(:where\\()?\\[data-skin=\"" + skin + "\"\\].*"));
        }
    }

    @Test
    void givenTheSharedSkinRules_whenRead_thenTheyAreInOatsComponentsLayerAndLeaveTheOatSkinAlone() throws IOException {
        // given
        String css = read("skins/skin.css").replaceAll("(?s)/\\*.*?\\*/", "");

        // when
        List<String> selectors = Pattern.compile("([^{};]+)\\{").matcher(css).results()
                .map(match -> match.group(1).trim())
                .filter(selector -> !selector.startsWith("@layer"))
                .flatMap(OatCssTest::selectorsIn)
                .map(String::trim)
                .toList();

        // then
        assertThat(css).contains("@layer components {");
        assertThat(selectors).isNotEmpty()
                .allSatisfy(selector -> assertThat(selector).startsWith(":where([data-skin]:not([data-skin=\"oat\"])) "));
    }

    private static Map<String, String> oatsDefaults() throws IOException {
        String oat = read("oat.min.css");
        int background = oat.indexOf("--background:");
        return declarations(oat.substring(oat.lastIndexOf(":root{", background), oat.indexOf('}', background)));
    }

    private static Map<String, String> defaultTheme() throws IOException {
        String themes = read("themes.css");
        int theme = themes.indexOf(DEFAULT_THEME);
        assertThat(theme).as("themes.css's " + DEFAULT_THEME).isPositive();
        return declarations(themes.substring(theme, themes.indexOf('}', theme)));
    }

    private static String printRule(String themes) {
        int print = themes.indexOf("@media print {");
        assertThat(print).as("themes.css's print rule").isPositive();
        return themes.substring(print);
    }

    private static String firstLayerStatement(String stylesheet, String pattern) throws IOException {
        Matcher layer = Pattern.compile(pattern).matcher(read(stylesheet));
        assertThat(layer.find()).as("an @layer in " + stylesheet).isTrue();
        return layer.group(0);
    }

    private static String layerNames(String layerStatement) {
        return layerStatement.replaceAll("^@layer |[;{]$| ", "");
    }

    /** The selectors of a list, split at its commas but not at those inside :is(), :where() or :not(). */
    private static Stream<String> selectorsIn(String list) {
        List<String> selectors = new ArrayList<>();
        int depth = 0;
        int start = 0;
        for (int i = 0; i < list.length(); i++) {
            char c = list.charAt(i);
            if (c == '(') {
                depth++;
            } else if (c == ')') {
                depth--;
            } else if (c == ',' && depth == 0) {
                selectors.add(list.substring(start, i));
                start = i + 1;
            }
        }
        selectors.add(list.substring(start));
        return selectors.stream();
    }

    private static Map<String, String> declarations(String block) {
        Map<String, String> declarations = new LinkedHashMap<>();
        Matcher matcher = DECLARATION.matcher(block);
        while (matcher.find()) {
            declarations.put(matcher.group(1), matcher.group(2).trim().replaceAll("\\s+", " "));
        }
        return declarations;
    }

    private static String read(String name) throws IOException {
        try (InputStream in = OatAppLayout.class.getResourceAsStream(name)) {
            assertThat(in).as(name).isNotNull();
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
