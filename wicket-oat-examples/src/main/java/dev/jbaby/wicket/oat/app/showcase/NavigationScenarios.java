package dev.jbaby.wicket.oat.app.showcase;

import dev.jbaby.wicket.oat.Oat;
import dev.jbaby.wicket.oat.OatVariant;
import dev.jbaby.wicket.oat.app.CustomersPage;
import dev.jbaby.wicket.oat.app.HomePage;
import dev.jbaby.wicket.oat.app.InboxPage;
import dev.jbaby.wicket.oat.app.InvoicePage;
import dev.jbaby.wicket.oat.app.MobileAddAbsencePage;
import dev.jbaby.wicket.oat.app.MobileCapacityPage;
import dev.jbaby.wicket.oat.app.MobileTeamPage;
import dev.jbaby.wicket.oat.app.MobileTodayPage;
import dev.jbaby.wicket.oat.app.AppearancePage;
import dev.jbaby.wicket.oat.behaviors.ButtonBehavior;
import dev.jbaby.wicket.oat.components.BottomNavItem;
import dev.jbaby.wicket.oat.components.MenuItem;
import dev.jbaby.wicket.oat.components.OatAccordion;
import dev.jbaby.wicket.oat.components.OatAjaxPagingNavigator;
import dev.jbaby.wicket.oat.components.OatBadge;
import dev.jbaby.wicket.oat.components.OatBottomNav;
import dev.jbaby.wicket.oat.components.OatBreadcrumb;
import dev.jbaby.wicket.oat.components.OatButton;
import dev.jbaby.wicket.oat.components.OatButtonGroup;
import dev.jbaby.wicket.oat.components.OatDescriptionList;
import dev.jbaby.wicket.oat.components.OatIcon;
import dev.jbaby.wicket.oat.components.OatMasterDetail;
import dev.jbaby.wicket.oat.components.OatMenuBar;
import dev.jbaby.wicket.oat.components.OatPageHeader;
import dev.jbaby.wicket.oat.components.OatSplitLayout;
import dev.jbaby.wicket.oat.components.OatSteps;
import dev.jbaby.wicket.oat.components.OatUserMenu;
import dev.jbaby.wicket.oat.components.OatWizard;
import dev.jbaby.wicket.oat.components.form.OatNumberField;
import dev.jbaby.wicket.oat.components.tree.OatTree;
import org.apache.wicket.AttributeModifier;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.markup.html.AjaxLink;
import org.apache.wicket.extensions.markup.html.repeater.tree.ITreeProvider;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.link.BookmarkablePageLink;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.markup.html.list.PageableListView;
import org.apache.wicket.markup.html.panel.Fragment;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/** The showcase's Navigation group: menus, trails, steps, layouts and trees. */
final class NavigationScenarios {

    private NavigationScenarios() {
    }

    static List<Scenario> all() {
        return List.of(
                Scenario.of("accordion", "OatAccordion", "OatAccordion.of(id, model, populateItem)", """
                        <details wicket:id="faq">
                            <summary wicket:id="question"></summary>
                            <p wicket:id="answer" class="p-4"></p>
                        </details>""", c -> c.add(
                        OatAccordion.of("faq", Model.ofList(List.of(
                                        new Question("What is Wicket Oat?", "A themeable component library for Apache Wicket, built on Oat."),
                                        new Question("Does it need JavaScript?", "Only Oat's small script, and Wicket's own for Ajax."))),
                                (item, question) -> item.add(new Label("question", question.question()),
                                        new Label("answer", question.answer()))))).asBlock(),

                Scenario.of("button-group", "OatButtonGroup", "OatButtonGroup.of(id, model, populateItem)", """
                        <menu wicket:id="align">
                            <li wicket:id="items"><button wicket:id="button"></button></li>
                        </menu>""", c -> c.add(
                        OatButtonGroup.of("align", Model.ofList(List.of("Left", "Center", "Right")), (item, label) -> item.add(
                                OatButton.onClick("button", label, Scenarios.NOTHING)
                                        .setStyle(ButtonBehavior.Style.OUTLINE).setSize(ButtonBehavior.Size.SMALL))))),

                Scenario.of("breadcrumb", "OatBreadcrumb", "OatBreadcrumb.of(id, model, populateItem)", """
                        <nav wicket:id="trail"></nav>""", c -> c.add(
                        OatBreadcrumb.of("trail", Model.ofList(List.of("Home", "Components")), NavigationScenarios::crumb))),

                Scenario.of("breadcrumb-collapsed", "OatBreadcrumb, collapsed",
                        "OatBreadcrumb.of(id, folders, populateItem).setMaxItems(3)", """
                        <nav wicket:id="folders" aria-label="Folders"></nav>""", c -> c.add(
                        OatBreadcrumb.of("folders", Model.ofList(List.of("Home", "Projects", "2026", "Wicket Oat", "Docs", "Breadcrumb")),
                                NavigationScenarios::crumb).setMaxItems(3))),

                Scenario.of("user-menu", "OatUserMenu",
                        "new OatUserMenu(id, () -> session.userName()).addLink(\"Inbox\", InboxPage.class).setIcon(\"mail\")", """
                        <div wicket:id="user"></div>""", c -> {
                    OatUserMenu user = new OatUserMenu("user", Model.of("Grace Hopper"))
                            .setDetail(Model.of("grace@example.com"));
                    user.addLink("Inbox", InboxPage.class).setIcon("mail");
                    user.addLink("Settings", AppearancePage.class).setIcon("settings");
                    c.add(user);
                }),

                Scenario.of("paging-navigator", "OatPagingNavigator", "new OatAjaxPagingNavigator(id, dataView)", """
                        <ul class="unstyled hstack gap-4 justify-center"><li wicket:id="invoices"><span wicket:id="invoice"></span></li></ul>
                        <div wicket:id="pages"></div>""", c -> {
                    PageableListView<String> invoices = new PageableListView<>("invoices",
                            List.of("INV-1001", "INV-1002", "INV-1003", "INV-1004", "INV-1005", "INV-1006", "INV-1007"), 3) {
                        @Override
                        protected void populateItem(ListItem<String> item) {
                            item.add(new Label("invoice", item.getModelObject()));
                        }
                    };
                    // The navigator updates the scenario, which shows the next page's invoices
                    c.setOutputMarkupId(true);
                    c.add(invoices, new OatAjaxPagingNavigator("pages", invoices));
                }),

                Scenario.of("page-header", "OatPageHeader",
                        "<header wicket:id=\"pageHeader\">your actions</header> · setBreadcrumb(...)", """
                        <header wicket:id="customer">
                            <button wicket:id="note"></button>
                            <button wicket:id="invoice"></button>
                        </header>""", c -> c.add(
                        new OatPageHeader("customer", "ACME GmbH")
                                .setSubtitle("Customer since 2019 · Vienna")
                                .setBreadcrumb(List.of(MenuItem.of("Home", HomePage.class), MenuItem.of("Customers", CustomersPage.class)))
                                .add(OatButton.onClick("note", "Quick note", Scenarios.NOTHING).setStyle(ButtonBehavior.Style.OUTLINE),
                                        OatButton.onClick("invoice", "New invoice", Scenarios.NOTHING)))).asBlock().asWide(),

                Scenario.of("wizard", "OatWizard", "wizard.addStep(\"Items\", id -> new ItemsStep(id, order))", """
                        <div wicket:id="order"></div>
                        <wicket:fragment wicket:id="customerStep"><p>ACME GmbH, Vienna</p></wicket:fragment>
                        <wicket:fragment wicket:id="itemsStep"><div wicket:id="quantity"></div></wicket:fragment>
                        <wicket:fragment wicket:id="reviewStep"><p>3 docking stations for ACME GmbH</p></wicket:fragment>""", c -> {
                    OatWizard order = OatWizard.onFinish("order", Scenarios.NOTHING);
                    order.addStep("Customer", id -> new Fragment(id, "customerStep", c));
                    order.addStep("Items", id -> new Fragment(id, "itemsStep", c)
                            .add(new OatNumberField<>("quantity", Model.of("Quantity"), Model.of(3)).setMin(1).setRequired(true)));
                    order.addStep("Review", id -> new Fragment(id, "reviewStep", c));
                    order.setCurrentStep(1);
                    c.add(order);
                }).asBlock().asWide(),

                Scenario.of("steps", "OatSteps", "new OatSteps(id, titles, () -> order.stage().ordinal()) · .setOnSelect(...)", """
                        <div wicket:id="status"></div>""", c -> c.add(
                        new OatSteps("status", List.of("Ordered", "Paid", "Shipped", "Delivered"), Model.of(2))
                                .setOnSelect((target, step) -> {
                                })
                                .setLabel(Model.of("Order status")))).asBlock(),

                Scenario.of("master-detail", "OatMasterDetail",
                        "md.setMaster(id -> list) · md.setDetail((id, item) -> panel) · md.select(target, item)", """
                        <div wicket:id="customers"></div>
                        <wicket:fragment wicket:id="list">
                            <nav class="showcase-master" aria-label="Customers">
                                <wicket:container wicket:id="rows"><a wicket:id="customer"><span wicket:id="name"></span><small wicket:id="city"></small></a></wicket:container>
                            </nav>
                        </wicket:fragment>
                        <wicket:fragment wicket:id="details">
                            <h4 wicket:id="name"></h4>
                            <dl wicket:id="facts"></dl>
                        </wicket:fragment>""", c -> {
                    OatMasterDetail<Customer> customers = new OatMasterDetail<>("customers", Model.of(CUSTOMERS.get(0)));
                    customers.setMaster(id -> {
                        Fragment list = new Fragment(id, "list", c);
                        list.setOutputMarkupId(true);
                        list.add(new ListView<>("rows", CUSTOMERS) {
                            @Override
                            protected void populateItem(ListItem<Customer> item) {
                                Customer customer = item.getModelObject();
                                AjaxLink<Void> link = new AjaxLink<>("customer") {
                                    @Override
                                    public void onClick(AjaxRequestTarget target) {
                                        customers.select(target, customer);
                                        target.add(list);
                                    }
                                };
                                link.add(AttributeModifier.replace("aria-current",
                                        (IModel<String>) () -> customers.isSelected(customer) ? "true" : null));
                                link.add(new Label("name", customer.name()), new Label("city", customer.city()));
                                item.add(link);
                            }
                        });
                        return list;
                    });
                    customers.setDetail((id, customer) -> new Fragment(id, "details", c).add(
                            new Label("name", customer.getObject().name()),
                            new OatDescriptionList("facts")
                                    .addItem("Billing email", Model.of(customer.getObject().email()))
                                    .addItem(Model.of("Status"), badge -> new OatBadge(badge, "Active", OatVariant.SUCCESS))));
                    c.add(customers);
                }).asBlock().asWide(),

                Scenario.of("menu-bar", "OatMenuBar",
                        "menuBar(id).addAction(\"Save\", t -> ...) · .addMenu(\"Export\").addAction(\"CSV\", ...)", """
                        <nav wicket:id="invoice" aria-label="Invoice"></nav>""", c -> {
                    OatMenuBar invoice = new OatMenuBar("invoice")
                            .addAction("Save", Scenarios.NOTHING)
                            .addAction("Send", Scenarios.NOTHING);
                    invoice.addMenu("Export").addAction("CSV", Scenarios.NOTHING).addAction("PDF", Scenarios.NOTHING);
                    invoice.addLink("Invoices", InvoicePage.class);
                    c.add(invoice);
                }).asBlock(),

                Scenario.of("split-layout", "OatSplitLayout", "splitLayout(id, id -> list, id -> detail).setSplit(40)", """
                        <div wicket:id="inbox"></div>
                        <wicket:fragment wicket:id="list"><strong>Inbox</strong><p class="text-light small">Order #1001 has shipped</p></wicket:fragment>
                        <wicket:fragment wicket:id="message"><strong>Order #1001 has shipped</strong><p class="text-light small">Drag the corner of the list to resize it.</p></wicket:fragment>""",
                        c -> c.add(new OatSplitLayout("inbox", id -> new Fragment(id, "list", c), id -> new Fragment(id, "message", c))
                                .setSplit(40))).asBlock(),

                Scenario.of("context-menu", "Context menu", "row.add(Oat.Behaviors.contextMenu().addAction(\"Open\", t -> ...))", """
                        <p wicket:id="message" class="hstack gap-2" tabindex="0"><svg wicket:id="icon"></svg> Quote Q-1003 approved</p>
                        <p class="text-light small">Right-click the message, or press Shift+F10 on it.</p>""", c -> c.add(
                        new WebMarkupContainer("message")
                                .add(new OatIcon("icon", "mail"))
                                .add(Oat.Behaviors.contextMenu()
                                        .addAction("Open", Scenarios.NOTHING)
                                        .addAction("Mark as unread", Scenarios.NOTHING)
                                        .addAction(Model.of("Delete"), OatVariant.DANGER, Scenarios.NOTHING)))).asBlock(),

                Scenario.of("tree", "OatTree / OatTableTree", "new OatTree<>(id, provider).setLabel(Folder::name).setOnSelect(...)", """
                        <div wicket:id="folders"></div>""", c -> c.add(
                        new OatTree<>("folders", new FolderProvider(), Model.ofSet(new HashSet<>(Set.of(FOLDERS.get(0)))),
                                Model.of(FOLDERS.get(0).children().get(0)))
                                .setLabel(Folder::name)
                                .setIcon(folder -> folder.children().isEmpty() ? "file" : "folder")
                                .setOnSelect((target, folder) -> {
                                }))).asBlock(),

                Scenario.of("bottom-nav", "OatBottomNav / OatMobileLayout",
                        "BottomNavItem.of(\"Team\", TeamPage.class).withIcon(Icon.sprite(\"team\")).withBadge(() -> open) · .asPrimary()", """
                        <div class="showcase-phone">
                            <div class="showcase-phone-screen vstack gap-1"><strong>Today</strong><small class="text-light">4 of 6 in the office</small></div>
                            <nav wicket:id="tabs" aria-label="Example tab bar"></nav>
                        </div>""", c -> c.add(
                        new OatBottomNav("tabs", List.of(
                                BottomNavItem.of("Today", MobileTodayPage.class).withIcon(BottomNavItem.Icon.named("calendar")),
                                BottomNavItem.of("Capacity", MobileCapacityPage.class).withIcon(BottomNavItem.Icon.named("chart-line")),
                                BottomNavItem.of("Team", MobileTeamPage.class).withIcon(BottomNavItem.Icon.named("users")).withBadge(Model.of(2)),
                                BottomNavItem.of("Add absence", MobileAddAbsencePage.class).withIcon(BottomNavItem.Icon.named("plus")).asPrimary()))
                                .setAlwaysVisible(true))).asBlock());
    }

    private static void crumb(ListItem<String> item, String label) {
        item.add(new BookmarkablePageLink<>("link", HomePage.class).add(new Label("label", label)));
    }

    private record Question(String question, String answer) implements Serializable {
    }

    private record Customer(String name, String city, String email) implements Serializable {
    }

    private static final List<Customer> CUSTOMERS = List.of(
            new Customer("ACME GmbH", "Vienna", "billing@acme.example"),
            new Customer("Globex", "Berlin", "accounts@globex.example"),
            new Customer("Initech", "Munich", "invoices@initech.example"));

    private record Folder(String name, List<Folder> children) implements Serializable {
    }

    private static final List<Folder> FOLDERS = List.of(
            new Folder("Customers", List.of(
                    new Folder("ACME GmbH", List.of(new Folder("Contracts", List.of()))),
                    new Folder("Globex", List.of()))),
            new Folder("Finance", List.of(new Folder("Invoices", List.of()))));

    private static final class FolderProvider implements ITreeProvider<Folder> {

        @Override
        public Iterator<? extends Folder> getRoots() {
            return FOLDERS.iterator();
        }

        @Override
        public boolean hasChildren(Folder folder) {
            return !folder.children().isEmpty();
        }

        @Override
        public Iterator<? extends Folder> getChildren(Folder folder) {
            return folder.children().iterator();
        }

        @Override
        public IModel<Folder> model(Folder folder) {
            return Model.of(folder);
        }

        @Override
        public void detach() {
        }
    }
}
