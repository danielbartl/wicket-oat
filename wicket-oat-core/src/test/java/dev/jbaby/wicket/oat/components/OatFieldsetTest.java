package dev.jbaby.wicket.oat.components;

import dev.jbaby.wicket.oat.components.form.OatTextField;
import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.model.CompoundPropertyModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.FormTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import java.io.Serializable;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/** OatFieldset: a group of fields under a legend, with an optional description. */
class OatFieldsetTest {

    private static final String FIELDSET = "<fieldset wicket:id='id'><span wicket:id='child'></span></fieldset>";
    private static final String BILLING_FORM = "<form wicket:id='form'><fieldset wicket:id='billing'><div wicket:id='street'></div></fieldset></form>";

    private final WicketTester tester = new WicketTester();

    @Test
    void givenALegend_whenRendered_thenItShowsAboveTheContentWithoutADescription() {
        // given
        OatFieldset billing = withContent(new OatFieldset("id", "Billing address"));

        // when
        tester.startComponentInPage(billing, Markup.of(FIELDSET));

        // then
        assertThat(tester.getTagByWicketId("legend").getName()).isEqualTo("legend");
        assertThat(tester.getTagByWicketId("legend").getValue()).isEqualTo("Billing address");
        assertThat(tester.getTagByWicketId("child").getValue()).isEqualTo("Inside");
        assertThat(tester.getTagByWicketId("description")).isNull();
    }

    @Test
    void givenNoLegend_whenRendered_thenTheLegendIsLookedUpByTheIdOrIsTheId() {
        // given
        OatFieldset fieldset = withContent(new OatFieldset("id"));

        // when
        tester.startComponentInPage(fieldset, Markup.of(FIELDSET));

        // then
        assertThat(tester.getTagByWicketId("legend").getValue()).isEqualTo("id");
    }

    @Test
    void givenADescription_whenRendered_thenItShows() {
        // given
        OatFieldset shipping = withContent(new OatFieldset("id", Model.of("Shipping")).setDescription("Where we send the goods"));

        // when
        tester.startComponentInPage(shipping, Markup.of(FIELDSET));

        // then
        assertThat(tester.getTagByWicketId("description").getValue()).isEqualTo("Where we send the goods");
    }

    @Test
    void givenADescriptionSetAndThenRemoved_whenRendered_thenThereIsNone() {
        // given
        OatFieldset shipping = withContent(new OatFieldset("id", Model.of("Shipping")).setDescription("Where we send the goods"));
        shipping.setDescription((String) null);

        // when
        tester.startComponentInPage(shipping, Markup.of(FIELDSET));

        // then
        assertThat(tester.getTagByWicketId("description")).isNull();
    }

    @Test
    void givenADivInsteadOfAFieldsetTag_whenRendered_thenItFailsNamingTheFieldsetTag() {
        // given
        OatFieldset billing = withContent(new OatFieldset("id", "Billing"));

        // when
        Throwable thrown = catchThrowable(() -> tester.startComponentInPage(billing,
                Markup.of("<div wicket:id='id'><span wicket:id='child'></span></div>")));

        // then
        assertThat(thrown).hasMessageContaining("fieldset");
    }

    @Test
    void givenAFieldInsideAFieldsetInAFormWithACompoundPropertyModel_whenRendered_thenItShowsItsProperty() {
        // given
        Form<Address> form = billingForm(new Address());

        // when
        tester.startComponentInPage(form, Markup.of(BILLING_FORM));

        // then
        assertThat(tester.getTagByWicketId("input").getAttribute("value")).isEqualTo("Main St");
    }

    @Test
    void givenAFieldInsideAFieldsetInAFormWithACompoundPropertyModel_whenSubmitted_thenItsPropertyIsUpdated() {
        // given
        Address address = new Address();
        tester.startComponentInPage(billingForm(address), Markup.of(BILLING_FORM));
        FormTester form = tester.newFormTester("form");
        form.setValue("billing:billing_body:street:input", "Elm St"); // a Border's children are in its body

        // when
        form.submit();

        // then
        assertThat(address.street).isEqualTo("Elm St");
    }

    private static OatFieldset withContent(OatFieldset fieldset) {
        fieldset.add(new Label("child", "Inside"));
        return fieldset;
    }

    private static Form<Address> billingForm(Address address) {
        Form<Address> form = new Form<>("form", new CompoundPropertyModel<>(address));
        OatFieldset billing = new OatFieldset("billing", "Billing");
        billing.add(new OatTextField<>("street"));
        form.add(billing);
        return form;
    }

    public static class Address implements Serializable {
        public String street = "Main St";
    }
}
