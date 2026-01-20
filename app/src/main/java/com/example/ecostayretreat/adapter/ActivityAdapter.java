package com.example.ecostayretreat.adapter;

import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecostayretreat.R;
import com.example.ecostayretreat.activity.ActivityBookingActivity;
import com.example.ecostayretreat.model.Activity;

import java.util.List;

public class ActivityAdapter extends RecyclerView.Adapter<ActivityAdapter.ServiceViewHolder> {

    private final List<Activity> activityList;
    private final Context context;

    public ActivityAdapter(Context context, List<Activity> activityList) {
        this.context = context;
        this.activityList = activityList;
    }

    @NonNull
    @Override
    public ServiceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_service, parent, false);
        return new ServiceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ServiceViewHolder holder, int position) {
        Activity activity = activityList.get(position);
        holder.textViewServiceName.setText(activity.getServiceName());

        Resources resources = context.getResources();
        int resourceId = resources.getIdentifier(activity.getImageUrl(), "drawable", context.getPackageName());
        if (resourceId != 0) {
            holder.imageViewService.setImageResource(resourceId);
        } else {
            holder.imageViewService.setImageResource(R.color.primary_variant);
        }

        // Set click listener to launch ActivityBookingActivity
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ActivityBookingActivity.class);
            intent.putExtra(ActivityBookingActivity.EXTRA_SERVICE_ID, activity.getId());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return activityList.size();
    }

    public static class ServiceViewHolder extends RecyclerView.ViewHolder {
        ImageView imageViewService;
        TextView textViewServiceName;

        public ServiceViewHolder(@NonNull View itemView) {
            super(itemView);
            imageViewService = itemView.findViewById(R.id.imageViewService);
            textViewServiceName = itemView.findViewById(R.id.textViewServiceName);
        }
    }
}
