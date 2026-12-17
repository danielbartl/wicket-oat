package dev.jbaby.wicket.oat;

import dev.jbaby.wicket.oat.app.*;
import dev.jbaby.wicket.oat.app.showcase.ShowcasePage;
import org.apache.wicket.Page;
import org.apache.wicket.csp.CSPDirective;
import org.apache.wicket.markup.head.MetaDataHeaderItem;
import org.apache.wicket.protocol.http.WebApplication;
import org.apache.wicket.protocol.http.WicketFilter;
import org.apache.wicket.request.cycle.RequestCycle;
import org.apache.wicket.request.resource.PackageResourceReference;
import org.apache.wicket.request.resource.ResourceReference;
import org.apache.wicket.spring.injection.annot.SpringComponentInjector;
import org.apache.wicket.util.lang.Bytes;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;

import java.time.Clock;
import java.time.ZoneId;

@SpringBootApplication
public class WicketOatApplication {

    public static void main(String[] args) {
        SpringApplication.run(WicketOatApplication.class, args);
    }

    /** The demo's calendar: Vienna time, wherever it runs. */
    @Bean
    Clock clock() {
        return Clock.system(ZoneId.of("Europe/Vienna"));
    }

    @Bean
    WebApplication wicketApp(ApplicationContext ctx) {
        return new WebApplication() {
            @Override
            public Class<? extends Page> getHomePage() {
                return HomePage.class;
            }

            @Override
            protected void init() {

                super.init();

                mountPage("/home", HomePage.class);
                mountPage("/getting-started", GettingStartedPage.class);
                mountPage("/accordion", AccordionPage.class);
                mountPage("/alert", AlertPage.class);
                mountPage("/badge", BadgePage.class);
                mountPage("/button", ButtonPage.class);
                mountPage("/button-group", ButtonGroupPage.class);
                mountPage("/card", CardPage.class);
                mountPage("/form", FormPage.class);
                mountPage("/invoice", InvoicePage.class);
                mountPage("/app-shell", AppShellPage.class);
                mountPage("/customer", CustomerPage.class);
                mountPage("/order", OrderWizardPage.class);
                mountPage("/customers", CustomersPage.class);
                mountPage("/reports", ReportsPage.class);
                mountPage("/inbox", InboxPage.class);
                mountPage("/products", ProductsPage.class);
                mountPage("/accounts", AccountsPage.class);
                mountPage("/sign-in", SignInPage.class);
                mountPage("/table", TablePage.class);
                mountPage("/data-table", DataTablePage.class);
                mountPage("/components", ComponentsPage.class);
                mountPage("/appearance", AppearancePage.class);
                mountPage("/breadcrumb", BreadcrumbPage.class);
                mountPage("/pagination", PaginationPage.class);
                mountPage("/dialog", DialogPage.class);
                mountPage("/dropdown", DropdownPage.class);
                mountPage("/tabs", TabsPage.class);
                mountPage("/upload", UploadPage.class);
                mountPage("/mobile/today", MobileTodayPage.class);
                mountPage("/mobile/capacity", MobileCapacityPage.class);
                mountPage("/mobile/team", MobileTeamPage.class);
                mountPage("/mobile/add", MobileAddAbsencePage.class);
                mountPage("/showcase", ShowcasePage.class);

                getComponentInstantiationListeners().add(
                        new SpringComponentInjector(this, ctx));

                // The built-in skins and themes plus a custom theme, whose CSS is in
                // examples.css. Oat's own look by default, in the system's mode, and
                // compact, as business apps often are.
                WicketOats.install(this)
                        .addTheme(new OatTheme("ocean", "Ocean", "🌊"))
                        .setDensity(OatDensity.COMPACT);

                // The avatar demo loads photos from Unsplash; image hosts for an app's own
                // content are the app's to allow, on top of Wicket's strict default CSP.
                getCspSettings().blocking().add(CSPDirective.IMG_SRC, "https://images.unsplash.com");

                // A public demo: cap uploads (Wicket's default is unlimited)
                getApplicationSettings().setDefaultMaximumUploadSize(Bytes.megabytes(5));

                // The Wicket Oat logo as every page's icon
                ResourceReference favicon = new PackageResourceReference(WicketOatApplication.class, "favicon.svg");
                getHeaderContributorListeners().add(response -> response.render(
                        MetaDataHeaderItem.forLinkTag("icon", RequestCycle.get().urlFor(favicon, null).toString())
                                .addTagAttribute("type", "image/svg+xml")));
            }
        };
    }

    @Bean
    public WicketFilter wicketFilter(WebApplication wicketApp) {

        final var filter = new WicketFilter(wicketApp);
        filter.setFilterPath("/");
        return filter;

    }
}
