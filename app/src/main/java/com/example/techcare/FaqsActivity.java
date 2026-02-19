package com.example.techcare;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class FaqsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_faqs);

        LinearLayout faq1Layout = findViewById(R.id.faq_1_layout);
        TextView faq1Answer = findViewById(R.id.faq_1_answer);
        ImageView faq1Arrow = findViewById(R.id.faq_1_arrow);

        LinearLayout faq2Layout = findViewById(R.id.faq_2_layout);
        TextView faq2Answer = findViewById(R.id.faq_2_answer);
        ImageView faq2Arrow = findViewById(R.id.faq_2_arrow);

        LinearLayout faq3Layout = findViewById(R.id.faq_3_layout);
        TextView faq3Answer = findViewById(R.id.faq_3_answer);
        ImageView faq3Arrow = findViewById(R.id.faq_3_arrow);

        LinearLayout faq4Layout = findViewById(R.id.faq_4_layout);
        TextView faq4Answer = findViewById(R.id.faq_4_answer);
        ImageView faq4Arrow = findViewById(R.id.faq_4_arrow);

        LinearLayout faq5Layout = findViewById(R.id.faq_5_layout);
        TextView faq5Answer = findViewById(R.id.faq_5_answer);
        ImageView faq5Arrow = findViewById(R.id.faq_5_arrow);

        LinearLayout faq6Layout = findViewById(R.id.faq_6_layout);
        TextView faq6Answer = findViewById(R.id.faq_6_answer);
        ImageView faq6Arrow = findViewById(R.id.faq_6_arrow);

        LinearLayout faq7Layout = findViewById(R.id.faq_7_layout);
        TextView faq7Answer = findViewById(R.id.faq_7_answer);
        ImageView faq7Arrow = findViewById(R.id.faq_7_arrow);

        LinearLayout faq8Layout = findViewById(R.id.faq_8_layout);
        TextView faq8Answer = findViewById(R.id.faq_8_answer);
        ImageView faq8Arrow = findViewById(R.id.faq_8_arrow);

        LinearLayout faq9Layout = findViewById(R.id.faq_9_layout);
        TextView faq9Answer = findViewById(R.id.faq_9_answer);
        ImageView faq9Arrow = findViewById(R.id.faq_9_arrow);

        LinearLayout faq10Layout = findViewById(R.id.faq_10_layout);
        TextView faq10Answer = findViewById(R.id.faq_10_answer);
        ImageView faq10Arrow = findViewById(R.id.faq_10_arrow);

        faq1Layout.setOnClickListener(v -> toggleFaq(faq1Answer, faq1Arrow));
        faq2Layout.setOnClickListener(v -> toggleFaq(faq2Answer, faq2Arrow));
        faq3Layout.setOnClickListener(v -> toggleFaq(faq3Answer, faq3Arrow));
        faq4Layout.setOnClickListener(v -> toggleFaq(faq4Answer, faq4Arrow));
        faq5Layout.setOnClickListener(v -> toggleFaq(faq5Answer, faq5Arrow));
        faq6Layout.setOnClickListener(v -> toggleFaq(faq6Answer, faq6Arrow));
        faq7Layout.setOnClickListener(v -> toggleFaq(faq7Answer, faq7Arrow));
        faq8Layout.setOnClickListener(v -> toggleFaq(faq8Answer, faq8Arrow));
        faq9Layout.setOnClickListener(v -> toggleFaq(faq9Answer, faq9Arrow));
        faq10Layout.setOnClickListener(v -> toggleFaq(faq10Answer, faq10Arrow));
    }

    private void toggleFaq(TextView answer, ImageView arrow) {
        if (answer.getVisibility() == View.GONE) {
            answer.setVisibility(View.VISIBLE);
            arrow.setImageResource(android.R.drawable.arrow_up_float);
        } else {
            answer.setVisibility(View.GONE);
            arrow.setImageResource(android.R.drawable.arrow_down_float);
        }
    }
}
