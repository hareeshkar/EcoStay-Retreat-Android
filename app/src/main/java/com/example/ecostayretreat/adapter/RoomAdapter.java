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
import com.example.ecostayretreat.activity.RoomDetailsActivity;
import com.example.ecostayretreat.model.Room;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class RoomAdapter extends RecyclerView.Adapter<RoomAdapter.RoomViewHolder> {

    private final List<Room> roomList;
    private final Context context;

    public RoomAdapter(Context context, List<Room> roomList) {
        this.context = context;
        this.roomList = roomList;
    }

    @NonNull
    @Override
    public RoomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_room, parent, false);
        return new RoomViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RoomViewHolder holder, int position) {
        Room room = roomList.get(position);

        holder.textViewRoomType.setText(room.getRoomType());

        NumberFormat format = NumberFormat.getCurrencyInstance(new Locale("si", "LK"));
        String formattedPrice = format.format(room.getPricePerNight());
        holder.textViewRoomPrice.setText(String.format("%s / night", formattedPrice));

        Resources resources = context.getResources();
        int resourceId = resources.getIdentifier(room.getImageUrl(), "drawable", context.getPackageName());
        if (resourceId != 0) {
            holder.imageViewRoom.setImageResource(resourceId);
        } else {
            holder.imageViewRoom.setImageResource(R.drawable.ic_hotel_black_24dp);
        }

        // --- NEW CODE: SET THE ON CLICK LISTENER ---
        // Set unique transition names ensuring they match what the detail activity expects dynamically (or just passed via intent)
        holder.imageViewRoom.setTransitionName("room_image_" + room.getId());
        holder.textViewRoomType.setTransitionName("room_title_" + room.getId());

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, RoomDetailsActivity.class);
            intent.putExtra(RoomDetailsActivity.EXTRA_ROOM_ID, room.getId());
            intent.putExtra("TRANSITION_NAME_IMAGE", holder.imageViewRoom.getTransitionName());
            intent.putExtra("TRANSITION_NAME_TITLE", holder.textViewRoomType.getTransitionName());

            android.app.Activity activity = (android.app.Activity) context;
            android.app.ActivityOptions options = android.app.ActivityOptions.makeSceneTransitionAnimation(
                    activity,
                    android.util.Pair.create(holder.imageViewRoom, holder.imageViewRoom.getTransitionName()),
                    android.util.Pair.create(holder.textViewRoomType, holder.textViewRoomType.getTransitionName())
            );
            context.startActivity(intent, options.toBundle());
        });
    }

    @Override
    public int getItemCount() {
        return roomList.size();
    }

    public static class RoomViewHolder extends RecyclerView.ViewHolder {
        ImageView imageViewRoom;
        TextView textViewRoomType;
        TextView textViewRoomPrice;

        public RoomViewHolder(@NonNull View itemView) {
            super(itemView);
            imageViewRoom = itemView.findViewById(R.id.imageViewRoom);
            textViewRoomType = itemView.findViewById(R.id.textViewRoomType);
            textViewRoomPrice = itemView.findViewById(R.id.textViewRoomPrice);
        }
    }
}
