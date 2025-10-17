package com.example.smarthomedevicecontrolhub.fragments;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.smarthomedevicecontrolhub.R;
import com.example.smarthomedevicecontrolhub.adapters.SceneAdapter;
import com.example.smarthomedevicecontrolhub.database.DatabaseHelper;
import com.example.smarthomedevicecontrolhub.models.Scene;
import com.example.smarthomedevicecontrolhub.utils.SceneController;
import com.example.smarthomedevicecontrolhub.utils.SharedPreferencesUtil;

import java.util.ArrayList;
import java.util.List;

public class ScenesFragment extends Fragment {

    private ListView lvScenes;
    private SceneAdapter sceneAdapter;
    private List<Scene> sceneList;
    private DatabaseHelper databaseHelper;
    private SharedPreferencesUtil sharedPreferencesUtil;
    private SceneController sceneController;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_scenes, container, false);

        databaseHelper = new DatabaseHelper(requireContext());
        sharedPreferencesUtil = new SharedPreferencesUtil(requireContext());

        int userId = sharedPreferencesUtil.getUserId();
        sceneController = new SceneController(requireContext(), userId);

        lvScenes = view.findViewById(R.id.lv_scenes);

        setupListView();
        loadScenes();

        return view;
    }

    private void setupListView() {
        sceneList = new ArrayList<>();
        sceneAdapter = new SceneAdapter(requireContext(), sceneList);
        lvScenes.setAdapter(sceneAdapter);

        sceneAdapter.setOnSceneToggleListener((scene, isActivating) -> {
            String message;
            if (isActivating) {
                // 播放启动音效
                com.example.smarthomedevicecontrolhub.utils.SoundPlayer.playSceneOnSound(requireContext());
                // 激活场景并控制设备
                message = sceneController.activateScene(scene.getName());
                // 保存场景状态
                saveSceneState(scene.getId(), true);
                scene.setActive(true);
                Toast.makeText(requireContext(),
                        "正在启动场景：" + scene.getName() + "\n" + message,
                        Toast.LENGTH_LONG).show();
            } else {
                // 播放关闭音效
                com.example.smarthomedevicecontrolhub.utils.SoundPlayer.playSceneOffSound(requireContext());
                // 关闭场景
                message = sceneController.deactivateScene(scene.getName());
                // 保存场景状态
                saveSceneState(scene.getId(), false);
                scene.setActive(false);
                Toast.makeText(requireContext(),
                        "已关闭场景：" + scene.getName() + "\n" + message,
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void loadScenes() {
        sceneList.clear();
        int userId = sharedPreferencesUtil.getUserId();

        // 加载数据库中的场景
        Cursor cursor = databaseHelper.getUserScenes(userId);
        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_SCENE_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_SCENE_NAME));
                String description = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_SCENE_DESCRIPTION));
                Scene scene = new Scene(id, name, description);
                // 恢复场景状态
                scene.setActive(getSceneState(id));
                sceneList.add(scene);
            } while (cursor.moveToNext());
            cursor.close();
        }

        // 如果没有场景，添加示例数据
        if (sceneList.isEmpty()) {
            addDefaultScenes(userId);
        }

        sceneAdapter.notifyDataSetChanged();
    }

    private void addDefaultScenes(int userId) {
        String[] sceneNames = {"回家模式", "离家模式", "睡眠模式", "影院模式", "阅读模式", "聚会模式"};
        String[] sceneDescriptions = {
                "自动开启客厅灯和空调",
                "关闭所有设备，启动安防",
                "关闭所有灯光，保持安静",
                "调暗灯光，打开电视和音响",
                "调整灯光亮度，营造舒适阅读环境",
                "灯光变换，音乐播放"
        };

        for (int i = 0; i < sceneNames.length; i++) {
            databaseHelper.addScene(sceneNames[i], sceneDescriptions[i], userId);
        }

        // 重新加载
        loadScenes();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadScenes();
    }

    /**
     * 保存场景状态到SharedPreferences
     */
    private void saveSceneState(int sceneId, boolean isActive) {
        sharedPreferencesUtil.saveSceneState(sceneId, isActive);
    }

    /**
     * 从SharedPreferences获取场景状态
     */
    private boolean getSceneState(int sceneId) {
        return sharedPreferencesUtil.getSceneState(sceneId);
    }
}
