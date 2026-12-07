package dev.jbaby.wicket.oat.components;

import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.link.Link;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * OatBreadcrumb: the trail of levels above the current page, each a link. A long trail collapses its middle levels
 * into a "…" menu.
 */
class OatBreadcrumbTest {

    private static final List<String> FOLDERS = List.of("Home", "Projects", "2026", "Wicket Oat", "Docs", "Breadcrumb");

    private final WicketTester tester = new WicketTester();

    @BeforeEach
    void inEnglish() {
        tester.getSession().setLocale(Locale.US);
    }

    @Test
    void givenSixLevels_whenRendered_thenAllShowInANavNamedBreadcrumb() {
        // given
        OatBreadcrumb<String> breadcrumb = breadcrumb(Model.ofList(FOLDERS));

        // when
        render(breadcrumb);

        // then
        assertThat(labels("items")).containsExactlyElementsOf(FOLDERS);
        tester.assertInvisible("breadcrumb:list:more");
        tester.assertInvisible("breadcrumb:list:currentItem");
        assertThat(tester.getTagByWicketId("breadcrumb").getAttribute("aria-label")).isEqualTo("Breadcrumb");
    }

    @Test
    void givenLevelsFilledBySubclass_whenRendered_thenEachButTheLastHasASeparatorAndTheLastIsTheCurrentPage() {
        // given
        OatBreadcrumb<String> breadcrumb = new OatBreadcrumb<String>("breadcrumb", Model.ofList(List.of("Home", "Docs", "Breadcrumb"))) {
            @Override
            protected void populateItem(ListItem<String> item) {
                item.add(link(item.getModelObject()));
            }
        };

        // when
        render(breadcrumb);

        // then
        tester.assertVisible("breadcrumb:list:items:0:separator");
        tester.assertInvisible("breadcrumb:list:items:2:separator");
        assertThat(currentPages()).singleElement().extracting(TagTester::getValue).asString().contains("Breadcrumb");
    }

    @Test
    void givenSixLevelsAndAMaximumOfThree_whenRendered_thenItShowsTheFirstLevelAMenuOfTheMiddleOnesAndTheLastTwo() {
        // given
        OatBreadcrumb<String> breadcrumb = breadcrumb(Model.ofList(FOLDERS)).setMaxItems(3);

        // when
        render(breadcrumb);

        // then
        assertThat(labels("items")).containsExactly("Home");
        assertThat(labels("hidden")).containsExactly("Projects", "2026", "Wicket Oat");
        assertThat(labels("tail")).containsExactly("Docs", "Breadcrumb");
    }

    @Test
    void givenACollapsedTrail_whenRendered_thenTheMoreButtonIsAClosedMenuButtonNamedForScreenReaders() {
        // given
        OatBreadcrumb<String> breadcrumb = breadcrumb(Model.ofList(FOLDERS)).setMaxItems(3);

        // when
        render(breadcrumb);

        // then
        TagTester button = tester.getTagByWicketId("button");
        assertThat(button.getAttribute("aria-label")).isEqualTo("Show more levels");
        assertThat(button.getAttribute("aria-haspopup")).isEqualTo("menu");
        assertThat(button.getAttribute("aria-expanded")).isEqualTo("false");
        assertThat(button.getAttribute("popovertarget")).isEqualTo(tester.getTagByWicketId("menu").getAttribute("id"));
    }

    @Test
    void givenACollapsedTrail_whenRendered_thenTheHiddenLevelsAreMenuItemsOfAMenu() {
        // given
        OatBreadcrumb<String> breadcrumb = breadcrumb(Model.ofList(FOLDERS)).setMaxItems(3);

        // when
        render(breadcrumb);

        // then
        assertThat(tester.getTagByWicketId("menu").getAttribute("role")).isEqualTo("menu");
        assertThat(TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "role", "menuitem", false)).hasSize(3);
    }

    @Test
    void givenACollapsedTrail_whenRendered_thenOnlyTheLastLevelIsTheCurrentPageAndHasNoSeparator() {
        // given
        OatBreadcrumb<String> breadcrumb = breadcrumb(Model.ofList(FOLDERS)).setMaxItems(3);

        // when
        render(breadcrumb);

        // then
        assertThat(currentPages()).singleElement().extracting(TagTester::getValue).asString().contains("Breadcrumb");
        tester.assertVisible("breadcrumb:list:items:0:separator");
        tester.assertVisible("breadcrumb:list:tail:4:separator");
        tester.assertInvisible("breadcrumb:list:tail:5:separator");
    }

    @Test
    void givenACollapsedTrailThatLostALevelSinceItRendered_whenALevelIsClicked_thenItsLinkGetsThatLevel() {
        // given
        List<String> folders = new ArrayList<>(FOLDERS);
        List<String> clicked = new ArrayList<>();
        render(OatBreadcrumb.of("breadcrumb", () -> folders, (item, folder) -> item.add(new Link<String>("link", item.getModel()) {
            @Override
            public void onClick() {
                clicked.add(getModelObject());
            }
        }.add(new Label("label", folder)))).setMaxItems(3));
        folders.remove("Breadcrumb");

        // when
        tester.clickLink("breadcrumb:list:tail:4:link");

        // then
        assertThat(clicked).containsExactly("Docs");
    }

    @Test
    void givenExactlyAsManyLevelsAsTheMaximum_whenRendered_thenAllShow() {
        // given
        OatBreadcrumb<String> breadcrumb = breadcrumb(Model.ofList(FOLDERS)).setMaxItems(6);

        // when
        render(breadcrumb);

        // then
        assertThat(labels("items")).containsExactlyElementsOf(FOLDERS);
        tester.assertInvisible("breadcrumb:list:more");
    }

    @Test
    void givenTheCurrentPagesTitle_whenRenderedWithAMaximumOfTwo_thenTheTitleEndsTheTrailAndCountsAsALevel() {
        // given
        OatBreadcrumb<String> breadcrumb = breadcrumb(Model.ofList(FOLDERS)).setCurrent(Model.of("Collapsing")).setMaxItems(2);

        // when
        render(breadcrumb);

        // then
        assertThat(labels("items")).containsExactly("Home");
        assertThat(labels("hidden")).containsExactly("Projects", "2026", "Wicket Oat", "Docs", "Breadcrumb");
        assertThat(labels("tail")).isEmpty();
        TagTester current = tester.getTagByWicketId("current");
        assertThat(current.getValue()).isEqualTo("Collapsing");
        assertThat(current.getAttribute("aria-current")).isEqualTo("page");
    }

    @Test
    void givenTheCurrentPagesTitle_whenRendered_thenNoneOfTheLinkedLevelsIsTheCurrentPage() {
        // given
        OatBreadcrumb<String> breadcrumb = breadcrumb(Model.ofList(FOLDERS)).setCurrent(Model.of("Collapsing")).setMaxItems(2);

        // when
        render(breadcrumb);

        // then
        assertThat(currentPages()).hasSize(1);
    }

    @Test
    void givenACurrentPageModelWithoutATitle_whenRendered_thenTheLastLevelIsTheCurrentPage() {
        // given
        OatBreadcrumb<String> breadcrumb = breadcrumb(Model.ofList(FOLDERS.subList(0, 2))).setCurrent(Model.of((String) null));

        // when
        render(breadcrumb);

        // then
        tester.assertInvisible("breadcrumb:list:currentItem");
        tester.assertInvisible("breadcrumb:list:items:1:separator");
        assertThat(currentPages()).singleElement().extracting(TagTester::getValue).asString().contains("Projects");
    }

    @Test
    void givenANameInTheMarkup_whenRendered_thenTheNavKeepsIt() {
        // given
        OatBreadcrumb<String> breadcrumb = breadcrumb(Model.ofList(FOLDERS));

        // when
        tester.startComponentInPage(breadcrumb, Markup.of("<nav wicket:id='breadcrumb' aria-label='Folders'></nav>"));

        // then
        assertThat(tester.getTagByWicketId("breadcrumb").getAttribute("aria-label")).isEqualTo("Folders");
    }

    @Test
    void givenANameSetInJava_whenRendered_thenTheNavHasIt() {
        // given
        OatBreadcrumb<String> breadcrumb = breadcrumb(Model.ofList(FOLDERS)).setLabel("Path");

        // when
        render(breadcrumb);

        // then
        assertThat(tester.getTagByWicketId("breadcrumb").getAttribute("aria-label")).isEqualTo("Path");
    }

    @Test
    void givenLevelsThatCountTheirLoads_whenRenderedCollapsed_thenTheyAreLoadedOnce() {
        // given
        AtomicInteger loads = new AtomicInteger();
        OatBreadcrumb<String> breadcrumb = breadcrumb(() -> {
            loads.incrementAndGet();
            return FOLDERS;
        }).setMaxItems(3);

        // when
        render(breadcrumb);

        // then
        assertThat(loads).hasValue(1);
    }

    @Test
    void givenNoLevels_whenRendered_thenNothingShows() {
        // given
        OatBreadcrumb<String> breadcrumb = breadcrumb(Model.ofList(null)).setMaxItems(2);

        // when
        render(breadcrumb);

        // then
        tester.assertInvisible("breadcrumb");
        assertThat(tester.getLastResponseAsString()).doesNotContain("<nav");
    }

    @Test
    void givenNoLevelsButACurrentPagesTitle_whenRendered_thenNothingShows() {
        // given
        OatBreadcrumb<String> breadcrumb = breadcrumb(Model.ofList(List.of())).setCurrent(Model.of("Home"));

        // when
        render(breadcrumb);

        // then
        tester.assertInvisible("breadcrumb");
    }

    @Test
    void givenAMaximumOfOne_whenSet_thenItIsRejectedAsATrailShowsAtLeastItsFirstAndLastLevel() {
        // given
        OatBreadcrumb<String> breadcrumb = breadcrumb(Model.ofList(FOLDERS));

        // when
        Throwable thrown = catchThrowable(() -> breadcrumb.setMaxItems(1));

        // then
        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void givenAGermanUser_whenACollapsedTrailRenders_thenTheNavAndTheMoreButtonAreNamedInGerman() {
        // given
        tester.getSession().setLocale(Locale.GERMAN);
        OatBreadcrumb<String> breadcrumb = breadcrumb(Model.ofList(FOLDERS)).setMaxItems(3);

        // when
        render(breadcrumb);

        // then
        assertThat(tester.getTagByWicketId("breadcrumb").getAttribute("aria-label")).isEqualTo("Brotkrümelnavigation");
        assertThat(tester.getTagByWicketId("button").getAttribute("aria-label")).isEqualTo("Weitere Ebenen anzeigen");
    }

    private static OatBreadcrumb<String> breadcrumb(IModel<List<String>> levels) {
        return OatBreadcrumb.of("breadcrumb", levels, (item, folder) -> item.add(link(folder)));
    }

    private static Link<Void> link(String folder) {
        Link<Void> link = new Link<>("link") {
            @Override
            public void onClick() {
            }
        };
        link.add(new Label("label", folder));
        return link;
    }

    private void render(OatBreadcrumb<String> breadcrumb) {
        tester.startComponentInPage(breadcrumb, Markup.of("<nav wicket:id='breadcrumb'></nav>"));
    }

    /** The labels of the levels in one part of the trail: "items", "hidden" (the "…" menu) or "tail". */
    private List<String> labels(String part) {
        return TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "wicket:id", part, false).stream()
                .map(item -> item.getChild("wicket:id", "label").getValue())
                .toList();
    }

    private List<TagTester> currentPages() {
        return TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "aria-current", "page", false);
    }
}
