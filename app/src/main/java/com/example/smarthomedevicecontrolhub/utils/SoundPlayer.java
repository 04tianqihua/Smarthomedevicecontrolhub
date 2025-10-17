package com.example.smarthomedevicecontrolhub.utils;

import android.content.Context;
import android.media.MediaPlayer;
import android.net.Uri;

import com.example.smarthomedevicecontrolhub.R;

/**
 * 音效播放工具类
 */
public class SoundPlayer {

    private static MediaPlayer mediaPlayer;

    /**
     * 播放场景启动音效
     */
    public static void playSceneOnSound(Context context) {
        playSound(context, R.raw.scene_on);
    }

    /**
     * 播放场景关闭音效
     */
    public static void playSceneOffSound(Context context) {
        playSound(context, R.raw.scene_off);
    }

    /**
     * 播放指定的音效资源
     */
    private static void playSound(Context context, int soundResourceId) {
        try {
            // 释放之前的MediaPlayer
            if (mediaPlayer != null) {
                mediaPlayer.release();
                mediaPlayer = null;
            }

            // 创建新的MediaPlayer
            mediaPlayer = MediaPlayer.create(context, soundResourceId);

            if (mediaPlayer != null) {
                mediaPlayer.setOnCompletionListener(mp -> {
                    mp.release();
                    mediaPlayer = null;
                });

                mediaPlayer.start();
            }
        } catch (Exception e) {
            e.printStackTrace();
            // 如果音效文件不存在或播放失败，使用系统默认音效
            playSystemSound(context);
        }
    }

    /**
     * 播放系统默认提示音（备用方案）
     */
    private static void playSystemSound(Context context) {
        try {
            Uri notification = android.provider.Settings.System.DEFAULT_NOTIFICATION_URI;
            mediaPlayer = MediaPlayer.create(context, notification);
            if (mediaPlayer != null) {
                mediaPlayer.setOnCompletionListener(mp -> {
                    mp.release();
                    mediaPlayer = null;
                });
                mediaPlayer.start();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 释放资源
     */
    public static void release() {
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}
