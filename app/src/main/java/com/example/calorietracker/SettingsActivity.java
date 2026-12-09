//Haydn McIntyre
//PROG1415 Final Project - Calorie Tracker
//Settings: the default daily goal and meals per day, managing saved foods and meals,
//reading the privacy policy again, and withdrawing consent.

package com.example.calorietracker;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputLayout;

public class SettingsActivity extends AppCompatActivity {

    private Helper helper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_settings);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        helper = new Helper(this);

        TextInputLayout tilGoal = findViewById(R.id.tilGoal);
        TextInputLayout tilSessions = findViewById(R.id.tilSessions);
        EditText etGoal = findViewById(R.id.etGoal);
        EditText etSessions = findViewById(R.id.etSessions);

        //fill the boxes from the Settings table (a rotation keeps what was typed)
        if (savedInstanceState == null) {
            AppSettings s = helper.getSettings();
            etGoal.setText(String.valueOf(s.defaultGoal));
            etSessions.setText(String.valueOf(s.sessionsPerDay));
        }

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        findViewById(R.id.btnSaveSettings).setOnClickListener(v -> {
            int goal = MainActivity.parseInt(etGoal.getText().toString());
            int sessions = MainActivity.parseInt(etSessions.getText().toString());
            boolean ok = true;
            if (goal < 500 || goal > 10000) {
                tilGoal.setError(getString(R.string.goal_invalid));
                ok = false;
            } else
                tilGoal.setError(null);
            if (sessions < 1 || sessions > 10) {
                tilSessions.setError(getString(R.string.sessions_invalid));
                ok = false;
            } else
                tilSessions.setError(null);
            if (!ok)
                return;
            helper.saveGoalSettings(goal, sessions);
            Toast.makeText(this, R.string.settings_saved, Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btnManageSaved).setOnClickListener(v ->
                startActivity(new Intent(this, SavedActivity.class)));

        findViewById(R.id.btnReadPolicy).setOnClickListener(v -> {
            Intent i = new Intent(this, PrivacyActivity.class);
            i.putExtra(PrivacyActivity.EXTRA_VIEW_ONLY, true);
            startActivity(i);
        });

        //withdrawing clears the saved agreement and starts the app over, so the policy is asked for again
        findViewById(R.id.btnWithdraw).setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle(R.string.withdraw_title)
                .setMessage(R.string.withdraw_msg)
                .setPositiveButton(R.string.withdraw, (d, w) -> {
                    helper.setPrivacyAccepted(false);
                    Intent i = new Intent(this, SplashActivity.class);
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(i);
                })
                .setNegativeButton(R.string.cancel, null)
                .show());

        AppSettings s = helper.getSettings();
        TextView txtAccepted = findViewById(R.id.txtSettingsAccepted);
        if (s.acceptedOn != null)
            txtAccepted.setText(getString(R.string.privacy_accepted_on, Util.niceDateTime(s.acceptedOn)));
    }
}
