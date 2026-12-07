package dev.jbaby.wicket.oat.components.form;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

/** DateRange: a period from one day to another, either of which may be open. */
class DateRangeTest {

    private static final DateRange FROM_FEBRUARY = new DateRange(LocalDate.of(2026, 2, 1), null);

    @Test
    void givenARangeOpenAtTheEnd_whenAskedForADayLongAfterItsStart_thenItContainsIt() {
        // given
        LocalDate day = LocalDate.of(2030, 1, 1);

        // when
        boolean contained = FROM_FEBRUARY.contains(day);

        // then
        assertThat(contained).isTrue();
    }

    @Test
    void givenARangeOpenAtTheEnd_whenAskedForTheDayBeforeItsStart_thenItDoesNotContainIt() {
        // given
        LocalDate day = LocalDate.of(2026, 1, 31);

        // when
        boolean contained = FROM_FEBRUARY.contains(day);

        // then
        assertThat(contained).isFalse();
    }
}
