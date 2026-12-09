//Haydn McIntyre
//PROG1415 Final Project - Calorie Tracker
//loading screen: a background thread opens the database and reads the settings while the bar fills
//(about 3.5 seconds), then goes to the privacy screen the first time, or straight to the main screen

package com.example.calorietracker;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.progressindicator.LinearProgressIndicator;

public class LoadingActivity extends AppCompatActivity {

    private LinearProgressIndicator progress;
    private TextView txtStep;
    private Thread loader;
    private volatile boolean stopped = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_loading);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).setAppearanceLightStatusBars(false);

        progress = findViewById(R.id.progressLoading);
        txtStep = findViewById(R.id.txtLoadingStep);

        //database work is done off the main UI thread so the screen never freezes
        loader = new Thread(() -> {
            Helper helper = new Helper(this);

            step(R.string.loading_db, 10);
            helper.getWritableDatabase(); //creates the tables the first time
            pause(1000);

            step(R.string.loading_foods, 40);
            helper.getSavedFoods();
            helper.getSavedMeals();
            pause(1000);

            step(R.string.loading_day, 70);
            AppSettings settings = helper.getSettings();
            pause(1000);

            step(R.string.loading_done, 100);
            pause(500);
            helper.close();

            if (stopped)
                return;
            //first run (or consent withdrawn): privacy screen. Otherwise the main screen
            Class<?> next = settings.privacyAccepted ? MainActivity.class : PrivacyActivity.class;
            runOnUiThread(() -> {
                startActivity(new Intent(this, next));
                finish();
            });
        });
        loader.start();
    }

    //UI changes have to happen on the main thread
    private void step(int textId, int percent) {
        runOnUiThread(() -> {
            txtStep.setText(textId);
            progress.setProgressCompat(percent, true);
        });
    }

    private void pause(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ignored) {
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopped = true;
    }
}
