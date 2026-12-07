package dev.jbaby.wicket.oat.components.form;

import org.apache.wicket.Component;
import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.FormTester;
import org.apache.wicket.util.tester.WicketTester;

import java.util.List;

/** The sizes the choice fields' specs choose from, and a form to put such a field in. */
final class ChoiceFields {

    static final IModel<List<String>> SIZES = Model.ofList(List.of("Small", "Medium", "Large"));

    private ChoiceFields() {
    }

    /** Renders the field, with the id "choice", in a form, and returns a FormTester for it. */
    static FormTester inAForm(WicketTester tester, Component field) {
        Form<Void> form = new Form<>("form");
        form.add(field);
        tester.startComponentInPage(form, Markup.of("<form wicket:id='form'><div wicket:id='choice'></div></form>"));
        return tester.newFormTester("form");
    }
}
