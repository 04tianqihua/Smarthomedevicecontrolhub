package com.example.smarthomedevicecontrolhub;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.smarthomedevicecontrolhub.fragments.DevicesFragment;
import com.example.smarthomedevicecontrolhub.fragments.ProfileFragment;
import com.example.smarthomedevicecontrolhub.fragments.ScenesFragment;
import com.example.smarthomedevicecontrolhub.fragments.StatisticsFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNavigationView = findViewById(R.id.bottom_navigation);

        // 默认显示设备页面
        if (savedInstanceState == null) {
            loadFragment(new DevicesFragment());
        }

        // 底部导航监听
        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment fragment = null;
            int itemId = item.getItemId();

            if (itemId == R.id.navigation_devices) {
                fragment = new DevicesFragment();
            } else if (itemId == R.id.navigation_scenes) {
                fragment = new ScenesFragment();
            } else if (itemId == R.id.navigation_statistics) {
                fragment = new StatisticsFragment();
            } else if (itemId == R.id.navigation_profile) {
                fragment = new ProfileFragment();
            }

            return loadFragment(fragment);
        });
    }

    private boolean loadFragment(Fragment fragment) {
        if (fragment != null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .commit();
            return true;
        }
        return false;
    }
}
