package dev.jbaby.wicket.oat.components;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

/** The parts of Wicket Oat's CSS that depend on the vendored oat.min.css. */
class OatCssTest {

    private static final Pattern DECLARATION = Pattern.compile("(--[a-z0-9-]+)\\s*:\\s*([^;}]+)");

    /** The tokens a theme sets: the palette, the corners and the shadows. */
    private static final Pattern THEME_TOKEN = Pattern.compile(
            "--(background|foreground|card|primary|secondary|muted|faint|accent|danger|success|warning|border|input|ring)(-foreground)?"
                    + "|--radius-(small|medium|large)|--shadow-[a-z]+");

    private static final String PINNED_LIGHT_AND_DARK = "[data-theme=\"light\"],\n[data-theme=\"dark\"] {";

    @Test
    void givenOatsDefaultThemeTokens_whenThePinnedLightAndDarkThemesAreRead_thenTheyRedeclareEachOfThem() throws IOException {
        // given
        Map<String, String> oatsTokens = new LinkedHashMap<>();
        oatsDefaults().forEach((token, value) -> {
            if (THEME_TOKEN.matcher(token).matches()) {
                oatsTokens.put(token, value);
            }
        });

        // when
        Map<String, String> redeclared = pinnedLightAndDark();

        // then
        assertThat(oatsTokens).as("Oat's theme tokens").containsKeys("--primary", "--radius-medium", "--shadow-large");
        assertThat(redeclared).as("themes.css, [data-theme=\"light\"], [data-theme=\"dark\"]").isEqualTo(oatsTokens);
    }

    @Test
    void givenTheDarkThemes_whenThePrintRuleIsRead_thenItCoversEachOfThem() throws IOException {
        // given
        List<String> darkThemes = darkThemes();

        // when
        String printRule = printRule();

        // then
        assertThat(darkThemes).as("dark themes").hasSizeGreaterThan(10);
        assertThat(darkThemes).allSatisfy(theme -> assertThat(printRule).as("the print rule").contains(theme));
    }

    @Test
    void givenOatsLightPalette_whenThePrintRuleIsRead_thenItSetsThatPalette() throws IOException {
        // given
        Map<String, String> lightPalette = new LinkedHashMap<>();
        pinnedLightAndDark().forEach((token, value) -> {
            if (!token.startsWith("--radius") && !token.startsWith("--shadow")) {
                lightPalette.put(token, value.replaceFirst("^light-dark\\(([^,]+),.*\\)$", "$1"));
            }
        });

        // when
        String printRule = printRule();

        // then
        assertThat(declarations(printRule)).as("the print rule's palette").isEqualTo(lightPalette);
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

    /**
     * wicket-oat.css opens dropdowns without Oat 1.0's zoom, because Oat places a menu while it is zoomed out
     * (https://github.com/knadh/oat/issues/189). Updating Oat fails this test as a reminder: if the issue is fixed in
     * the new version, drop that block from wicket-oat.css; either way, update the version here.
     */
    @Test
    void givenTheDropdownZoomWorkaround_whenTheVendoredOatIsRead_thenItIsTheVersionTheWorkaroundWasCheckedAgainst() throws IOException {
        // given: the workaround in wicket-oat.css, checked against Oat 1.0.0

        // when
        String oat = read("oat.min.css");

        // then
        assertThat(oat).startsWith("/* Oat UI v1.0.0 ");
    }

    private static Map<String, String> oatsDefaults() throws IOException {
        String oat = read("oat.min.css");
        int background = oat.indexOf("--background:");
        return declarations(oat.substring(oat.lastIndexOf(":root{", background), oat.indexOf('}', background)));
    }

    private static Map<String, String> pinnedLightAndDark() throws IOException {
        String themes = read("themes.css");
        int pinned = themes.indexOf(PINNED_LIGHT_AND_DARK);
        return declarations(themes.substring(pinned, themes.indexOf('}', pinned)));
    }

    /** The selectors of the themes with a dark color scheme, such as [data-theme="dracula"]. */
    private static List<String> darkThemes() throws IOException {
        return Pattern.compile("\\n(\\[data-theme=\"[a-z-]+\"\\]) \\{\\s*color-scheme: dark;").matcher(read("themes.css"))
                .results().map(match -> match.group(1)).toList();
    }

    private static String printRule() throws IOException {
        String themes = read("themes.css");
        int print = themes.indexOf("@media print {");
        assertThat(print).as("themes.css's print rule").isPositive();
        return themes.substring(print, themes.indexOf('}', print));
    }

    private static String firstLayerStatement(String stylesheet, String pattern) throws IOException {
        Matcher layer = Pattern.compile(pattern).matcher(read(stylesheet));
        assertThat(layer.find()).as("an @layer in " + stylesheet).isTrue();
        return layer.group(0);
    }

    private static String layerNames(String layerStatement) {
        return layerStatement.replaceAll("^@layer |[;{]$| ", "");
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
