//Haydn McIntyre
//PROG1415 Final Project - Calorie Tracker
//RecyclerView adapter for the Saved Foods and Meals screen

package com.example.calorietracker;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class SavedAdapter extends RecyclerView.Adapter<SavedAdapter.ViewHolder> {

    public interface SavedListener {
        void onEdit(SavedOption option);
        void onDelete(SavedOption option);
    }

    private final List<SavedOption> options = new ArrayList<>();
    private final SavedListener listener;

    public SavedAdapter(SavedListener listener) {
        this.listener = listener;
    }

    public void setOptions(List<SavedOption> newOptions) {
        options.clear();
        options.addAll(newOptions);
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtName, txtDetail;
        Button btnEdit, btnDelete;

        ViewHolder(View v) {
            super(v);
            txtName = v.findViewById(R.id.txtSavedName);
            txtDetail = v.findViewById(R.id.txtSavedDetail);
            btnEdit = v.findViewById(R.id.btnSavedEdit);
            btnDelete = v.findViewById(R.id.btnSavedDelete);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_saved, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        SavedOption o = options.get(position);
        Context c = h.itemView.getContext();
        h.txtName.setText(o.name);

        String times = c.getResources().getQuantityString(R.plurals.times_count, o.timesUsed, o.timesUsed);
        if (o.isMeal) {
            String foods = c.getResources().getQuantityString(R.plurals.foods_count, o.foodCount, o.foodCount);
            h.txtDetail.setText(c.getString(R.string.saved_meal_detail, foods, Util.num(o.calories), times));
        } else
            h.txtDetail.setText(c.getString(R.string.saved_food_detail, Util.num(o.calories), times));

        //only foods have calories to edit, a saved meal is changed by logging it again
        h.btnEdit.setVisibility(o.isMeal ? View.GONE : View.VISIBLE);
        h.btnEdit.setContentDescription(c.getString(R.string.edit_desc, o.name));
        h.btnDelete.setContentDescription(c.getString(R.string.delete_desc, o.name));
        h.btnEdit.setOnClickListener(v -> listener.onEdit(o));
        h.btnDelete.setOnClickListener(v -> listener.onDelete(o));
    }

    @Override
    public int getItemCount() {
        return options.size();
    }
}
