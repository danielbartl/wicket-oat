package dev.jbaby.wicket.oat.app;

import dev.jbaby.wicket.oat.components.MenuItem;
import dev.jbaby.wicket.oat.components.OatAppLayout;
import dev.jbaby.wicket.oat.components.OatModeSwitcher;
import dev.jbaby.wicket.oat.components.OatThemeSwitcher;
import dev.jbaby.wicket.oat.components.OatUserMenu;
import org.apache.wicket.Component;
import org.apache.wicket.markup.head.CssHeaderItem;
import org.apache.wicket.markup.head.IHeaderResponse;
import org.apache.wicket.markup.html.panel.Fragment;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.request.resource.CssResourceReference;
import org.jspecify.annotations.NonNull;

import java.util.List;

public class BasePage extends OatAppLayout {

    private static final CssResourceReference EXAMPLES_CSS = new CssResourceReference(BasePage.class, "examples.css");

    private OatUserMenu userMenu;

    @Override
    public void renderHead(IHeaderResponse response) {
        super.renderHead(response);
        response.render(CssHeaderItem.forReference(EXAMPLES_CSS));
    }

    @Override
    protected @NonNull IModel<String> appNameModel() {
        return Model.of("Wicket Oat Demo");
    }

    @Override
    protected Component newSidebarFooter(String id) {
        Fragment appearance = new Fragment(id, "appearance", this);
        // The skins have names rather than icons; the appearance page lists them
        appearance.add(new OatModeSwitcher("modes"), new OatThemeSwitcher("themes"));
        return appearance;
    }

    @Override
    protected Component newTopNavExtra(String id) {
        Fragment topBar = new Fragment(id, "topBar", this);
        topBar.add(new CurrentAppearanceLink("appearance"));
        // "Sign in" until you sign in as demo / demo, then Ada's menu
        userMenu = new OatUserMenu("user", DemoUser::name);
        userMenu.setDetail(Model.of(DemoUser.EMAIL));
        userMenu.addLink("Inbox", InboxPage.class).setIcon("mail");
        userMenu.addLink("Appearance", AppearancePage.class).setIcon("settings");
        userMenu.setSignInPage(SignInPage.class);
        topBar.add(userMenu);
        return topBar;
    }

    /** The user menu in the top bar, e.g. to update it after a sign-in over Ajax. */
    protected OatUserMenu getUserMenu() {
        return userMenu;
    }

    @Override
    protected @NonNull IModel<List<MenuItem>> sidebarMenuItemsModel() {
        return Model.ofList(List.of(
                MenuItem.of("Home", HomePage.class),
                MenuItem.of("Getting Started", GettingStartedPage.class),
                MenuItem.group("Demos",
                        MenuItem.of("Event Registration", EventRegistrationPage.class),
                        MenuItem.of("Invoice", InvoicePage.class),
                        MenuItem.of("Customer", CustomerPage.class),
                        MenuItem.of("Customers (Master-Detail)", CustomersPage.class),
                        MenuItem.of("Sign In", SignInPage.class),
                        MenuItem.of("New Order (Wizard)", OrderWizardPage.class),
                        MenuItem.of("Reports (Charts)", ReportsPage.class),
                        MenuItem.of("Inbox", InboxPage.class),
                        MenuItem.of("Products (CRUD)", ProductsPage.class),
                        MenuItem.of("Accounts (Trees)", AccountsPage.class),
                        MenuItem.of("Time Off (Mobile)", MobileTodayPage.class),
                        // A badge that follows the data: AppShellPage re-renders the sidebar after a delete
                        MenuItem.of("App Shell", AppShellPage.class).withBadge(() -> DemoTasks.get().size())),
                MenuItem.group("Components",
                        MenuItem.of("Accordion", AccordionPage.class),
                        MenuItem.of("Alert", AlertPage.class),
                        MenuItem.of("Badge", BadgePage.class),
                        MenuItem.of("Breadcrumb", BreadcrumbPage.class),
                        MenuItem.of("Button", ButtonPage.class),
                        MenuItem.of("Button Group", ButtonGroupPage.class),
                        MenuItem.of("Card", CardPage.class),
                        MenuItem.of("Dialog", DialogPage.class),
                        MenuItem.of("Dropdown", DropdownPage.class),
                        MenuItem.of("Pagination", PaginationPage.class),
                        MenuItem.of("Tabs", TabsPage.class),
                        MenuItem.of("More Components", ComponentsPage.class)),
                MenuItem.group("Forms & Data",
                        MenuItem.of("Forms & Feedback", FormPage.class),
                        MenuItem.of("Upload", UploadPage.class),
                        MenuItem.of("Table (Simple)", TablePage.class),
                        MenuItem.of("Data Table (Advanced)", DataTablePage.class)),
                MenuItem.of("Appearance", AppearancePage.class)
        ));
    }
}
