//Haydn McIntyre
//PROG1415 Final Project - Calorie Tracker
//splash screen: the logo and app name for 3 seconds, then the loading screen

package com.example.calorietracker;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DELAY = 3000; //3 seconds (rubric: 3 to 5)
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable goNext = () -> {
        startActivity(new Intent(this, LoadingActivity.class));
        finish(); //so Back from the next screen doesn't come back here
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_splash);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        //white status bar icons on the green background
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).setAppearanceLightStatusBars(false);

        handler.postDelayed(goNext, SPLASH_DELAY);
    }

    //if the user leaves during the splash, don't open the next screen behind their back
    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(goNext);
    }
}
