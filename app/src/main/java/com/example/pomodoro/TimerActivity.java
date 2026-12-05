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

public class TimerActivity extends AppCompatActivity {

    // Session length: 25 minutes
    private static final long SESSION_MILLIS = 25 * 60 * 1000L;

    // Same preferences as the home screen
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
    private static final String SECONDARY = "#FFE59A";
    private static final String ACCENT_PINK = "#F6B6D2";
    private static final String TEXT_DARK = "#29213B";

    private TextView goalTitle;
    private TextView timerText;
    private TextView statusText;
    private Button pauseButton;
    private Button resetButton;
    private Button finishButton;

    private CountDownTimer countDownTimer;
    private long millisLeft = SESSION_MILLIS;
    private boolean isRunning = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_timer);

        // Keep the screen on during the session
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        View rootLayout = findViewById(R.id.rootLayout);
        goalTitle = findViewById(R.id.goalTitle);
        timerText = findViewById(R.id.timerText);
        statusText = findViewById(R.id.statusText);
        pauseButton = findViewById(R.id.pauseButton);
        resetButton = findViewById(R.id.resetButton);
        finishButton = findViewById(R.id.finishButton);

        // 1. Show the goal typed on the home screen
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String goal = getIntent().getStringExtra(MainActivity.EXTRA_GOAL);
        if (goal == null || goal.isEmpty()) {
            goal = prefs.getString(KEY_GOAL, "");
        }
        goalTitle.setText(goal);

        // 2. Apply the color mode chosen on the home screen
        int mode = prefs.getInt(KEY_MODE, 0);
        if (mode < 0 || mode >= BACKGROUNDS.length) {
            mode = 0;
        }
        rootLayout.setBackgroundColor(Color.parseColor(BACKGROUNDS[mode]));
        styleButton(pauseButton, Color.parseColor(PRIMARIES[mode]));
        styleButton(resetButton, Color.parseColor(SECONDARY));
        styleButton(finishButton, Color.parseColor(ACCENT_PINK));

        // 3. Buttons
        pauseButton.setOnClickListener(v -> {
            if (isRunning) {
                pauseTimer();
            } else {
                startTimer();
            }
        });
        resetButton.setOnClickListener(v -> restartTimer());

        // Finish: stop the timer and go back to the home page
        finishButton.setOnClickListener(v -> {
            if (countDownTimer != null) {
                countDownTimer.cancel();
            }
            finish();
        });

        // 4. The timer starts automatically
        updateTimerText();
        startTimer();
    }

    private void startTimer() {
        countDownTimer = new CountDownTimer(millisLeft, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                millisLeft = millisUntilFinished;
                updateTimerText();
            }

            @Override
            public void onFinish() {
                millisLeft = 0;
                isRunning = false;
                updateTimerText();

                // 25 minutes done: open the 5-minute break screen
                Intent intent = new Intent(TimerActivity.this, BreakActivity.class);
                intent.putExtra(MainActivity.EXTRA_GOAL, goalTitle.getText().toString());
                startActivity(intent);
                finish();
            }
        }.start();

        isRunning = true;
        pauseButton.setText(R.string.btn_pause);
        statusText.setText(R.string.status_running);
    }

    private void pauseTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        isRunning = false;
        pauseButton.setText(R.string.btn_resume);
        statusText.setText(R.string.status_paused);
    }

    private void restartTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        millisLeft = SESSION_MILLIS;
        updateTimerText();
        startTimer();
    }

    private void updateTimerText() {
        long totalSeconds = (millisLeft + 999) / 1000;
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;
        timerText.setText(String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds));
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