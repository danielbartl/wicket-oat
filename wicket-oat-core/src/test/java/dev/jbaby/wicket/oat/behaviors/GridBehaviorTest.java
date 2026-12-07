package dev.jbaby.wicket.oat.behaviors;

import dev.jbaby.wicket.oat.Oat;
import dev.jbaby.wicket.oat.components.form.OatTextField;
import org.apache.wicket.behavior.Behavior;
import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.junit.jupiter.params.provider.Arguments.arguments;

/** GridBehavior: Oat's 12-column grid on any tag: a container, a row, and columns with an offset. */
class GridBehaviorTest {

    private final WicketTester tester = new WicketTester();

    static Stream<Arguments> grid() {
        return Stream.of(
                arguments("row()", Oat.Behaviors.row(), "mine row"),
                arguments("col(6)", Oat.Behaviors.col(6), "mine col-6"),
                arguments("col(4, 2)", Oat.Behaviors.col(4, 2), "mine col-4 offset-2"),
                arguments("col(12, 0)", Oat.Behaviors.col(12, 0), "mine col-12"),
                arguments("container()", Oat.Behaviors.container(), "mine container"));
    }

    @ParameterizedTest(name = "{0} -> \"{2}\"")
    @MethodSource("grid")
    void givenATagWithAClassOfItsOwn_whenAGridBehaviorIsAdded_thenOatsClassIsAppended(String name, Behavior behavior, String classes) {
        // given: <div class='mine'>, and the behavior and the classes it ends with, from the list above
        WebMarkupContainer container = new WebMarkupContainer("id");
        container.add(behavior);

        // when
        tester.startComponentInPage(container, Markup.of("<div wicket:id='id' class='mine'></div>"));

        // then
        assertThat(tester.getTagByWicketId("id").getAttribute("class")).isEqualTo(classes);
    }

    @ParameterizedTest(name = "col({0}, {1})")
    @CsvSource({"0, 0", "13, 0", "4, -1", "4, 7", "8, 6"})
    void givenAColumnThatDoesNotFitTheTwelveColumns_whenMade_thenItIsRejected(int span, int offset) {
        // given: a span from 1 to 12 and an offset that keeps the column within the grid

        // when
        Throwable thrown = catchThrowable(() -> GridBehavior.col(span, offset));

        // then
        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void givenAColumnOnAnOatField_whenRendered_thenItIsOnTheFieldsOwnTagNotOnTheInput() {
        // given
        OatTextField<String> name = new OatTextField<>("id", "Name", Model.of("x"));
        name.add(Oat.Behaviors.col(6));

        // when
        tester.startComponentInPage(name);

        // then
        assertThat(tester.getTagByWicketId("id").getAttribute("class")).isEqualTo("col-6");
        assertThat(tester.getTagByWicketId("input").getAttribute("class")).isNull();
    }
}
