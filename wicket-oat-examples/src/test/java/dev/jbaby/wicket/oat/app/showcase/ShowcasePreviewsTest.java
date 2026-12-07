package dev.jbaby.wicket.oat.app.showcase;

import org.apache.wicket.protocol.http.WebApplication;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * The showcase page's scenarios as the website shows them: rendered in English and without
 * Wicket's own tags and attributes, written to {@code target/showcase/previews.json}, and with
 * {@code -Dshowcase.site=../wicket-oat-site/index.html} put into the website's card with the
 * same {@code data-preview}, so the site shows what the library renders rather than a copy of it.
 */
@SpringBootTest
class ShowcasePreviewsTest {

    private static final Path PREVIEWS_JSON = Path.of("target/showcase/previews.json");
    private static final Pattern RELATIVE_LINK = Pattern.compile("href=\"(\\./|\\.\\./|\\?)[^\"]*\"");
    private static final Pattern CARD = Pattern.compile("<div[^>]*\\sdata-preview=\"([a-z0-9-]+)\"[^>]*>");
    private static final Pattern ID = Pattern.compile("\\sid=\"([^\"]+)\"");
    private static final Pattern DIV = Pattern.compile("<div[\\s>]|</div>");

    @Autowired
    private WebApplication wicketApp;

    @Test
    void givenEveryScenario_whenTheShowcaseIsRenderedAsTheWebsiteShowsIt_thenEachHasAPreviewWithoutWicketsTags() {
        // given
        List<String> scenarios = Scenarios.ALL.stream().flatMap(group -> group.scenarios().stream()).map(Scenario::id).toList();

        // when
        Map<String, String> previews = render();

        // then
        assertThat(previews).containsOnlyKeys(scenarios);
        assertThat(previews).allSatisfy((id, preview) -> assertThat(preview).as(id).isNotBlank().doesNotContain("wicket:"));
    }

    @Test
    void givenThePreviews_whenWrittenForTheWebsite_thenPreviewsJsonHasEveryScenarioByItsId() throws IOException {
        // given
        Map<String, String> previews = render();

        // when
        Files.createDirectories(PREVIEWS_JSON.getParent());
        Files.writeString(PREVIEWS_JSON, json(previews));

        // then
        assertThat(Files.readString(PREVIEWS_JSON)).startsWith("{\n").endsWith("\n}\n")
                .contains(previews.keySet().stream().map(id -> "\n  \"" + id + "\": \"").toList());
    }

    @Test
    @EnabledIfSystemProperty(named = "showcase.site", matches = ".+")
    void givenTheWebsitesPage_whenItsCardsAreFilledWithThePreviews_thenNoMarkupIdOnItIsTakenTwice() throws IOException {
        // given
        Path index = Path.of(System.getProperty("showcase.site"));
        Map<String, String> previews = render();

        // when
        Files.writeString(index, fillCards(Files.readString(index), previews));

        // then: previews bring markup ids, and one taken twice breaks labels and menus
        assertThat(ID.matcher(Files.readString(index)).results().map(id -> id.group(1)).toList()).doesNotHaveDuplicates();
    }

    @Test
    void givenTheShowcasePage_whenItIsSerializedForThePageStore_thenNothingStopsIt() {
        // given: Wicket keeps a page by serializing it, and one field that can't be leaves it unstored
        WicketTester tester = new WicketTester(wicketApp);
        tester.startPage(ShowcasePage.class, new PageParameters());

        // when
        Throwable thrown = catchThrowable(() -> serialize(tester.getLastRenderedPage()));

        // then
        assertThat(thrown).isNull();
    }

    @Test
    void givenAWebsiteCardWithACopyOfThePreview_whenFilled_thenItShowsTheRenderedPreviewInItsScenariosLayout() {
        // given
        String site = """
                <div class="showcase-card"><div class="showcase-preview" style="display:block" data-preview="alert">
                    <div role="alert">A copy</div>
                </div><div class="showcase-footer">OatAlert</div></div>""";

        // when
        String filled = fillCards(site, Map.of("alert", "<div role=\"alert\">Rendered</div>"));

        // then
        assertThat(filled).isEqualTo("""
                <div class="showcase-card"><div class="showcase-preview block" data-preview="alert">
                <div role="alert">Rendered</div>
                </div><div class="showcase-footer">OatAlert</div></div>""");
    }

    @Test
    void givenANarrowCardForAWideScenarioAndAWideCardForANarrowOne_whenFilled_thenEachCardIsAsWideAsItsScenario() {
        // given
        String site = """
                <div class="showcase-card"><div class="showcase-preview" data-preview="row-details">
                </div></div>
                <div class="showcase-card wide"><div class="showcase-preview" data-preview="alert">
                </div></div>""";

        // when
        String filled = fillCards(site, Map.of("row-details", "<p>Table</p>", "alert", "<p>Alert</p>"));

        // then
        assertThat(filled).isEqualTo("""
                <div class="showcase-card wide"><div class="showcase-preview block" data-preview="row-details">
                <p>Table</p>
                </div></div>
                <div class="showcase-card"><div class="showcase-preview block" data-preview="alert">
                <p>Alert</p>
                </div></div>""");
    }

    @Test
    void givenAWebsiteCardWithoutAScenario_whenFilled_thenItFailsNamingTheCard() {
        // given
        String site = """
                <div class="showcase-card"><div class="showcase-preview" data-preview="no-such-component">
                </div></div>""";

        // when
        Throwable thrown = catchThrowable(() -> fillCards(site, Map.of()));

        // then
        assertThat(thrown).isInstanceOf(AssertionError.class).hasMessageContaining("the website's card no-such-component has a scenario");
    }

    private Map<String, String> render() {
        // The tester initializes the application, which opens its settings
        WicketTester tester = new WicketTester(wicketApp);
        boolean strip = wicketApp.getMarkupSettings().getStripWicketTags();
        wicketApp.getMarkupSettings().setStripWicketTags(true);
        try {
            tester.getSession().setLocale(Locale.ENGLISH);
            tester.startPage(ShowcasePage.class, new PageParameters());
            String html = tester.getLastResponseAsString();

            Map<String, String> previews = new LinkedHashMap<>();
            for (Scenarios.Group group : Scenarios.ALL) {
                for (Scenario scenario : group.scenarios()) {
                    TagTester preview = TagTester.createTagByAttribute(html, "data-preview", scenario.id());
                    assertThat(preview).as(scenario.id()).isNotNull();
                    // Links into the examples app lead nowhere on the website
                    previews.put(scenario.id(), RELATIVE_LINK.matcher(preview.getValue().strip()).replaceAll("href=\"#\""));
                }
            }
            return previews;
        } finally {
            wicketApp.getMarkupSettings().setStripWicketTags(strip);
        }
    }

    // The website's page with each card's preview and layout replaced; a card without a
    // scenario fails
    static String fillCards(String site, Map<String, String> previews) {
        StringBuilder filled = new StringBuilder();
        Matcher card = CARD.matcher(site);
        int copied = 0;
        while (card.find(copied)) {
            String id = card.group(1);
            Scenario scenario = Scenarios.find(id);
            assertThat(scenario).as("the website's card " + id + " has a scenario").isNotNull();
            int end = closingDiv(site, card.end());
            // The card around the preview spans two columns if the scenario's does
            String before = site.substring(copied, card.start());
            int cardStart = before.lastIndexOf("<div class=\"showcase-card");
            if (cardStart >= 0) {
                int classEnd = before.indexOf('"', cardStart + "<div class=\"".length());
                before = before.substring(0, cardStart) + "<div class=\"showcase-card" + (scenario.wide() ? " wide" : "")
                        + before.substring(classEnd);
            }
            filled.append(before)
                    .append("<div class=\"showcase-preview").append(scenario.block() ? " block" : "")
                    .append("\" data-preview=\"").append(id).append("\">\n")
                    .append(previews.get(id)).append('\n');
            copied = end;
        }
        return filled.append(site.substring(copied)).toString();
    }

    private static void serialize(Object page) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(OutputStream.nullOutputStream())) {
            out.writeObject(page);
        }
    }

    // Where the </div> closing the div whose content starts at the given index starts
    private static int closingDiv(String html, int from) {
        Matcher tag = DIV.matcher(html);
        int depth = 1;
        while (tag.find(from)) {
            depth += tag.group().startsWith("</") ? -1 : 1;
            if (depth == 0) {
                return tag.start();
            }
            from = tag.end();
        }
        throw new IllegalArgumentException("A preview's <div> isn't closed");
    }

    private static String json(Map<String, String> previews) {
        return previews.entrySet().stream()
                .map(preview -> "  " + quote(preview.getKey()) + ": " + quote(preview.getValue()))
                .collect(Collectors.joining(",\n", "{\n", "\n}\n"));
    }

    private static String quote(String text) {
        StringBuilder quoted = new StringBuilder("\"");
        for (char c : text.toCharArray()) {
            switch (c) {
                case '"' -> quoted.append("\\\"");
                case '\\' -> quoted.append("\\\\");
                case '\n' -> quoted.append("\\n");
                case '\r' -> quoted.append("\\r");
                case '\t' -> quoted.append("\\t");
                default -> quoted.append(c < 0x20 ? String.format("\\u%04x", (int) c) : String.valueOf(c));
            }
        }
        return quoted.append('"').toString();
    }
}
