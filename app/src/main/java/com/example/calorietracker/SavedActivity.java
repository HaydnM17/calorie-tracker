//Haydn McIntyre
//PROG1415 Final Project - Calorie Tracker
//Saved Foods and Meals: everything the dropdowns offer, most used first. Search to find one,
//change a saved food's calories, or delete foods and meals you don't want in the dropdowns.

package com.example.calorietracker;

import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SavedActivity extends AppCompatActivity implements SavedAdapter.SavedListener {

    private Helper helper;
    private SavedAdapter adapter;
    private MaterialButtonToggleGroup toggle;
    private EditText etSearch;
    private TextView txtEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_saved);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        helper = new Helper(this);
        toggle = findViewById(R.id.toggleSaved);
        etSearch = findViewById(R.id.etSearch);
        txtEmpty = findViewById(R.id.txtSavedEmpty);

        RecyclerView recycler = findViewById(R.id.recyclerSaved);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SavedAdapter(this);
        recycler.setAdapter(adapter);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        toggle.addOnButtonCheckedListener((group, id, checked) -> {
            if (checked)
                refresh();
        });
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                refresh();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    //runs after a rotation has put back the tab and the search text
    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private boolean showingMeals() {
        return toggle.getCheckedButtonId() == R.id.btnTabMeals;
    }

    private void refresh() {
        boolean meals = showingMeals();
        List<SavedOption> all = meals ? helper.getSavedMeals() : helper.getSavedFoods();

        //search anywhere in the name, keeping the most-used order
        String q = etSearch.getText().toString().trim().toLowerCase(Locale.CANADA);
        List<SavedOption> shown = new ArrayList<>();
        for (SavedOption o : all)
            if (q.isEmpty() || o.name.toLowerCase(Locale.CANADA).contains(q))
                shown.add(o);
        adapter.setOptions(shown);

        if (all.isEmpty())
            txtEmpty.setText(meals ? R.string.saved_empty_meals : R.string.saved_empty_foods);
        else
            txtEmpty.setText(getString(R.string.saved_no_match, etSearch.getText().toString().trim()));
        txtEmpty.setVisibility(shown.isEmpty() ? View.VISIBLE : View.GONE);
    }

    //change a saved food's calories (used the next time it's picked from the dropdown)
    @Override
    public void onEdit(SavedOption option) {
        View view = getLayoutInflater().inflate(R.layout.dialog_number, null);
        TextInputLayout til = view.findViewById(R.id.tilNumber);
        EditText et = view.findViewById(R.id.etNumber);
        til.setHint(R.string.calories_each);
        et.setInputType(InputType.TYPE_CLASS_NUMBER);
        et.setText(String.valueOf(option.calories));
        et.selectAll();

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(getString(R.string.edit_saved_food_title, option.name))
                .setView(view)
                .setPositiveButton(R.string.save, null) //set below so a bad number doesn't close it
                .setNegativeButton(R.string.cancel, null)
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            int cal = MainActivity.parseInt(et.getText().toString());
            if (cal < 0 || cal > 10000) {
                til.setError(getString(R.string.err_calories));
                return;
            }
            helper.updateSavedFoodCalories(option.id, cal);
            dialog.dismiss();
            refresh();
        }));
        dialog.show();
        et.requestFocus();
    }

    @Override
    public void onDelete(SavedOption option) {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.delete_saved_title, option.name))
                .setMessage(option.isMeal ? R.string.delete_saved_meal_msg : R.string.delete_saved_food_msg)
                .setPositiveButton(R.string.delete, (d, w) -> {
                    if (option.isMeal)
                        helper.deleteSavedMeal(option.id);
                    else
                        helper.deleteSavedFood(option.id);
                    refresh();
                    Toast.makeText(this, getString(R.string.deleted, option.name), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
