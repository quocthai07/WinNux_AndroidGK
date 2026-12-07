package com.example.kiemtra;

import android.app.Activity;
import android.app.Instrumentation;
import android.view.Menu;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.widget.Toolbar;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.kiemtra.controller.MainActivity;
import com.example.kiemtra.controller.CaroActivity;
import com.example.kiemtra.controller.MortgageActivity;
import com.example.kiemtra.controller.TipActivity;
import com.google.android.material.textfield.TextInputLayout;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.text.NumberFormat;
import java.util.Locale;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.openActionBarOverflowOrOptionsMenu;
import static androidx.test.espresso.Espresso.pressBackUnconditionally;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isPlatformPopup;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** Tests the actual navigation and View -> TextWatcher -> Model -> View flow. */
@RunWith(AndroidJUnit4.class)
public class MenuAndTipInstrumentedTest {
    private static final int[] OUTPUT_IDS = {
            R.id.amount_discount, R.id.amount_after_discount, R.id.amount_tip,
            R.id.mount_total, R.id.amount_per_person
    };
    private static final int[] INPUT_IDS = {
            R.id.amount_bill, R.id.amount_discount_percent,
            R.id.amount_tip_percent, R.id.amount_people
    };
    private static final int[] INPUT_LAYOUT_IDS = {
            R.id.bill_input_layout, R.id.discount_input_layout,
            R.id.tip_input_layout, R.id.people_input_layout
    };

    @Test
    public void optionsMenuHasThreeDestinationsAndBackReturnsHome() {
        Instrumentation instrumentation = InstrumentationRegistry.getInstrumentation();
        int[] menuIds = {R.id.action_tip, R.id.action_caro, R.id.action_mortgage};
        int[] titleIds = {R.string.menu_tip, R.string.menu_caro, R.string.menu_mortgage};
        Class<?>[] targets = {TipActivity.class, CaroActivity.class, MortgageActivity.class};

        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.main_toolbar)).check(matches(isDisplayed()));
            scenario.onActivity(activity -> {
                Toolbar toolbar = activity.findViewById(R.id.main_toolbar);
                Menu menu = toolbar.getMenu();
                assertEquals("The required Options Menu has exactly three entries", 3, menu.size());
                for (int index = 0; index < menuIds.length; index++) {
                    assertNotNull(menu.findItem(menuIds[index]));
                    assertEquals(activity.getString(titleIds[index]),
                            menu.findItem(menuIds[index]).getTitle().toString());
                }
            });

            for (int index = 0; index < titleIds.length; index++) {
                Instrumentation.ActivityMonitor monitor = instrumentation.addMonitor(
                        targets[index].getName(), null, false);
                try {
                    openActionBarOverflowOrOptionsMenu(instrumentation.getTargetContext());
                    // Match the popup so the Caro/Mortgage shortcut labels cannot satisfy this.
                    for (int titleId : titleIds) {
                        onView(withText(titleId)).inRoot(isPlatformPopup())
                                .check(matches(isDisplayed()));
                    }
                    onView(withText(titleIds[index])).inRoot(isPlatformPopup()).perform(click());

                    Activity opened = instrumentation.waitForMonitorWithTimeout(monitor, 5000);
                    assertNotNull("Menu must open " + targets[index].getSimpleName(), opened);
                    assertEquals(targets[index], opened.getClass());
                    instrumentation.waitForIdleSync();

                    pressBackUnconditionally();
                    onView(withId(R.id.main_toolbar)).check(matches(isDisplayed()));
                } finally {
                    instrumentation.removeMonitor(monitor);
                }
            }
        }
    }

    @Test
    public void textWatcherUpdatesAllAmountsWhenDiscountOrPeopleChange() {
        try (ActivityScenario<TipActivity> scenario = ActivityScenario.launch(TipActivity.class)) {
            scenario.onActivity(activity -> {
                enter(activity, "1000000", "10", "10", "4");
                assertAmounts(activity, 100000, 900000, 90000, 990000, 247500);
                assertNoErrors(activity);

                // No calculate button: changing either added field must update immediately.
                field(activity, R.id.amount_discount_percent).setText("20");
                assertAmounts(activity, 200000, 800000, 80000, 880000, 220000);
                field(activity, R.id.amount_people).setText("5");
                assertAmounts(activity, 200000, 800000, 80000, 880000, 176000);

                field(activity, R.id.amount_discount_percent).setText("100");
                assertAmounts(activity, 1000000, 0, 0, 0, 0);
                assertEquals(activity.getString(R.string.tip_status_ready),
                        text(activity, R.id.tip_status));
            });
        }
    }

    @Test
    public void decimalPercentagesAndCommaAmountsAreCalculatedWithoutEarlyRounding() {
        try (ActivityScenario<TipActivity> scenario = ActivityScenario.launch(TipActivity.class)) {
            scenario.onActivity(activity -> {
                // Exercise real fields: pasted decimal commas must reach the Controller intact.
                setRawText(activity, R.id.amount_bill, "1000,5");
                setRawText(activity, R.id.amount_discount_percent, "12,5");
                setRawText(activity, R.id.amount_tip_percent, "7,25");
                field(activity, R.id.amount_people).setText("3");
                assertAmounts(activity, 125.0625, 875.4375, 63.46921875,
                        938.90671875, 312.96890625);
                assertNoErrors(activity);

                // Both halves must display the same value. Rounding the discount before
                // subtracting it would make these two amounts differ by one cent.
                enter(activity, "0.05", "50", "0", "1");
                assertAmounts(activity, 0.025, 0.025, 0, 0.025, 0.025);
            });
        }
    }

    @Test
    public void invalidInputsClearEveryOldResultAndValidInputRecovers() {
        try (ActivityScenario<TipActivity> scenario = ActivityScenario.launch(TipActivity.class)) {
            scenario.onActivity(activity -> {
                int[] invalidFields = {
                        R.id.amount_bill, R.id.amount_bill, R.id.amount_bill,
                        R.id.amount_bill, R.id.amount_bill, R.id.amount_bill,
                        R.id.amount_discount_percent, R.id.amount_discount_percent,
                        R.id.amount_discount_percent, R.id.amount_tip_percent,
                        R.id.amount_tip_percent, R.id.amount_tip_percent,
                        R.id.amount_people, R.id.amount_people,
                        R.id.amount_people, R.id.amount_people
                };
                int[] errorLayouts = {
                        R.id.bill_input_layout, R.id.bill_input_layout, R.id.bill_input_layout,
                        R.id.bill_input_layout, R.id.bill_input_layout, R.id.bill_input_layout,
                        R.id.discount_input_layout, R.id.discount_input_layout,
                        R.id.discount_input_layout, R.id.tip_input_layout,
                        R.id.tip_input_layout, R.id.tip_input_layout,
                        R.id.people_input_layout, R.id.people_input_layout,
                        R.id.people_input_layout, R.id.people_input_layout
                };
                String[] invalidValues = {
                        "", "-1", "abc", "NaN", "Infinity", "1e309",
                        "-0.1", "100.1", "NaN", "-1", "101", "Infinity",
                        "0", "21", "2,5", "2.5"
                };

                for (int index = 0; index < invalidValues.length; index++) {
                    enter(activity, "1000000", "10", "10", "4");
                    assertAmounts(activity, 100000, 900000, 90000, 990000, 247500);
                    setRawText(activity, invalidFields[index], invalidValues[index]);
                    assertEquals(invalidValues[index], text(activity, invalidFields[index]));
                    assertNotNull("Expected an error for raw input '" + invalidValues[index] + "'",
                            inputLayout(activity, errorLayouts[index]).getError());
                    assertUnavailable(activity, R.string.tip_status_invalid);
                }

                // Finite inputs whose total overflows must also replace every old result.
                enter(activity, "100", "0", "100", "1");
                setRawText(activity, R.id.amount_bill, "1e308");
                assertUnavailable(activity, R.string.tip_status_overflow);

                enter(activity, "200000", "100", "15", "2");
                assertAmounts(activity, 200000, 0, 0, 0, 0);
                assertNoErrors(activity);
            });
        }
    }

    @Test
    public void resetRestoresDefaultsAndClearsAllErrors() {
        try (ActivityScenario<TipActivity> scenario = ActivityScenario.launch(TipActivity.class)) {
            scenario.onActivity(activity -> {
                enter(activity, "1000000", "10", "10", "4");
                field(activity, R.id.amount_bill).setText("");
                field(activity, R.id.amount_discount_percent).setText("101");
                field(activity, R.id.amount_people).setText("0");
                assertUnavailable(activity, R.string.tip_status_invalid);

                assertTrue(activity.findViewById(R.id.reset_tip).performClick());
                assertInputs(activity, "0", "0", "10", "1");
                assertAmounts(activity, 0, 0, 0, 0, 0);
                assertNoErrors(activity);
                assertFalse(activity.findViewById(R.id.people_minus).isEnabled());
                assertTrue(activity.findViewById(R.id.people_plus).isEnabled());
            });
        }
    }

    @Test
    public void peopleStepperUpdatesResultsAndHonorsBothBounds() {
        try (ActivityScenario<TipActivity> scenario = ActivityScenario.launch(TipActivity.class)) {
            scenario.onActivity(activity -> {
                enter(activity, "100", "0", "0", "1");
                assertFalse(activity.findViewById(R.id.people_minus).isEnabled());
                assertTrue(activity.findViewById(R.id.people_plus).isEnabled());

                activity.findViewById(R.id.people_plus).performClick();
                assertEquals("2", text(activity, R.id.amount_people));
                assertAmounts(activity, 0, 100, 0, 100, 50);
                activity.findViewById(R.id.people_minus).performClick();
                assertEquals("1", text(activity, R.id.amount_people));
                assertAmounts(activity, 0, 100, 0, 100, 100);

                field(activity, R.id.amount_people).setText("20");
                assertFalse(activity.findViewById(R.id.people_plus).isEnabled());
                assertTrue(activity.findViewById(R.id.people_minus).isEnabled());
                activity.findViewById(R.id.people_minus).performClick();
                assertEquals("19", text(activity, R.id.amount_people));
                assertEquals(formatMoney(100.0 / 19), text(activity, R.id.amount_per_person));

                field(activity, R.id.amount_people).setText("");
                assertFalse(activity.findViewById(R.id.people_minus).isEnabled());
                assertFalse(activity.findViewById(R.id.people_plus).isEnabled());
                assertUnavailable(activity, R.string.tip_status_invalid);
            });
        }
    }

    @Test
    public void recreationPreservesValidAndInvalidRawFieldsAndRecalculates() {
        try (ActivityScenario<TipActivity> scenario = ActivityScenario.launch(TipActivity.class)) {
            String[] before = new String[OUTPUT_IDS.length];
            scenario.onActivity(activity -> {
                enter(activity, "1500.75", "12.5", "8.25", "3");
                assertNoErrors(activity);
                for (int index = 0; index < OUTPUT_IDS.length; index++) {
                    before[index] = text(activity, OUTPUT_IDS[index]);
                }
            });
            scenario.recreate();
            scenario.onActivity(activity -> {
                assertInputs(activity, "1500.75", "12.5", "8.25", "3");
                for (int index = 0; index < OUTPUT_IDS.length; index++) {
                    assertEquals(before[index], text(activity, OUTPUT_IDS[index]));
                }
                assertNoErrors(activity);

                field(activity, R.id.amount_bill).setText("");
                field(activity, R.id.amount_discount_percent).setText("101");
                field(activity, R.id.amount_tip_percent).setText("-1");
                setRawText(activity, R.id.amount_people, "2,5");
                assertUnavailable(activity, R.string.tip_status_invalid);
            });
            scenario.recreate();
            scenario.onActivity(activity -> {
                assertInputs(activity, "", "101", "-1", "2,5");
                assertUnavailable(activity, R.string.tip_status_invalid);
                for (int layoutId : INPUT_LAYOUT_IDS) {
                    assertNotNull(inputLayout(activity, layoutId).getError());
                }
            });
        }
    }

    private static void enter(TipActivity activity, String bill, String discount,
                              String tip, String people) {
        String[] values = {bill, discount, tip, people};
        for (int index = 0; index < INPUT_IDS.length; index++) {
            field(activity, INPUT_IDS[index]).setText(values[index]);
        }
    }

    private static void setRawText(TipActivity activity, int id, String value) {
        field(activity, id).setText(value);
        // A numeric keyboard must not turn a pasted invalid "2,5" into valid "25".
        assertEquals("Input must preserve the exact pasted text", value, text(activity, id));
    }

    private static void assertInputs(TipActivity activity, String... expected) {
        for (int index = 0; index < INPUT_IDS.length; index++) {
            assertEquals(expected[index], text(activity, INPUT_IDS[index]));
        }
    }

    private static void assertAmounts(TipActivity activity, double... expected) {
        assertEquals(OUTPUT_IDS.length, expected.length);
        for (int index = 0; index < OUTPUT_IDS.length; index++) {
            assertEquals("Unexpected amount in view " + OUTPUT_IDS[index],
                    formatMoney(expected[index]), text(activity, OUTPUT_IDS[index]));
        }
    }

    private static void assertUnavailable(TipActivity activity, int statusResource) {
        for (int outputId : OUTPUT_IDS) {
            assertEquals(activity.getString(R.string.tip_result_unavailable),
                    text(activity, outputId));
        }
        assertEquals(activity.getString(statusResource), text(activity, R.id.tip_status));
    }

    private static void assertNoErrors(TipActivity activity) {
        for (int layoutId : INPUT_LAYOUT_IDS) {
            assertNull(inputLayout(activity, layoutId).getError());
        }
    }

    private static EditText field(Activity activity, int id) {
        return activity.findViewById(id);
    }

    private static TextInputLayout inputLayout(Activity activity, int id) {
        return activity.findViewById(id);
    }

    private static String text(Activity activity, int id) {
        return ((TextView) activity.findViewById(id)).getText().toString();
    }

    private static String formatMoney(double amount) {
        NumberFormat formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"));
        formatter.setMinimumFractionDigits(2);
        formatter.setMaximumFractionDigits(2);
        return formatter.format(amount);
    }
}
