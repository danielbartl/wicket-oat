package dev.jbaby.wicket.oat.components.form;

import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.markup.html.form.FormComponentPanel;
import org.apache.wicket.markup.html.form.TextField;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.FormTester;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.apache.wicket.validation.validator.PatternValidator;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/** OatCustomField: an input of your own, such as a FormComponentPanel, given an Oat field's label, hint and error. */
class OatCustomFieldTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenARequiredSizeInput_whenRendered_thenItHasALegendAndItsInputsAreDescribedRequiredAndValid() {
        // given
        OatCustomField<String> size = new OatCustomField<>("size", "Size", new Model<>(), SizeInput::new);
        size.setRequired(true);

        // when
        startInAForm(size);

        // then
        assertThat(tester.getTagByWicketId("label").getName()).isEqualTo("legend");
        assertThat(tester.getTagByWicketId("width").getAttribute("aria-describedby")).isEqualTo(tester.getTagByWicketId("feedback").getAttribute("id"));
        assertThat(tester.getTagByWicketId("width").getAttribute("aria-required")).isEqualTo("true");
        assertThat(tester.getTagByWicketId("height").getAttribute("aria-invalid")).isEqualTo("false");
        assertThat(tester.getTagByWicketId("input").getAttribute("aria-required")).as("the inputs' wrapper").isNull();
    }

    @Test
    void givenAWidthAndAHeight_whenSubmitted_thenTheModelIsTheInputsConvertedValue() {
        // given
        IModel<String> model = new Model<>();
        FormTester form = startInAForm(new OatCustomField<>("size", "Size", model, SizeInput::new));
        form.setValue("size:input:width", "3");
        form.setValue("size:input:height", "4");

        // when
        form.submit();

        // then
        assertThat(model.getObject()).isEqualTo("3x4");
    }

    @Test
    void givenARequiredSizeInputLeftEmpty_whenSubmitted_thenItsInputsAndTheFieldShowTheError() {
        // given
        OatCustomField<String> size = new OatCustomField<>("size", "Size", new Model<>(), SizeInput::new);
        size.setRequired(true);
        FormTester form = startInAForm(size);
        form.setValue("size:input:width", "");
        form.setValue("size:input:height", "");

        // when
        form.submit();

        // then
        assertThat(tester.getTagByWicketId("width").getAttribute("aria-invalid")).isEqualTo("true");
        assertThat(tester.getTagByWicketId("container").getAttribute("data-field")).isEqualTo("error");
    }

    @Test
    void givenAnInnerInputRequiredLabelledAndWithAPattern_whenRendered_thenTheBrowserIsLeftNoCheckOfItsOwnAndNoLabelPlaceholder() {
        // given
        OatCustomField<String> size = new OatCustomField<>("size", "Size", new Model<>(), (id, model) -> {
            SizeInput input = new SizeInput(id, model);
            input.width.setRequired(true).setLabel(Model.of("Width")).add(new PatternValidator("[0-9]+"));
            return input;
        });

        // when
        startInAForm(size);

        // then
        TagTester width = tester.getTagByWicketId("width");
        assertThat(width.getAttribute("required")).isNull();
        assertThat(width.getAttribute("pattern")).isNull();
        assertThat(width.getAttribute("placeholder")).isNull();
    }

    @Test
    void givenAnInputWithAnotherIdThanItIsGiven_whenTheFieldMakesIt_thenItIsRejected() {
        // given
        OatCustomField<String> field = new OatCustomField<>("size", "Size", new Model<>(), (id, model) -> new TextField<>("other", model));

        // when
        Throwable thrown = catchThrowable(field::getInput);

        // then
        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    private FormTester startInAForm(OatCustomField<String> field) {
        Form<Void> form = new Form<>("form");
        form.add(field);
        tester.startComponentInPage(form, Markup.of("<form wicket:id='form'><div wicket:id='size'></div></form>"));
        return tester.newFormTester("form");
    }

    /** A size as width x height, from two inputs. */
    static class SizeInput extends FormComponentPanel<String> {

        private final TextField<String> width = new TextField<>("width", new Model<>());
        private final TextField<String> height = new TextField<>("height", new Model<>());

        SizeInput(String id, IModel<String> model) {
            super(id, model);
            add(width, height);
        }

        @Override
        public void convertInput() {
            setConvertedInput(width.getConvertedInput() == null ? null : width.getConvertedInput() + "x" + height.getConvertedInput());
        }
    }
}
