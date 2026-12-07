package dev.jbaby.wicket.oat.components.form;

import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.util.tester.FormTester;
import org.apache.wicket.util.tester.WicketTester;

/** Typing into a money or percent field and submitting it, as the decimal fields' specs do. */
final class DecimalFields {

    private DecimalFields() {
    }

    /** Renders the field in a form and returns a FormTester with the text typed into the field. */
    static FormTester typedInto(WicketTester tester, BaseOatField<?, ?, ?> field, String text) {
        Form<Void> form = new Form<>("form");
        form.add(field);
        tester.startComponentInPage(form, Markup.of("<form wicket:id='form'><div wicket:id='" + field.getId() + "'></div></form>"));
        FormTester formTester = tester.newFormTester("form");
        formTester.setValue(field.getId() + ":input", text);
        return formTester;
    }
}
