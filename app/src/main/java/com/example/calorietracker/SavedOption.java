//Haydn McIntyre
//PROG1415 Final Project - Calorie Tracker
//one row in a dropdown or on the Saved screen: a SavedFood, a SavedMeal, or a plain meal name

package com.example.calorietracker;

public class SavedOption {

    public long id;          //FoodID or SavedMealID, 0 for a plain meal name (Breakfast, Lunch...)
    public String name;
    public int calories;     //calories each (food) or the whole meal's calories (meal)
    public int foodCount;    //meals only: how many foods are in it
    public int timesUsed;    //worked out from FoodEntry / Meal rows, used for sorting
    public boolean isMeal;

    public SavedOption(long id, String name, int calories, int foodCount, int timesUsed, boolean isMeal) {
        this.id = id;
        this.name = name;
        this.calories = calories;
        this.foodCount = foodCount;
        this.timesUsed = timesUsed;
        this.isMeal = isMeal;
    }

    //AutoCompleteTextView puts toString() in the box when an option is picked
    @Override
    public String toString() {
        return name;
    }
}
