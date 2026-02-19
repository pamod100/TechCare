package com.example.techcare;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.android.material.card.MaterialCardView;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ServicesFragment extends Fragment {
    private LinearLayout servicesContainer;
    private LayoutInflater inflater;
    private ScrollView scrollView;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        this.inflater = inflater;
        View view = inflater.inflate(R.layout.fragment_services, container, false);
        servicesContainer = view.findViewById(R.id.services_container);
        scrollView = view.findViewById(R.id.scrollView);

        List<Category> categories = getSampleData();
        populateServices(categories);

        Bundle args = getArguments();
        if (args != null) {
            String category = args.getString("category");
            if (category != null) {
                // Scroll to the selected category
                view.post(() -> {
                    for (int i = 0; i < servicesContainer.getChildCount(); i++) {
                        View child = servicesContainer.getChildAt(i);
                        if (child instanceof TextView) {
                            TextView titleView = (TextView) child;
                            if (titleView.getText().toString().equals(category)) {
                                scrollView.smoothScrollTo(0, titleView.getTop());
                                break;
                            }
                        }
                    }
                });
            }
        }

        return view;
    }

    private void populateServices(List<Category> categories) {
        for (Category category : categories) {
            addCategoryTitle(category.getName());
            for (Service service : category.getServices()) {
                addServiceCard(service);
            }
        }
    }

    private void addCategoryTitle(String title) {
        TextView titleView = (TextView) inflater.inflate(R.layout.category_title, servicesContainer, false);
        titleView.setText(title);
        servicesContainer.addView(titleView);
    }

    private void addServiceCard(Service service) {
        MaterialCardView cardView = (MaterialCardView) inflater.inflate(R.layout.service_card, servicesContainer, false);

        ImageView imageView = cardView.findViewById(R.id.service_image);
        TextView nameView = cardView.findViewById(R.id.service_name);
        TextView descriptionView = cardView.findViewById(R.id.service_description);
        Button bookButton = cardView.findViewById(R.id.btn_book_service);

        nameView.setText(service.getName());
        descriptionView.setText(service.getDescription());

        Context context = getContext();
        if (context != null) {
            int imageResourceId = context.getResources().getIdentifier(service.getImage(), "drawable", context.getPackageName());
            if (imageResourceId != 0) {
                imageView.setImageResource(imageResourceId);
            }
        }

        bookButton.setOnClickListener(v -> openBooking(service.getName(), service.getCost(), service.getDeviceTypes()));

        servicesContainer.addView(cardView);
    }


    private List<Category> getSampleData() {
        List<Category> categories = new ArrayList<>();

        List<Service> smartphoneServices = Arrays.asList(
                new Service("Smartphone Repair", 1500, new String[]{"Apple", "Samsung", "OnePlus"}, "Common Issues: Screen replacement, battery issues, and more.\nSupported Brands: Apple, Samsung, OnePlus, etc.\n\n• Certified technicians\n• Genuine parts\n• Fast service\n\nPrice: LKR 1500.00 Onwards", "phone")
        );
        categories.add(new Category("Smartphone Services", smartphoneServices));

        List<Service> laptopServices = Arrays.asList(
                new Service("Laptop & PC Repair", 2500, new String[]{"Lenovo", "HP", "Dell", "Samsung"}, "Common Issues: Hardware upgrades, software issues, and diagnostics.\nSupported Brands: Lenovo, HP, Dell, Samsung, etc.\n\n• Expert diagnosis\n• All brands supported\n• Quick turnaround\n\nPrice: LKR 2500.00 Onwards", "laptop"),
                new Service("Data Recovery", 5000, new String[]{"HDD", "SSD", "SD Card"}, "Common Issues: Recovering lost or corrupted files from any device.\nDevice Types: HDD, SSD, SD Card, etc.\n\n• Certified experts\n• Secure process\n• High success rate\n\nPrice: LKR 5000.00 Onwards", "recovery"),
                new Service("Virus & Malware Removal", 2000, new String[]{"Laptop", "Desktop"}, "Common Issues: Complete removal of harmful software and security setup.\nDevice Types: Laptops, Desktops, etc.\n\n• All types of devices\n• Quick and effective\n• Security ensured\n\nPrice: LKR 2000.00 Onwards", "virus")
        );
        categories.add(new Category("Laptop Services", laptopServices));

        List<Service> homeApplianceServices = Arrays.asList(
                new Service("Television Repair", 3000, new String[]{"LED", "OLED", "QLED"}, "Common Issues: Screen issues, sound problems, and more.\nDevice Types: LED, OLED, QLED, etc.\n\n• All brands\n• In-home service\n• Quick repair\n\nPrice: LKR 3000.00 Onwards", "tv"),
                new Service("Air Conditioner Repair", 2000, new String[]{"Split AC", "Window AC"}, "Common Issues: Cooling problems, gas refilling, and general service.\nDevice Types: Split AC, Window AC, etc.\n\n• All brands\n• Certified technicians\n• 1-year warranty\n\nPrice: LKR 2000.00 Onwards", "condition"),
                new Service("Refrigerator Repair", 2500, new String[]{"Single door", "Double door"}, "Common Issues: Not cooling, freezer issues, and strange noises.\nDevice Types: Single door, Double door, etc.\n\n• All brands\n• Expert technicians\n• 1-year warranty\n\nPrice: LKR 2500.00 Onwards", "frige"),
                new Service("Washing Machine Repair", 1800, new String[]{"Top load", "Front load"}, "Common Issues: Drum not spinning, water leakage, and electronic faults.\nDevice Types: Top load, Front load, etc.\n\n• All brands\n• Genuine parts\n• 1-year warranty\n\nPrice: LKR 1800.00 Onwards", "washing"),
                new Service("Microwave Oven Repair", 1200, new String[]{"Solo", "Grill", "Convection"}, "Common Issues: Not heating, turntable not working, and other issues.\nDevice Types: Solo, Grill, Convection, etc.\n\n• All brands\n• Doorstep service\n• 1-year warranty\n\nPrice: LKR 1200.00 Onwards", "oven"),
                new Service("Water Purifier Repair", 1000, new String[]{"RO", "UV", "UF"}, "Common Issues: Not dispensing water, bad taste or smell, and leakage.\nDevice Types: RO, UV, UF, etc.\n\n• All brands\n• Genuine filters\n• Regular maintenance\n\nPrice: LKR 1000.00 Onwards", "water"),
                new Service("CCTV Camera Installation & Repair", 3500, new String[]{"Dome", "Bullet", "PTZ"}, "Services: Installation, configuration, and repair of security cameras.\nDevice Types: Dome, Bullet, PTZ, etc.\n\n• All brands\n• Professional installation\n• Remote viewing setup\n\nPrice: LKR 3500.00 Onwards", "cctv"),
                new Service("Printer Repair", 1500, new String[]{"Inkjet", "Laser", "All-in-one"}, "Common Issues: Paper jams, connectivity issues, and poor print quality.\nDevice Types: Inkjet, Laser, All-in-one, etc.\n\n• All brands\n• Expert technicians\n• Quick service\n\nPrice: LKR 1500.00 Onwards", "printer"),
                new Service("Home Theatre Installation", 4000, new String[]{"5.1", "7.1", "Dolby Atmos"}, "Services: Setup and configuration of audio and video equipment.\nDevice Types: 5.1, 7.1, Dolby Atmos, etc.\n\n• Professional setup\n• Cable management\n• Sound calibration\n\nPrice: LKR 4000.00 Onwards", "home")
        );
        categories.add(new Category("Home Appliances", homeApplianceServices));

        List<Service> otherServices = Arrays.asList(
                new Service("Smart Home Installation", 3000, new String[]{"Smart lights", "Echo speakers"}, "Services: Installation and setup of smart devices in your home.\nDevice Types: Smart lights, Echo speakers, etc.\n\n• All major brands\n• Seamless integration\n• Personalized setup\n\nPrice: LKR 3000.00 Onwards", "smart"),
                new Service("Gaming Console Repair", 3500, new String[]{"PlayStation", "Xbox", "Nintendo"}, "Common Issues: Not turning on, disc read errors, and overheating issues.\nDevice Types: PlayStation, Xbox, Nintendo, etc.\n\n• All generations\n• Expert technicians\n• Quick turnaround\n\nPrice: LKR 3500.00 Onwards", "game"),
                new Service("Drone Repair", 4000, new String[]{"DJI", "Parrot"}, "Common Issues: Broken propellers, camera issues, and connectivity problems.\nDevice Types: DJI, Parrot, etc.\n\n• All major brands\n• Genuine parts\n• Quick turnaround\n\nPrice: LKR 4000.00 Onwards", "drone")
        );
        categories.add(new Category("Others", otherServices));

        return categories;
    }

    private void openBooking(String serviceName, int serviceCost, String[] deviceTypes) {
        if (getActivity() == null) {
            return;
        }
        Intent intent = new Intent(getActivity(), BookingActivity.class);
        intent.putExtra("serviceName", serviceName);
        intent.putExtra("serviceCost", serviceCost);
        intent.putExtra("deviceTypes", deviceTypes);
        startActivity(intent);
    }
}
