package com.example.smarthomedevicecontrolhub.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smarthomedevicecontrolhub.R;
import com.example.smarthomedevicecontrolhub.models.Device;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textview.MaterialTextView;

import java.util.List;

public class DeviceAdapter extends RecyclerView.Adapter<DeviceAdapter.DeviceViewHolder> {

    private final List<Device> deviceList;
    private OnDeviceClickListener clickListener;
    private OnDeviceStatusChangeListener statusChangeListener;

    public interface OnDeviceClickListener {
        void onDeviceClick(Device device);
    }

    public interface OnDeviceStatusChangeListener {
        void onStatusChange(Device device, boolean isChecked);
    }

    public DeviceAdapter(List<Device> deviceList) {
        this.deviceList = deviceList;
    }

    public void setOnDeviceClickListener(OnDeviceClickListener listener) {
        this.clickListener = listener;
    }

    public void setOnDeviceStatusChangeListener(OnDeviceStatusChangeListener listener) {
        this.statusChangeListener = listener;
    }

    @NonNull
    @Override
    public DeviceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_device, parent, false);
        return new DeviceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DeviceViewHolder holder, int position) {
        Device device = deviceList.get(position);
        holder.bind(device);
    }

    @Override
    public int getItemCount() {
        return deviceList.size();
    }

    class DeviceViewHolder extends RecyclerView.ViewHolder {
        private final ImageView ivDeviceIcon;
        private final MaterialTextView tvDeviceName;
        private final MaterialTextView tvDeviceType;
        private final SwitchMaterial switchDeviceStatus;

        public DeviceViewHolder(@NonNull View itemView) {
            super(itemView);
            ivDeviceIcon = itemView.findViewById(R.id.iv_device_icon);
            tvDeviceName = itemView.findViewById(R.id.tv_device_name);
            tvDeviceType = itemView.findViewById(R.id.tv_device_type);
            switchDeviceStatus = itemView.findViewById(R.id.switch_device_status);
        }

        public void bind(Device device) {
            tvDeviceName.setText(device.getName());
            tvDeviceType.setText(device.getType());
            ivDeviceIcon.setImageResource(device.getIconResId());
            switchDeviceStatus.setChecked(device.isStatus());

            // 点击整个卡片查看详情
            itemView.setOnClickListener(v -> {
                if (clickListener != null) {
                    clickListener.onDeviceClick(device);
                }
            });

            // 开关状态改变
            switchDeviceStatus.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (statusChangeListener != null && buttonView.isPressed()) {
                    statusChangeListener.onStatusChange(device, isChecked);
                }
            });
        }
    }
}
