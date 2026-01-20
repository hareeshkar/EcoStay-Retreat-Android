package com.example.ecostayretreat.adapter;

import android.content.Context;
import android.content.res.Resources;
import android.util.Log;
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
import com.example.ecostayretreat.model.Booking;
import com.example.ecostayretreat.model.Room;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.ViewHolder> {

    private final Context context;
    private final List<Booking> bookings;
    private final DatabaseHelper databaseHelper;
    private static final String TAG = "BookingAdapter";
    private final SimpleDateFormat dbDateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private final SimpleDateFormat displayDateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());


    public BookingAdapter(Context context, List<Booking> bookings) {
        this.context = context;
        this.bookings = bookings;
        this.databaseHelper = new DatabaseHelper(context);
    }

    @NonNull
    @Override
    public BookingAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_booking, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingAdapter.ViewHolder holder, int position) {
        Booking booking = bookings.get(position);
        Room room = databaseHelper.getRoomById(booking.getRoomId());

        if (room != null) {
            holder.roomName.setText(room.getRoomType());

            Resources resources = context.getResources();
            int resId = resources.getIdentifier(room.getImageUrl(), "drawable", context.getPackageName());
            holder.thumb.setImageResource(resId != 0 ? resId : R.drawable.ic_hotel_black_24dp);
        } else {
            holder.roomName.setText(R.string.unknown_room);
            holder.thumb.setImageResource(R.drawable.ic_hotel_black_24dp);
        }

        // --- NEW LOGIC FOR DATES AND STATUS BAR ---
        try {
            Date checkInDate = dbDateFormat.parse(booking.getCheckInDate());
            Date checkOutDate = dbDateFormat.parse(booking.getCheckOutDate());

            holder.checkInDate.setText(displayDateFormat.format(checkInDate));
            holder.checkOutDate.setText(displayDateFormat.format(checkOutDate));

            // Set status bar color based on dates
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            Date today = cal.getTime();

            int statusBarColor;
            if (today.after(checkOutDate) || today.equals(checkOutDate)) {
                // Completed
                statusBarColor = ContextCompat.getColor(context, R.color.text_secondary);
            } else if (today.before(checkInDate)) {
                // Upcoming
                statusBarColor = ContextCompat.getColor(context, R.color.primary_dark);
            } else {
                // In-Progress (today is between check-in and check-out)
                statusBarColor = ContextCompat.getColor(context, R.color.accent);
            }
            holder.statusBar.setBackgroundColor(statusBarColor);

        } catch (ParseException e) {
            Log.e(TAG, "Failed to parse booking dates", e);
            // Fallback to raw text if parsing fails
            holder.checkInDate.setText(booking.getCheckInDate());
            holder.checkOutDate.setText(booking.getCheckOutDate());
        }
    }

    @Override
    public int getItemCount() {
        return bookings != null ? bookings.size() : 0;
    }

    // --- VIEW HOLDER UPDATED WITH NEW IDs ---
    static class ViewHolder extends RecyclerView.ViewHolder {
        View statusBar;
        ImageView thumb;
        TextView roomName;
        TextView checkInDate;
        TextView checkOutDate;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            statusBar = itemView.findViewById(R.id.status_bar);
            thumb = itemView.findViewById(R.id.imageViewBookedThumb);
            roomName = itemView.findViewById(R.id.textViewBookedRoomName);
            checkInDate = itemView.findViewById(R.id.textViewCheckInDate);
            checkOutDate = itemView.findViewById(R.id.textViewCheckOutDate);
        }
    }
}