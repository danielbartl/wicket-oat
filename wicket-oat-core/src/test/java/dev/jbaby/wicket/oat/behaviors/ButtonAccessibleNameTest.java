package dev.jbaby.wicket.oat.behaviors;

import dev.jbaby.wicket.oat.Oat;
import dev.jbaby.wicket.oat.OatSettings;
import dev.jbaby.wicket.oat.components.OatButton;
import dev.jbaby.wicket.oat.components.OatIcon;
import dev.jbaby.wicket.oat.components.OatSubmitButton;
import org.apache.wicket.AttributeModifier;
import org.apache.wicket.RuntimeConfigurationType;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.mock.MockApplication;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * The accessibility check of buttons: in development, a button or anything styled as one fails to render without
 * an accessible name, such as an icon-only button without an aria-label; in deployment it is not checked.
 * WicketTester's application runs in development.
 */
class ButtonAccessibleNameTest {

    private static final String ICON_BUTTON = "<button wicket:id=\"button\"><svg wicket:id=\"icon\"></svg></button>";
    private static final String LINK_BUTTON = "<a wicket:id=\"button\"></a>";

    private final WicketTester tester = new WicketTester();

    // --- Rendering buttons ---

    @Test
    void givenAnIconOnlyButtonWithoutAName_whenRendered_thenItFailsSayingWhichButtonAndHowToNameItOrTurnTheCheckOff() {
        // given
        OatButton delete = button(null).setIcon(true);
        delete.add(new OatIcon("icon", "trash-2"));

        // when
        Throwable thrown = catchThrowable(() -> tester.startComponentInPage(delete, Markup.of(ICON_BUTTON)));

        // then
        assertThat(thrown).isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("The button \"button\" (OatButton on ")
                .hasMessageContaining("has no accessible name")
                .hasMessageContaining("aria-label")
                .hasMessageContaining("OatSettings.setAccessibilityChecks(false)");
    }

    @Test
    void givenAnIconOnlyButtonWithAnAriaLabelAddedAfterwards_whenRendered_thenItIsNamedByIt() {
        // given
        OatButton delete = button(null).setIcon(true);
        delete.add(new OatIcon("icon", "trash-2"));
        delete.add(AttributeModifier.replace("aria-label", "Delete"));

        // when
        tester.startComponentInPage(delete, Markup.of(ICON_BUTTON));

        // then
        assertThat(tester.getTagByWicketId("button").getAttribute("aria-label")).isEqualTo("Delete");
    }

    @Test
    void givenAnIconOnlyButtonWithALabelledIcon_whenRendered_thenTheIconNamesIt() {
        // given
        OatButton delete = button(null).setIcon(true);
        delete.add(new OatIcon("icon", "trash-2").setLabel(Model.of("Delete")));

        // when
        tester.startComponentInPage(delete, Markup.of(ICON_BUTTON));

        // then
        assertThat(tester.getTagByWicketId("icon").getAttribute("aria-label")).isEqualTo("Delete");
    }

    @Test
    void givenANamedButton_whenRendered_thenItIsRenderedOnceAndUnchangedByTheCheck() {
        // given
        OatButton save = button(Model.of("Save"));

        // when
        tester.startComponentInPage(save, Markup.of(LINK_BUTTON));

        // then
        assertThat(tester.getLastResponseAsString()).containsOnlyOnce("wicket:id=\"button\"");
        assertThat(tester.getTagByWicketId("button").getValue()).isEqualTo("Save");
    }

    @Test
    void givenANamedButton_whenItIsUpdatedOverAjax_thenItIsRenderedOnce() {
        // given
        tester.startComponentInPage(button(Model.of("Save")), Markup.of(LINK_BUTTON));

        // when
        tester.clickLink("button");

        // then
        assertThat(tester.getLastResponseAsString()).containsOnlyOnce("Save</a>");
    }

    @Test
    void givenAButtonWhoseLabelBecameEmpty_whenItIsUpdatedOverAjax_thenTheUpdateIsCheckedAndFails() {
        // given
        IModel<String> label = Model.of("Save");
        tester.startComponentInPage(button(label), Markup.of(LINK_BUTTON));
        label.setObject("");

        // when
        Throwable thrown = catchThrowable(() -> tester.clickLink("button"));

        // then
        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("has no accessible name");
    }

    @Test
    void givenALinkStyledAsAButtonWithoutAName_whenRendered_thenItFailsToo() {
        // given
        WebMarkupContainer link = new WebMarkupContainer("link");
        link.add(Oat.Behaviors.button());

        // when
        Throwable thrown = catchThrowable(() -> tester.startComponentInPage(link, Markup.of("<a wicket:id=\"link\" href=\"#\"><svg></svg></a>")));

        // then
        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("The button \"link\" (WebMarkupContainer on ");
    }

    @Test
    void givenASubmitInputWithoutAValue_whenRendered_thenItRendersAsTheBrowserNamesIt() {
        // given
        Form<Void> form = new Form<>("form");
        form.add(new OatSubmitButton("save"));

        // when
        tester.startComponentInPage(form, Markup.of("<form wicket:id=\"form\"><input type=\"submit\" wicket:id=\"save\"></form>"));

        // then
        assertThat(tester.getTagByWicketId("save").getAttribute("type")).isEqualTo("submit");
    }

    // --- Turning the check off ---

    @Test
    void givenTheCheckTurnedOff_whenAButtonWithoutANameRenders_thenItRenders() {
        // given
        OatSettings.get(tester.getApplication()).setAccessibilityChecks(false);

        // when
        tester.startComponentInPage(button(null), Markup.of(LINK_BUTTON));

        // then
        assertThat(tester.getTagByWicketId("button")).isNotNull();
    }

    @Test
    void givenAnApplicationInDeployment_whenAButtonWithoutANameRenders_thenItRendersAsTheCheckIsOff() {
        // given
        WicketTester deployment = new WicketTester(new MockApplication() {
            @Override
            public RuntimeConfigurationType getConfigurationType() {
                return RuntimeConfigurationType.DEPLOYMENT;
            }
        });

        // when
        deployment.startComponentInPage(button(null), Markup.of(LINK_BUTTON));

        // then
        assertThat(deployment.getLastResponseAsString()).contains("<a");
        deployment.destroy();
    }

    // --- What names a button ---

    @ParameterizedTest(name = "{0} -> named: {1}")
    @CsvSource(delimiter = '|', textBlock = """
            <button>Save</button>                                                    | true
            <button><wicket:message key="save">Save</wicket:message></button>        | true
            <button aria-label="Delete"><svg></svg></button>                         | true
            <button aria-labelledby="delete-label"><svg></svg></button>              | true
            <button title="Delete"><svg></svg></button>                              | true
            <button title="Delete"><svg aria-hidden="true"></svg></button>           | true
            <button title="Save changes">Save</button>                               | true
            <button title="Delete"><span aria-hidden="true">×</span><svg role="img" aria-label="Trash"></svg></button> | true
            <img title="Delete" src="trash.png">                                     | true
            <button><svg role="img" aria-label="Delete"></svg></button>              | true
            <button><span class="sr-only">Delete</span><svg></svg></button>          | true
            <button><img src="trash.png" alt="Delete"></button>                      | true
            <button><img src="trash.png" aria-hidden="true"> Delete</button>         | true
            <button><span aria-hidden="true"><span>×</span></span>Delete</button>    | true
            <input type="submit" wicket:id="save">                                   | true
            ''                                                                       | true
            <button></button>                                                        | false
            <button/>                                                                | false
            <button aria-label=" "><svg></svg></button>                              | false
            <button>&nbsp;</button>                                                  | false
            <button> <svg aria-hidden="true"></svg> </button>                        | false
            <button><svg aria-hidden="true"></svg></button>                          | false
            <button><svg aria-hidden="true"><title>Delete</title></svg></button>     | false
            <button><span aria-hidden="true">×</span></button>                       | false
            <button title="Delete"><span aria-hidden="true">×</span></button>        | false
            <button title="Delete"><span hidden>Delete row</span></button>           | false
            <a title="Delete"><span aria-hidden="true">delete</span></a> Next        | false
            <button><span hidden>Delete</span></button>                              | false
            <button><img src="trash.png" alt=""></button>                            | false
            <a href="#"><span aria-hidden="true"><b>Delete</b></span></a> Next       | false
            """)
    void givenAButtonsMarkup_whenItsAccessibleNameIsLookedFor_thenItHasOneOrNot(String html, boolean named) {
        // given: the markup and whether it is named, from the table above; '' is no markup at all

        // when
        boolean hasName = AccessibleNames.hasName(html == null ? "" : html);

        // then
        assertThat(hasName).isEqualTo(named);
    }

    private static OatButton button(IModel<String> label) {
        return new OatButton("button", label) {
            @Override
            public void onClick(AjaxRequestTarget target) {
                target.add(this);
            }
        };
    }
}
