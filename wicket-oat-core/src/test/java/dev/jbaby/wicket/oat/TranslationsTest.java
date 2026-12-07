package dev.jbaby.wicket.oat;

import dev.jbaby.wicket.oat.components.OatDialog;
import dev.jbaby.wicket.oat.components.form.OatMoneyField;
import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.FormTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.Set;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Wicket Oat's texts in the user's language: English, German, Spanish, French, Italian, Japanese, Dutch and
 * Portuguese, falling back to the language of a regional locale and then to English. Apps can override any text.
 */
class TranslationsTest {

    /** Placeholders apps are meant to override, so they stay untranslated. */
    private static final Set<String> UNTRANSLATED = Set.of("OatAppLayout.title", "OatAppLayout.name");

    /** The library's sources, so a deleted file isn't hidden by a stale copy in target/classes. */
    private static final Path SOURCES = Path.of("src/main/resources/dev/jbaby/wicket/oat");

    private final WicketTester tester = new WicketTester();

    @ParameterizedTest(name = "{0} -> {1}, {2}")
    @CsvSource({
            "de-DE, Abbrechen, Bestätigen",
            "de-AT, Abbrechen, Bestätigen",
            "fi,    Cancel,    Confirm"})
    void givenAUsersLocale_whenADialogRenders_thenItsButtonsAreInTheLanguageOrItsFallback(String locale, String cancel, String confirm) {
        // given: German, Austrian German falling back to German, and Finnish, not translated, falling back to English
        tester.getSession().setLocale(Locale.forLanguageTag(locale));

        // when
        tester.startComponentInPage(new OatDialog("dialog", "Edit"));

        // then
        assertThat(tester.getTagByWicketId("cancelLabel").getValue()).isEqualTo(cancel);
        assertThat(tester.getTagByWicketId("confirmLabel").getValue()).isEqualTo(confirm);
    }

    @Test
    void givenTextsOverriddenInAPagesAndInTheApplicationsProperties_whenTheDialogRendersInGerman_thenItShowsThem() {
        // given: Cancel in OverridePage.properties, Confirm in OverrideApp_de.properties
        WicketTester app = new WicketTester(new OverrideApp());
        app.getSession().setLocale(Locale.GERMANY);

        // when
        app.startPage(OverridePage.class);

        // then
        assertThat(app.getTagByWicketId("cancelLabel").getValue()).isEqualTo("Verwerfen (Page)");
        assertThat(app.getTagByWicketId("confirmLabel").getValue()).isEqualTo("Speichern (App)");
        app.destroy();
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', textBlock = """
            de-DE | Der Wert von &#039;Price&#039; ist kein gültiger Betrag.
            ja-JP | &#039;Price&#039; は有効な金額ではありません。
            """)
    void givenAUsersLocale_whenAnAmountThatIsNoAmountIsSubmitted_thenTheErrorIsInTheirLanguage(String locale, String error) {
        // given: Japanese also shows the files are read as UTF-8
        tester.getSession().setLocale(Locale.forLanguageTag(locale));
        Form<Void> form = new Form<>("form");
        form.add(new OatMoneyField("price", "Price", Model.of(BigDecimal.ONE)));
        tester.startComponentInPage(form, Markup.of("<form wicket:id='form'><div wicket:id='price'></div></form>"));
        FormTester formTester = tester.newFormTester("form");
        formTester.setValue("price:input", "abc");

        // when
        formTester.submit();

        // then
        assertThat(tester.getTagByWicketId("feedback").getValue()).isEqualTo(error);
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"de", "es", "fr", "it", "ja", "nl", "pt"})
    void givenALanguage_whenTheLibrarysTextsAreReadInIt_thenEveryOneIsTranslated(String language) throws IOException {
        // given: the library's .properties files, but the icons', which are drawing data

        // when
        List<String> untranslated = untranslatedTexts(language);

        // then
        assertThat(untranslated).isEmpty();
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"de", "es", "fr", "it", "ja", "nl", "pt"})
    void givenALanguage_whenItsTranslationsAreRead_thenNoneHasATextTheEnglishFilesLack(String language) throws IOException {
        // given: the library's .properties files, but the icons'

        // when
        List<String> extra = textsOnlyTranslated(language);

        // then
        assertThat(extra).isEmpty();
    }

    /** The texts without a translation into the language, as "File_xx.utf8.properties: key". */
    private static List<String> untranslatedTexts(String language) throws IOException {
        List<String> untranslated = new ArrayList<>();
        for (Path bundle : bundles()) {
            Path translation = translationOf(bundle, language);
            if (!Files.exists(translation)) {
                untranslated.add(translation.getFileName() + " is missing");
                continue;
            }
            Properties translated = load(translation, StandardCharsets.UTF_8);
            for (String key : load(bundle, StandardCharsets.ISO_8859_1).stringPropertyNames()) {
                String text = translated.getProperty(key);
                if (!UNTRANSLATED.contains(key) && (text == null || text.isBlank())) {
                    untranslated.add(translation.getFileName() + ": " + key);
                }
            }
        }
        return untranslated;
    }

    /** The texts translated into the language that the English files don't have. */
    private static List<String> textsOnlyTranslated(String language) throws IOException {
        List<String> extra = new ArrayList<>();
        for (Path bundle : bundles()) {
            Path translation = translationOf(bundle, language);
            if (Files.exists(translation)) {
                Set<String> english = load(bundle, StandardCharsets.ISO_8859_1).stringPropertyNames();
                load(translation, StandardCharsets.UTF_8).stringPropertyNames().stream()
                        .filter(key -> !english.contains(key))
                        .forEach(key -> extra.add(translation.getFileName() + ": " + key));
            }
        }
        return extra;
    }

    private static List<Path> bundles() throws IOException {
        try (Stream<Path> files = Files.walk(SOURCES)) {
            List<Path> bundles = files.filter(file -> file.getFileName().toString().matches("[A-Za-z]+\\.properties"))
                    .filter(file -> !file.getParent().endsWith("icons")).toList();
            assertThat(bundles).as("the library's .properties files").isNotEmpty();
            return bundles;
        }
    }

    private static Path translationOf(Path bundle, String language) {
        return bundle.resolveSibling(bundle.getFileName().toString().replace(".properties", "_" + language + ".utf8.properties"));
    }

    private static Properties load(Path file, Charset charset) throws IOException {
        Properties properties = new Properties();
        try (InputStream in = Files.newInputStream(file); Reader reader = new InputStreamReader(in, charset)) {
            properties.load(reader);
        }
        return properties;
    }
}
