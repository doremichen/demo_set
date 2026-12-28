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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.robolectric.Shadows.shadowOf;

import android.app.AlarmManager;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Looper;
import android.provider.Settings;

import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;

import com.adam.app.demoset.R;
import com.adam.app.demoset.alarm.data.receiver.MyAlarmReceiver;
import com.adam.app.demoset.alarm.presentation.viewmodel.AlarmViewModel;
import com.adam.app.demoset.databinding.ActivityDemoAlarmBinding;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlarmManager;

/**
 * Tests for DemoAlarmAct with its real layout, ViewModel and repository.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = Build.VERSION_CODES.S)
public class DemoAlarmActTest {

    private static final String RECEIVER_PERMISSION_SUFFIX = ".DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION";

    private ActivityController<DemoAlarmAct> mController;
    private DemoAlarmAct mActivity;
    private ActivityDemoAlarmBinding mBinding;
    private AlarmViewModel mViewModel;

    @Before
    public void setUp() {
        // A device grants this signature permission at install time, Robolectric does not
        Application application = RuntimeEnvironment.getApplication();
        shadowOf(application).grantPermissions(application.getPackageName() + RECEIVER_PERMISSION_SUFFIX);

        mController = Robolectric.buildActivity(DemoAlarmAct.class).setup();
        mActivity = mController.get();
        mBinding = DataBindingUtil.findBinding(mActivity.findViewById(R.id.root_layout));
        mViewModel = new ViewModelProvider(mActivity).get(AlarmViewModel.class);
        mBinding.executePendingBindings();
    }

    @After
    public void tearDown() {
        mController.pause().stop().destroy();
    }

    @Test
    public void testClickOption_UpdatesSelectedStrategy() {
        int[] optionIds = {R.id.inexactRepeat, R.id.allWhileIdle, R.id.exectAllowWhileIde, R.id.Repeat};
        for (int id : optionIds) {
            mActivity.findViewById(id).performClick();
            assertEquals(Integer.valueOf(id), mViewModel.getSelectedStrategyId().getValue());
        }
    }

    @Test
    public void testStartExact_PermissionMissing_OpensSettingsWithoutScheduling() {
        ShadowAlarmManager.setCanScheduleExactAlarms(false);

        mActivity.findViewById(R.id.exectAllowWhileIde).performClick();
        mBinding.btnAlarm.performClick();

        Intent settings = shadowOf(mActivity).getNextStartedActivity();
        assertNotNull(settings);
        assertEquals(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, settings.getAction());
        assertEquals(Boolean.FALSE, mViewModel.isRunning().getValue());
        assertNull(peekNextAlarm());
    }

    @Test
    public void testStartExact_PermissionGranted_Schedules() {
        ShadowAlarmManager.setCanScheduleExactAlarms(true);

        mActivity.findViewById(R.id.exectAllowWhileIde).performClick();
        mBinding.btnAlarm.performClick();

        assertNull(shadowOf(mActivity).getNextStartedActivity());
        assertEquals(Boolean.TRUE, mViewModel.isRunning().getValue());
        assertNotNull(peekNextAlarm());
    }

    @Test
    public void testStartInexact_PermissionMissing_StillSchedules() {
        ShadowAlarmManager.setCanScheduleExactAlarms(false);

        mActivity.findViewById(R.id.allWhileIdle).performClick();
        mBinding.btnAlarm.performClick();

        assertNull(shadowOf(mActivity).getNextStartedActivity());
        assertNotNull(peekNextAlarm());
    }

    @Test
    @Config(sdk = {Build.VERSION_CODES.N, Build.VERSION_CODES.S, Build.VERSION_CODES.TIRAMISU})
    public void testAlarmTrigger_IncrementsCount() {
        new MyAlarmReceiver().onReceive(mActivity, new Intent());
        shadowOf(Looper.getMainLooper()).idle();

        assertEquals(Integer.valueOf(1), mViewModel.getAlarmCount().getValue());
    }

    private ShadowAlarmManager.ScheduledAlarm peekNextAlarm() {
        AlarmManager alarmManager = (AlarmManager) mActivity.getSystemService(Context.ALARM_SERVICE);
        return shadowOf(alarmManager).peekNextScheduledAlarm();
    }
}
