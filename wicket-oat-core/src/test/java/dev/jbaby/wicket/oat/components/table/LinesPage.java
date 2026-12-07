package dev.jbaby.wicket.oat.components.table;

import dev.jbaby.wicket.oat.behaviors.FeedbackToastsBehavior;
import dev.jbaby.wicket.oat.components.OatDataTable;
import org.apache.wicket.MarkupContainer;
import org.apache.wicket.extensions.markup.html.repeater.data.sort.SortOrder;
import org.apache.wicket.extensions.markup.html.repeater.data.table.IColumn;
import org.apache.wicket.extensions.markup.html.repeater.data.table.LambdaColumn;
import org.apache.wicket.extensions.markup.html.repeater.util.SortableDataProvider;
import org.apache.wicket.markup.IMarkupResourceStreamProvider;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.resource.IResourceStream;
import org.apache.wicket.util.resource.StringResourceStream;
import org.apache.wicket.validation.validator.RangeValidator;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

/**
 * Order lines, sorted by product: "=HYPERLINK("x")" (1 at -5), Gadget (no quantity, 1234.5, no date) and
 * "Widget, large" (2 at 19.90). With details, an editable quantity of at least 1, a column chooser, a CSV export
 * and the page's messages as toasts; optionally inside a form of the page.
 */
public class LinesPage extends WebPage implements IMarkupResourceStreamProvider {

    public static final class Line implements Serializable {

        final int id;
        final String product;
        Integer quantity;
        final BigDecimal price;
        final LocalDate added;

        Line(int id, String product, Integer quantity, BigDecimal price, LocalDate added) {
            this.id = id;
            this.product = product;
            this.quantity = quantity;
            this.price = price;
            this.added = added;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Line line && line.id == id;
        }

        @Override
        public int hashCode() {
            return id;
        }
    }

    public final List<Line> lines = new ArrayList<>(List.of(
            new Line(1, "Widget, large", 2, new BigDecimal("19.90"), LocalDate.of(2026, 10, 1)),
            new Line(2, "=HYPERLINK(\"x\")", 1, new BigDecimal("-5"), LocalDate.of(2026, 10, 2)),
            new Line(3, "Gadget", null, new BigDecimal("1234.5"), null)));
    public final List<String> saved = new ArrayList<>();
    public final OatDataTable<Line, String> table;
    private final boolean inAForm;

    public LinesPage() {
        this(false);
    }

    public LinesPage(boolean inAForm) {
        this.inAForm = inAForm;
        List<IColumn<Line, String>> columns = new ArrayList<>();
        columns.add(new OatRowDetailsColumn<>((id, line) -> new Label(id, () -> "Details of " + line.getObject().product)));
        columns.add(new LambdaColumn<>(Model.of("Product"), "product", (Line line) -> line.product));
        columns.add(new OatEditableColumn<Line, String, Integer>(Model.of("Quantity"), line -> line.quantity, (line, q) -> line.quantity = q)
                .setType(Integer.class).setRequired(true).addValidator(RangeValidator.minimum(1))
                .setOnSave((target, line) -> saved.add(line.product + "=" + line.quantity)));
        columns.add(new OatNumberColumn<>(Model.of("Price"), line -> line.price));
        columns.add(new OatDateColumn<>(Model.of("Added"), line -> line.added));
        table = new OatDataTable<>("table", columns, new SortableDataProvider<>() {
            {
                setSort("product", SortOrder.ASCENDING);
            }

            @Override
            public Iterator<? extends Line> iterator(long first, long count) {
                Comparator<Line> order = Comparator.comparing(line -> line.product);
                if (!getSort().isAscending()) {
                    order = order.reversed();
                }
                return lines.stream().sorted(order).skip(first).limit(count).iterator();
            }

            @Override
            public long size() {
                return lines.size();
            }

            @Override
            public IModel<Line> model(Line line) {
                return Model.of(line);
            }
        }, 10);
        table.setColumnChooser(true).setCsvExport("lines.csv");
        add(new FeedbackToastsBehavior());
        if (inAForm) {
            Form<Void> form = new Form<>("form");
            add(form);
            form.add(table);
        } else {
            add(table);
        }
    }

    @Override
    public IResourceStream getMarkupResourceStream(MarkupContainer container, Class<?> containerClass) {
        String table = "<div wicket:id='table'></div>";
        return new StringResourceStream("<html><head></head><body>"
                + (inAForm ? "<form wicket:id='form'>" + table + "</form>" : table) + "</body></html>");
    }
}
