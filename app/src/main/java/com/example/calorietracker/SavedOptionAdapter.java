//Haydn McIntyre
//PROG1415 Final Project - Calorie Tracker
//adapter for the food and meal dropdowns. It's a normal ArrayAdapter, so typing filters the list
//to names where any word starts with what was typed ("chick" finds "Grilled chicken").
//The list comes from Helper already sorted most-used first. getView adds the calories under each name.

package com.example.calorietracker;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.List;

public class SavedOptionAdapter extends ArrayAdapter<SavedOption> {

    public SavedOptionAdapter(Context context, List<SavedOption> options) {
        //each row uses item_dropdown.xml, and the name (toString) goes in txtOptionName
        super(context, R.layout.item_dropdown, R.id.txtOptionName, new ArrayList<>(options));
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        View v = super.getView(position, convertView, parent); //sets the name
        SavedOption o = getItem(position);
        Context c = getContext();
        TextView detail = v.findViewById(R.id.txtOptionDetail);
        if (!o.isMeal) //a food: "75 cal each"
            detail.setText(c.getString(R.string.cal_each, Util.num(o.calories)));
        else if (o.id > 0) //a saved meal: "2 foods · 275 cal"
            detail.setText(c.getResources().getQuantityString(R.plurals.foods_count, o.foodCount, o.foodCount)
                    + " · " + c.getString(R.string.cal_value, Util.num(o.calories)));
        else //one of the 5 session names (Breakfast, Snack 1...) that hasn't been saved yet
            detail.setText(R.string.new_meal_name);
        return v;
    }
}
