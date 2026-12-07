package dev.jbaby.wicket.oat.app;

import dev.jbaby.wicket.oat.Browser;
import org.apache.wicket.protocol.http.WebApplication;
import org.apache.wicket.util.tester.FormTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The products page, in US English: a table of products with a column chooser, a CSV export, a search,
 * category chips and a dialog to create a product.
 */
@SpringBootTest
class ProductsPageTest {
    private static final String EDITOR = "products:editor:dialog:form";
    private static final String SEARCH_FORM = "products:table:toolbar:search:form";
    private static final String CATEGORY_CHIPS = "products:table:toolbar:search:category:form:choice";

    @Autowired
    private WebApplication wicketApp;

    private WicketTester tester;

    @BeforeEach
    void aTesterForTheExampleAppInUsEnglish() {
        tester = new WicketTester(wicketApp);
        tester.getSession().setLocale(Locale.US);
    }

    @Test
    void givenTheProducts_whenOpened_thenTheTableListsThemWithItsColumnsAndExportButtons() {
        // given: the demo's products

        // when
        tester.startPage(ProductsPage.class);

        // then
        assertThat(tester.getLastResponseAsString())
                .contains("Antivirus, yearly")
                .contains(">Columns<")
                .contains(">Export CSV<");
    }

    @Test
    void givenTheNewProductDialogFilledIn_whenSaved_thenItSaysTheProductWasSaved() {
        // given
        tester.startPage(ProductsPage.class);
        tester.clickLink("products:table:toolbar:new");
        FormTester form = tester.newFormTester(EDITOR);
        form.setValue("content:name:input", "Webcam");
        form.select("content:category:input", 3);
        form.setValue("content:price:input", "79.00");
        form.setValue("content:stock:input", "30");

        // when
        tester.executeAjaxEvent(EDITOR + ":confirm", "click");

        // then
        assertThat(tester.getLastResponseAsString()).contains("Webcam saved.");
    }

    @Test
    void givenTheProducts_whenAntivirusIsSearchedFor_thenTheRowsAreRenderedAgainWithItButTheSearchFieldIsNot() {
        // given
        tester.startPage(ProductsPage.class);
        tester.newFormTester(SEARCH_FORM).setValue("search:input", "antivirus");

        // when
        tester.executeAjaxEvent(SEARCH_FORM + ":search:input", "input");

        // then: rendering the field again would lose what's typed while the rows load
        assertThat(tester.getLastResponseAsString())
                .contains("Antivirus, yearly")
                .doesNotContain("Docking station")
                .doesNotContain("type=\"search\"");
    }

    @Test
    void givenTheProducts_whenTheServicesChipIsChosen_thenOnlyServicesAreListed() {
        // given
        tester.startPage(ProductsPage.class);
        new Browser(tester).type("choice", "Services");

        // when
        tester.executeAjaxEvent(CATEGORY_CHIPS, "change");

        // then
        assertThat(tester.getLastResponseAsString())
                .contains("On-site setup")
                .contains("Backup, 1 TB")
                .doesNotContain("Docking station");
    }
}
