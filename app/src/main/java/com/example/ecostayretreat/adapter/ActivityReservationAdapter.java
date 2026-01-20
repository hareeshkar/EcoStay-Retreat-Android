package com.example.ecostayretreat.adapter;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecostayretreat.R;
import com.example.ecostayretreat.database.DatabaseHelper;
import com.example.ecostayretreat.model.Activity;
import com.example.ecostayretreat.model.ActivityReservation;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ActivityReservationAdapter extends RecyclerView.Adapter<ActivityReservationAdapter.ServiceReservationViewHolder> {

    private final Context context;
    private final List<ActivityReservation> activityReservations;
    private final DatabaseHelper databaseHelper;
    private final SimpleDateFormat dbDateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private final SimpleDateFormat displayDateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());


    public ActivityReservationAdapter(Context context, List<ActivityReservation> activityReservations) {
        this.context = context;
        this.activityReservations = activityReservations;
        this.databaseHelper = new DatabaseHelper(context);
    }

    @NonNull
    @Override
    public ServiceReservationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_service_reservation, parent, false);
        return new ServiceReservationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ServiceReservationViewHolder holder, int position) {
        ActivityReservation reservation = activityReservations.get(position);
        Activity activity = databaseHelper.getServiceById(reservation.getServiceId());

        if (activity != null) {
            holder.textViewServiceName.setText(activity.getServiceName());

            Resources resources = context.getResources();
            int resId = resources.getIdentifier(activity.getImageUrl(), "drawable", context.getPackageName());
            if (resId != 0) {
                holder.imageViewThumb.setImageResource(resId);
            } else {
                holder.imageViewThumb.setImageResource(R.drawable.ic_spa_black_24dp); // Fallback
            }
        } else {
            holder.textViewServiceName.setText(R.string.unknown_service);
            holder.imageViewThumb.setImageResource(R.drawable.ic_spa_black_24dp);
        }

        // --- NEW LOGIC FOR SEPARATE DATE AND TIME ---
        try {
            Date reservationDate = dbDateFormat.parse(reservation.getReservationDate());
            holder.textViewReservationDate.setText(displayDateFormat.format(reservationDate));

            // --- NEW LOGIC FOR STATUS BAR COLOR ---
            Date today = new Date();
            // Compare dates only, ignoring time, to correctly handle "today"
            if (dbDateFormat.format(reservationDate).compareTo(dbDateFormat.format(today)) < 0) {
                // Reservation is in the past
                int pastColor = ContextCompat.getColor(context, R.color.text_secondary);
                holder.statusBar.setBackgroundColor(pastColor);
            } else {
                // Reservation is today or in the future
                int upcomingColor = ContextCompat.getColor(context, R.color.primary_dark);
                holder.statusBar.setBackgroundColor(upcomingColor);
            }

        } catch (ParseException e) {
            // Fallback to raw string if parsing fails
            holder.textViewReservationDate.setText(reservation.getReservationDate());
            holder.statusBar.setBackgroundColor(Color.GRAY);
        }

        holder.textViewReservationTime.setText(reservation.getReservationTime());
    }

    @Override
    public int getItemCount() {
        return activityReservations != null ? activityReservations.size() : 0;
    }

    // --- VIEW HOLDER UPDATED WITH NEW IDs ---
    static class ServiceReservationViewHolder extends RecyclerView.ViewHolder {
        View statusBar;
        ImageView imageViewThumb;
        TextView textViewServiceName;
        TextView textViewReservationDate;
        TextView textViewReservationTime;

        public ServiceReservationViewHolder(@NonNull View itemView) {
            super(itemView);
            statusBar = itemView.findViewById(R.id.status_bar);
            imageViewThumb = itemView.findViewById(R.id.imageViewServiceThumb);
            textViewServiceName = itemView.findViewById(R.id.textViewServiceName);
            textViewReservationDate = itemView.findViewById(R.id.textViewReservationDate);
            textViewReservationTime = itemView.findViewById(R.id.textViewReservationTime);
        }
    }
}