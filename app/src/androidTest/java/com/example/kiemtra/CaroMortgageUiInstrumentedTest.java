package com.example.kiemtra;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Context;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.kiemtra.controller.CaroActivity;
import com.example.kiemtra.controller.MortgageActivity;
import com.example.kiemtra.controller.MortgageInputActivity;
import com.example.kiemtra.model.Mortgage;
import com.example.kiemtra.storage.MortgageStorage;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.closeSoftKeyboard;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBackUnconditionally;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/** Protects the existing gameplay and loan flows while the Views/packages change. */
@RunWith(AndroidJUnit4.class)
public class CaroMortgageUiInstrumentedTest {
    private final Instrumentation instrumentation =
            InstrumentationRegistry.getInstrumentation();

    @Before
    public void startWithCleanLoanPreferences() {
        clearLoanPreferences();
    }

    @After
    public void cleanUpLoanPreferences() {
        clearLoanPreferences();
    }

    @Test
    public void caroKeepsAlternatingTurnsRejectsOccupiedCellAndResetsMidGame() {
        try (ActivityScenario<CaroActivity> scenario = ActivityScenario.launch(CaroActivity.class)) {
            scenario.onActivity(activity -> {
                assertEmptyBoard(activity);
                assertEquals(activity.getString(R.string.caro_turn, "X"),
                        text(activity, R.id.caro_status));

                cell(activity, 0, 0).performClick();
                assertEquals("X", cell(activity, 0, 0).getText().toString());
                assertEquals(activity.getString(R.string.caro_turn, "O"),
                        text(activity, R.id.caro_status));
                cell(activity, 0, 0).performClick();
                assertEquals("X", cell(activity, 0, 0).getText().toString());
                assertEquals(activity.getString(R.string.caro_turn, "O"),
                        text(activity, R.id.caro_status));
                cell(activity, 1, 0).performClick();
                assertEquals("O", cell(activity, 1, 0).getText().toString());

                activity.findViewById(R.id.caro_new_game).performClick();
                assertEmptyBoard(activity);
                assertEquals(activity.getString(R.string.caro_turn, "X"),
                        text(activity, R.id.caro_status));
            });
        }
    }

    @Test
    public void caroWinStillLocksBoardAndDialogActionsKeepTheirOriginalMeaning() {
        try (ActivityScenario<CaroActivity> scenario = ActivityScenario.launch(CaroActivity.class)) {
            scenario.onActivity(activity -> {
                playHorizontalWin(activity);
                assertWonBoard(activity);
            });
            onView(withText(R.string.caro_game_over)).inRoot(isDialog())
                    .check(matches(isDisplayed()));
            onView(withText(R.string.caro_play_again)).inRoot(isDialog()).perform(click());
            scenario.onActivity(activity -> {
                assertEmptyBoard(activity);
                playHorizontalWin(activity);
            });
            onView(withText(R.string.caro_close)).inRoot(isDialog()).perform(click());
            scenario.onActivity(activity -> {
                assertFalse("Close dismisses the dialog without leaving the game", activity.isFinishing());
                assertWonBoard(activity);
                cell(activity, 9, 9).performClick();
                assertEquals("", cell(activity, 9, 9).getText().toString());
                activity.findViewById(R.id.caro_new_game).performClick();
                assertEmptyBoard(activity);
            });
        }
    }

    @Test
    public void mortgageShowsDefaultsSavesCustomZeroRateLoanAndRestoresIt() {
        try (ActivityScenario<MortgageActivity> scenario =
                     ActivityScenario.launch(MortgageActivity.class)) {
            onView(withId(R.id.mortgage_toolbar)).check(matches(isDisplayed()));
            scenario.onActivity(activity -> {
                assertEquals("$100,000.00", text(activity, R.id.amount));
                assertEquals("3.5%", text(activity, R.id.rate));
                assertEquals(activity.getString(R.string.mortgage_years_value, 30),
                        text(activity, R.id.years));
                assertEquals("$449.04", text(activity, R.id.payment));
                assertEquals("$161,656.09", text(activity, R.id.total));
                assertEquals("$61,656.09", text(activity, R.id.interest));
            });

            MortgageInputActivity editor = openEditor(scenario);
            try {
                instrumentation.runOnMainSync(() -> {
                    input(editor, R.id.data_amount).setText("84000");
                    input(editor, R.id.data_rate).setText("0");
                    ((RadioGroup) editor.findViewById(R.id.rg_years)).check(R.id.other);
                    assertEquals(View.VISIBLE, input(editor, R.id.data_custom_years).getVisibility());
                    input(editor, R.id.data_custom_years).setText("7");
                    editor.findViewById(R.id.button_save).performClick();
                    assertTrue(editor.isFinishing());
                });
                instrumentation.waitForIdleSync();
                scenario.onActivity(CaroMortgageUiInstrumentedTest::assertCustomZeroRateLoan);
                scenario.recreate();
                scenario.onActivity(CaroMortgageUiInstrumentedTest::assertCustomZeroRateLoan);

                Mortgage saved = new MortgageStorage(context()).load();
                assertEquals(84000, saved.getAmount(), 0);
                assertEquals(0, saved.getRate(), 0);
                assertEquals(7, saved.getYears());
            } finally {
                finishEditorIfOpen(editor);
            }
        }
    }

    @Test
    public void mortgageInvalidSaveAndBackDoNotOverwriteThePreviousLoan() {
        new MortgageStorage(context()).save(new Mortgage(120000, 0, 10));
        try (ActivityScenario<MortgageActivity> scenario =
                     ActivityScenario.launch(MortgageActivity.class)) {
            MortgageInputActivity editor = openEditor(scenario);
            try {
                instrumentation.runOnMainSync(() -> {
                    input(editor, R.id.data_amount).setText("0");
                    editor.findViewById(R.id.button_save).performClick();
                    assertFalse(editor.isFinishing());
                    assertNotNull(input(editor, R.id.data_amount).getError());

                    input(editor, R.id.data_amount).setText("999999");
                    input(editor, R.id.data_rate).setText("12");
                    ((RadioGroup) editor.findViewById(R.id.rg_years)).check(R.id.other);
                    input(editor, R.id.data_custom_years).setText("7.5");
                    editor.findViewById(R.id.button_save).performClick();
                    assertFalse(editor.isFinishing());
                    assertNotNull(input(editor, R.id.data_custom_years).getError());

                    // A valid draft is still discarded when Back is used without Save.
                    input(editor, R.id.data_custom_years).setText("7");
                });
                assertStoredOriginalLoan();
                closeSoftKeyboard();
                pressBackUnconditionally();
                instrumentation.waitForIdleSync();
                scenario.onActivity(activity -> {
                    assertEquals("$120,000.00", text(activity, R.id.amount));
                    assertEquals("$1,000.00", text(activity, R.id.payment));
                    assertEquals("$0.00", text(activity, R.id.interest));
                    assertEquals(activity.getString(R.string.mortgage_years_value, 10),
                            text(activity, R.id.years));
                });
                assertStoredOriginalLoan();
            } finally {
                finishEditorIfOpen(editor);
            }
        }
    }

    private MortgageInputActivity openEditor(ActivityScenario<MortgageActivity> scenario) {
        Instrumentation.ActivityMonitor monitor = instrumentation.addMonitor(
                MortgageInputActivity.class.getName(), null, false);
        try {
            scenario.onActivity(activity -> activity.findViewById(R.id.button_modify).performClick());
            Activity opened = instrumentation.waitForMonitorWithTimeout(monitor, 5000);
            assertNotNull("Modify must open the existing editor Activity", opened);
            assertTrue(opened instanceof MortgageInputActivity);
            instrumentation.waitForIdleSync();
            return (MortgageInputActivity) opened;
        } finally {
            instrumentation.removeMonitor(monitor);
        }
    }

    private void finishEditorIfOpen(MortgageInputActivity editor) {
        instrumentation.runOnMainSync(() -> {
            if (!editor.isFinishing()) {
                editor.finish();
            }
        });
    }

    private static void playHorizontalWin(CaroActivity activity) {
        for (int col = 0; col < 5; col++) {
            cell(activity, 0, col).performClick();
            if (col < 4) {
                cell(activity, 1, col).performClick();
            }
        }
    }

    private static void assertWonBoard(CaroActivity activity) {
        assertEquals(activity.getString(R.string.caro_win, "X"), text(activity, R.id.caro_status));
        for (int row = 0; row < 10; row++) {
            for (int col = 0; col < 10; col++) {
                assertFalse(cell(activity, row, col).isEnabled());
            }
        }
    }

    private static void assertEmptyBoard(CaroActivity activity) {
        for (int row = 0; row < 10; row++) {
            for (int col = 0; col < 10; col++) {
                TextView cell = cell(activity, row, col);
                assertEquals("", cell.getText().toString());
                assertTrue(cell.isEnabled());
            }
        }
    }

    private static TextView cell(Activity activity, int row, int col) {
        View cell = activity.findViewById(android.R.id.content).findViewWithTag(row * 10 + col);
        assertNotNull("Missing generated board cell " + row + "," + col, cell);
        assertTrue(cell instanceof TextView);
        return (TextView) cell;
    }

    private static void assertCustomZeroRateLoan(MortgageActivity activity) {
        assertEquals("$84,000.00", text(activity, R.id.amount));
        assertEquals("0%", text(activity, R.id.rate));
        assertEquals(activity.getString(R.string.mortgage_years_value, 7), text(activity, R.id.years));
        assertEquals("$1,000.00", text(activity, R.id.payment));
        assertEquals("$84,000.00", text(activity, R.id.total));
        assertEquals("$0.00", text(activity, R.id.interest));
    }

    private static void assertStoredOriginalLoan() {
        Mortgage loan = new MortgageStorage(context()).load();
        assertEquals(120000, loan.getAmount(), 0);
        assertEquals(0, loan.getRate(), 0);
        assertEquals(10, loan.getYears());
    }

    private static EditText input(Activity activity, int id) {
        return activity.findViewById(id);
    }

    private static String text(Activity activity, int id) {
        return ((TextView) activity.findViewById(id)).getText().toString();
    }

    private static Context context() {
        return InstrumentationRegistry.getInstrumentation().getTargetContext();
    }

    private static void clearLoanPreferences() {
        assertTrue(context().getSharedPreferences("mortgage_data", Context.MODE_PRIVATE)
                .edit().clear().commit());
    }
}
