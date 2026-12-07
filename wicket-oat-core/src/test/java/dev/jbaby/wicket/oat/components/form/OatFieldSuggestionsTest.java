package dev.jbaby.wicket.oat.components.form;

import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** A field's suggestions: values the browser offers as the user types, from a datalist. */
class OatFieldSuggestionsTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenSuggestions_whenTheFieldRenders_thenItsInputOffersThemFromADatalist() {
        // given
        OatTextField<String> city = new OatTextField<String>("city", "City", Model.of("")).setSuggestions(List.of("Berlin", "Vienna"));

        // when
        tester.startComponentInPage(city);

        // then
        TagTester datalist = tester.getTagByWicketId("suggestions");
        assertThat(datalist.getName()).isEqualTo("datalist");
        assertThat(tester.getTagByWicketId("input").getAttribute("list")).isEqualTo(datalist.getAttribute("id"));
        assertThat(TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "wicket:id", "option", false))
                .extracting(option -> option.getAttribute("value")).containsExactly("Berlin", "Vienna");
    }

    @Test
    void givenNoSuggestions_whenTheFieldRenders_thenThereIsNoDatalist() {
        // given
        OatTextField<String> city = new OatTextField<>("city", "City", Model.of(""));

        // when
        tester.startComponentInPage(city);

        // then
        assertThat(tester.getLastResponseAsString()).doesNotContain("datalist");
        assertThat(tester.getTagByWicketId("input").getAttribute("list")).isNull();
    }
}
