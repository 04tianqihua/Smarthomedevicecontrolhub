package com.example.smarthomedevicecontrolhub.fragments;

import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.smarthomedevicecontrolhub.ChangePasswordActivity;
import com.example.smarthomedevicecontrolhub.EditProfileActivity;
import com.example.smarthomedevicecontrolhub.LoginActivity;
import com.example.smarthomedevicecontrolhub.R;
import com.example.smarthomedevicecontrolhub.database.DatabaseHelper;
import com.example.smarthomedevicecontrolhub.utils.SharedPreferencesUtil;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textview.MaterialTextView;

public class ProfileFragment extends Fragment {

    private MaterialTextView tvUsername, tvEmail;
    private MaterialCardView cardPersonalInfo, cardChangePassword, cardLogout;
    private SharedPreferencesUtil sharedPreferencesUtil;
    private DatabaseHelper databaseHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        sharedPreferencesUtil = new SharedPreferencesUtil(requireContext());
        databaseHelper = new DatabaseHelper(requireContext());

        tvUsername = view.findViewById(R.id.tv_username);
        tvEmail = view.findViewById(R.id.tv_email);
        cardPersonalInfo = view.findViewById(R.id.card_personal_info);
        cardChangePassword = view.findViewById(R.id.card_change_password);
        cardLogout = view.findViewById(R.id.card_logout);

        loadUserInfo();

        cardPersonalInfo.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), EditProfileActivity.class);
            startActivity(intent);
        });

        cardChangePassword.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), ChangePasswordActivity.class);
            startActivity(intent);
        });

        cardLogout.setOnClickListener(v -> showLogoutDialog());

        return view;
    }

    private void loadUserInfo() {
        String username = sharedPreferencesUtil.getUsername();
        tvUsername.setText(username);

        Cursor cursor = databaseHelper.getUserInfo(username);
        if (cursor != null && cursor.moveToFirst()) {
            String email = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_EMAIL));
            tvEmail.setText(email != null && !email.isEmpty() ? email : "未设置邮箱");
            cursor.close();
        }
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.logout)
                .setMessage(R.string.logout_confirm)
                .setPositiveButton(R.string.confirm, (dialog, which) -> logout())
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void logout() {
        sharedPreferencesUtil.clearLoginInfo();
        Intent intent = new Intent(requireContext(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadUserInfo();
    }
}
