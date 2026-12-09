//Haydn McIntyre
//PROG1415 Final Project - Calorie Tracker
//one row on the History screen: a past day with its total

package com.example.calorietracker;

public class HistoryDay {

    public String logDate;   //Day.LogDate, yyyy-MM-dd
    public int goal;         //Day.CalorieGoal
    public int total;        //SUM(CaloriesEach x Quantity)
    public int itemCount;    //how many FoodEntries

    public HistoryDay(String logDate, int goal, int total, int itemCount) {
        this.logDate = logDate;
        this.goal = goal;
        this.total = total;
        this.itemCount = itemCount;
    }
}
