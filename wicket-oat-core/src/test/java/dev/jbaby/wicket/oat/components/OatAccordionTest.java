package dev.jbaby.wicket.oat.components;

import dev.jbaby.wicket.oat.Oat;
import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** OatAccordion: a list rendered as details elements that open one at a time, or independently. */
class OatAccordionTest {

    private static final String ACCORDION = "<details wicket:id='faq'><summary wicket:id='title'></summary>"
            + "<div wicket:id='content'></div></details>";

    private final WicketTester tester = new WicketTester();

    @Test
    void givenASubclassFillingEachItem_whenRendered_thenEachItemIsADetailsWithItsTitleAndContent() {
        // given
        OatAccordion<String> accordion = new OatAccordion<String>("faq", Model.ofList(List.of("Shipping", "Returns"))) {
            @Override
            protected void populateItem(ListItem<String> item) {
                item.add(new Label("title", item.getModelObject()));
                item.add(new Label("content", "About " + item.getModelObject()));
            }
        };

        // when
        tester.startComponentInPage(accordion, Markup.of(ACCORDION));

        // then
        assertThat(tester.getTagsByWicketId("title").get(0).getValue()).isEqualTo("Shipping");
        assertThat(tester.getTagsByWicketId("content").get(1).getValue()).isEqualTo("About Returns");
    }

    @Test
    void givenALambdaFillingEachItemFromItsObject_whenRendered_thenEachItemShowsItsObject() {
        // given
        OatAccordion<String> accordion = OatAccordion.of("faq", Model.ofList(List.of("Shipping", "Returns")), (item, question) -> {
            item.add(new Label("title", question));
            item.add(new Label("content", "About " + question));
        });

        // when
        tester.startComponentInPage(accordion, Markup.of(ACCORDION));

        // then
        assertThat(tester.getTagsByWicketId("content").get(1).getValue()).isEqualTo("About Returns");
    }

    @Test
    void givenAnAccordion_whenRendered_thenItsItemsShareANameSoOnlyOneIsOpenAtATime() {
        // given
        OatAccordion<String> accordion = OatAccordion.of("faq", Model.ofList(List.of("Shipping", "Returns")), (item, question) -> {
            item.add(new Label("title", question));
            item.add(new Label("content", "About " + question));
        });

        // when
        tester.startComponentInPage(accordion, Markup.of(ACCORDION));

        // then
        List<TagTester> items = tagsNamed("details");
        assertThat(items).extracting(item -> item.getAttribute("name")).doesNotContainNull().containsOnly(items.get(0).getAttribute("name"));
    }

    @Test
    void givenANonExclusiveAccordionMadeByTheOatFacade_whenRendered_thenItsItemsHaveNoNameSoEachOpensOnItsOwn() {
        // given
        OatAccordion<String> accordion = Oat.Components.accordion("faq", Model.ofList(List.of("1", "2")), false, (item, value) -> {
            item.add(new Label("title", "Title " + value));
            item.add(new Label("content", "Content " + value));
        });

        // when
        tester.startComponentInPage(accordion, Markup.of(ACCORDION));

        // then
        assertThat(tester.getTagsByWicketId("title").get(0).getValue()).isEqualTo("Title 1");
        assertThat(tagsNamed("details"))
                .extracting(item -> item.getAttribute("name")).containsOnlyNulls();
    }

    private List<TagTester> tagsNamed(String name) {
        return TagTester.createTags(tester.getLastResponseAsString(), tag -> tag.getName().equals(name), false);
    }
}
