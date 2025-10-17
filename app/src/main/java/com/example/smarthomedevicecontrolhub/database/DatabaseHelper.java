package com.example.smarthomedevicecontrolhub.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "SmartHomeDB.db";
    private static final int DATABASE_VERSION = 1;

    // 用户表
    public static final String TABLE_USERS = "users";
    public static final String COLUMN_USER_ID = "user_id";
    public static final String COLUMN_USERNAME = "username";
    public static final String COLUMN_PASSWORD = "password";
    public static final String COLUMN_EMAIL = "email";
    public static final String COLUMN_PHONE = "phone";

    // 设备表
    public static final String TABLE_DEVICES = "devices";
    public static final String COLUMN_DEVICE_ID = "device_id";
    public static final String COLUMN_DEVICE_NAME = "device_name";
    public static final String COLUMN_DEVICE_TYPE = "device_type";
    public static final String COLUMN_DEVICE_STATUS = "device_status";
    public static final String COLUMN_DEVICE_USER_ID = "user_id";

    // 场景表
    public static final String TABLE_SCENES = "scenes";
    public static final String COLUMN_SCENE_ID = "scene_id";
    public static final String COLUMN_SCENE_NAME = "scene_name";
    public static final String COLUMN_SCENE_DESCRIPTION = "scene_description";
    public static final String COLUMN_SCENE_USER_ID = "user_id";

    // 创建用户表的SQL语句
    private static final String CREATE_TABLE_USERS = "CREATE TABLE " + TABLE_USERS + "("
            + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_USERNAME + " TEXT UNIQUE NOT NULL,"
            + COLUMN_PASSWORD + " TEXT NOT NULL,"
            + COLUMN_EMAIL + " TEXT,"
            + COLUMN_PHONE + " TEXT"
            + ")";

    // 创建设备表的SQL语句
    private static final String CREATE_TABLE_DEVICES = "CREATE TABLE " + TABLE_DEVICES + "("
            + COLUMN_DEVICE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_DEVICE_NAME + " TEXT NOT NULL,"
            + COLUMN_DEVICE_TYPE + " TEXT NOT NULL,"
            + COLUMN_DEVICE_STATUS + " INTEGER DEFAULT 0,"
            + COLUMN_DEVICE_USER_ID + " INTEGER,"
            + "FOREIGN KEY(" + COLUMN_DEVICE_USER_ID + ") REFERENCES "
            + TABLE_USERS + "(" + COLUMN_USER_ID + ")"
            + ")";

    // 创建场景表的SQL语句
    private static final String CREATE_TABLE_SCENES = "CREATE TABLE " + TABLE_SCENES + "("
            + COLUMN_SCENE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_SCENE_NAME + " TEXT NOT NULL,"
            + COLUMN_SCENE_DESCRIPTION + " TEXT,"
            + COLUMN_SCENE_USER_ID + " INTEGER,"
            + "FOREIGN KEY(" + COLUMN_SCENE_USER_ID + ") REFERENCES "
            + TABLE_USERS + "(" + COLUMN_USER_ID + ")"
            + ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_DEVICES);
        db.execSQL(CREATE_TABLE_SCENES);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DEVICES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SCENES);
        onCreate(db);
    }

    // 用户相关操作

    /**
     * 添加新用户
     */
    public boolean addUser(String username, String password, String email, String phone) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USERNAME, username);
        values.put(COLUMN_PASSWORD, password);
        values.put(COLUMN_EMAIL, email);
        values.put(COLUMN_PHONE, phone);

        long result = db.insert(TABLE_USERS, null, values);
        db.close();
        return result != -1;
    }

    /**
     * 检查用户是否存在
     */
    public boolean checkUser(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS,
                new String[]{COLUMN_USER_ID},
                COLUMN_USERNAME + "=?",
                new String[]{username},
                null, null, null);

        int count = cursor.getCount();
        cursor.close();
        db.close();
        return count > 0;
    }

    /**
     * 验证用户登录
     */
    public boolean checkUserLogin(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS,
                new String[]{COLUMN_USER_ID},
                COLUMN_USERNAME + "=? AND " + COLUMN_PASSWORD + "=?",
                new String[]{username, password},
                null, null, null);

        int count = cursor.getCount();
        cursor.close();
        db.close();
        return count > 0;
    }

    /**
     * 获取用户ID
     */
    public int getUserId(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS,
                new String[]{COLUMN_USER_ID},
                COLUMN_USERNAME + "=?",
                new String[]{username},
                null, null, null);

        int userId = -1;
        if (cursor.moveToFirst()) {
            userId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID));
        }
        cursor.close();
        db.close();
        return userId;
    }

    /**
     * 获取用户信息
     */
    public Cursor getUserInfo(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_USERS,
                null,
                COLUMN_USERNAME + "=?",
                new String[]{username},
                null, null, null);
    }

    /**
     * 更新用户信息
     */
    public boolean updateUserInfo(String username, String email, String phone) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_EMAIL, email);
        values.put(COLUMN_PHONE, phone);

        int result = db.update(TABLE_USERS, values,
                COLUMN_USERNAME + "=?",
                new String[]{username});
        db.close();
        return result > 0;
    }

    /**
     * 修改密码
     */
    public boolean updatePassword(String username, String oldPassword, String newPassword) {
        if (!checkUserLogin(username, oldPassword)) {
            return false;
        }

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_PASSWORD, newPassword);

        int result = db.update(TABLE_USERS, values,
                COLUMN_USERNAME + "=?",
                new String[]{username});
        db.close();
        return result > 0;
    }

    // 设备相关操作

    /**
     * 添加设备
     */
    public boolean addDevice(String deviceName, String deviceType, int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_DEVICE_NAME, deviceName);
        values.put(COLUMN_DEVICE_TYPE, deviceType);
        values.put(COLUMN_DEVICE_STATUS, 0);
        values.put(COLUMN_DEVICE_USER_ID, userId);

        long result = db.insert(TABLE_DEVICES, null, values);
        db.close();
        return result != -1;
    }

    /**
     * 获取用户的所有设备
     */
    public Cursor getUserDevices(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_DEVICES,
                null,
                COLUMN_DEVICE_USER_ID + "=?",
                new String[]{String.valueOf(userId)},
                null, null, null);
    }

    /**
     * 更新设备状态
     */
    public boolean updateDeviceStatus(int deviceId, int status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_DEVICE_STATUS, status);

        int result = db.update(TABLE_DEVICES, values,
                COLUMN_DEVICE_ID + "=?",
                new String[]{String.valueOf(deviceId)});
        db.close();
        return result > 0;
    }

    /**
     * 删除设备
     */
    public boolean deleteDevice(int deviceId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_DEVICES,
                COLUMN_DEVICE_ID + "=?",
                new String[]{String.valueOf(deviceId)});
        db.close();
        return result > 0;
    }

    /**
     * 根据设备名称更新设备状态
     */
    public boolean updateDeviceStatusByName(String deviceName, int userId, int status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_DEVICE_STATUS, status);

        int result = db.update(TABLE_DEVICES, values,
                COLUMN_DEVICE_NAME + "=? AND " + COLUMN_DEVICE_USER_ID + "=?",
                new String[]{deviceName, String.valueOf(userId)});
        db.close();
        return result > 0;
    }

    /**
     * 批量更新多个设备状态
     */
    public void updateMultipleDeviceStatus(String[] deviceNames, int userId, int status) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put(COLUMN_DEVICE_STATUS, status);

            for (String deviceName : deviceNames) {
                db.update(TABLE_DEVICES, values,
                        COLUMN_DEVICE_NAME + "=? AND " + COLUMN_DEVICE_USER_ID + "=?",
                        new String[]{deviceName, String.valueOf(userId)});
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
            db.close();
        }
    }

    // 场景相关操作

    /**
     * 添加场景
     */
    public boolean addScene(String sceneName, String description, int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_SCENE_NAME, sceneName);
        values.put(COLUMN_SCENE_DESCRIPTION, description);
        values.put(COLUMN_SCENE_USER_ID, userId);

        long result = db.insert(TABLE_SCENES, null, values);
        db.close();
        return result != -1;
    }

    /**
     * 获取用户的所有场景
     */
    public Cursor getUserScenes(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_SCENES,
                null,
                COLUMN_SCENE_USER_ID + "=?",
                new String[]{String.valueOf(userId)},
                null, null, null);
    }

    /**
     * 删除场景
     */
    public boolean deleteScene(int sceneId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_SCENES,
                COLUMN_SCENE_ID + "=?",
                new String[]{String.valueOf(sceneId)});
        db.close();
        return result > 0;
    }
}
