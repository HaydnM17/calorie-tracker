//Haydn McIntyre
//PROG1415 Final Project - Calorie Tracker
//History: every day that has food logged, newest first, with its total out of the goal.
//Tapping a day (or picking any date with the calendar button) sends it back to the main screen.

package com.example.calorietracker;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.time.LocalDate;
import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_history);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        //any date, even one with nothing logged
        findViewById(R.id.btnPickDay).setOnClickListener(v -> {
            LocalDate today = LocalDate.now();
            new DatePickerDialog(this, (view, y, m, d) -> openDay(LocalDate.of(y, m + 1, d).toString()),
                    today.getYear(), today.getMonthValue() - 1, today.getDayOfMonth()).show();
        });

        RecyclerView recycler = findViewById(R.id.recyclerHistory);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        HistoryAdapter adapter = new HistoryAdapter(day -> openDay(day.logDate));
        recycler.setAdapter(adapter);

        List<HistoryDay> days = new Helper(this).getHistory();
        adapter.setDays(days);
        findViewById(R.id.txtHistoryEmpty).setVisibility(days.isEmpty() ? View.VISIBLE : View.GONE);
    }

    //send the day back to MainActivity (Activity Result API)
    private void openDay(String logDate) {
        Intent result = new Intent();
        result.putExtra(MainActivity.EXTRA_DATE, logDate);
        setResult(RESULT_OK, result);
        finish();
    }
}
