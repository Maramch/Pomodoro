package com.example.pomodoro;

import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {

    // Key used to pass the goal to the next screen (Pomodoro Timer)
    public static final String EXTRA_GOAL = "extra_goal";

    private static final String PREFS_NAME = "focus_club_prefs";
    private static final String KEY_GOAL = "current_goal";
    private static final String KEY_MODE = "current_mode";

    // Color themes: name, background, main color, chip color
    private static final String[] MODE_NAMES = {
            "STUDY MODE", "PINK MODE", "MINT MODE", "SUNNY MODE"
    };
    private static final String[] BACKGROUNDS = {
            "#F5EEFF", "#FFEFF6", "#EAF9F1", "#FFF8DF"
    };
    private static final String[] PRIMARIES = {
            "#B69AE8", "#F6B6D2", "#8FD3B0", "#F2C95C"
    };
    private static final String[] CHIPS = {
            "#FFE59A", "#FFE59A", "#FFE59A", "#F6B6D2"
    };
    private static final String TEXT_DARK = "#29213B";

    private View rootLayout;
    private EditText goalInput;
    private Button startButton;
    private TextView studyModeChip;
    private int currentMode = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        rootLayout = findViewById(R.id.rootLayout);
        goalInput = findViewById(R.id.goalInput);
        startButton = findViewById(R.id.startButton);
        studyModeChip = findViewById(R.id.studyModeChip);

        // Restore the last chosen mode
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        currentMode = prefs.getInt(KEY_MODE, 0);
        applyMode(currentMode);

        // Click on the chip = next color mode
        studyModeChip.setOnClickListener(v -> {
            currentMode = (currentMode + 1) % MODE_NAMES.length;
            applyMode(currentMode);
            getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit().putInt(KEY_MODE, currentMode).apply();
        });

        startButton.setOnClickListener(v -> startSession());

        // Pressing "Done" on the keyboard does the same as the button
        goalInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                startSession();
                return true;
            }
            return false;
        });
    }

    // Applies one color theme to the whole screen
    private void applyMode(int index) {
        int background = Color.parseColor(BACKGROUNDS[index]);
        int primary = Color.parseColor(PRIMARIES[index]);
        int chipColor = Color.parseColor(CHIPS[index]);
        int dark = Color.parseColor(TEXT_DARK);

        // Screen background
        rootLayout.setBackgroundColor(background);

        // Chip (text + rounded background)
        studyModeChip.setText(MODE_NAMES[index]);
        GradientDrawable chip = new GradientDrawable();
        chip.setColor(chipColor);
        chip.setCornerRadius(dp(50));
        chip.setStroke(dp(1), dark);
        studyModeChip.setBackground(chip);

        // Main button (rounded, outline, ripple)
        GradientDrawable buttonShape = new GradientDrawable();
        buttonShape.setColor(primary);
        buttonShape.setCornerRadius(dp(32));
        buttonShape.setStroke(dp(2), dark);
        startButton.setBackground(new RippleDrawable(
                ColorStateList.valueOf(Color.parseColor("#55FFFFFF")), buttonShape, null));

        // Input field (border uses the main color, darker when focused)
        GradientDrawable normal = new GradientDrawable();
        normal.setColor(Color.WHITE);
        normal.setCornerRadius(dp(20));
        normal.setStroke(dp(2), primary);

        GradientDrawable focused = new GradientDrawable();
        focused.setColor(Color.WHITE);
        focused.setCornerRadius(dp(20));
        focused.setStroke(dp(3), dark);

        StateListDrawable inputBackground = new StateListDrawable();
        inputBackground.addState(new int[]{android.R.attr.state_focused}, focused);
        inputBackground.addState(new int[]{}, normal);
        goalInput.setBackground(inputBackground);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void startSession() {
        String goal = goalInput.getText().toString().trim();

        // 1. Validate
        if (goal.isEmpty()) {
            Toast.makeText(this, R.string.error_empty_goal, Toast.LENGTH_SHORT).show();
            shake(goalInput);
            goalInput.requestFocus();
            return;
        }

        // 2. Save the goal
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_GOAL, goal).apply();

        // 3. Navigate to the Pomodoro Timer screen (to do later)
        // Intent intent = new Intent(this, TimerActivity.class);
        // intent.putExtra(EXTRA_GOAL, goal);
        // startActivity(intent);

        // 3. Open the Pomodoro Timer screen
        Intent intent = new Intent(this, TimerActivity.class);
        intent.putExtra(EXTRA_GOAL, goal);
        startActivity(intent);
    }

    // Small playful "no no" animation when the input is empty
    private void shake(EditText view) {
        ObjectAnimator.ofFloat(view, "translationX", 0f, 20f, -20f, 14f, -14f, 6f, -6f, 0f)
                .setDuration(450)
                .start();
    }
}