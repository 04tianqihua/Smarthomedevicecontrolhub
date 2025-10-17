package com.example.smarthomedevicecontrolhub.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * SharedPreferences工具类，用于保存登录状态等信息
 */
public class SharedPreferencesUtil {

    private static final String PREF_NAME = "SmartHomePrefs";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_SCENE_STATE_PREFIX = "scene_state_";

    private final SharedPreferences sharedPreferences;
    private final SharedPreferences.Editor editor;

    public SharedPreferencesUtil(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }

    /**
     * 保存登录状态
     */
    public void setLogin(boolean isLoggedIn, String username, int userId) {
        editor.putBoolean(KEY_IS_LOGGED_IN, isLoggedIn);
        editor.putString(KEY_USERNAME, username);
        editor.putInt(KEY_USER_ID, userId);
        editor.apply();
    }

    /**
     * 检查是否已登录
     */
    public boolean isLoggedIn() {
        return sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    /**
     * 获取当前登录的用户名
     */
    public String getUsername() {
        return sharedPreferences.getString(KEY_USERNAME, "");
    }

    /**
     * 获取当前登录的用户ID
     */
    public int getUserId() {
        return sharedPreferences.getInt(KEY_USER_ID, -1);
    }

    /**
     * 清除登录信息（退出登录）
     */
    public void clearLoginInfo() {
        editor.clear();
        editor.apply();
    }

    /**
     * 保存字符串值
     */
    public void putString(String key, String value) {
        editor.putString(key, value);
        editor.apply();
    }

    /**
     * 获取字符串值
     */
    public String getString(String key, String defaultValue) {
        return sharedPreferences.getString(key, defaultValue);
    }

    /**
     * 保存整型值
     */
    public void putInt(String key, int value) {
        editor.putInt(key, value);
        editor.apply();
    }

    /**
     * 获取整型值
     */
    public int getInt(String key, int defaultValue) {
        return sharedPreferences.getInt(key, defaultValue);
    }

    /**
     * 保存布尔值
     */
    public void putBoolean(String key, boolean value) {
        editor.putBoolean(key, value);
        editor.apply();
    }

    /**
     * 获取布尔值
     */
    public boolean getBoolean(String key, boolean defaultValue) {
        return sharedPreferences.getBoolean(key, defaultValue);
    }

    /**
     * 保存场景状态
     */
    public void saveSceneState(int sceneId, boolean isActive) {
        editor.putBoolean(KEY_SCENE_STATE_PREFIX + sceneId, isActive);
        editor.apply();
    }

    /**
     * 获取场景状态
     */
    public boolean getSceneState(int sceneId) {
        return sharedPreferences.getBoolean(KEY_SCENE_STATE_PREFIX + sceneId, false);
    }

    /**
     * 清除所有场景状态
     */
    public void clearAllSceneStates() {
        // 清除所有以场景状态前缀开头的键
        SharedPreferences.Editor ed = sharedPreferences.edit();
        for (String key : sharedPreferences.getAll().keySet()) {
            if (key.startsWith(KEY_SCENE_STATE_PREFIX)) {
                ed.remove(key);
            }
        }
        ed.apply();
    }
}
