package com.example.techcare;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.techcare.db.Booking;
import java.util.List;
import java.util.Objects;
import java.util.Calendar;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.BookingViewHolder> {

    private final List<Booking> bookings;
    private final OnCancelBookingListener onCancelBookingListener;

    public interface OnCancelBookingListener {
        void onCancel(Booking booking);
    }

    public BookingAdapter(List<Booking> bookings, OnCancelBookingListener onCancelBookingListener) {
        this.bookings = bookings;
        this.onCancelBookingListener = onCancelBookingListener;
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_booking, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        Booking booking = bookings.get(position);
        if (booking == null) return;

        holder.tvServiceName.setText(booking.serviceName != null ? booking.serviceName : "");
        holder.tvIssue.setText(booking.issueDetails != null ? booking.issueDetails : "");
        holder.tvDeviceType.setText(booking.deviceType != null ? booking.deviceType : "");
        holder.tvDate.setText(booking.date != null ? booking.date : "");
        holder.tvTime.setText(booking.time != null ? booking.time : "");
        holder.tvServiceMethod.setText(booking.serviceMethod != null ? booking.serviceMethod : "");
        holder.tvStatus.setText(booking.status != null ? booking.status : "");

        holder.tvCost.setText("LKR " + String.format("%.2f", booking.cost) + " onwards");

        if ("Completed".equals(booking.status) && "Service Center Drop-off".equals(booking.serviceMethod)) {
            Calendar calendar = Calendar.getInstance();
            calendar.add(Calendar.DAY_OF_YEAR, 1);
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH) + 1;
            int day = calendar.get(Calendar.DAY_OF_MONTH);
            String pickupDate = day + "/" + month + "/" + year;
            String pickupTime = "10:00 AM";
            holder.tvItemPickupTime.setText(pickupDate + " at " + pickupTime);
            holder.tvItemPickupTime.setVisibility(View.VISIBLE);
            holder.labelPickupTime.setVisibility(View.VISIBLE);
        } else {
            holder.tvItemPickupTime.setVisibility(View.GONE);
            holder.labelPickupTime.setVisibility(View.GONE);
        }

        if ("Under Repair".equals(booking.status) || "Completed".equals(booking.status)) {
            holder.btnCancelBooking.setVisibility(View.GONE);
        } else {
            holder.btnCancelBooking.setVisibility(View.VISIBLE);
        }

        holder.btnCancelBooking.setOnClickListener(v -> {
            if (onCancelBookingListener != null) {
                onCancelBookingListener.onCancel(booking);
            }
        });
    }

    @Override
    public int getItemCount() {
        return bookings != null ? bookings.size() : 0;
    }

    static class BookingViewHolder extends RecyclerView.ViewHolder {
        TextView tvServiceName, tvIssue, tvDeviceType, tvDate, tvTime, tvServiceMethod, tvCost, tvStatus, tvItemPickupTime, labelPickupTime;
        Button btnCancelBooking;

        public BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            tvServiceName = Objects.requireNonNull(itemView.findViewById(R.id.tvItemServiceName));
            tvIssue = Objects.requireNonNull(itemView.findViewById(R.id.tvItemIssue));
            tvDeviceType = Objects.requireNonNull(itemView.findViewById(R.id.tvItemDeviceType));
            tvDate = Objects.requireNonNull(itemView.findViewById(R.id.tvItemDate));
            tvTime = Objects.requireNonNull(itemView.findViewById(R.id.tvItemTime));
            tvServiceMethod = Objects.requireNonNull(itemView.findViewById(R.id.tvItemServiceMethod));
            tvCost = Objects.requireNonNull(itemView.findViewById(R.id.tvItemCost));
            tvStatus = Objects.requireNonNull(itemView.findViewById(R.id.tvItemStatus));
            tvItemPickupTime = Objects.requireNonNull(itemView.findViewById(R.id.tvItemPickupTime));
            labelPickupTime = Objects.requireNonNull(itemView.findViewById(R.id.label_pickup_time));
            btnCancelBooking = Objects.requireNonNull(itemView.findViewById(R.id.btnCancelBooking));
        }
    }
}
