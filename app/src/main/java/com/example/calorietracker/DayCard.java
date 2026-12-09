//Haydn McIntyre
//PROG1415 Final Project - Calorie Tracker
//one card on the main screen: a meal with its foods, or a single food on its own

package com.example.calorietracker;

import java.util.ArrayList;
import java.util.List;

public class DayCard {

    public boolean isMeal;   //true = a Meal row, false = a FoodEntry with no MealID
    public long id;          //MealID for a meal, EntryID for a single food
    public String name;      //MealName or FoodName
    public List<FoodItem> foods = new ArrayList<>();

    public DayCard(boolean isMeal, long id, String name) {
        this.isMeal = isMeal;
        this.id = id;
        this.name = name;
    }

    public int total() {
        int sum = 0;
        for (FoodItem f : foods)
            sum += f.total();
        return sum;
    }
}
