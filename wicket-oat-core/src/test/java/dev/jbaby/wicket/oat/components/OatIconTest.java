package dev.jbaby.wicket.oat.components;

import org.apache.wicket.markup.Markup;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/** OatIcon: one of 64 icons, or one you register, as inline SVG; decorative unless it has a label. */
class OatIconTest {

    private static final String BRAND = "brand";
    private static final String BRAND_SHAPES = "<circle cx=\"12\" cy=\"12\" r=\"10\"/>";

    private final WicketTester tester = new WicketTester();

    @Test
    void givenAnIconOnAnSvgTag_whenRendered_thenItIsADecorativeInlineSvg() {
        // given
        OatIcon pencil = new OatIcon("icon", "pencil");

        // when
        tester.startComponentInPage(pencil, Markup.of("<svg wicket:id='icon'></svg>"));

        // then
        TagTester svg = tester.getTagByWicketId("icon");
        assertThat(svg.getAttribute("class")).isEqualTo("oat-icon");
        assertThat(svg.getAttribute("viewBox")).isEqualTo("0 0 24 24");
        assertThat(svg.getAttribute("aria-hidden")).isEqualTo("true");
        assertThat(svg.getValue()).startsWith("<path d=\"");
    }

    @Test
    void givenAnIconWithALabelOnASpan_whenRendered_thenItIsAnSvgImageNamedByTheLabel() {
        // given
        OatIcon delete = new OatIcon("icon", "trash-2").setLabel("Delete");

        // when
        tester.startComponentInPage(delete, Markup.of("<span wicket:id='icon'></span>"));

        // then
        assertThat(tester.getLastResponseAsString()).contains("<svg class=\"oat-icon\"").contains("role=\"img\" aria-label=\"Delete\"");
    }

    @Test
    void givenAnIconOfYourOwnRegistered_whenTheIconsAreListed_thenTheyAreTheSixtyFourBuiltInOnesAndIt() {
        // given: the same icon the test below draws, as the icons are one list for the whole application
        OatIcon.register(BRAND, BRAND_SHAPES);

        // when
        Set<String> names = OatIcon.names();

        // then
        assertThat(names).hasSize(65).contains("plus", "search", "chart-line", BRAND);
    }

    @Test
    void givenANameThatIsNoIcon_whenAnIconIsMade_thenItIsRejected() {
        // given
        String name = "no-such-icon";

        // when
        Throwable thrown = catchThrowable(() -> new OatIcon("icon", name));

        // then
        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void givenAnIconOfYourOwnRegistered_whenRendered_thenItDrawsItsShapes() {
        // given
        OatIcon.register(BRAND, BRAND_SHAPES);

        // when
        tester.startComponentInPage(new OatIcon("icon", BRAND), Markup.of("<svg wicket:id='icon'></svg>"));

        // then
        assertThat(tester.getTagByWicketId("icon").getValue()).contains("<circle");
    }
}
