package com.example.techcare;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.techcare.db.AppDatabase;
import com.example.techcare.db.Booking;
import com.example.techcare.db.Notification;
import com.google.android.material.snackbar.Snackbar;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BookingsFragment extends Fragment implements BookingAdapter.OnCancelBookingListener {

    private RecyclerView rvBookings;
    private ExecutorService executor;
    private Handler handler;
    private int userId;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_bookings, container, false);

        rvBookings = view.findViewById(R.id.rvBookings);
        rvBookings.setLayoutManager(new LinearLayoutManager(getContext()));

        SharedPreferences prefs = requireActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        userId = prefs.getInt("USER_ID", -1);

        executor = Executors.newSingleThreadExecutor();
        handler = new Handler(Looper.getMainLooper());

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadBookings();
    }

    private void loadBookings() {
        executor.execute(() -> {
            List<Booking> bookings = AppDatabase.getDatabase(requireContext()).bookingDao().getUserBookings(userId);

            handler.post(() -> {
                BookingAdapter adapter = new BookingAdapter(bookings, this);
                rvBookings.setAdapter(adapter);
            });
        });
    }

    @Override
    public void onCancel(Booking booking) {
        executor.execute(() -> {
            AppDatabase db = AppDatabase.getDatabase(requireContext());
            booking.status = "Cancelled";
            db.bookingDao().updateBooking(booking);

            Notification notification = new Notification();
            notification.userId = booking.userId;
            notification.title = "Booking Cancelled";
            notification.message = "Your booking for " + booking.serviceName + " on " + booking.date + " has been cancelled.";
            db.appDao().addNotification(notification);

            handler.post(() -> {
                loadBookings();
                Snackbar.make(requireView(), "Booking cancelled.", Snackbar.LENGTH_SHORT).show();
            });
        });
    }
}
