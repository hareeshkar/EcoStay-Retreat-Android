package com.example.ecostayretreat.adapter;

import android.content.Context;
import android.content.res.Resources;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecostayretreat.R;
import com.example.ecostayretreat.model.NatureReserve;

import java.util.List;

public class NatureReserveAdapter extends RecyclerView.Adapter<NatureReserveAdapter.AttractionViewHolder> {

    private final Context context;
    private final List<NatureReserve> natureReserves;

    public NatureReserveAdapter(Context context, List<NatureReserve> natureReserves) {
        this.context = context;
        this.natureReserves = natureReserves;
    }

    @NonNull
    @Override
    public AttractionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_attraction, parent, false);
        return new AttractionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AttractionViewHolder holder, int position) {
        NatureReserve natureReserve = natureReserves.get(position);

        holder.textViewAttractionName.setText(natureReserve.getName());
        holder.textViewAttractionDescription.setText(natureReserve.getDescription());

        Resources resources = context.getResources();
        int resourceId = resources.getIdentifier(natureReserve.getImageUrl(), "drawable", context.getPackageName());
        if (resourceId != 0) {
            holder.imageViewAttraction.setImageResource(resourceId);
        } else {
            holder.imageViewAttraction.setImageResource(R.drawable.ic_hotel_black_24dp); // Fallback
        }

        // --- NEW CODE: SET THE ON CLICK LISTENER ---
        holder.itemView.setOnClickListener(v -> {
            // Create and show an AlertDialog with the natureReserve's details
            new AlertDialog.Builder(context)
                    .setTitle(natureReserve.getName())
                    .setMessage(natureReserve.getDescription())
                    .setIcon(R.drawable.ic_info_outline)
                    .setPositiveButton("Close", (dialog, which) -> dialog.dismiss())
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return natureReserves.size();
    }

    static class AttractionViewHolder extends RecyclerView.ViewHolder {
        ImageView imageViewAttraction;
        TextView textViewAttractionName;
        TextView textViewAttractionDescription;

        public AttractionViewHolder(@NonNull View itemView) {
            super(itemView);
            imageViewAttraction = itemView.findViewById(R.id.imageViewAttraction);
            textViewAttractionName = itemView.findViewById(R.id.textViewAttractionName);
            textViewAttractionDescription = itemView.findViewById(R.id.textViewAttractionDescription);
        }
    }
}
