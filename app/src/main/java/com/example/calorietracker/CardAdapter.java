//Haydn McIntyre
//PROG1415 Final Project - Calorie Tracker
//RecyclerView adapter for the main screen's cards (meals and single foods)

package com.example.calorietracker;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class CardAdapter extends RecyclerView.Adapter<CardAdapter.ViewHolder> {

    //the activity handles the buttons through this interface, so the adapter doesn't depend on MainActivity
    public interface CardListener {
        void onEdit(DayCard card);
        void onCopy(DayCard card);
        void onDelete(DayCard card);
    }

    private final List<DayCard> cards = new ArrayList<>();
    private final CardListener listener;
    private int sessionTarget = 400;

    public CardAdapter(CardListener listener) {
        this.listener = listener;
    }

    public void setCards(List<DayCard> newCards, int sessionTarget) {
        cards.clear();
        cards.addAll(newCards);
        this.sessionTarget = sessionTarget;
        notifyDataSetChanged();
    }

    //holds the views of one card so they're only looked up once
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtName, txtTotal, txtDetail;
        LinearLayout layoutFoods;
        Button btnEdit, btnCopy, btnDelete;

        ViewHolder(View v) {
            super(v);
            txtName = v.findViewById(R.id.txtCardName);
            txtTotal = v.findViewById(R.id.txtCardTotal);
            txtDetail = v.findViewById(R.id.txtCardDetail);
            layoutFoods = v.findViewById(R.id.layoutFoods);
            btnEdit = v.findViewById(R.id.btnCardEdit);
            btnCopy = v.findViewById(R.id.btnCardCopy);
            btnDelete = v.findViewById(R.id.btnCardDelete);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_card, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        DayCard card = cards.get(position);
        Context c = h.itemView.getContext();
        int total = card.total();

        h.txtName.setText(card.name);
        h.txtTotal.setText(c.getString(R.string.cal_value, Util.num(total)));
        h.layoutFoods.removeAllViews();

        if (card.isMeal) {
            //meal: how it compares to the per-session target (words, not just colour), then its foods
            if (total <= sessionTarget) {
                h.txtDetail.setText(c.getString(R.string.meal_left, Util.num(sessionTarget - total), Util.num(sessionTarget)));
                h.txtDetail.setTextColor(c.getColor(R.color.text_secondary));
                h.txtDetail.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, 0, 0);
            } else {
                h.txtDetail.setText(c.getString(R.string.meal_over, Util.num(total - sessionTarget), Util.num(sessionTarget)));
                h.txtDetail.setTextColor(c.getColor(R.color.over_red));
                h.txtDetail.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_warning, 0, 0, 0);
                h.txtDetail.setCompoundDrawableTintList(android.content.res.ColorStateList.valueOf(c.getColor(R.color.over_red)));
            }
            LayoutInflater inflater = LayoutInflater.from(c);
            for (FoodItem f : card.foods) {
                View line = inflater.inflate(R.layout.item_food_line, h.layoutFoods, false);
                ((TextView) line.findViewById(R.id.txtLineName)).setText(c.getString(R.string.food_line, f.name, Util.qty(f.quantity)));
                ((TextView) line.findViewById(R.id.txtLineCal)).setText(c.getString(R.string.cal_value, Util.num(f.total())));
                h.layoutFoods.addView(line);
            }
            h.layoutFoods.setVisibility(View.VISIBLE);
        } else {
            //single food: "Single food · 2 × 75 cal"
            FoodItem f = card.foods.get(0);
            h.txtDetail.setText(c.getString(R.string.single_food) + " · " +
                    c.getString(R.string.qty_times_cal, Util.qty(f.quantity), Util.num(f.caloriesEach)));
            h.txtDetail.setTextColor(c.getColor(R.color.text_secondary));
            h.txtDetail.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, 0, 0);
            h.layoutFoods.setVisibility(View.GONE);
        }

        //screen readers hear "Edit Breakfast" instead of just "Edit"
        h.btnEdit.setContentDescription(c.getString(R.string.edit_desc, card.name));
        h.btnCopy.setContentDescription(c.getString(R.string.copy_desc, card.name));
        h.btnDelete.setContentDescription(c.getString(R.string.delete_desc, card.name));
        h.btnEdit.setOnClickListener(v -> listener.onEdit(card));
        h.btnCopy.setOnClickListener(v -> listener.onCopy(card));
        h.btnDelete.setOnClickListener(v -> listener.onDelete(card));
    }

    @Override
    public int getItemCount() {
        return cards.size();
    }
}
