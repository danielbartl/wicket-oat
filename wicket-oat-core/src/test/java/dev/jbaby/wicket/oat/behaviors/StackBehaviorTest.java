package dev.jbaby.wicket.oat.behaviors;

import dev.jbaby.wicket.oat.Oat;
import org.apache.wicket.behavior.Behavior;
import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

/** StackBehavior and InputGroupBehavior: children in a row or a column, or fields and buttons as one group. */
class StackBehaviorTest {

    private final WicketTester tester = new WicketTester();

    static Stream<Arguments> stacks() {
        return Stream.of(
                arguments("hstack()", Oat.Behaviors.hstack(), "mine hstack"),
                arguments("vstack()", Oat.Behaviors.vstack(), "mine vstack"),
                arguments("new StackBehavior()", new StackBehavior(), "mine hstack"),
                arguments("inputGroup()", Oat.Behaviors.inputGroup(), "mine group"));
    }

    @ParameterizedTest(name = "{0} -> \"{2}\"")
    @MethodSource("stacks")
    void givenATagWithAClassOfItsOwn_whenAStackOrGroupBehaviorIsAdded_thenOatsClassIsAppended(String name, Behavior behavior, String classes) {
        // given: <div class='mine'>, and the behavior and the classes it ends with, from the list above
        WebMarkupContainer container = new WebMarkupContainer("id");
        container.add(behavior);

        // when
        tester.startComponentInPage(container, Markup.of("<div wicket:id='id' class='mine'></div>"));

        // then
        assertThat(tester.getTagByWicketId("id").getAttribute("class")).isEqualTo(classes);
    }
}
