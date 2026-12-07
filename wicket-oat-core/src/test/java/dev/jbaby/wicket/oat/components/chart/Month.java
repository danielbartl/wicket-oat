package dev.jbaby.wicket.oat.components.chart;

import java.io.Serializable;
import java.util.List;

/** A month's revenue this year and last; either may be missing. */
record Month(String label, Integer revenue, Integer lastYear) implements Serializable {

    /** January to April; March has no revenue yet. */
    static final List<Month> JANUARY_TO_APRIL = List.of(
            new Month("Jan", 1200, 1000),
            new Month("Feb", 3000, 2500),
            new Month("Mar", null, 2800),
            new Month("Apr", 2400, 2600));
}
