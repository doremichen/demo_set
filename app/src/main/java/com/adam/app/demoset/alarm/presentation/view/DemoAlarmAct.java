/*
 * Copyright (c) 2026 Adam Chen
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package com.adam.app.demoset.alarm.presentation.view;

import android.Manifest;
import android.app.AlarmManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Menu;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.annotation.RequiresPermission;
import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;

import com.adam.app.demoset.R;
import com.adam.app.demoset.alarm.presentation.viewmodel.AlarmViewModel;
import com.adam.app.demoset.databinding.ActivityDemoAlarmBinding;
import com.adam.app.demoset.utils.DemoAppConstants;
import com.adam.app.demoset.utils.UIUtils;
import com.adam.app.demoset.utils.Utils;

import dagger.hilt.android.AndroidEntryPoint;

/**
 * Activity following MVVM and Clean Architecture for Alarm demo.
 */
@AndroidEntryPoint
public class DemoAlarmAct extends AppCompatActivity {

    private AlarmViewModel mViewModel;
    private UIReceiver mUIReceiver;

    @RequiresApi(api = Build.VERSION_CODES.TIRAMISU)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        ActivityDemoAlarmBinding binding = DataBindingUtil.setContentView(this, R.layout.activity_demo_alarm);
        mViewModel = new ViewModelProvider(this).get(AlarmViewModel.class);
        binding.setVm(mViewModel);
        binding.setLifecycleOwner(this);

        UIUtils.applySystemBarInsets(binding.getRoot(), binding.titleAlarm);

        initSystemHandlers();
        observeViewModel();
    }

    private void observeViewModel() {
        mViewModel.isRunning().observe(this, running -> {
            if (Boolean.TRUE.equals(running)) {
                checkPermissions();
            }
        });

        mViewModel.getErrorMessage().observe(this, message -> {
            if (message != null) {
                Utils.showToast(this, message);
            }
        });
    }

    private void checkPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            if (alarmManager != null && !alarmManager.canScheduleExactAlarms()) {
                Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                intent.setData(Uri.fromParts("package", getPackageName(), null));
                startActivity(intent);
                mViewModel.setRunning(false);
            }
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.TIRAMISU)
    private void initSystemHandlers() {
        mUIReceiver = new UIReceiver();
        IntentFilter filter = new IntentFilter();
        filter.addAction(DemoAppConstants.ACTION_UPDATE_ALARM_INFO);
        filter.addAction(AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED);
        registerReceiver(mUIReceiver, filter, RECEIVER_EXPORTED);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mUIReceiver != null) unregisterReceiver(mUIReceiver);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.action_exit, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.demo_exit) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private class UIReceiver extends BroadcastReceiver {
        @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
        @Override
        public void onReceive(Context context, Intent intent) {
            if (DemoAppConstants.ACTION_UPDATE_ALARM_INFO.equals(intent.getAction())) {
                mViewModel.incrementCount();
                Boolean running = mViewModel.isRunning().getValue();
                if (Boolean.TRUE.equals(running)) {
                    mViewModel.requestSchedule();
                }
                Utils.makeStatusNotification(getApplicationContext(), "Alarm Triggered");
            }
        }
    }
}
