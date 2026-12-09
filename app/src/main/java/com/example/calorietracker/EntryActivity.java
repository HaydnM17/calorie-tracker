//Haydn McIntyre
//PROG1415 Final Project - Calorie Tracker
//data entry screen, as drawn in the planning doc: Single item or Meal, a meal name box with saved meals,
//a food box with saved foods (type to search), quantity (1 by default), calories each, Add puts the food
//in the list below (X removes it), the total, and Cancel / Save. Also used to edit a meal or a single food.

package com.example.calorietracker;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.textfield.TextInputLayout;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EntryActivity extends AppCompatActivity {

    public static final String EXTRA_MEAL_ID = "mealId";
    public static final String EXTRA_ENTRY_ID = "entryId";

    private Helper helper;
    private String logDate;
    private long editMealId = 0;    //editing a meal
    private long editEntryId = 0;   //editing a single food
    private boolean mealMode = false;
    private boolean dirty = false;  //something changed, so Back asks before throwing it away
    private boolean loading = true; //ignore text changes while the screen is being filled in

    private ArrayList<FoodItem> foods = new ArrayList<>();

    private MaterialButtonToggleGroup toggleMode;
    private TextInputLayout tilMealName, tilFood, tilQty, tilCalories;
    private AutoCompleteTextView acMealName, acFood;
    private EditText etQty, etCalories;
    private LinearLayout layoutList;
    private TextView txtListHeading, txtListEmpty, txtEntryTotal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_entry);
        //ime() too, so the Save bar sits above the keyboard
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        helper = new Helper(this);
        logDate = getIntent().getStringExtra(MainActivity.EXTRA_DATE);
        if (logDate == null)
            logDate = LocalDate.now().toString();
        editMealId = getIntent().getLongExtra(EXTRA_MEAL_ID, 0);
        editEntryId = getIntent().getLongExtra(EXTRA_ENTRY_ID, 0);

        toggleMode = findViewById(R.id.toggleMode);
        tilMealName = findViewById(R.id.tilMealName);
        tilFood = findViewById(R.id.tilFood);
        tilQty = findViewById(R.id.tilQty);
        tilCalories = findViewById(R.id.tilCalories);
        acMealName = findViewById(R.id.acMealName);
        acFood = findViewById(R.id.acFood);
        etQty = findViewById(R.id.etQty);
        etCalories = findViewById(R.id.etCalories);
        layoutList = findViewById(R.id.layoutList);
        txtListHeading = findViewById(R.id.txtListHeading);
        txtListEmpty = findViewById(R.id.txtListEmpty);
        txtEntryTotal = findViewById(R.id.txtEntryTotal);
        TextView txtTitle = findViewById(R.id.txtEntryTitle);

        setUpDropdowns();

        //fill the screen: new entry, editing a meal, or editing one food
        String dayName = Util.friendlyDate(this, LocalDate.parse(logDate));
        if (editMealId > 0) {
            DayCard meal = helper.getMeal(editMealId);
            if (meal == null) { finish(); return; }
            mealMode = true;
            txtTitle.setText(getString(R.string.edit_title, meal.name));
            toggleMode.setVisibility(View.GONE);
            acMealName.setText(meal.name, false);
            foods.addAll(meal.foods);
        } else if (editEntryId > 0) {
            FoodItem f = helper.getEntry(editEntryId);
            if (f == null) { finish(); return; }
            txtTitle.setText(getString(R.string.edit_title, f.name));
            toggleMode.setVisibility(View.GONE);
            findViewById(R.id.btnAdd).setVisibility(View.GONE);
            findViewById(R.id.layoutListSection).setVisibility(View.GONE);
            acFood.setText(f.name, false);
            etQty.setText(Util.qty(f.quantity));
            etCalories.setText(String.valueOf(f.caloriesEach));
        } else {
            txtTitle.setText(getString(R.string.add_to_day, dayName));
            acMealName.setText(suggestMealName(), false);
        }

        //coming back from rotation: restore the list and mode (the text boxes restore themselves)
        if (savedInstanceState != null) {
            //the newer getSerializable needs Android 13, this app supports Android 8 and up
            @SuppressWarnings({"unchecked", "deprecation"})
            ArrayList<FoodItem> saved = (ArrayList<FoodItem>) savedInstanceState.getSerializable("foods");
            if (saved != null)
                foods = saved;
            mealMode = savedInstanceState.getBoolean("mealMode", mealMode);
            dirty = savedInstanceState.getBoolean("dirty", false);
        }
        toggleMode.check(mealMode ? R.id.btnModeMeal : R.id.btnModeSingle);
        toggleMode.addOnButtonCheckedListener((group, id, checked) -> {
            if (checked) {
                mealMode = id == R.id.btnModeMeal;
                updateMode();
            }
        });
        updateMode();
        drawList();

        findViewById(R.id.btnAdd).setOnClickListener(v -> addFromFields());
        findViewById(R.id.btnOther).setOnClickListener(v -> {
            //"Other": calories without naming the food
            acFood.setText(getString(R.string.other), false);
            etQty.setText("1");
            tilFood.setError(null);
            tilCalories.setError(null);
            etCalories.requestFocus();
        });
        findViewById(R.id.btnSave).setOnClickListener(v -> save());
        findViewById(R.id.btnCancel).setOnClickListener(v -> leave());
        findViewById(R.id.btnBack).setOnClickListener(v -> leave());
        //the phone's Back button/gesture asks too, instead of closing straight away
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                leave();
            }
        });

        //any typing marks the screen as changed, and clears the box's error
        watch(acMealName, tilMealName);
        watch(acFood, tilFood);
        watch(etQty, tilQty);
        watch(etCalories, tilCalories);
        loading = false;
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putSerializable("foods", foods);
        outState.putBoolean("mealMode", mealMode);
        outState.putBoolean("dirty", dirty);
    }

    private void watch(EditText et, TextInputLayout til) {
        et.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            public void onTextChanged(CharSequence s, int a, int b, int c) { }
            public void afterTextChanged(Editable s) {
                if (loading) return;
                dirty = true;
                til.setError(null);
                //typed a saved food's exact name: fill in its calories if the box is empty
                if (et == acFood && etCalories.getText().toString().trim().isEmpty()) {
                    int cal = helper.findSavedCalories(s.toString());
                    if (cal >= 0)
                        etCalories.setText(String.valueOf(cal));
                }
            }
        });
    }

    //region dropdowns
    private void setUpDropdowns() {
        //foods: every saved food, most eaten first
        acFood.setAdapter(new SavedOptionAdapter(this, helper.getSavedFoods()));
        acFood.setOnItemClickListener((parent, view, position, id) -> {
            SavedOption o = (SavedOption) parent.getItemAtPosition(position);
            etCalories.setText(String.valueOf(o.calories));
            etQty.requestFocus();
            etQty.selectAll();
        });
        //tapping the box (not just the arrow) opens the list too
        acFood.setOnClickListener(v -> acFood.showDropDown());

        //meals: saved meals (most logged first) plus any of the 5 session names that aren't saved yet
        List<SavedOption> mealOptions = new ArrayList<>();
        List<String> savedNames = new ArrayList<>();
        for (SavedOption o : helper.getSavedMeals()) {
            if (o.foodCount > 0) {
                mealOptions.add(o);
                savedNames.add(o.name.toLowerCase());
            }
        }
        for (String s : getResources().getStringArray(R.array.session_names))
            if (!savedNames.contains(s.toLowerCase()))
                mealOptions.add(new SavedOption(0, s, 0, 0, 0, true));
        acMealName.setAdapter(new SavedOptionAdapter(this, mealOptions));
        acMealName.setOnClickListener(v -> acMealName.showDropDown());
        acMealName.setOnItemClickListener((parent, view, position, id) -> {
            SavedOption o = (SavedOption) parent.getItemAtPosition(position);
            if (o.id > 0)
                useSavedMeal(o);
            acFood.requestFocus();
        });
    }

    //picking a saved meal adds its foods (asks first if the list already has foods)
    private void useSavedMeal(SavedOption meal) {
        List<FoodItem> mealFoods = helper.getSavedMealFoods(meal.id);
        if (mealFoods.isEmpty())
            return;
        if (foods.isEmpty()) {
            addFoods(mealFoods, meal.name);
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.saved_meal_title, meal.name))
                .setMessage(getString(R.string.saved_meal_msg, foodsCount(mealFoods.size())))
                .setPositiveButton(R.string.replace, (d, w) -> {
                    foods.clear();
                    addFoods(mealFoods, meal.name);
                })
                .setNeutralButton(R.string.add_them, (d, w) -> addFoods(mealFoods, meal.name))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void addFoods(List<FoodItem> newFoods, String mealName) {
        foods.addAll(newFoods);
        dirty = true;
        drawList();
        Toast.makeText(this, getString(R.string.loaded_meal, foodsCount(newFoods.size()), mealName), Toast.LENGTH_SHORT).show();
    }

    private String foodsCount(int n) {
        return getResources().getQuantityString(R.plurals.foods_count, n, n);
    }

    //suggests the first of the 5 sessions not logged yet today (Breakfast, then Snack 1...)
    private String suggestMealName() {
        List<String> used = new ArrayList<>();
        for (DayCard c : helper.getCards(logDate))
            if (c.isMeal)
                used.add(c.name.toLowerCase());
        for (String s : getResources().getStringArray(R.array.session_names))
            if (!used.contains(s.toLowerCase()))
                return s;
        return "";
    }
    //endregion

    //region the list
    private void updateMode() {
        tilMealName.setVisibility(mealMode ? View.VISIBLE : View.GONE);
        txtListHeading.setText(mealMode ? R.string.foods_in_meal : R.string.foods_to_add);
    }

    //reads the food boxes. Returns null (and shows the errors) if something's wrong
    private FoodItem readFields() {
        String name = acFood.getText().toString().trim();
        if (name.equalsIgnoreCase("other"))
            name = getString(R.string.other);
        double qty;
        try {
            qty = Double.parseDouble(etQty.getText().toString().trim());
        } catch (Exception e) {
            qty = -1;
        }
        int cal = MainActivity.parseInt(etCalories.getText().toString());
        if (cal < 0 && !name.isEmpty()) {
            cal = helper.findSavedCalories(name); //a saved food's calories if the box was left empty
            if (cal >= 0)
                etCalories.setText(String.valueOf(cal));
        }

        boolean ok = true;
        if (name.isEmpty()) {
            tilFood.setError(getString(R.string.err_food_name));
            ok = false;
        }
        if (qty <= 0 || qty > 1000) {
            tilQty.setError(getString(R.string.err_quantity));
            ok = false;
        }
        if (cal < 0 || cal > 10000) {
            tilCalories.setError(getString(R.string.err_calories));
            ok = false;
        }
        return ok ? new FoodItem(0, 0, name, cal, qty) : null;
    }

    private boolean fieldsHaveInput() {
        return !acFood.getText().toString().trim().isEmpty() || !etCalories.getText().toString().trim().isEmpty();
    }

    //Add: puts the food in the list and clears the boxes for the next one
    private boolean addFromFields() {
        FoodItem f = readFields();
        if (f == null)
            return false;
        foods.add(f);
        dirty = true;
        loading = true;
        acFood.setText("", false);
        etQty.setText("1");
        etCalories.setText("");
        loading = false;
        acFood.requestFocus();
        drawList();
        return true;
    }

    private void drawList() {
        layoutList.removeAllViews();
        LayoutInflater inflater = getLayoutInflater();
        int total = 0;
        for (FoodItem f : foods) {
            View row = inflater.inflate(R.layout.item_entry_food, layoutList, false);
            ((TextView) row.findViewById(R.id.txtItemName)).setText(f.name);
            ((TextView) row.findViewById(R.id.txtItemDetail)).setText(getString(R.string.qty_times_cal, Util.qty(f.quantity), Util.num(f.caloriesEach)));
            ((TextView) row.findViewById(R.id.txtItemTotal)).setText(getString(R.string.cal_value, Util.num(f.total())));
            Button remove = row.findViewById(R.id.btnItemRemove);
            remove.setContentDescription(getString(R.string.remove_desc, f.name));
            remove.setOnClickListener(v -> {
                foods.remove(f);
                dirty = true;
                drawList();
            });
            layoutList.addView(row);
            total += f.total();
        }
        txtListEmpty.setVisibility(foods.isEmpty() ? View.VISIBLE : View.GONE);
        txtEntryTotal.setVisibility(foods.isEmpty() ? View.GONE : View.VISIBLE);
        txtEntryTotal.setText(getString(R.string.entry_total, Util.num(total)));
    }
    //endregion

    //region save and leave
    private void save() {
        //editing one food: save straight from the boxes
        if (editEntryId > 0) {
            FoodItem f = readFields();
            if (f == null)
                return;
            f.entryId = editEntryId;
            helper.updateSingleFood(f);
            finish();
            return;
        }

        //a food typed in but not added yet is added for them, so nothing is lost
        if (fieldsHaveInput() && !addFromFields())
            return;
        if (foods.isEmpty()) {
            tilFood.setError(getString(R.string.err_no_foods));
            acFood.requestFocus();
            return;
        }

        if (mealMode) {
            String mealName = acMealName.getText().toString().trim();
            if (mealName.isEmpty()) {
                tilMealName.setError(getString(R.string.err_meal_name));
                acMealName.requestFocus();
                return;
            }
            if (editMealId > 0)
                helper.updateMeal(editMealId, mealName, foods);
            else
                helper.addMeal(logDate, mealName, foods);
        } else {
            helper.addSingleFoods(logDate, foods);
        }
        finish(); //Save saves and closes, the main screen refreshes in onResume
    }

    //Back, the back arrow and Cancel all come here: ask before throwing away changes
    private void leave() {
        if (!dirty) {
            finish();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.discard_title)
                .setMessage(R.string.discard_msg)
                .setPositiveButton(R.string.discard, (d, w) -> finish())
                .setNegativeButton(R.string.keep_editing, null)
                .show();
    }
    //endregion
}
