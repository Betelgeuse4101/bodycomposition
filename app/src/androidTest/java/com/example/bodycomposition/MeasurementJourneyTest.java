package com.example.bodycomposition;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.assertEquals;

import android.app.Instrumentation;
import android.content.Context;
import android.graphics.Bitmap;
import android.os.SystemClock;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.NoMatchingViewException;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry;
import androidx.test.runner.lifecycle.Stage;

import com.example.bodycomposition.database.AppDatabase;
import com.example.bodycomposition.database.MeasurementDao;
import com.example.bodycomposition.database.MeasurementEntity;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.FileOutputStream;
import java.io.IOException;

@RunWith(AndroidJUnit4.class)
public class MeasurementJourneyTest {
    @Test
    public void calculatesSavesAndOpensOneMeasurement() throws Exception {
        Instrumentation instrumentation = InstrumentationRegistry.getInstrumentation();
        Context context = instrumentation.getTargetContext();
        MeasurementDao dao = AppDatabase.getInstance(context).measurementDao();
        boolean screenshots = "true".equals(InstrumentationRegistry.getArguments()
                .getString("portfolioScreenshots"));
        String demoName = screenshots ? "Демо" : "Demo " + SystemClock.uptimeMillis();
        String summary = context.getString(R.string.result_name_age, demoName, 30);
        String bmi = context.getString(R.string.result_bmi_value, 23.15);
        int baseline = dao.getCount();
        try (ActivityScenario<WelcomeActivity> ignored = ActivityScenario.launch(WelcomeActivity.class)) {
            onView(withId(R.id.btnGetStarted)).perform(scrollTo(), click());
            onView(withId(R.id.btnStartMeasurements)).perform(click());
            onView(withId(R.id.etName)).perform(closeSoftKeyboard());
            onView(withId(R.id.btnCalculate)).perform(scrollTo(), click());
            onView(withText(R.string.measurement_error_name)).check(matches(isDisplayed()));
            fill(R.id.etName, demoName);
            onView(withId(R.id.rbMale)).perform(scrollTo(), click());
            fill(R.id.etAge, "30");
            fill(R.id.etHeight, "180");
            fill(R.id.etWeight, "75");
            fill(R.id.etSkinfoldChest, "12");
            fill(R.id.etSkinfoldAbdominal, "20");
            fill(R.id.etSkinfoldThigh, "15");
            fill(R.id.etSkinfoldTriceps, "11");
            fill(R.id.etSkinfoldSubscapular, "14");
            fill(R.id.etSkinfoldSuprailiac, "12");
            fill(R.id.etSkinfoldMidaxillary, "10");
            fill(R.id.etSkinfoldCalf, "10");
            fill(R.id.etCircumferenceArm, "32");
            fill(R.id.etCircumferenceForearm, "27");
            fill(R.id.etCircumferenceThigh, "55");
            fill(R.id.etCircumferenceCalf, "37");
            fill(R.id.etDiameterArm, "7");
            fill(R.id.etDiameterForearm, "5.5");
            fill(R.id.etDiameterThigh, "9.5");
            fill(R.id.etDiameterCalf, "7");
            onView(withId(R.id.btnCalculate)).perform(scrollTo(), click());
            onView(withId(R.id.tvBMI)).check(matches(withText(bmi)));
            if (screenshots) {
                capture(instrumentation, "portfolio-result.png");
            }
            assertEquals(baseline, dao.getCount());
            onView(withId(R.id.btnSaveMeasurement)).perform(click());
            awaitVisible(R.string.result_saved);
            instrumentation.runOnMainSync(() -> ActivityLifecycleMonitorRegistry.getInstance()
                    .getActivitiesInStage(Stage.RESUMED).stream()
                    .filter(ResultsActivity.class::isInstance)
                    .findFirst().orElseThrow(AssertionError::new).recreate());
            awaitVisible(R.string.result_saved);
            assertEquals(baseline + 1, dao.getCount());
            onView(withId(R.id.btnHistory)).perform(click());
            awaitVisible(demoName);
            if (screenshots) {
                capture(instrumentation, "portfolio-history.png");
            }
            onView(withText(demoName)).perform(click());
            awaitVisible(R.string.history_detail);
            onView(withId(R.id.tvUserName)).check(matches(withText(summary)));
            onView(withId(R.id.tvBMI)).check(matches(withText(bmi)));
        } finally {
            for (MeasurementEntity measurement : dao.getAllMeasurements()) {
                if (demoName.equals(measurement.getName())) {
                    dao.delete(measurement);
                }
            }
        }
    }

    private static void fill(int viewId, String value) {
        onView(withId(viewId)).perform(scrollTo(), replaceText(value), closeSoftKeyboard());
    }

    private static void capture(Instrumentation instrumentation, String fileName) throws IOException {
        instrumentation.waitForIdleSync();
        Bitmap screenshot = instrumentation.getUiAutomation().takeScreenshot();
        if (screenshot == null) {
            throw new IOException("Unable to capture " + fileName);
        }
        try (FileOutputStream stream = instrumentation.getTargetContext()
                .openFileOutput(fileName, Context.MODE_PRIVATE)) {
            if (!screenshot.compress(Bitmap.CompressFormat.PNG, 100, stream)) {
                throw new IOException("Unable to encode " + fileName);
            }
        } finally {
            screenshot.recycle();
        }
    }

    private static void awaitVisible(int label) {
        awaitVisible(InstrumentationRegistry.getInstrumentation().getTargetContext().getString(label));
    }

    private static void awaitVisible(String label) {
        long deadline = SystemClock.uptimeMillis() + 5000;
        do {
            try {
                onView(withText(label)).check(matches(isDisplayed()));
                return;
            } catch (NoMatchingViewException | AssertionError notReady) {
                SystemClock.sleep(50);
            }
        } while (SystemClock.uptimeMillis() < deadline);
        onView(withText(label)).check(matches(isDisplayed()));
    }
}
