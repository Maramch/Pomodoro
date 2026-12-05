package com.example.pomodoro;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class BreakActivity extends AppCompatActivity {

    // Break length: 5 minutes
    private static final long BREAK_MILLIS = 5 * 60 * 1000L;

    // Same preferences as the other screens
    private static final String PREFS_NAME = "focus_club_prefs";
    private static final String KEY_GOAL = "current_goal";
    private static final String KEY_MODE = "current_mode";

    // Same color modes as the home screen
    private static final String[] BACKGROUNDS = {
            "#F5EEFF", "#FFEFF6", "#EAF9F1", "#FFF8DF"
    };
    private static final String[] PRIMARIES = {
            "#B69AE8", "#F6B6D2", "#8FD3B0", "#F2C95C"
    };
    private static final String ACCENT_PINK = "#F6B6D2";
    private static final String TEXT_DARK = "#29213B";

    private TextView breakTimerText;
    private String goal = "";
    private CountDownTimer countDownTimer;
    private boolean leaving = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_break);

        // Keep the screen on during the break
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        View rootLayout = findViewById(R.id.rootLayout);
        breakTimerText = findViewById(R.id.breakTimerText);
        TextView nextGoal = findViewById(R.id.nextGoal);
        Button backButton = findViewById(R.id.backButton);
        Button finishButton = findViewById(R.id.finishButton);

        // 1. Get the goal (sent by the timer screen)
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        goal = getIntent().getStringExtra(MainActivity.EXTRA_GOAL);
        if (goal == null || goal.isEmpty()) {
            goal = prefs.getString(KEY_GOAL, "");
        }
        nextGoal.setText(goal);

        // 2. Apply the color mode chosen on the home screen
        int mode = prefs.getInt(KEY_MODE, 0);
        if (mode < 0 || mode >= BACKGROUNDS.length) {
            mode = 0;
        }
        rootLayout.setBackgroundColor(Color.parseColor(BACKGROUNDS[mode]));
        styleButton(backButton, Color.parseColor(PRIMARIES[mode]));
        styleButton(finishButton, Color.parseColor(ACCENT_PINK));

        // 3. Buttons
        backButton.setOnClickListener(v -> backToFocus());
        finishButton.setOnClickListener(v -> finishAndGoHome());

        // 4. The break starts automatically
        startBreakTimer();
    }

    private void startBreakTimer() {
        updateTimerText(BREAK_MILLIS);
        countDownTimer = new CountDownTimer(BREAK_MILLIS, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                updateTimerText(millisUntilFinished);
            }

            @Override
            public void onFinish() {
                // Break over: back to a new 25-minute session
                backToFocus();
            }
        }.start();
    }

    // Opens the timer screen again (new 25-minute session)
    private void backToFocus() {
        if (leaving) {
            return;
        }
        leaving = true;
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        Intent intent = new Intent(this, TimerActivity.class);
        intent.putExtra(MainActivity.EXTRA_GOAL, goal);
        startActivity(intent);
        finish();
    }

    // Closes this screen: the home page is right below in the stack
    private void finishAndGoHome() {
        if (leaving) {
            return;
        }
        leaving = true;
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        finish();
    }

    private void updateTimerText(long millisLeft) {
        long totalSeconds = (millisLeft + 999) / 1000;
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;
        breakTimerText.setText(String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds));
    }

    // Rounded button with dark outline and ripple
    private void styleButton(Button button, int color) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(32));
        shape.setStroke(dp(2), Color.parseColor(TEXT_DARK));
        button.setBackground(new RippleDrawable(
                ColorStateList.valueOf(Color.parseColor("#55FFFFFF")), shape, null));
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}