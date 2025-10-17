package com.example.smarthomedevicecontrolhub;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.smarthomedevicecontrolhub.database.DatabaseHelper;
import com.example.smarthomedevicecontrolhub.utils.SharedPreferencesUtil;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class ChangePasswordActivity extends AppCompatActivity {

    private MaterialToolbar toolbar;
    private TextInputEditText etOldPassword, etNewPassword, etConfirmNewPassword;
    private MaterialButton btnChangePassword;

    private DatabaseHelper databaseHelper;
    private SharedPreferencesUtil sharedPreferencesUtil;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        databaseHelper = new DatabaseHelper(this);
        sharedPreferencesUtil = new SharedPreferencesUtil(this);

        toolbar = findViewById(R.id.toolbar);
        etOldPassword = findViewById(R.id.et_old_password);
        etNewPassword = findViewById(R.id.et_new_password);
        etConfirmNewPassword = findViewById(R.id.et_confirm_new_password);
        btnChangePassword = findViewById(R.id.btn_change_password);

        toolbar.setNavigationOnClickListener(v -> finish());

        btnChangePassword.setOnClickListener(v -> changePassword());
    }

    private void changePassword() {
        String oldPassword = etOldPassword.getText().toString().trim();
        String newPassword = etNewPassword.getText().toString().trim();
        String confirmNewPassword = etConfirmNewPassword.getText().toString().trim();

        if (TextUtils.isEmpty(oldPassword)) {
            Toast.makeText(this, "请输入旧密码", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(newPassword)) {
            Toast.makeText(this, R.string.password_empty, Toast.LENGTH_SHORT).show();
            return;
        }

        if (!newPassword.equals(confirmNewPassword)) {
            Toast.makeText(this, R.string.password_mismatch, Toast.LENGTH_SHORT).show();
            return;
        }

        String username = sharedPreferencesUtil.getUsername();
        if (databaseHelper.updatePassword(username, oldPassword, newPassword)) {
            Toast.makeText(this, R.string.password_changed, Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, R.string.old_password_wrong, Toast.LENGTH_SHORT).show();
        }
    }
}
