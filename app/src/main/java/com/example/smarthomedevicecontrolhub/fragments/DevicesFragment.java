package com.example.smarthomedevicecontrolhub.fragments;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smarthomedevicecontrolhub.DeviceDetailActivity;
import com.example.smarthomedevicecontrolhub.R;
import com.example.smarthomedevicecontrolhub.adapters.DeviceAdapter;
import com.example.smarthomedevicecontrolhub.database.DatabaseHelper;
import com.example.smarthomedevicecontrolhub.models.Device;
import com.example.smarthomedevicecontrolhub.utils.SharedPreferencesUtil;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class DevicesFragment extends Fragment {

    private RecyclerView rvDevices;
    private FloatingActionButton fabAddDevice;
    private DeviceAdapter deviceAdapter;
    private List<Device> deviceList;
    private DatabaseHelper databaseHelper;
    private SharedPreferencesUtil sharedPreferencesUtil;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_devices, container, false);

        databaseHelper = new DatabaseHelper(requireContext());
        sharedPreferencesUtil = new SharedPreferencesUtil(requireContext());

        rvDevices = view.findViewById(R.id.rv_devices);
        fabAddDevice = view.findViewById(R.id.fab_add_device);

        setupRecyclerView();
        loadDevices();

        fabAddDevice.setOnClickListener(v -> addSampleDevice());

        return view;
    }

    private void setupRecyclerView() {
        deviceList = new ArrayList<>();
        deviceAdapter = new DeviceAdapter(deviceList);
        rvDevices.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvDevices.setAdapter(deviceAdapter);

        // 设置点击监听
        deviceAdapter.setOnDeviceClickListener(device -> {
            Intent intent = new Intent(requireContext(), DeviceDetailActivity.class);
            intent.putExtra("device_id", device.getId());
            intent.putExtra("device_name", device.getName());
            intent.putExtra("device_type", device.getType());
            intent.putExtra("device_status", device.isStatus());
            startActivity(intent);
        });

        deviceAdapter.setOnDeviceStatusChangeListener((device, isChecked) -> {
            device.setStatus(isChecked);
            databaseHelper.updateDeviceStatus(device.getId(), isChecked ? 1 : 0);
            Toast.makeText(requireContext(),
                    device.getName() + " " + (isChecked ? "已开启" : "已关闭"),
                    Toast.LENGTH_SHORT).show();
        });
    }

    private void loadDevices() {
        deviceList.clear();
        int userId = sharedPreferencesUtil.getUserId();
        Cursor cursor = databaseHelper.getUserDevices(userId);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DEVICE_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DEVICE_NAME));
                String type = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DEVICE_TYPE));
                int status = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DEVICE_STATUS));

                deviceList.add(new Device(id, name, type, status == 1));
            } while (cursor.moveToNext());
            cursor.close();
        }

        // 如果没有设备，初始化预设设备
        if (deviceList.isEmpty()) {
            initializeDefaultDevices(userId);
        }

        deviceAdapter.notifyDataSetChanged();
    }

    /**
     * 初始化预设设备
     */
    private void initializeDefaultDevices(int userId) {
        // 预设设备列表：设备名称和设备类型
        String[][] defaultDevices = {
                {"客厅灯", "智能灯"},
                {"卧室灯", "智能灯"},
                {"书房灯", "智能灯"},
                {"客厅窗帘", "智能窗帘"},
                {"卧室窗帘", "智能窗帘"},
                {"客厅空调", "空调"},
                {"卧室空调", "空调"},
                {"客厅电视", "电视"},
                {"智能音箱", "音箱"},
                {"门口摄像头", "摄像头"}
        };

        for (String[] device : defaultDevices) {
            databaseHelper.addDevice(device[0], device[1], userId);
        }

        // 重新加载设备列表
        loadDevices();
    }

    private void addSampleDevice() {
        int userId = sharedPreferencesUtil.getUserId();
        String[] deviceTypes = {"智能灯", "智能窗帘", "空调", "电视", "音箱", "摄像头"};
        String[] deviceNames = {"客厅灯", "卧室窗帘", "客厅空调", "客厅电视", "智能音箱", "门口摄像头"};

        int randomIndex = (int) (Math.random() * deviceTypes.length);
        String deviceName = deviceNames[randomIndex];
        String deviceType = deviceTypes[randomIndex];

        if (databaseHelper.addDevice(deviceName, deviceType, userId)) {
            loadDevices();
            Toast.makeText(requireContext(), "添加设备成功", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        loadDevices();
    }
}
