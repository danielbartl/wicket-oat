package dev.jbaby.wicket.oat.components;

import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.link.Link;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

/** OatPagination: a named nav with a row of buttons, one per page, filled from a list. */
class OatPaginationTest {

    private static final String PAGINATION_WITH_LINKS = "<nav wicket:id='pagination'><menu wicket:id='menu'><li wicket:id='items'>"
            + "<a wicket:id='link' class='button outline small'><span wicket:id='label'></span></a>"
            + "</li></menu></nav>";

    private final WicketTester tester = new WicketTester();

    @BeforeEach
    void inEnglish() {
        tester.getSession().setLocale(Locale.US);
    }

    @Test
    void givenThreePagesFilledBySubclass_whenRendered_thenANavNamedPaginationHasARowOfThreeButtons() {
        // given
        OatPagination<String> pagination = new OatPagination<>("pagination", Model.ofList(List.of("1", "2", "3"))) {
            @Override
            protected void populateItem(ListItem<String> item) {
                Link<Void> link = new Link<>("link") {
                    @Override
                    public void onClick() {
                    }
                };
                link.add(new Label("label", item.getModelObject()));
                item.add(link);
            }
        };

        // when
        tester.startComponentInPage(pagination, Markup.of(PAGINATION_WITH_LINKS));

        // then
        assertThat(tester.getTagByWicketId("pagination").getAttribute("aria-label")).isEqualTo("Pagination");
        TagTester menu = tester.getTagByWicketId("menu");
        assertThat(menu.getName()).isEqualTo("menu");
        assertThat(menu.getAttribute("class")).contains("buttons");
        assertThat(TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "wicket:id", "link", false))
                .extracting(TagTester::getValue)
                .containsExactly("<span wicket:id=\"label\">1</span>", "<span wicket:id=\"label\">2</span>", "<span wicket:id=\"label\">3</span>");
    }

    @Test
    void givenAGermanUser_whenRendered_thenTheNavIsNamedInGerman() {
        // given
        tester.getSession().setLocale(Locale.GERMAN);

        // when
        String name = renderedName("");

        // then
        assertThat(name).isEqualTo("Seitennavigation");
    }

    @Test
    void givenANameInTheMarkup_whenRendered_thenTheNavKeepsItAlone() {
        // given
        tester.getSession().setLocale(Locale.GERMAN);

        // when
        String name = renderedName(" aria-label='Seiten'");

        // then: not "Seiten Seitennavigation"
        assertThat(name).isEqualTo("Seiten");
    }

    private String renderedName(String navAttributes) {
        OatPagination<String> pagination = OatPagination.of("pagination", Model.ofList(List.of("1")),
                (item, page) -> item.add(new Label("label", page)));
        tester.startComponentInPage(pagination, Markup.of("<nav wicket:id='pagination'" + navAttributes + ">"
                + "<menu wicket:id='menu'><li wicket:id='items'><span wicket:id='label'></span></li></menu></nav>"));
        return tester.getTagByWicketId("pagination").getAttribute("aria-label");
    }
}
