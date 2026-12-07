package dev.jbaby.wicket.oat.components.table;

import dev.jbaby.wicket.oat.WicketOats;
import org.apache.wicket.mock.MockApplication;
import org.apache.wicket.util.tester.WicketTester;

import java.util.Locale;

/** A WicketTester for LinesPage: an application with Wicket Oat installed, in American English. */
final class LinesTester {

    private LinesTester() {
    }

    static WicketTester create() {
        WicketTester tester = new WicketTester(new MockApplication() {
            @Override
            protected void init() {
                super.init();
                WicketOats.install(this);
            }
        });
        tester.getSession().setLocale(Locale.US);
        return tester;
    }
}
