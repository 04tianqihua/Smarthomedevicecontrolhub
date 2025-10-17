package com.example.smarthomedevicecontrolhub.fragments;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.smarthomedevicecontrolhub.R;
import com.example.smarthomedevicecontrolhub.database.DatabaseHelper;
import com.example.smarthomedevicecontrolhub.models.Device;
import com.example.smarthomedevicecontrolhub.utils.SharedPreferencesUtil;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textview.MaterialTextView;

import java.util.HashMap;
import java.util.Map;

public class StatisticsFragment extends Fragment {

    private MaterialTextView tvTotalDevices, tvActiveDevices;
    private LinearLayout layoutDeviceStats;
    private DatabaseHelper databaseHelper;
    private SharedPreferencesUtil sharedPreferencesUtil;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_statistics, container, false);

        databaseHelper = new DatabaseHelper(requireContext());
        sharedPreferencesUtil = new SharedPreferencesUtil(requireContext());

        tvTotalDevices = view.findViewById(R.id.tv_total_devices);
        tvActiveDevices = view.findViewById(R.id.tv_active_devices);
        layoutDeviceStats = view.findViewById(R.id.layout_device_stats);

        loadStatistics();

        return view;
    }

    private void loadStatistics() {
        int userId = sharedPreferencesUtil.getUserId();
        Cursor cursor = databaseHelper.getUserDevices(userId);

        int totalDevices = 0;
        int activeDevices = 0;
        Map<String, Integer> deviceTypeCount = new HashMap<>();
        Map<String, Integer> deviceTypeActive = new HashMap<>();

        if (cursor != null && cursor.moveToFirst()) {
            do {
                totalDevices++;
                String type = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DEVICE_TYPE));
                int status = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DEVICE_STATUS));

                // 统计各类设备数量
                deviceTypeCount.put(type, deviceTypeCount.getOrDefault(type, 0) + 1);

                if (status == 1) {
                    activeDevices++;
                    deviceTypeActive.put(type, deviceTypeActive.getOrDefault(type, 0) + 1);
                }
            } while (cursor.moveToNext());
            cursor.close();
        }

        // 更新概览数据
        tvTotalDevices.setText(String.valueOf(totalDevices));
        tvActiveDevices.setText(String.valueOf(activeDevices));

        // 显示各类设备统计
        displayDeviceTypeStats(deviceTypeCount, deviceTypeActive);
    }

    private void displayDeviceTypeStats(Map<String, Integer> typeCount, Map<String, Integer> typeActive) {
        // 清除之前的统计（保留标题）
        int childCount = layoutDeviceStats.getChildCount();
        if (childCount > 1) {
            layoutDeviceStats.removeViews(1, childCount - 1);
        }

        // 为每种设备类型添加统计
        for (Map.Entry<String, Integer> entry : typeCount.entrySet()) {
            String type = entry.getKey();
            int total = entry.getValue();
            int active = typeActive.getOrDefault(type, 0);
            int percentage = total > 0 ? (active * 100 / total) : 0;

            addDeviceStatItem(type, percentage);
        }

        // 如果没有设备，显示提示
        if (typeCount.isEmpty()) {
            MaterialTextView tvNoData = new MaterialTextView(requireContext());
            tvNoData.setText("暂无设备数据");
            tvNoData.setTextSize(14);
            tvNoData.setPadding(0, 24, 0, 0);
            layoutDeviceStats.addView(tvNoData);
        }
    }

    private void addDeviceStatItem(String deviceType, int percentage) {
        View itemView = LayoutInflater.from(requireContext()).inflate(R.layout.item_device_stat, layoutDeviceStats, false);

        ImageView ivIcon = itemView.findViewById(R.id.iv_stat_icon);
        MaterialTextView tvType = itemView.findViewById(R.id.tv_stat_type);
        LinearProgressIndicator progressIndicator = itemView.findViewById(R.id.progress_stat);
        MaterialTextView tvPercentage = itemView.findViewById(R.id.tv_stat_percentage);

        // 创建临时设备对象获取图标
        Device tempDevice = new Device(0, "", deviceType, false);
        ivIcon.setImageResource(tempDevice.getIconResId());

        tvType.setText(deviceType);
        progressIndicator.setProgress(percentage);
        tvPercentage.setText(percentage + "%");

        layoutDeviceStats.addView(itemView);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadStatistics();
    }
}
