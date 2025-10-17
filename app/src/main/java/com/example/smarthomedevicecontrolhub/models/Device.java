package com.example.smarthomedevicecontrolhub.models;

public class Device {
    private int id;
    private String name;
    private String type;
    private boolean status;
    private int iconResId;

    public Device(int id, String name, String type, boolean status) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.status = status;
        this.iconResId = getIconForType(type);
    }

    private int getIconForType(String type) {
        switch (type) {
            case "智能灯":
                return com.example.smarthomedevicecontrolhub.R.drawable.ic_light;
            case "智能窗帘":
                return com.example.smarthomedevicecontrolhub.R.drawable.ic_curtain;
            case "空调":
                return com.example.smarthomedevicecontrolhub.R.drawable.ic_airconditioner;
            case "电视":
                return com.example.smarthomedevicecontrolhub.R.drawable.ic_tv;
            case "音箱":
                return com.example.smarthomedevicecontrolhub.R.drawable.ic_speaker;
            case "摄像头":
                return com.example.smarthomedevicecontrolhub.R.drawable.ic_camera;
            default:
                return com.example.smarthomedevicecontrolhub.R.drawable.ic_devices;
        }
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
        this.iconResId = getIconForType(type);
    }

    public boolean isStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    public int getIconResId() {
        return iconResId;
    }
}
