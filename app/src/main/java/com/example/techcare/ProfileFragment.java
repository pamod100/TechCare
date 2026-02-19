package com.example.techcare;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import com.example.techcare.db.AppDatabase;
import com.example.techcare.db.User;
import de.hdodenhof.circleimageview.CircleImageView;

public class ProfileFragment extends Fragment {
    private static final String TAG = "ProfileFragment";
    private TextView tvProfileName;
    private CircleImageView ivProfileImage;
    private ImageView ivAddPhoto;
    private User currentUser;

    private final ActivityResultLauncher<Intent> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (getView() == null || !isAdded() || getActivity() == null) return;

                if (result.getResultCode() == AppCompatActivity.RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    if (uri != null) {
                        try {
                            final int takeFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION;
                            getActivity().getContentResolver().takePersistableUriPermission(uri, takeFlags);

                            if (ivProfileImage != null) {
                                ivProfileImage.setImageURI(uri);
                            }
                            saveImageUri(uri);
                        } catch (SecurityException e) {
                            Log.e(TAG, "Failed to take persistable URI permission.", e);
                        }
                    }
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvProfileName = view.findViewById(R.id.tvProfileName);
        ivProfileImage = view.findViewById(R.id.ivProfileImage);
        ivAddPhoto = view.findViewById(R.id.iv_add_photo);
        LinearLayout layoutManageProfile = view.findViewById(R.id.layoutManageProfile);
        LinearLayout layoutMyBookings = view.findViewById(R.id.layoutMyBookings);
        LinearLayout layoutSupportCentre = view.findViewById(R.id.layoutSupportCentre);
        LinearLayout layoutTerms = view.findViewById(R.id.layoutTerms);
        LinearLayout layoutFaqs = view.findViewById(R.id.layoutFaqs);
        Button btnLogout = view.findViewById(R.id.btnLogout);

        loadUserData();

        if (layoutManageProfile != null) {
            layoutManageProfile.setOnClickListener(v -> {
                if (getActivity() != null) {
                    Intent intent = new Intent(getActivity(), ManageProfileActivity.class);
                    startActivity(intent);
                }
            });
        }

        if (layoutMyBookings != null) {
            layoutMyBookings.setOnClickListener(v -> {
                if (getParentFragmentManager() != null) {
                    getParentFragmentManager().beginTransaction()
                            .replace(R.id.fragment_container, new BookingsFragment())
                            .addToBackStack(null)
                            .commit();
                }
            });
        }

        if (layoutSupportCentre != null) {
            layoutSupportCentre.setOnClickListener(v -> {
                if (getActivity() != null) {
                    Intent intent = new Intent(getActivity(), SupportCentreActivity.class);
                    startActivity(intent);
                }
            });
        }

        if (layoutTerms != null) {
            layoutTerms.setOnClickListener(v -> {
                if (getActivity() != null) {
                    Intent intent = new Intent(getActivity(), TermsAndConditionsActivity.class);
                    startActivity(intent);
                }
            });
        }

        if (layoutFaqs != null) {
            layoutFaqs.setOnClickListener(v -> {
                if (getActivity() != null) {
                    Intent intent = new Intent(getActivity(), FaqsActivity.class);
                    startActivity(intent);
                }
            });
        }

        if (ivAddPhoto != null) {
            ivAddPhoto.setOnClickListener(v -> openGallery());
            ivAddPhoto.setOnLongClickListener(v -> {
                removeImage();
                return true;
            });
        }

        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> logout());
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        loadUserData();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        tvProfileName = null;
        ivProfileImage = null;
        ivAddPhoto = null;
        currentUser = null;
    }

    private void loadUserData() {
        if (getView() == null || getActivity() == null) {
            return;
        }

        SharedPreferences prefs = getActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        int userId = prefs.getInt("USER_ID", -1);
        if (userId == -1) {
            if (tvProfileName != null) {
                tvProfileName.setText("Not Logged In");
            }
            return;
        }

        AppDatabase.databaseWriteExecutor.execute(() -> {
            Context context = getContext();
            if (context == null) return;

            AppDatabase db = AppDatabase.getDatabase(context);
            currentUser = db.appDao().getUserById(userId);

            new Handler(Looper.getMainLooper()).post(() -> {
                if (getView() != null && isAdded()) {
                    if (currentUser != null) {
                        if (tvProfileName != null) {
                            tvProfileName.setText(currentUser.fullName != null && !currentUser.fullName.isEmpty() ? currentUser.fullName : "No Name Provided");
                        }

                        if (ivProfileImage != null && currentUser.profileImageUri != null) {
                            try {
                                Uri imageUri = Uri.parse(currentUser.profileImageUri);
                                getContext().getContentResolver().openInputStream(imageUri).close();
                                ivProfileImage.setImageURI(imageUri);
                            } catch (Exception e) {
                                Log.e(TAG, "Failed to load image URI. It may be invalid.", e);
                                ivProfileImage.setImageResource(R.mipmap.ic_launcher);
                            }
                        } else if (ivProfileImage != null) {
                            ivProfileImage.setImageResource(R.mipmap.ic_launcher);
                        }
                    } else {
                        if (tvProfileName != null) {
                            tvProfileName.setText("User Not Found");
                        }
                    }
                }
            });
        });
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        galleryLauncher.launch(intent);
    }

    private void saveImageUri(Uri uri) {
        if (currentUser != null) {
            currentUser.profileImageUri = uri.toString();
            AppDatabase.databaseWriteExecutor.execute(() -> {
                AppDatabase db = AppDatabase.getDatabase(getContext());
                db.appDao().updateUser(currentUser);
            });
        }
    }

    private void removeImage() {
        if (ivProfileImage != null) {
            ivProfileImage.setImageResource(R.mipmap.ic_launcher);
        }
        if (currentUser != null) {
            currentUser.profileImageUri = null;
            AppDatabase.databaseWriteExecutor.execute(() -> {
                AppDatabase db = AppDatabase.getDatabase(getContext());
                db.appDao().updateUser(currentUser);
            });
        }
    }

    private void logout() {
        if (getActivity() != null) {
            SharedPreferences prefs = getActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            editor.clear();
            editor.apply();

            Intent intent = new Intent(getActivity(), GetStartedActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        }
    }
}
