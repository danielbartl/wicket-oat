package dev.jbaby.wicket.oat.components;

import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/** OatPageHeader: a page's title, with an optional subtitle, breadcrumb trail and actions. */
class OatPageHeaderTest {

    private static final Class<LayoutAndNavigationTestPages.Home> HOME = LayoutAndNavigationTestPages.Home.class;

    private final WicketTester tester = new WicketTester();

    @BeforeEach
    void inEnglish() {
        tester.getSession().setLocale(Locale.US);
    }

    @Test
    void givenATitleASubtitleAndAnAction_whenRendered_thenItShowsThemInOatsPageHeader() {
        // given
        OatPageHeader header = new OatPageHeader("header", "Invoices").setSubtitle("23 open");
        header.add(new Label("new", "New invoice"));

        // when
        tester.startComponentInPage(header, Markup.of("<header wicket:id='header'><span wicket:id='new'></span></header>"));

        // then
        assertThat(tester.getTagByWicketId("header").getAttribute("class")).isEqualTo("oat-page-header");
        assertThat(tester.getTagByWicketId("title").getValue()).isEqualTo("Invoices");
        assertThat(tester.getTagByWicketId("subtitle").getValue()).isEqualTo("23 open");
        assertThat(tester.getTagByWicketId("new").getValue()).isEqualTo("New invoice");
    }

    @Test
    void givenABreadcrumb_whenRendered_thenTheLevelsAreLinksAndTheTitleIsTheCurrentPage() {
        // given
        OatPageHeader header = new OatPageHeader("header", "Invoices").setBreadcrumb(List.of(MenuItem.of("Home", HOME)));

        // when
        render(header);

        // then
        assertThat(tester.getTagByWicketId("breadcrumb").getAttribute("aria-label")).isEqualTo("Breadcrumb");
        assertThat(tester.getTagByWicketId("link").getName()).isEqualTo("a");
        TagTester current = tester.getTagByWicketId("current");
        assertThat(current.getValue()).isEqualTo("Invoices");
        assertThat(current.getAttribute("aria-current")).isEqualTo("page");
    }

    @Test
    void givenOnlyAnId_whenRendered_thenTheTitleIsLookedUpByTheIdOrIsTheIdAndNothingElseShows() {
        // given
        OatPageHeader header = new OatPageHeader("orders");

        // when
        tester.startComponentInPage(header, Markup.of("<header wicket:id='orders'></header>"));

        // then
        assertThat(tester.getTagByWicketId("title").getValue()).isEqualTo("orders");
        assertThat(tester.getTagByWicketId("subtitle")).isNull();
        assertThat(tester.getTagByWicketId("breadcrumb")).isNull();
    }

    @Test
    void givenABreadcrumbWithAGroup_whenSet_thenItIsRejected() {
        // given
        OatPageHeader header = new OatPageHeader("header", "Title");

        // when
        Throwable thrown = catchThrowable(() -> header.setBreadcrumb(List.of(MenuItem.group("Group", MenuItem.of("Home", HOME)))));

        // then
        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void givenADivInsteadOfAHeaderTag_whenRendered_thenItFailsNamingTheHeaderTag() {
        // given
        OatPageHeader header = new OatPageHeader("h", "Title");

        // when
        Throwable thrown = catchThrowable(() -> tester.startComponentInPage(header, Markup.of("<div wicket:id='h'></div>")));

        // then
        assertThat(thrown).hasMessageContaining("header");
    }

    @Test
    void givenFourLevelsAndAMaximumOfThree_whenRendered_thenTheBreadcrumbCollapsesWithTheTitleAsItsLastLevel() {
        // given
        OatPageHeader header = new OatPageHeader("header", "Invoice INV-1")
                .setBreadcrumb(List.of(
                        MenuItem.of("Home", HOME),
                        MenuItem.of("Sales", HOME),
                        MenuItem.of("Customers", HOME),
                        MenuItem.of("ACME", HOME)))
                .setBreadcrumbMaxItems(3);

        // when
        render(header);

        // then
        assertThat(levels("items")).containsExactly("Home");
        assertThat(levels("hidden")).containsExactly("Sales", "Customers");
        assertThat(levels("tail")).containsExactly("ACME");
        assertThat(tester.getTagByWicketId("current").getValue()).isEqualTo("Invoice INV-1");
        assertThat(tester.getTagByWicketId("breadcrumb").getAttribute("aria-label")).isEqualTo("Breadcrumb");
    }

    @Test
    void givenABreadcrumbThatCountsItsLoads_whenRendered_thenItIsLoadedOnce() {
        // given
        AtomicInteger loads = new AtomicInteger();
        OatPageHeader header = new OatPageHeader("header", "Invoice INV-1").setBreadcrumb(() -> {
            loads.incrementAndGet();
            return List.of(MenuItem.of("Home", HOME));
        });
        loads.set(0); // setBreadcrumb checks the levels once when it is called

        // when
        render(header);

        // then
        assertThat(loads).hasValue(1);
    }

    @Test
    void givenAGermanUser_whenRenderedWithABreadcrumb_thenTheBreadcrumbIsNamedInGerman() {
        // given
        tester.getSession().setLocale(Locale.GERMAN);
        OatPageHeader header = new OatPageHeader("header", "Rechnung").setBreadcrumb(List.of(MenuItem.of("Start", HOME)));

        // when
        render(header);

        // then
        assertThat(tester.getTagByWicketId("breadcrumb").getAttribute("aria-label")).isEqualTo("Brotkrümelnavigation");
    }

    private void render(OatPageHeader header) {
        tester.startComponentInPage(header, Markup.of("<header wicket:id='header'></header>"));
    }

    /** The labels of the levels in one part of the trail: "items", "hidden" (the "…" menu) or "tail". */
    private List<String> levels(String part) {
        return TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "wicket:id", part, false).stream()
                .map(item -> item.getChild("wicket:id", "label").getValue())
                .toList();
    }
}
