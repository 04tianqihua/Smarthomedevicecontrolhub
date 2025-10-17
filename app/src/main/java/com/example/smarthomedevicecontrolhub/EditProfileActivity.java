package com.example.smarthomedevicecontrolhub;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.smarthomedevicecontrolhub.database.DatabaseHelper;
import com.example.smarthomedevicecontrolhub.utils.SharedPreferencesUtil;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class EditProfileActivity extends AppCompatActivity {

    private MaterialToolbar toolbar;
    private TextInputEditText etUsername, etEmail, etPhone;
    private MaterialButton btnSave;

    private DatabaseHelper databaseHelper;
    private SharedPreferencesUtil sharedPreferencesUtil;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        databaseHelper = new DatabaseHelper(this);
        sharedPreferencesUtil = new SharedPreferencesUtil(this);

        toolbar = findViewById(R.id.toolbar);
        etUsername = findViewById(R.id.et_username);
        etEmail = findViewById(R.id.et_email);
        etPhone = findViewById(R.id.et_phone);
        btnSave = findViewById(R.id.btn_save);

        toolbar.setNavigationOnClickListener(v -> finish());

        loadUserInfo();

        btnSave.setOnClickListener(v -> saveUserInfo());
    }

    private void loadUserInfo() {
        String username = sharedPreferencesUtil.getUsername();
        Cursor cursor = databaseHelper.getUserInfo(username);

        if (cursor != null && cursor.moveToFirst()) {
            etUsername.setText(username);
            String email = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_EMAIL));
            String phone = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PHONE));

            etEmail.setText(email);
            etPhone.setText(phone);
            cursor.close();
        }
    }

    private void saveUserInfo() {
        String username = sharedPreferencesUtil.getUsername();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();

        if (databaseHelper.updateUserInfo(username, email, phone)) {
            Toast.makeText(this, "个人信息已更新", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "更新失败", Toast.LENGTH_SHORT).show();
        }
    }
}
