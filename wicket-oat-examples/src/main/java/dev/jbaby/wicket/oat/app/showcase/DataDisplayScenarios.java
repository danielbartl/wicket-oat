package dev.jbaby.wicket.oat.app.showcase;

import dev.jbaby.wicket.oat.Oat;
import dev.jbaby.wicket.oat.OatVariant;
import dev.jbaby.wicket.oat.behaviors.SkeletonBehavior;
import dev.jbaby.wicket.oat.behaviors.SpinnerBehavior;
import dev.jbaby.wicket.oat.components.OatAvatar;
import dev.jbaby.wicket.oat.components.OatBadge;
import dev.jbaby.wicket.oat.components.OatCrud;
import dev.jbaby.wicket.oat.components.OatDataTable;
import dev.jbaby.wicket.oat.components.OatDescriptionList;
import dev.jbaby.wicket.oat.components.OatFilter;
import dev.jbaby.wicket.oat.components.OatLazyLoadPanel;
import dev.jbaby.wicket.oat.components.OatList;
import dev.jbaby.wicket.oat.components.OatLoadMoreList;
import dev.jbaby.wicket.oat.components.OatMessageInput;
import dev.jbaby.wicket.oat.components.OatMessageList;
import dev.jbaby.wicket.oat.components.OatMeter;
import dev.jbaby.wicket.oat.components.OatProgress;
import dev.jbaby.wicket.oat.components.OatRadialProgress;
import dev.jbaby.wicket.oat.components.OatRating;
import dev.jbaby.wicket.oat.components.OatSkeleton;
import dev.jbaby.wicket.oat.components.OatSpinner;
import dev.jbaby.wicket.oat.components.OatTimeline;
import dev.jbaby.wicket.oat.components.chart.OatBarChart;
import dev.jbaby.wicket.oat.components.chart.OatColumnChart;
import dev.jbaby.wicket.oat.components.chart.OatDonutChart;
import dev.jbaby.wicket.oat.components.chart.OatLineChart;
import dev.jbaby.wicket.oat.components.form.OatDropdownChoice;
import dev.jbaby.wicket.oat.components.form.OatNumberField;
import dev.jbaby.wicket.oat.components.form.OatTextField;
import dev.jbaby.wicket.oat.components.table.OatActionsColumn;
import dev.jbaby.wicket.oat.components.table.OatBadgeColumn;
import dev.jbaby.wicket.oat.components.table.OatEditableColumn;
import dev.jbaby.wicket.oat.components.table.OatNumberColumn;
import dev.jbaby.wicket.oat.components.table.OatRowDetailsColumn;
import dev.jbaby.wicket.oat.components.table.OatSelectionColumn;
import org.apache.wicket.MarkupContainer;
import org.apache.wicket.extensions.markup.html.repeater.data.grid.ICellPopulator;
import org.apache.wicket.extensions.markup.html.repeater.data.sort.SortOrder;
import org.apache.wicket.extensions.markup.html.repeater.data.table.IColumn;
import org.apache.wicket.extensions.markup.html.repeater.data.table.LambdaColumn;
import org.apache.wicket.extensions.markup.html.repeater.util.SortableDataProvider;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.panel.Fragment;
import org.apache.wicket.markup.repeater.data.ListDataProvider;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.validation.validator.RangeValidator;
import org.danekja.java.util.function.serializable.SerializableFunction;

import java.io.Serializable;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Currency;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.IntStream;

/** The showcase's Data Display group: tables, lists, charts and indicators. */
final class DataDisplayScenarios {

    enum Status { OPEN, PAID, OVERDUE }

    record Invoice(String number, String customer, Status status, BigDecimal total) implements Serializable {
    }

    record Event(String title, LocalDateTime at, OatVariant variant) implements Serializable {
    }

    record Message(String author, String text, LocalDateTime at) implements Serializable {
    }

    record Month(String label, int revenue, int lastYear) implements Serializable {
    }

    record Share(String name, int revenue) implements Serializable {
    }

    record Person(String name, String role, boolean online) implements Serializable {
        String initials() {
            return name.chars().filter(Character::isUpperCase)
                    .collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append).toString();
        }
    }

    /** A product, changed in place by an editable column and OatCrud's dialog. */
    public static final class Product implements Serializable {
        private String name;
        private String category;
        private BigDecimal price;
        private Integer stock;

        public Product() {
        }

        Product(String name, String category, String price, int stock) {
            this.name = name;
            this.category = category;
            this.price = new BigDecimal(price);
            this.stock = stock;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public BigDecimal getPrice() { return price; }
        public void setPrice(BigDecimal price) { this.price = price; }
        public Integer getStock() { return stock; }
        public void setStock(Integer stock) { this.stock = stock; }
    }

    private static final List<String> CATEGORIES = List.of("Hardware", "Accessories", "Software");

    private static final List<Month> MONTHS = List.of(
            new Month("Jul", 104_900, 88_700), new Month("Aug", 97_600, 84_300), new Month("Sep", 112_300, 95_600),
            new Month("Oct", 118_400, 99_100), new Month("Nov", 121_900, 104_200), new Month("Dec", 128_400, 111_800));

    private DataDisplayScenarios() {
    }

    static List<Scenario> all() {
        return List.of(
                Scenario.of("data-table", "OatDataTable", "new OatDataTable<>(id, columns, provider, rowsPerPage)", """
                        <div wicket:id="table"></div>""", c -> c.add(new OatDataTable<>("table", List.<IColumn<Invoice, String>>of(
                                new LambdaColumn<>(Model.of("Name"), "number", Invoice::number),
                                new OatBadgeColumn<>(Model.of("Status"), DataDisplayScenarios::label, DataDisplayScenarios::variant)),
                        new ListProvider<>(invoices().subList(0, 2), DataDisplayScenarios::invoiceOrder, "number"), 5))).asBlock(),

                Scenario.of("progress-meter", "OatProgress / OatMeter", "new OatProgress(id, value)", """
                        <progress wicket:id="progress" aria-label="Upload" class="w-100"></progress>
                        <meter wicket:id="meter" aria-label="Disk used" class="w-100 mt-2"></meter>""",
                        c -> c.add(new OatProgress("progress", 60), new OatMeter("meter", 0.8))).asBlock(),

                Scenario.of("spinner-skeleton", "OatSpinner / OatSkeleton", "new OatSpinner(id)", """
                        <span wicket:id="small"></span>
                        <span wicket:id="spinner"></span>
                        <div wicket:id="skeleton"></div>""", c -> c.add(
                        new OatSpinner("small", SpinnerBehavior.Size.SMALL),
                        new OatSpinner("spinner"),
                        new OatSkeleton("skeleton", SkeletonBehavior.Shape.LINE))),

                Scenario.of("data-table-actions", "OatDataTable: selection, bulk and row actions, Oat columns",
                        "OatSelectionColumn · OatBadgeColumn · OatNumberColumn · OatActionsColumn · table.addBulkAction(label, (target, rows) -> ...)", """
                        <div wicket:id="table"></div>""", c -> {
                    List<Invoice> invoices = new ArrayList<>(invoices());
                    Set<Invoice> selected = new HashSet<>(List.of(invoices.get(0), invoices.get(2)));
                    List<IColumn<Invoice, String>> columns = new ArrayList<>();
                    columns.add(new OatSelectionColumn<>(Model.ofSet(selected)));
                    columns.add(new LambdaColumn<>(Model.of("Number"), "number", Invoice::number));
                    columns.add(new LambdaColumn<>(Model.of("Customer"), "customer", Invoice::customer));
                    columns.add(new OatBadgeColumn<>(Model.of("Status"), "status",
                            DataDisplayScenarios::label, DataDisplayScenarios::variant));
                    columns.add(new OatNumberColumn<Invoice, String>(Model.of("Total"), "total", Invoice::total)
                            .setCurrency(Currency.getInstance("EUR")));
                    OatActionsColumn<Invoice, String> actions = new OatActionsColumn<>();
                    columns.add(actions);
                    OatDataTable<Invoice, String> table = new OatDataTable<>("table", columns,
                            new ListProvider<>(invoices, DataDisplayScenarios::invoiceOrder, "number"), 5);
                    c.add(table);
                    actions.addAction("View", (target, invoice) -> Oat.toast(target, invoice.customer(), OatVariant.DEFAULT, invoice.number()));
                    actions.addAction("Delete", (target, invoice) -> {
                        invoices.remove(invoice);
                        target.add(table);
                    }).setVariant(OatVariant.DANGER);
                    table.addBulkAction("Mark as paid", (target, rows) -> {
                        rows.forEach(row -> invoices.set(invoices.indexOf(row),
                                new Invoice(row.number(), row.customer(), Status.PAID, row.total())));
                        table.clearSelection(target);
                    });
                    table.addBulkAction(Model.of("Delete"), OatVariant.DANGER, (target, rows) -> {
                        invoices.removeAll(rows);
                        table.clearSelection(target);
                    });
                }).asBlock().asWide(),

                Scenario.of("description-list", "OatDescriptionList", "new OatDescriptionList(id, model).addProperty(\"vatId\")", """
                        <dl wicket:id="details"></dl>""", c -> c.add(new OatDescriptionList("details")
                        .addItem("VAT ID", Model.of("ATU12345678"))
                        .addItem("Customer since", Model.of(LocalDate.of(2019, 3, 1)))
                        .addItem(Model.of("Status"), id -> new OatBadge(id, "Active", OatVariant.SUCCESS))
                        .addItem("Notes", Model.of()))).asBlock(),

                Scenario.of("timeline", "OatTimeline", "new OatTimeline<>(id, events, Event::title, Event::at)", """
                        <div wicket:id="timeline"></div>""", c -> c.add(new OatTimeline<>("timeline", Model.ofList(List.of(
                                new Event("Payment received", LocalDateTime.of(2026, 10, 9, 14, 5), OatVariant.SUCCESS),
                                new Event("Invoice sent", LocalDateTime.of(2026, 10, 2, 9, 30), null),
                                new Event("Reminder sent", LocalDateTime.of(2026, 9, 28, 8, 0), OatVariant.WARNING))),
                        Event::title, Event::at).setVariant(Event::variant))).asBlock(),

                Scenario.of("messages", "OatMessageList / OatMessageInput", "new OatMessageInput(id, (target, text) -> ...)", """
                        <div wicket:id="messages"></div>
                        <div wicket:id="input" class="mt-4"></div>""", c -> {
                    List<Message> messages = new ArrayList<>(List.of(
                            new Message("Jordan Lee", "Called about the late payment; they'll pay on Friday.", LocalDateTime.of(2026, 10, 7, 10, 12)),
                            new Message("Alex Kim", "Thanks! I'll hold the reminder.", LocalDateTime.of(2026, 10, 7, 10, 40))));
                    OatMessageList<Message> list = new OatMessageList<>("messages", Model.ofList(messages),
                            Message::author, Message::text, Message::at);
                    c.add(list, new OatMessageInput("input", (target, text) -> {
                        messages.add(new Message("You", text, LocalDateTime.now().withNano(0)));
                        target.add(list);
                    }));
                }).asBlock(),

                Scenario.of("lazy-load", "OatLazyLoadPanel", "OatLazyLoadPanel.of(id, id -> new RevenuePanel(id))", """
                        <div wicket:id="revenue"></div>
                        <wicket:fragment wicket:id="loaded"><p>Revenue this month: <strong>€128,400</strong></p></wicket:fragment>""",
                        c -> c.add(OatLazyLoadPanel.of("revenue", id -> {
                            pause(1500);
                            return new Fragment(id, "loaded", c);
                        }).setPlaceholder(SkeletonBehavior.Shape.LINE, 2))).asBlock(),

                Scenario.of("column-chart", "OatColumnChart", "columnChart(id, months, Month::label, Month::revenue)", """
                        <div wicket:id="chart"></div>""", c -> c.add(new OatColumnChart<>("chart", Model.ofList(MONTHS), Month::label, Month::revenue)
                        .setTitle("Revenue per month").setCategoryHeader(Model.of("Month"))
                        .setValueFormat(DataDisplayScenarios::euros))).asBlock(),

                Scenario.of("line-chart", "OatLineChart", "lineChart(id, months, Month::label).addSeries(\"2026\", Month::revenue)", """
                        <div wicket:id="chart"></div>""", c -> c.add(new OatLineChart<>("chart", Model.ofList(MONTHS), Month::label)
                        .addSeries("2026", Month::revenue).addSeries("2025", Month::lastYear)
                        .setTitle("Revenue, this year and last").setCategoryHeader(Model.of("Month"))
                        .setValueFormat(DataDisplayScenarios::euros))).asBlock(),

                Scenario.of("donut-chart", "OatDonutChart", "donutChart(id, regions, Region::name, Region::revenue)", """
                        <div wicket:id="chart"></div>""", c -> c.add(new OatDonutChart<>("chart", Model.ofList(List.of(
                                new Share("DACH", 512_300), new Share("Benelux", 241_800), new Share("Nordics", 198_400),
                                new Share("France", 132_600))), Share::name, Share::revenue)
                        .setTitle("Revenue by region").setCategoryHeader(Model.of("Region"))
                        .setValueFormat(DataDisplayScenarios::euros))).asBlock(),

                Scenario.of("bar-chart", "OatBarChart", "barChart(id, customers, Row::name, Row::revenue)", """
                        <div wicket:id="chart"></div>""", c -> c.add(new OatBarChart<>("chart", Model.ofList(List.of(
                                new Share("ACME GmbH", 182_400), new Share("Globex", 151_900), new Share("Initech", 118_300),
                                new Share("Umbrella Corporation", 96_700))), Share::name, Share::revenue)
                        .setTitle("Top customers").setCategoryHeader(Model.of("Customer"))
                        .setValueFormat(DataDisplayScenarios::euros))).asBlock(),

                Scenario.of("load-more", "OatLoadMoreList", "loadMoreList(id, provider, 20, (id, item) -> row).setLoadOnScroll(true)", """
                        <div wicket:id="list"></div>""", c -> c.add(new OatLoadMoreList<>("list",
                        new ListDataProvider<>(IntStream.rangeClosed(1, 30).mapToObj(i -> "Message " + i).toList()), 5,
                        (id, item) -> new Label(id, item)))).asBlock(),

                Scenario.of("crud", "OatCrud", ".setEditor((id, c) -> new CustomerFields(id, c)).setOnSave(...).setOnDelete(...)", """
                        <div wicket:id="crud"></div>
                        <wicket:fragment wicket:id="fields">
                            <div wicket:id="name"></div>
                            <div wicket:id="category"></div>
                        </wicket:fragment>""", c -> {
                    List<Product> products = products();
                    c.add(new OatCrud<Product, String>("crud", List.of(
                            new LambdaColumn<>(Model.of("Name"), "name", Product::getName),
                            new LambdaColumn<>(Model.of("Category"), "category", Product::getCategory)),
                            new ListProvider<>(products, DataDisplayScenarios::productOrder, "name"), 3)
                            .setEditor((id, product) -> new Fragment(id, "fields", c).add(
                                    new OatTextField<String>("name", "Name", null).setRequired(true),
                                    new OatDropdownChoice<String>("category", Model.ofList(CATEGORIES))
                                            .setLabel(Model.of("Category")).setRequired(true)))
                            .setNewItem(Product::new)
                            .setTitle(Product::getName)
                            .setOnSave((target, product) -> {
                                if (!products.contains(product)) {
                                    products.add(product);
                                }
                            })
                            .setOnDelete((target, product) -> products.remove(product)));
                }).asBlock().asWide(),

                Scenario.of("row-details", "Row details, editing in place, columns, CSV",
                        "OatRowDetailsColumn · OatEditableColumn · table.setColumnChooser(true) · setCsvExport(\"invoices.csv\")", """
                        <div wicket:id="table"></div>
                        <wicket:fragment wicket:id="details"><dl wicket:id="list"></dl></wicket:fragment>""", c -> {
                    List<IColumn<Product, String>> columns = new ArrayList<>();
                    columns.add(new OatRowDetailsColumn<>((id, product) -> new Fragment(id, "details", c).add(
                            new OatDescriptionList("list")
                                    .addItem("Category", Model.of(product.getObject().getCategory()))
                                    .addItem("Price", Model.of(euros(product.getObject().getPrice(), Locale.ENGLISH))))));
                    columns.add(new LambdaColumn<>(Model.of("Name"), "name", Product::getName));
                    columns.add(new OatNumberColumn<Product, String>(Model.of("Price"), "price", Product::getPrice)
                            .setCurrency(Currency.getInstance("EUR")));
                    columns.add(new OatEditableColumn<Product, String, Integer>(Model.of("Stock"), "stock", Product::getStock, Product::setStock)
                            .setType(Integer.class).setRequired(true).addValidator(RangeValidator.minimum(0)));
                    c.add(new OatDataTable<>("table", columns, new ListProvider<>(products(), DataDisplayScenarios::productOrder, "name"), 5)
                            .setColumnChooser(true).setCsvExport("products.csv"));
                }).asBlock().asWide(),

                Scenario.of("list", "OatList", "new OatList<>(id, people, Person::name).setSubtitle(Person::role).setLeading(...).setOnClick(...)", """
                        <div wicket:id="people"></div>""", c -> c.add(new OatList<>("people", Model.ofList(List.of(
                                new Person("Jordan Lee", "Account manager", true),
                                new Person("Alex Kim", "Support", false),
                                new Person("Sam Rivera", "Finance", true))), Person::name)
                        .setSubtitle(Person::role)
                        .setLeading((id, person) -> new OatAvatar(id, person.getObject().initials()))
                        .setTrailing((id, person) -> new OatBadge(id, person.getObject().online() ? "In" : "Out",
                                person.getObject().online() ? OatVariant.SUCCESS : OatVariant.SECONDARY))
                        .setOnClick((target, person) -> Oat.toast(target, person.role(), OatVariant.DEFAULT, person.name())))).asBlock(),

                Scenario.of("rating", "OatRating", "new OatRating(id, () -> reviews.averageFor(product))", """
                        <span wicket:id="rated"></span>
                        <span wicket:id="unrated"></span>""", c -> c.add(
                        new OatRating("rated", 4.3),
                        new OatRating("unrated", Model.of()))),

                Scenario.of("radial-progress", "OatRadialProgress",
                        "new OatRadialProgress(id, used, quota).setVariant(OatVariant.DANGER) · .setText(Model.of(\"3/5\"))", """
                        <div wicket:id="upload" aria-label="Upload"></div>
                        <div wicket:id="profile" aria-label="Profile filled in"></div>
                        <div wicket:id="disk" aria-label="Disk used"></div>""", c -> c.add(
                        new OatRadialProgress("upload", 60),
                        new OatRadialProgress("profile", Model.of(3), Model.of(5)).setText(Model.of("3/5")).setVariant(OatVariant.SECONDARY),
                        new OatRadialProgress("disk", 93).setVariant(OatVariant.DANGER))),

                Scenario.of("filter", "OatFilter", "OatFilter.onChange(id, status, statuses, target -> target.add(orders)).setNullValid(true)", """
                        <div wicket:id="status"></div>
                        <p class="mt-2">Showing: <strong wicket:id="showing"></strong></p>""", c -> {
                    IModel<String> status = new Model<>();
                    Label showing = new Label("showing", () -> status.getObject() == null ? "all orders" : status.getObject());
                    showing.setOutputMarkupId(true);
                    c.add(showing, OatFilter.onChange("status", status, Model.ofList(List.of("Open", "Paid", "Overdue")),
                            target -> target.add(showing)).setNullValid(true).setLabel(Model.of("Status")));
                }).asBlock());
    }

    private static List<Invoice> invoices() {
        return List.of(
                new Invoice("INV-1001", "Globex", Status.OPEN, new BigDecimal("1240.00")),
                new Invoice("INV-1002", "Initech", Status.PAID, new BigDecimal("980.50")),
                new Invoice("INV-1005", "Wayne Enterprises", Status.OVERDUE, new BigDecimal("2612.50")),
                new Invoice("INV-1007", "ACME GmbH", Status.PAID, new BigDecimal("312.00")));
    }

    private static List<Product> products() {
        return new ArrayList<>(List.of(
                new Product("Laptop 14\"", "Hardware", "1299.00", 12),
                new Product("Docking station", "Accessories", "189.00", 40),
                new Product("Office suite, yearly", "Software", "99.00", 250),
                new Product("Wireless keyboard", "Accessories", "59.00", 75)));
    }

    private static String label(Invoice invoice) {
        String status = invoice.status().name();
        return status.charAt(0) + status.substring(1).toLowerCase(Locale.ROOT);
    }

    private static OatVariant variant(Invoice invoice) {
        return switch (invoice.status()) {
            case PAID -> OatVariant.SUCCESS;
            case OVERDUE -> OatVariant.DANGER;
            case OPEN -> OatVariant.SECONDARY;
        };
    }

    private static Comparator<Invoice> invoiceOrder(String property) {
        return switch (property) {
            case "customer" -> Comparator.comparing(Invoice::customer);
            case "status" -> Comparator.comparing(Invoice::status);
            case "total" -> Comparator.comparing(Invoice::total);
            default -> Comparator.comparing(Invoice::number);
        };
    }

    private static Comparator<Product> productOrder(String property) {
        return switch (property) {
            case "category" -> Comparator.comparing(Product::getCategory);
            case "price" -> Comparator.comparing(Product::getPrice);
            case "stock" -> Comparator.comparing(Product::getStock);
            default -> Comparator.comparing(Product::getName);
        };
    }

    /** Whole euros: €128,400. */
    private static String euros(Number value, Locale locale) {
        NumberFormat format = NumberFormat.getCurrencyInstance(locale);
        format.setCurrency(Currency.getInstance("EUR"));
        format.setMaximumFractionDigits(0);
        return format.format(value);
    }

    // Slow content, for the lazy panel's placeholder to show
    private static void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** Sorts a list by the property a column's header asks for. */
    private static final class ListProvider<T extends Serializable> extends SortableDataProvider<T, String> {
        private final List<T> rows;
        private final SerializableFunction<String, Comparator<T>> order;

        ListProvider(List<T> rows, SerializableFunction<String, Comparator<T>> order, String sort) {
            this.rows = List.copyOf(rows); // a serializable copy: a sublist is not
            this.order = order;
            setSort(sort, SortOrder.ASCENDING);
        }

        @Override
        public Iterator<? extends T> iterator(long first, long count) {
            Comparator<T> comparator = order.apply(getSort() == null ? "" : getSort().getProperty());
            if (getSort() != null && !getSort().isAscending()) {
                comparator = comparator.reversed();
            }
            return rows.stream().sorted(comparator).skip(first).limit(count).iterator();
        }

        @Override
        public long size() {
            return rows.size();
        }

        @Override
        public IModel<T> model(T object) {
            return Model.of(object);
        }
    }
}
