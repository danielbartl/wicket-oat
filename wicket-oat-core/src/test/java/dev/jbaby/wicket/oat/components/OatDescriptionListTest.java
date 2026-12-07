package dev.jbaby.wicket.oat.components;

import dev.jbaby.wicket.oat.OatVariant;
import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.model.CompoundPropertyModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/** OatDescriptionList: labels and values, such as a record's details, as a description list. */
class OatDescriptionListTest {

    private final WicketTester tester = new WicketTester();

    @BeforeEach
    void inEnglish() {
        tester.getSession().setLocale(Locale.US);
    }

    @Test
    void givenPropertiesValuesAndAComponent_whenRendered_thenEachIsATermWithItsValueFormattedForTheUser() {
        // given
        OatDescriptionList details = new OatDescriptionList("details", new CompoundPropertyModel<>(new Customer()))
                .addProperty("name")
                .addProperty("vatId")
                .addProperty("since")
                .addItem("Revenue", Model.of(1234))
                .addItem(Model.of("Status"), id -> new OatBadge(id, "Active", OatVariant.SUCCESS));

        // when
        tester.startComponentInPage(details, Markup.of("<dl wicket:id='details'></dl>"));

        // then
        assertThat(tester.getTagByWicketId("details").getAttribute("class")).isEqualTo("oat-dl");
        assertThat(tags("term")).extracting(TagTester::getValue).containsExactly("name", "vatId", "since", "Revenue", "Status");
        assertThat(tags("term")).allMatch(term -> "dt".equals(term.getName()));
        assertThat(tags("value")).extracting(TagTester::getValue).containsExactly("ACME GmbH", "—", "Mar 1, 2019", "1,234", "Active");
        assertThat(tags("value").get(4).getAttribute("class")).isEqualTo("badge");
    }

    @Test
    void givenAComponentWithAnotherIdThanItIsGiven_whenAdded_thenItIsRejected() {
        // given
        OatDescriptionList list = new OatDescriptionList("d");

        // when
        Throwable thrown = catchThrowable(() -> list.addItem(Model.of("x"), id -> new Label("other")));

        // then
        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void givenADivInsteadOfADlTag_whenRendered_thenItFailsNamingTheDlTag() {
        // given
        OatDescriptionList list = new OatDescriptionList("d").addItem("a", Model.of("b"));

        // when
        Throwable thrown = catchThrowable(() -> tester.startComponentInPage(list, Markup.of("<div wicket:id='d'></div>")));

        // then
        assertThat(thrown).hasMessageContaining("dl");
    }

    private List<TagTester> tags(String wicketId) {
        return TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "wicket:id", wicketId, false);
    }

    public static class Customer implements Serializable {
        public String name = "ACME GmbH";
        public String vatId;
        public LocalDate since = LocalDate.of(2019, 3, 1);
    }
}
