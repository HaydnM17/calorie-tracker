//Haydn McIntyre
//PROG1415 Final Project - Calorie Tracker
//the one row of the Settings table

package com.example.calorietracker;

public class AppSettings {

    public int defaultGoal;          //goal for a new day
    public int sessionsPerDay;       //meals + snacks a day, the per-session target is goal / this
    public boolean privacyAccepted;  //added for the privacy policy
    public String acceptedOn;        //added for the privacy policy, when it was accepted
    public String lastViewedDate;    //added so the app reopens on the day you left off
}
