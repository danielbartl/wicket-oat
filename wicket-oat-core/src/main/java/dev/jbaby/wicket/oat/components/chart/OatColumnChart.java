package dev.jbaby.wicket.oat.components.chart;

import dev.jbaby.wicket.oat.util.SerializableFunction;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.StringResourceModel;

import java.util.Arrays;
import java.util.List;

/**
 * Columns comparing a value across a few ordered categories - revenue per month, orders
 * per weekday:
 * <pre>{@code
 * add(new OatColumnChart<>("revenue", () -> reports.monthly(), Month::label, Month::revenue)
 *         .setTitle("Revenue per month"));
 * }</pre>
 * Columns start at zero; the highest and the last are labelled with their value, the
 * others show it on hover and in the table. When the two labels would be on one line
 * the highest's goes a line above, so they never overlap however narrow the chart is,
 * and the axis goes up a step if the labels need the room. One series, in the palette's
 * first color; for several series over time use an {@link OatLineChart}.
 *
 * @param <T> the item type, one per column
 */
public class OatColumnChart<T> extends OatXYChart<T> {

    public OatColumnChart(String id, IModel<? extends List<T>> data, SerializableFunction<T, String> category,
                          SerializableFunction<T, ? extends Number> value) {
        super(id, data, category);
        addSeriesInternal(new StringResourceModel("OatChart.value", this).setDefaultValue("Value"), value);
    }

    // A value label's baseline is this far above its column, its text this high, and a
    // label moved above another this far above it
    private static final int LABEL_GAP = 8;
    private static final int LABEL_HEIGHT = 12;
    private static final int LINE = 14;

    // The highest column, or -1 if no column has a value
    private int highest() {
        List<T> items = items();
        SerializableFunction<T, ? extends Number> value = series().get(0).value();
        int highest = -1;
        for (int i = 0; i < items.size(); i++) {
            Number v = value.apply(items.get(i));
            if (v != null && (highest < 0 || v.doubleValue() > value.apply(items.get(highest)).doubleValue())) {
                highest = i;
            }
        }
        return highest;
    }

    // Whether the last column has a label of its own, besides the highest's
    private boolean twoLabels(int highest) {
        List<T> items = items();
        int last = items.size() - 1;
        return highest >= 0 && highest != last && series().get(0).value().apply(items.get(last)) != null;
    }

    /** As the axis needs, and a step higher if the highest column leaves no room above it for the labels. */
    @Override
    protected double[] ticks() {
        double[] ticks = super.ticks();
        int highest = highest();
        if (highest < 0) {
            return ticks;
        }
        double max = series().get(0).value().apply(items().get(highest)).doubleValue();
        int room = LABEL_HEIGHT + LABEL_GAP + (twoLabels(highest) ? LINE : 0);
        while (max > 0 && ticks.length > 1 && y(max, ticks) < room) {
            double[] higher = Arrays.copyOf(ticks, ticks.length + 1);
            higher[ticks.length] = ticks[ticks.length - 1] + (ticks[1] - ticks[0]);
            ticks = higher;
        }
        return ticks;
    }

    @Override
    protected String plot(double[] ticks) {
        List<T> items = items();
        int count = items.size();
        SerializableFunction<T, ? extends Number> value = series().get(0).value();
        int highest = highest();
        // Each label's baseline. The highest's goes a line above the last's when they'd be
        // on one line: at a column's width apart, or less, they would overlap.
        double[] labelY = new double[count];
        for (int i = 0; i < count; i++) {
            Number v = value.apply(items.get(i));
            labelY[i] = (v == null ? y(0, ticks) : y(Math.max(0, v.doubleValue()), ticks)) - LABEL_GAP;
        }
        if (twoLabels(highest) && labelY[count - 1] - labelY[highest] < LINE) {
            labelY[highest] = labelY[count - 1] - LINE;
        }
        StringBuilder svg = new StringBuilder(open("oat-xy-svg")).append(grid(ticks));
        double zero = y(0, ticks);
        for (int i = 0; i < count; i++) {
            T item = items.get(i);
            Number v = value.apply(item);
            double top = v == null ? zero : y(Math.max(0, v.doubleValue()), ticks);
            double height = zero - top;
            // Each column in its own slot; 24px wide while they fit, a share of the slot otherwise
            svg.append("<svg x=\"").append(num(i * 100.0 / count)).append("%\" width=\"").append(num(100.0 / count))
                    .append("%\" height=\"").append(HEIGHT).append("\" overflow=\"visible\">");
            String x = count <= 8 ? "50%\" transform=\"translate(-12 0)" : "20%";
            String width = count <= 8 ? "24" : "60%";
            if (height > 0) {
                svg.append("<rect class=\"oat-fill-1\" x=\"").append(x).append("\" width=\"").append(width)
                        .append("\" y=\"").append(num(top)).append("\" height=\"").append(num(height)).append("\" rx=\"4\"/>");
                if (height > 4) {
                    // Square at the baseline
                    svg.append("<rect class=\"oat-fill-1\" x=\"").append(x).append("\" width=\"").append(width)
                            .append("\" y=\"").append(num(zero - 4)).append("\" height=\"4\"/>");
                }
            }
            if (v != null && (i == highest || i == count - 1)) {
                // The last column's label ends at its right edge, so it stays inside the plot
                boolean last = i == count - 1;
                svg.append("<text class=\"oat-chart-value\" x=\"50%\" y=\"").append(num(Math.max(LABEL_HEIGHT, labelY[i])))
                        .append(last ? "\" text-anchor=\"end\" dx=\"" + (count <= 8 ? "12" : "0") + "\">" : "\" text-anchor=\"middle\">")
                        .append(escape(format(v))).append("</text>");
            }
            svg.append("</svg>");
        }
        for (int i = 0; i < count; i++) {
            svg.append(band(i, count, items.get(i)));
        }
        return svg.append("</svg>").toString();
    }

    @Override
    protected String chartClass() {
        return "oat-column-chart";
    }
}
