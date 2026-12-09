//Haydn McIntyre
//PROG1415 Final Project - Calorie Tracker
//Helper creates the SQLite database from the planning doc's data model and does every read and write.
//Tables: Day, Meal, FoodEntry, SavedFood, SavedMeal, SavedMealItem, Settings

package com.example.calorietracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class Helper extends SQLiteOpenHelper {

    private static final String DB_NAME = "CalorieTracker.db";
    private static final int DB_VERSION = 1;

    //region table SQL (same tables, fields and relationships as the data model)
    //LogDate is unique: one Day per date
    private static final String CREATE_DAY = "CREATE TABLE Day (" +
            "DayID INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "LogDate TEXT NOT NULL UNIQUE, " +
            "CalorieGoal INTEGER NOT NULL)";
    //one Day has many Meals
    private static final String CREATE_MEAL = "CREATE TABLE Meal (" +
            "MealID INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "DayID INTEGER NOT NULL REFERENCES Day(DayID) ON DELETE CASCADE, " +
            "MealName TEXT NOT NULL, " +
            "TimeAdded TEXT NOT NULL)";
    //foods the user has entered before, so they can be picked from a dropdown.
    //COLLATE NOCASE means "egg" and "Egg" count as the same name
    private static final String CREATE_SAVED_FOOD = "CREATE TABLE SavedFood (" +
            "FoodID INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "FoodName TEXT NOT NULL UNIQUE COLLATE NOCASE, " +
            "CaloriesEach INTEGER NOT NULL)";
    //one row per food eaten. MealID is optional (a single food has none), FoodID is optional (not every food is saved)
    private static final String CREATE_FOOD_ENTRY = "CREATE TABLE FoodEntry (" +
            "EntryID INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "MealID INTEGER REFERENCES Meal(MealID) ON DELETE CASCADE, " +
            "DayID INTEGER NOT NULL REFERENCES Day(DayID) ON DELETE CASCADE, " +
            "FoodID INTEGER REFERENCES SavedFood(FoodID) ON DELETE SET NULL, " +
            "FoodName TEXT NOT NULL, " +
            "CaloriesEach INTEGER NOT NULL, " +
            "Quantity REAL NOT NULL)";
    //meals saved by name so a whole meal can be added in one step
    private static final String CREATE_SAVED_MEAL = "CREATE TABLE SavedMeal (" +
            "SavedMealID INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "MealName TEXT NOT NULL UNIQUE COLLATE NOCASE)";
    //the foods in a saved meal and how many of each, links SavedMeal to SavedFood
    private static final String CREATE_SAVED_MEAL_ITEM = "CREATE TABLE SavedMealItem (" +
            "ItemID INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "SavedMealID INTEGER NOT NULL REFERENCES SavedMeal(SavedMealID) ON DELETE CASCADE, " +
            "FoodID INTEGER NOT NULL REFERENCES SavedFood(FoodID) ON DELETE CASCADE, " +
            "Quantity REAL NOT NULL)";
    //one row, not linked to the other tables.
    //PrivacyAccepted, AcceptedOn and LastViewedDate were added to the data model for the privacy policy
    //(and so the app reopens on the last day viewed)
    private static final String CREATE_SETTINGS = "CREATE TABLE Settings (" +
            "SettingID INTEGER PRIMARY KEY, " +
            "DefaultGoal INTEGER NOT NULL, " +
            "SessionsPerDay INTEGER NOT NULL, " +
            "PrivacyAccepted INTEGER NOT NULL DEFAULT 0, " +
            "AcceptedOn TEXT, " +
            "LastViewedDate TEXT)";
    //endregion

    public Helper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    //SQLite leaves foreign keys off unless asked, this turns them on so the CASCADE rules work
    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_DAY);
        db.execSQL(CREATE_MEAL);
        db.execSQL(CREATE_SAVED_FOOD);
        db.execSQL(CREATE_FOOD_ENTRY);
        db.execSQL(CREATE_SAVED_MEAL);
        db.execSQL(CREATE_SAVED_MEAL_ITEM);
        db.execSQL(CREATE_SETTINGS);
        //the one Settings row: 2,000 a day over 5 meals and snacks
        ContentValues cv = new ContentValues();
        cv.put("SettingID", 1);
        cv.put("DefaultGoal", 2000);
        cv.put("SessionsPerDay", 5);
        cv.put("PrivacyAccepted", 0);
        db.insert("Settings", null, cv);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        //version 1 is the only version so far
    }

    //the date and time right now, for Meal.TimeAdded and Settings.AcceptedOn
    private static String now() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    //region Settings
    public AppSettings getSettings() {
        AppSettings s = new AppSettings();
        s.defaultGoal = 2000;
        s.sessionsPerDay = 5;
        Cursor c = getReadableDatabase().rawQuery("SELECT DefaultGoal, SessionsPerDay, PrivacyAccepted, " +
                "AcceptedOn, LastViewedDate FROM Settings WHERE SettingID = 1", null);
        if (c.moveToFirst()) {
            s.defaultGoal = c.getInt(0);
            s.sessionsPerDay = c.getInt(1);
            s.privacyAccepted = c.getInt(2) == 1;
            s.acceptedOn = c.getString(3);      //null if never accepted
            s.lastViewedDate = c.getString(4);  //null the first time
        }
        c.close();
        return s;
    }

    public void saveGoalSettings(int defaultGoal, int sessionsPerDay) {
        ContentValues cv = new ContentValues();
        cv.put("DefaultGoal", defaultGoal);
        cv.put("SessionsPerDay", sessionsPerDay);
        getWritableDatabase().update("Settings", cv, "SettingID = 1", null);
    }

    //records the user's choice so the privacy screen isn't shown again
    public void setPrivacyAccepted(boolean accepted) {
        ContentValues cv = new ContentValues();
        cv.put("PrivacyAccepted", accepted ? 1 : 0);
        if (accepted)
            cv.put("AcceptedOn", now());
        else
            cv.putNull("AcceptedOn");
        getWritableDatabase().update("Settings", cv, "SettingID = 1", null);
    }

    public void setLastViewedDate(String logDate) {
        ContentValues cv = new ContentValues();
        cv.put("LastViewedDate", logDate);
        getWritableDatabase().update("Settings", cv, "SettingID = 1", null);
    }
    //endregion

    //region Day
    //the DayID for a date, or -1 if that day has no row yet
    private long findDayId(String logDate) {
        long id = -1;
        Cursor c = getReadableDatabase().rawQuery("SELECT DayID FROM Day WHERE LogDate = ?", new String[]{logDate});
        if (c.moveToFirst())
            id = c.getLong(0);
        c.close();
        return id;
    }

    //a Day row is only made once something is added, so browsing dates doesn't fill History with empty days
    private long getOrCreateDay(String logDate) {
        long id = findDayId(logDate);
        if (id != -1)
            return id;
        ContentValues cv = new ContentValues();
        cv.put("LogDate", logDate);
        cv.put("CalorieGoal", getSettings().defaultGoal);
        return getWritableDatabase().insert("Day", null, cv);
    }

    //the day's own goal, or the default goal if the day has no row yet
    public int getGoal(String logDate) {
        int goal = getSettings().defaultGoal;
        Cursor c = getReadableDatabase().rawQuery("SELECT CalorieGoal FROM Day WHERE LogDate = ?", new String[]{logDate});
        if (c.moveToFirst())
            goal = c.getInt(0);
        c.close();
        return goal;
    }

    public void setDayGoal(String logDate, int goal) {
        long dayId = getOrCreateDay(logDate);
        ContentValues cv = new ContentValues();
        cv.put("CalorieGoal", goal);
        getWritableDatabase().update("Day", cv, "DayID = ?", new String[]{String.valueOf(dayId)});
    }
    //endregion

    //region reading a day
    //reads one FoodEntry row. The columns must be EntryID, FoodID, FoodName, CaloriesEach, Quantity
    private FoodItem readFood(Cursor c) {
        long foodId = c.isNull(1) ? 0 : c.getLong(1); //0 means not linked to a saved food
        return new FoodItem(c.getLong(0), foodId, c.getString(2), c.getInt(3), c.getDouble(4));
    }

    //every meal and single food for one date, in the order they were added (by EntryID)
    public List<DayCard> getCards(String logDate) {
        List<DayCard> cards = new ArrayList<>();
        long dayId = findDayId(logDate);
        if (dayId == -1)
            return cards;
        String[] args = {String.valueOf(dayId)};
        SQLiteDatabase db = getReadableDatabase();

        //meal names for this day: MealID -> MealName
        HashMap<Long, String> mealNames = new HashMap<>();
        Cursor c = db.rawQuery("SELECT MealID, MealName FROM Meal WHERE DayID = ?", args);
        while (c.moveToNext())
            mealNames.put(c.getLong(0), c.getString(1));
        c.close();

        //each food goes on its meal's card, or on its own card if MealID is null
        HashMap<Long, DayCard> mealCards = new HashMap<>();
        c = db.rawQuery("SELECT EntryID, FoodID, FoodName, CaloriesEach, Quantity, MealID " +
                "FROM FoodEntry WHERE DayID = ? ORDER BY EntryID", args);
        while (c.moveToNext()) {
            FoodItem f = readFood(c);
            if (c.isNull(5)) {
                DayCard single = new DayCard(false, f.entryId, f.name);
                single.foods.add(f);
                cards.add(single);
            } else {
                long mealId = c.getLong(5);
                DayCard meal = mealCards.get(mealId);
                if (meal == null) {
                    //first food of this meal: make its card here, so it sits where the meal was added
                    meal = new DayCard(true, mealId, mealNames.get(mealId));
                    mealCards.put(mealId, meal);
                    cards.add(meal);
                }
                meal.foods.add(f);
            }
        }
        c.close();
        return cards;
    }

    //one meal and its foods, for the edit screen
    public DayCard getMeal(long mealId) {
        String[] args = {String.valueOf(mealId)};
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT MealName FROM Meal WHERE MealID = ?", args);
        DayCard card = null;
        if (c.moveToFirst())
            card = new DayCard(true, mealId, c.getString(0));
        c.close();
        if (card == null)
            return null;

        c = db.rawQuery("SELECT EntryID, FoodID, FoodName, CaloriesEach, Quantity FROM FoodEntry " +
                "WHERE MealID = ? ORDER BY EntryID", args);
        while (c.moveToNext())
            card.foods.add(readFood(c));
        c.close();
        return card;
    }

    //one single food, for the edit screen
    public FoodItem getEntry(long entryId) {
        Cursor c = getReadableDatabase().rawQuery("SELECT EntryID, FoodID, FoodName, CaloriesEach, Quantity " +
                "FROM FoodEntry WHERE EntryID = ?", new String[]{String.valueOf(entryId)});
        FoodItem f = null;
        if (c.moveToFirst())
            f = readFood(c);
        c.close();
        return f;
    }

    //past days with at least one food, newest first, with their totals and how many foods
    public List<HistoryDay> getHistory() {
        List<HistoryDay> days = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT d.LogDate, d.CalorieGoal, SUM(fe.CaloriesEach * fe.Quantity), COUNT(fe.EntryID) " +
                "FROM Day d JOIN FoodEntry fe ON fe.DayID = d.DayID " +
                "GROUP BY d.DayID ORDER BY d.LogDate DESC", null);
        while (c.moveToNext())
            days.add(new HistoryDay(c.getString(0), c.getInt(1), (int) Math.round(c.getDouble(2)), c.getInt(3)));
        c.close();
        return days;
    }
    //endregion

    //region adding, editing, deleting
    //adds one FoodEntry row. mealId 0 means a single food (MealID is left null)
    private long insertEntry(long dayId, long mealId, FoodItem f) {
        ContentValues cv = new ContentValues();
        if (mealId > 0)
            cv.put("MealID", mealId);
        cv.put("DayID", dayId);
        if (f.foodId > 0)
            cv.put("FoodID", f.foodId);
        cv.put("FoodName", f.name);
        cv.put("CaloriesEach", f.caloriesEach);
        cv.put("Quantity", f.quantity);
        return getWritableDatabase().insert("FoodEntry", null, cv);
    }

    //adds one Meal row and returns its new MealID
    private long insertMeal(long dayId, String mealName) {
        ContentValues cv = new ContentValues();
        cv.put("DayID", dayId);
        cv.put("MealName", mealName);
        cv.put("TimeAdded", now());
        return getWritableDatabase().insert("Meal", null, cv);
    }

    //Single item mode: each food is its own FoodEntry with no MealID
    public void addSingleFoods(String logDate, List<FoodItem> foods) {
        long dayId = getOrCreateDay(logDate);
        for (FoodItem f : foods) {
            autosaveFood(f);
            insertEntry(dayId, 0, f);
        }
    }

    //Meal mode: one Meal row and a FoodEntry for each food, then the meal is autosaved by name
    public void addMeal(String logDate, String mealName, List<FoodItem> foods) {
        long dayId = getOrCreateDay(logDate);
        long mealId = insertMeal(dayId, mealName);
        for (FoodItem f : foods) {
            autosaveFood(f);
            insertEntry(dayId, mealId, f);
        }
        autosaveMeal(mealName, foods);
    }

    //edits a meal: kept foods are updated in place, new ones inserted, removed ones deleted.
    //a meal needs at least one food, so a meal with none left is deleted
    public void updateMeal(long mealId, String mealName, List<FoodItem> foods) {
        SQLiteDatabase db = getWritableDatabase();
        String[] args = {String.valueOf(mealId)};
        if (foods.isEmpty()) {
            deleteMeal(mealId);
            return;
        }

        long dayId = -1;
        Cursor c = db.rawQuery("SELECT DayID FROM Meal WHERE MealID = ?", args);
        if (c.moveToFirst())
            dayId = c.getLong(0);
        c.close();
        if (dayId == -1)
            return;

        ContentValues cv = new ContentValues();
        cv.put("MealName", mealName);
        db.update("Meal", cv, "MealID = ?", args);

        //update the foods that were already there, insert the new ones, and remember every EntryID kept
        List<Long> kept = new ArrayList<>();
        for (FoodItem f : foods) {
            autosaveFood(f);
            if (f.entryId > 0) {
                updateEntryRow(f);
                kept.add(f.entryId);
            } else
                kept.add(insertEntry(dayId, mealId, f));
        }

        //any of the meal's foods not kept were removed with X, so delete them
        List<Long> removed = new ArrayList<>();
        c = db.rawQuery("SELECT EntryID FROM FoodEntry WHERE MealID = ?", args);
        while (c.moveToNext())
            if (!kept.contains(c.getLong(0)))
                removed.add(c.getLong(0));
        c.close();
        for (long id : removed)
            deleteEntry(id);

        autosaveMeal(mealName, foods);
    }

    private void updateEntryRow(FoodItem f) {
        ContentValues cv = new ContentValues();
        if (f.foodId > 0)
            cv.put("FoodID", f.foodId);
        else
            cv.putNull("FoodID");
        cv.put("FoodName", f.name);
        cv.put("CaloriesEach", f.caloriesEach);
        cv.put("Quantity", f.quantity);
        getWritableDatabase().update("FoodEntry", cv, "EntryID = ?", new String[]{String.valueOf(f.entryId)});
    }

    public void updateSingleFood(FoodItem f) {
        autosaveFood(f);
        updateEntryRow(f);
    }

    //deleting a Meal also deletes its FoodEntries (ON DELETE CASCADE)
    public void deleteMeal(long mealId) {
        getWritableDatabase().delete("Meal", "MealID = ?", new String[]{String.valueOf(mealId)});
    }

    public void deleteEntry(long entryId) {
        getWritableDatabase().delete("FoodEntry", "EntryID = ?", new String[]{String.valueOf(entryId)});
    }

    //a meal is copied to another day as a new Meal with copies of its FoodEntries
    public void copyMeal(long mealId, String toDate) {
        DayCard meal = getMeal(mealId);
        if (meal == null)
            return;
        long dayId = getOrCreateDay(toDate);
        long newMealId = insertMeal(dayId, meal.name);
        for (FoodItem f : meal.foods)
            insertEntry(dayId, newMealId, f);
    }

    //a single food is copied the same way
    public void copyEntry(long entryId, String toDate) {
        FoodItem f = getEntry(entryId);
        if (f != null)
            insertEntry(getOrCreateDay(toDate), 0, f);
    }
    //endregion

    //region autosave (saved foods and saved meals)
    //every food entered is saved by name with its latest calories each. "Other" isn't saved
    //because its calories change every time. Sets f.foodId so the FoodEntry links to it.
    private void autosaveFood(FoodItem f) {
        if (f.isOther()) {
            f.foodId = 0;
            return;
        }
        SQLiteDatabase db = getWritableDatabase();
        long id = -1;
        Cursor c = db.rawQuery("SELECT FoodID FROM SavedFood WHERE FoodName = ?", new String[]{f.name});
        if (c.moveToFirst())
            id = c.getLong(0);
        c.close();

        ContentValues cv = new ContentValues();
        cv.put("CaloriesEach", f.caloriesEach);
        if (id == -1) {
            cv.put("FoodName", f.name);
            id = db.insert("SavedFood", null, cv);
        } else
            db.update("SavedFood", cv, "FoodID = ?", new String[]{String.valueOf(id)});
        f.foodId = id;
    }

    //every meal is saved by name with its latest foods. "Other" foods are left out because
    //SavedMealItem has to point to a SavedFood. A meal of only "Other" isn't saved.
    private void autosaveMeal(String mealName, List<FoodItem> foods) {
        List<FoodItem> savable = new ArrayList<>();
        for (FoodItem f : foods)
            if (f.foodId > 0)
                savable.add(f);
        if (savable.isEmpty())
            return;

        SQLiteDatabase db = getWritableDatabase();
        long savedMealId = -1;
        Cursor c = db.rawQuery("SELECT SavedMealID FROM SavedMeal WHERE MealName = ?", new String[]{mealName});
        if (c.moveToFirst())
            savedMealId = c.getLong(0);
        c.close();

        if (savedMealId == -1) {
            ContentValues cv = new ContentValues();
            cv.put("MealName", mealName);
            savedMealId = db.insert("SavedMeal", null, cv);
        } else //already saved: replace its foods with this meal's foods
            db.delete("SavedMealItem", "SavedMealID = ?", new String[]{String.valueOf(savedMealId)});

        for (FoodItem f : savable) {
            ContentValues cv = new ContentValues();
            cv.put("SavedMealID", savedMealId);
            cv.put("FoodID", f.foodId);
            cv.put("Quantity", f.quantity);
            db.insert("SavedMealItem", null, cv);
        }
    }

    //saved foods for the dropdown, most eaten first (counted from FoodEntry), then most recent, then A to Z
    public List<SavedOption> getSavedFoods() {
        List<SavedOption> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT sf.FoodID, sf.FoodName, sf.CaloriesEach, COUNT(fe.EntryID) AS Uses, MAX(fe.EntryID) AS LastUse " +
                "FROM SavedFood sf LEFT JOIN FoodEntry fe ON fe.FoodID = sf.FoodID " +
                "GROUP BY sf.FoodID ORDER BY Uses DESC, LastUse DESC, sf.FoodName", null);
        while (c.moveToNext())
            list.add(new SavedOption(c.getLong(0), c.getString(1), c.getInt(2), 0, c.getInt(3), false));
        c.close();
        return list;
    }

    //saved meals for the dropdown, most logged first (counted from Meal rows with the same name), then A to Z.
    //each of the 4 inner SELECTs works out one number for that saved meal.
    //sm.MealName is written first so its NOCASE rule is used ("lunch" matches "Lunch")
    public List<SavedOption> getSavedMeals() {
        List<SavedOption> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT sm.SavedMealID, sm.MealName, " +
                "(SELECT SUM(sf.CaloriesEach * i.Quantity) FROM SavedMealItem i JOIN SavedFood sf ON sf.FoodID = i.FoodID " +
                "WHERE i.SavedMealID = sm.SavedMealID) AS Calories, " +
                "(SELECT COUNT(*) FROM SavedMealItem i WHERE i.SavedMealID = sm.SavedMealID) AS Foods, " +
                "(SELECT COUNT(*) FROM Meal m WHERE sm.MealName = m.MealName) AS Uses, " +
                "(SELECT MAX(m.MealID) FROM Meal m WHERE sm.MealName = m.MealName) AS LastUse " +
                "FROM SavedMeal sm ORDER BY Uses DESC, LastUse DESC, sm.MealName", null);
        while (c.moveToNext())
            list.add(new SavedOption(c.getLong(0), c.getString(1), (int) Math.round(c.getDouble(2)),
                    c.getInt(3), c.getInt(4), true));
        c.close();
        return list;
    }

    //the foods in a saved meal, ready to add to the entry screen's list
    public List<FoodItem> getSavedMealFoods(long savedMealId) {
        List<FoodItem> foods = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT sf.FoodID, sf.FoodName, sf.CaloriesEach, i.Quantity FROM SavedMealItem i " +
                "JOIN SavedFood sf ON sf.FoodID = i.FoodID WHERE i.SavedMealID = ? ORDER BY i.ItemID",
                new String[]{String.valueOf(savedMealId)});
        while (c.moveToNext())
            foods.add(new FoodItem(0, c.getLong(0), c.getString(1), c.getInt(2), c.getDouble(3)));
        c.close();
        return foods;
    }

    //the saved calories each for a typed food name, or -1 if it isn't saved
    public int findSavedCalories(String foodName) {
        int cal = -1;
        Cursor c = getReadableDatabase().rawQuery("SELECT CaloriesEach FROM SavedFood WHERE FoodName = ?",
                new String[]{foodName.trim()});
        if (c.moveToFirst())
            cal = c.getInt(0);
        c.close();
        return cal;
    }

    public void updateSavedFoodCalories(long foodId, int caloriesEach) {
        ContentValues cv = new ContentValues();
        cv.put("CaloriesEach", caloriesEach);
        getWritableDatabase().update("SavedFood", cv, "FoodID = ?", new String[]{String.valueOf(foodId)});
    }

    //logged days keep their foods: FoodEntry.FoodID is set to null (SET NULL), SavedMealItems using it are deleted (CASCADE)
    public void deleteSavedFood(long foodId) {
        getWritableDatabase().delete("SavedFood", "FoodID = ?", new String[]{String.valueOf(foodId)});
    }

    public void deleteSavedMeal(long savedMealId) {
        getWritableDatabase().delete("SavedMeal", "SavedMealID = ?", new String[]{String.valueOf(savedMealId)});
    }
    //endregion
}
