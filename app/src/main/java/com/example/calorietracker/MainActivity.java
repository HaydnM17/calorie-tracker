//Haydn McIntyre
//PROG1415 Final Project - Calorie Tracker
//main screen: one day. Arrows and a date picker pick the day, the summary shows the total out of the goal,
//and each meal or single food is a card with Edit, Copy and Delete. Add opens the entry screen.

package com.example.calorietracker;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputLayout;

import java.time.LocalDate;
import java.util.List;

public class MainActivity extends AppCompatActivity implements CardAdapter.CardListener {

    public static final String EXTRA_DATE = "date";

    private Helper helper;
    private LocalDate currentDate;
    private CardAdapter adapter;

    private Button btnDate, btnToday, btnChangeGoal;
    private TextView txtDayTotal, txtLeft, txtSessionTarget, txtEmpty;
    private LinearProgressIndicator progressDay;

    //History returns the date that was tapped (Activity Result API)
    private final ActivityResultLauncher<Intent> historyLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String date = result.getData().getStringExtra(EXTRA_DATE);
                    if (date != null)
                        showDate(LocalDate.parse(date));
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        helper = new Helper(this);

        btnDate = findViewById(R.id.btnDate);
        btnToday = findViewById(R.id.btnToday);
        btnChangeGoal = findViewById(R.id.btnChangeGoal);
        txtDayTotal = findViewById(R.id.txtDayTotal);
        txtLeft = findViewById(R.id.txtLeft);
        txtSessionTarget = findViewById(R.id.txtSessionTarget);
        txtEmpty = findViewById(R.id.txtEmpty);
        progressDay = findViewById(R.id.progressDay);

        RecyclerView recycler = findViewById(R.id.recyclerCards);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CardAdapter(this);
        recycler.setAdapter(adapter);

        //continue where the user left off: the day being viewed before rotation,
        //or the last day viewed before the app was closed, or today
        String start = null;
        if (savedInstanceState != null)
            start = savedInstanceState.getString(EXTRA_DATE);
        if (start == null)
            start = helper.getSettings().lastViewedDate;
        currentDate = start == null ? LocalDate.now() : LocalDate.parse(start);

        findViewById(R.id.btnPrevDay).setOnClickListener(v -> showDate(currentDate.minusDays(1)));
        findViewById(R.id.btnNextDay).setOnClickListener(v -> showDate(currentDate.plusDays(1)));
        btnToday.setOnClickListener(v -> showDate(LocalDate.now()));
        btnDate.setOnClickListener(v -> pickDate(currentDate, this::showDate));
        btnChangeGoal.setOnClickListener(v -> showGoalDialog());

        findViewById(R.id.btnHistory).setOnClickListener(v ->
                historyLauncher.launch(new Intent(this, HistoryActivity.class)));
        findViewById(R.id.btnSettings).setOnClickListener(v ->
                startActivity(new Intent(this, SettingsActivity.class)));

        ExtendedFloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setOnClickListener(v -> {
            Intent i = new Intent(this, EntryActivity.class);
            i.putExtra(EXTRA_DATE, currentDate.toString());
            startActivity(i);
        });
    }

    //refresh every time the screen comes back (after adding, editing or changing settings)
    @Override
    protected void onResume() {
        super.onResume();
        showDate(currentDate);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(EXTRA_DATE, currentDate.toString());
    }

    //switch to a day, remember it in the Settings table, and redraw
    private void showDate(LocalDate date) {
        currentDate = date;
        helper.setLastViewedDate(date.toString());
        refresh();
    }

    private void refresh() {
        String key = currentDate.toString();
        AppSettings settings = helper.getSettings();
        int goal = helper.getGoal(key);
        List<DayCard> cards = helper.getCards(key);
        int total = 0;
        for (DayCard c : cards)
            total += c.total();
        int sessionTarget = Math.round(goal / (float) settings.sessionsPerDay);

        //date button: "Today · Mon, Dec 7" or "Wed, Dec 2, 2026"
        String friendly = Util.friendlyDate(this, currentDate);
        boolean isNamed = !friendly.equals(Util.longDate(currentDate));
        btnDate.setText(isNamed ? friendly + " · " + Util.shortDate(currentDate) : friendly);
        btnDate.setContentDescription(getString(R.string.pick_date) + ". " + Util.longDate(currentDate));
        btnToday.setVisibility(currentDate.equals(LocalDate.now()) ? View.GONE : View.VISIBLE);

        //total out of the goal, a bar, and what's left (or over, in words and with an icon)
        txtDayTotal.setText(getString(R.string.total_of_goal, Util.num(total), Util.num(goal)));
        progressDay.setProgressCompat(goal == 0 ? 0 : Math.min(100, total * 100 / goal), true);
        int colour;
        if (total < goal) {
            txtLeft.setText(getString(R.string.cal_left, Util.num(goal - total)));
            colour = getColor(R.color.good_green);
            txtLeft.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, 0, 0);
        } else if (total == goal) {
            txtLeft.setText(R.string.goal_reached);
            colour = getColor(R.color.good_green);
            txtLeft.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, 0, 0);
        } else {
            txtLeft.setText(getString(R.string.cal_over, Util.num(total - goal)));
            colour = getColor(R.color.over_red);
            txtLeft.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_warning, 0, 0, 0);
        }
        txtLeft.setTextColor(colour);
        txtLeft.setCompoundDrawableTintList(ColorStateList.valueOf(colour));
        progressDay.setIndicatorColor(colour);
        txtSessionTarget.setText(getString(R.string.session_target, Util.num(sessionTarget), settings.sessionsPerDay));

        adapter.setCards(cards, sessionTarget);
        txtEmpty.setVisibility(cards.isEmpty() ? View.VISIBLE : View.GONE);
    }

    //the date picker, used to pick the day to view and the day to copy to
    private interface DatePicked {
        void picked(LocalDate date);
    }

    private void pickDate(LocalDate start, DatePicked onPicked) {
        //DatePickerDialog months are 0-11, LocalDate months are 1-12
        new DatePickerDialog(this, (view, y, m, d) -> onPicked.picked(LocalDate.of(y, m + 1, d)),
                start.getYear(), start.getMonthValue() - 1, start.getDayOfMonth()).show();
    }

    //custom AlertDialog with a number box to change just this day's goal
    private void showGoalDialog() {
        View view = getLayoutInflater().inflate(R.layout.dialog_number, null);
        TextInputLayout til = view.findViewById(R.id.tilNumber);
        EditText et = view.findViewById(R.id.etNumber);
        til.setHint(R.string.goal_dialog_hint);
        et.setInputType(InputType.TYPE_CLASS_NUMBER);
        et.setText(String.valueOf(helper.getGoal(currentDate.toString())));
        et.selectAll();

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(getString(R.string.goal_dialog_title, Util.friendlyDate(this, currentDate)))
                .setView(view)
                .setPositiveButton(R.string.save, null) //set below so a bad number doesn't close it
                .setNegativeButton(R.string.cancel, null)
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            int goal = parseInt(et.getText().toString());
            if (goal < 500 || goal > 10000) {
                til.setError(getString(R.string.goal_invalid));
                return;
            }
            helper.setDayGoal(currentDate.toString(), goal);
            dialog.dismiss();
            refresh();
        }));
        dialog.show();
        et.requestFocus();
    }

    static int parseInt(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return -1;
        }
    }

    //card buttons (CardAdapter.CardListener)
    @Override
    public void onEdit(DayCard card) {
        Intent i = new Intent(this, EntryActivity.class);
        i.putExtra(EXTRA_DATE, currentDate.toString());
        i.putExtra(card.isMeal ? EntryActivity.EXTRA_MEAL_ID : EntryActivity.EXTRA_ENTRY_ID, card.id);
        startActivity(i);
    }

    @Override
    public void onCopy(DayCard card) {
        //pick the day to copy to (the picker starts on the next day)
        pickDate(currentDate.plusDays(1), date -> {
            if (card.isMeal)
                helper.copyMeal(card.id, date.toString());
            else
                helper.copyEntry(card.id, date.toString());
            refresh();
            Toast.makeText(this, getString(R.string.copied, card.name, Util.friendlyDate(this, date)), Toast.LENGTH_LONG).show();
        });
    }

    @Override
    public void onDelete(DayCard card) {
        String day = Util.friendlyDate(this, currentDate);
        String msg = card.isMeal ? getString(R.string.delete_meal_msg,
                getResources().getQuantityString(R.plurals.foods_count, card.foods.size(), card.foods.size()), day)
                : getString(R.string.delete_food_msg, day);
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.delete_meal_title, card.name))
                .setMessage(msg)
                .setPositiveButton(R.string.delete, (d, w) -> {
                    if (card.isMeal)
                        helper.deleteMeal(card.id);
                    else
                        helper.deleteEntry(card.id);
                    refresh();
                    Toast.makeText(this, getString(R.string.deleted, card.name), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
