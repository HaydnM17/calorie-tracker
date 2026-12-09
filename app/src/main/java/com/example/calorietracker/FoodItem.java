//Haydn McIntyre
//PROG1415 Final Project - Calorie Tracker
//one food: a FoodEntry row in a day, a row on the entry screen, or a SavedMealItem

package com.example.calorietracker;

import java.io.Serializable;

//Serializable so the entry screen's list survives rotation (saved in the Bundle)
public class FoodItem implements Serializable {

    public long entryId;      //FoodEntry.EntryID, 0 if not saved yet
    public long foodId;       //SavedFood.FoodID, 0 if none (FoodID is optional in FoodEntry)
    public String name;       //FoodEntry.FoodName
    public int caloriesEach;  //FoodEntry.CaloriesEach, calories for one
    public double quantity;   //FoodEntry.Quantity, how many were eaten

    public FoodItem(long entryId, long foodId, String name, int caloriesEach, double quantity) {
        this.entryId = entryId;
        this.foodId = foodId;
        this.name = name;
        this.caloriesEach = caloriesEach;
        this.quantity = quantity;
    }

    //a food's calories = CaloriesEach x Quantity (never stored, always worked out)
    public int total() {
        return (int) Math.round(caloriesEach * quantity);
    }

    //"Other" holds calories without naming the food
    public boolean isOther() {
        return name.equalsIgnoreCase("Other");
    }
}
