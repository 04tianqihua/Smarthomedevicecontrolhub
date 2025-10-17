package com.example.smarthomedevicecontrolhub.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;

import com.example.smarthomedevicecontrolhub.R;
import com.example.smarthomedevicecontrolhub.models.Scene;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textview.MaterialTextView;

import java.util.List;

public class SceneAdapter extends BaseAdapter {

    private final Context context;
    private final List<Scene> sceneList;
    private OnSceneToggleListener toggleListener;

    public interface OnSceneToggleListener {
        void onToggle(Scene scene, boolean isActivating);
    }

    public SceneAdapter(Context context, List<Scene> sceneList) {
        this.context = context;
        this.sceneList = sceneList;
    }

    public void setOnSceneToggleListener(OnSceneToggleListener listener) {
        this.toggleListener = listener;
    }

    @Override
    public int getCount() {
        return sceneList.size();
    }

    @Override
    public Object getItem(int position) {
        return sceneList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return sceneList.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_scene, parent, false);
            holder = new ViewHolder();
            holder.tvSceneName = convertView.findViewById(R.id.tv_scene_name);
            holder.tvSceneDescription = convertView.findViewById(R.id.tv_scene_description);
            holder.btnToggle = convertView.findViewById(R.id.btn_toggle_scene);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Scene scene = sceneList.get(position);
        holder.tvSceneName.setText(scene.getName());
        holder.tvSceneDescription.setText(scene.getDescription());

        // 更新按钮状态
        updateButtonState(holder.btnToggle, scene.isActive());

        holder.btnToggle.setOnClickListener(v -> {
            boolean newState = !scene.isActive();
            scene.setActive(newState);
            updateButtonState(holder.btnToggle, newState);

            if (toggleListener != null) {
                toggleListener.onToggle(scene, newState);
            }
        });

        return convertView;
    }

    private void updateButtonState(MaterialButton button, boolean isActive) {
        if (isActive) {
            button.setText("关闭");
            button.setBackgroundColor(context.getColor(R.color.device_on));
        } else {
            button.setText("启动");
            button.setBackgroundColor(context.getColor(R.color.md_theme_light_secondaryContainer));
        }
    }

    static class ViewHolder {
        MaterialTextView tvSceneName;
        MaterialTextView tvSceneDescription;
        MaterialButton btnToggle;
    }
}
