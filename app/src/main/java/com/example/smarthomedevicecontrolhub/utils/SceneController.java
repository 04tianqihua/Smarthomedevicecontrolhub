package com.example.smarthomedevicecontrolhub.utils;

import android.content.Context;

import com.example.smarthomedevicecontrolhub.database.DatabaseHelper;

import java.util.HashMap;
import java.util.Map;

/**
 * 场景控制器
 * 管理场景与设备的对应关系
 */
public class SceneController {

    private final DatabaseHelper databaseHelper;
    private final int userId;

    // 场景与设备的映射关系
    private static final Map<String, SceneConfig> sceneConfigs = new HashMap<>();

    static {
        // 回家模式：开启客厅灯、客厅空调、客厅电视
        sceneConfigs.put("回家模式", new SceneConfig(
                new String[]{"客厅灯", "客厅空调", "客厅电视"},
                new String[]{}
        ));

        // 离家模式：关闭所有灯、关闭所有空调、开启门口摄像头
        sceneConfigs.put("离家模式", new SceneConfig(
                new String[]{"门口摄像头"},
                new String[]{"客厅灯", "卧室灯", "书房灯", "客厅空调", "卧室空调", "客厅电视"}
        ));

        // 睡眠模式：关闭所有灯、关闭客厅电视、开启卧室空调
        sceneConfigs.put("睡眠模式", new SceneConfig(
                new String[]{"卧室空调"},
                new String[]{"客厅灯", "卧室灯", "书房灯", "客厅电视", "智能音箱"}
        ));

        // 影院模式：关闭客厅灯、开启客厅电视、开启智能音箱
        sceneConfigs.put("影院模式", new SceneConfig(
                new String[]{"客厅电视", "智能音箱", "客厅空调"},
                new String[]{"客厅灯"}
        ));

        // 阅读模式：开启书房灯、关闭电视、关闭音箱
        sceneConfigs.put("阅读模式", new SceneConfig(
                new String[]{"书房灯", "客厅窗帘"},
                new String[]{"客厅电视", "智能音箱", "客厅灯"}
        ));

        // 聚会模式：开启所有灯、开启智能音箱、开启客厅空调
        sceneConfigs.put("聚会模式", new SceneConfig(
                new String[]{"客厅灯", "卧室灯", "书房灯", "智能音箱", "客厅空调"},
                new String[]{"客厅电视"}
        ));
    }

    public SceneController(Context context, int userId) {
        this.databaseHelper = new DatabaseHelper(context);
        this.userId = userId;
    }

    /**
     * 启动场景
     */
    public String activateScene(String sceneName) {
        SceneConfig config = sceneConfigs.get(sceneName);
        if (config == null) {
            return "未知场景";
        }

        // 开启指定设备
        if (config.devicesToTurnOn.length > 0) {
            databaseHelper.updateMultipleDeviceStatus(config.devicesToTurnOn, userId, 1);
        }

        // 关闭指定设备
        if (config.devicesToTurnOff.length > 0) {
            databaseHelper.updateMultipleDeviceStatus(config.devicesToTurnOff, userId, 0);
        }

        return getSceneActivationMessage(config);
    }

    /**
     * 关闭场景
     */
    public String deactivateScene(String sceneName) {
        SceneConfig config = sceneConfigs.get(sceneName);
        if (config == null) {
            return "未知场景";
        }

        // 关闭之前开启的设备
        if (config.devicesToTurnOn.length > 0) {
            databaseHelper.updateMultipleDeviceStatus(config.devicesToTurnOn, userId, 0);
        }

        // 开启之前关闭的设备（部分设备）
        // 注意：为了避免混乱，关闭场景时只关闭之前开启的设备
        return getSceneDeactivationMessage(config);
    }

    /**
     * 获取场景启动消息
     */
    private String getSceneActivationMessage(SceneConfig config) {
        StringBuilder message = new StringBuilder();

        if (config.devicesToTurnOn.length > 0) {
            message.append("已开启：");
            for (int i = 0; i < config.devicesToTurnOn.length; i++) {
                message.append(config.devicesToTurnOn[i]);
                if (i < config.devicesToTurnOn.length - 1) {
                    message.append("、");
                }
            }
        }

        if (config.devicesToTurnOff.length > 0) {
            if (message.length() > 0) {
                message.append("\n");
            }
            message.append("已关闭：");
            for (int i = 0; i < config.devicesToTurnOff.length; i++) {
                message.append(config.devicesToTurnOff[i]);
                if (i < config.devicesToTurnOff.length - 1) {
                    message.append("、");
                }
            }
        }

        return message.toString();
    }

    /**
     * 获取场景关闭消息
     */
    private String getSceneDeactivationMessage(SceneConfig config) {
        if (config.devicesToTurnOn.length > 0) {
            StringBuilder message = new StringBuilder("已关闭：");
            for (int i = 0; i < config.devicesToTurnOn.length; i++) {
                message.append(config.devicesToTurnOn[i]);
                if (i < config.devicesToTurnOn.length - 1) {
                    message.append("、");
                }
            }
            return message.toString();
        }
        return "场景已关闭";
    }

    /**
     * 场景配置类
     */
    private static class SceneConfig {
        String[] devicesToTurnOn;   // 要开启的设备
        String[] devicesToTurnOff;  // 要关闭的设备

        SceneConfig(String[] devicesToTurnOn, String[] devicesToTurnOff) {
            this.devicesToTurnOn = devicesToTurnOn;
            this.devicesToTurnOff = devicesToTurnOff;
        }
    }
}
