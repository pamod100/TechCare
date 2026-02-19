package com.example.techcare;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import com.example.techcare.db.AppDatabase;
import com.example.techcare.db.User;
import java.util.Calendar;

public class HomeFragment extends Fragment {
    private TextView tvLocation;
    private SharedPreferences prefs;
    private int userId;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        prefs = getActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        String name = prefs.getString("USER_NAME", "User");
        userId = prefs.getInt("USER_ID", -1);
        TextView tvGreeting = view.findViewById(R.id.tvGreeting);
        tvGreeting.setText(getGreeting() + ", " + name);

        tvLocation = view.findViewById(R.id.tvLocation);
        loadUserData();

        view.findViewById(R.id.ivNotifications).setOnClickListener(v -> {
            if (getActivity() != null) {
                FragmentTransaction transaction = getActivity().getSupportFragmentManager().beginTransaction();
                transaction.replace(R.id.fragment_container, new NotificationsFragment());
                transaction.addToBackStack(null);
                transaction.commit();
            }
        });

        // Category navigation
        view.findViewById(R.id.btnGoToLaptop).setOnClickListener(v -> navigateToServices("Laptop Services"));
        view.findViewById(R.id.btnGoToSmartphone).setOnClickListener(v -> navigateToServices("Smartphone Services"));
        view.findViewById(R.id.btnGoToHomeAppliances).setOnClickListener(v -> navigateToServices("Home Appliances"));
        view.findViewById(R.id.btnGoToOthers).setOnClickListener(v -> navigateToServices("Others"));
        view.findViewById(R.id.tvViewAll).setOnClickListener(v -> navigateToServices(null));

        // Popular services booking
        view.findViewById(R.id.btnBookPopularPhoneRepair).setOnClickListener(v -> openBooking("Smartphone Repair", 1500, new String[]{"Apple", "Samsung", "OnePlus"}));
        view.findViewById(R.id.btnBookPopularAcRepair).setOnClickListener(v -> openBooking("Air Conditioner Repair", 2000, new String[]{"Split AC", "Window AC"}));
        view.findViewById(R.id.btnBookPopularTvRepair).setOnClickListener(v -> openBooking("Television Repair", 3000, new String[]{"LED", "OLED", "QLED"}));
        view.findViewById(R.id.btnBookPopularLaptopRepair).setOnClickListener(v -> openBooking("Laptop & PC Repair", 2500, new String[]{"Lenovo", "HP", "Dell", "Samsung"}));

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadUserData();
    }

    private void loadUserData() {
        if (userId == -1) return;

        AppDatabase.databaseWriteExecutor.execute(() -> {
            Context context = getContext();
            if (context == null) return;

            AppDatabase db = AppDatabase.getDatabase(context);
            User currentUser = db.appDao().getUserById(userId);

            new Handler(Looper.getMainLooper()).post(() -> {
                if (isAdded() && currentUser != null) {
                    if (currentUser.serviceLocation != null && !currentUser.serviceLocation.isEmpty()) {
                        tvLocation.setText(currentUser.serviceLocation);
                    } else {
                        tvLocation.setText("Sri Lanka"); // Default location
                    }
                }
            });
        });
    }

    private String getGreeting() {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);

        if (hour >= 5 && hour < 12) {
            return "Good morning";
        } else if (hour >= 12 && hour < 18) {
            return "Good afternoon";
        } else {
            return "Good evening";
        }
    }

    private void navigateToServices(String category) {
        if (getActivity() != null) {
            FragmentTransaction transaction = getActivity().getSupportFragmentManager().beginTransaction();
            ServicesFragment servicesFragment = new ServicesFragment();
            if (category != null) {
                Bundle args = new Bundle();
                args.putString("category", category);
                servicesFragment.setArguments(args);
            }
            transaction.replace(R.id.fragment_container, servicesFragment);
            transaction.addToBackStack(null);
            transaction.commit();
        }
    }

    private void openBooking(String serviceName, int serviceCost, String[] deviceTypes) {
        Intent intent = new Intent(getActivity(), BookingActivity.class);
        intent.putExtra("serviceName", serviceName);
        intent.putExtra("serviceCost", serviceCost);
        intent.putExtra("deviceTypes", deviceTypes);
        startActivity(intent);
    }
}
