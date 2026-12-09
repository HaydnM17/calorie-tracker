//Haydn McIntyre
//PROG1415 Final Project - Calorie Tracker
//RecyclerView adapter for the History screen: one card per day that has food logged

package com.example.calorietracker;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {

    public interface DayListener {
        void onDayTapped(HistoryDay day);
    }

    private final List<HistoryDay> days = new ArrayList<>();
    private final DayListener listener;

    public HistoryAdapter(DayListener listener) {
        this.listener = listener;
    }

    public void setDays(List<HistoryDay> newDays) {
        days.clear();
        days.addAll(newDays);
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtDate, txtLine, txtLeft;

        ViewHolder(View v) {
            super(v);
            txtDate = v.findViewById(R.id.txtHistoryDate);
            txtLine = v.findViewById(R.id.txtHistoryLine);
            txtLeft = v.findViewById(R.id.txtHistoryLeft);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_history, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        HistoryDay day = days.get(position);
        Context c = h.itemView.getContext();
        LocalDate date = LocalDate.parse(day.logDate);

        //"Yesterday · Sun, Dec 6" for the named days, the full date for the rest
        String friendly = Util.friendlyDate(c, date);
        boolean isNamed = !friendly.equals(Util.longDate(date));
        h.txtDate.setText(isNamed ? friendly + " · " + Util.shortDate(date) : friendly);

        String items = c.getResources().getQuantityString(R.plurals.items_count, day.itemCount, day.itemCount);
        h.txtLine.setText(c.getString(R.string.history_line, Util.num(day.total), Util.num(day.goal), items));

        //left in green, over in red with a warning icon so it isn't shown by colour alone
        int colour;
        if (day.total <= day.goal) {
            h.txtLeft.setText(c.getString(R.string.history_left, Util.num(day.goal - day.total)));
            colour = c.getColor(R.color.good_green);
            h.txtLeft.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, 0, 0);
        } else {
            h.txtLeft.setText(c.getString(R.string.history_over, Util.num(day.total - day.goal)));
            colour = c.getColor(R.color.over_red);
            h.txtLeft.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_warning, 0, 0, 0);
        }
        h.txtLeft.setTextColor(colour);
        h.txtLeft.setCompoundDrawableTintList(ColorStateList.valueOf(colour));

        h.itemView.setOnClickListener(v -> listener.onDayTapped(day));
    }

    @Override
    public int getItemCount() {
        return days.size();
    }
}
