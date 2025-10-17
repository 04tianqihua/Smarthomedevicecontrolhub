package com.example.smarthomedevicecontrolhub;

import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.smarthomedevicecontrolhub.database.DatabaseHelper;
import com.example.smarthomedevicecontrolhub.models.Device;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textview.MaterialTextView;

public class DeviceDetailActivity extends AppCompatActivity {

    private MaterialToolbar toolbar;
    private ImageView ivDeviceIcon;
    private MaterialTextView tvDeviceName, tvDeviceType;
    private SwitchMaterial switchDeviceStatus;
    private MaterialButton btnDeleteDevice;

    private DatabaseHelper databaseHelper;
    private int deviceId;
    private String deviceName;
    private String deviceType;
    private boolean deviceStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_device_detail);

        databaseHelper = new DatabaseHelper(this);

        // 获取传递的数据
        deviceId = getIntent().getIntExtra("device_id", -1);
        deviceName = getIntent().getStringExtra("device_name");
        deviceType = getIntent().getStringExtra("device_type");
        deviceStatus = getIntent().getBooleanExtra("device_status", false);

        // 绑定视图
        toolbar = findViewById(R.id.toolbar);
        ivDeviceIcon = findViewById(R.id.iv_device_icon);
        tvDeviceName = findViewById(R.id.tv_device_name);
        tvDeviceType = findViewById(R.id.tv_device_type);
        switchDeviceStatus = findViewById(R.id.switch_device_status);
        btnDeleteDevice = findViewById(R.id.btn_delete_device);

        // 设置返回按钮
        toolbar.setNavigationOnClickListener(v -> finish());

        // 显示设备信息
        tvDeviceName.setText(deviceName);
        tvDeviceType.setText(deviceType);
        switchDeviceStatus.setChecked(deviceStatus);

        // 设置设备图标
        Device device = new Device(deviceId, deviceName, deviceType, deviceStatus);
        ivDeviceIcon.setImageResource(device.getIconResId());

        // 开关状态改变
        switchDeviceStatus.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (buttonView.isPressed()) {
                databaseHelper.updateDeviceStatus(deviceId, isChecked ? 1 : 0);
                Toast.makeText(this,
                        deviceName + " " + (isChecked ? "已开启" : "已关闭"),
                        Toast.LENGTH_SHORT).show();
            }
        });

        // 删除设备
        btnDeleteDevice.setOnClickListener(v -> showDeleteDialog());
    }

    private void showDeleteDialog() {
        new AlertDialog.Builder(this)
                .setTitle("删除设备")
                .setMessage("确定要删除 " + deviceName + " 吗？")
                .setPositiveButton(R.string.confirm, (dialog, which) -> {
                    if (databaseHelper.deleteDevice(deviceId)) {
                        Toast.makeText(this, "设备已删除", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
