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

package com.adam.app.demoset.alarm.data.repository;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import com.adam.app.demoset.alarm.data.receiver.MyAlarmReceiver;
import com.adam.app.demoset.alarm.domain.repository.AlarmRepository;
import com.adam.app.demoset.utils.Utils;

import javax.inject.Inject;

/**
 * Implementation of AlarmRepository using Android AlarmManager.
 */
public class AlarmRepositoryImpl implements AlarmRepository {

    private final Context mContext;
    private final AlarmManager mAlarmManager;
    private final PendingIntent mAlarmIntent;

    @Inject
    public AlarmRepositoryImpl(Context context) {
        mContext = context;
        mAlarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        mAlarmIntent = createPendingIntent();
    }

    private PendingIntent createPendingIntent() {
        Intent intent = new Intent(mContext, MyAlarmReceiver.class);
        return PendingIntent.getBroadcast(mContext, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    @Override
    public void scheduleRepeating(long triggerTime, long interval) {
        if (mAlarmManager != null) {
            mAlarmManager.setRepeating(AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerTime, interval, mAlarmIntent);
            Utils.info(mContext, "System Call: setRepeating");
        }
    }

    @Override
    public void scheduleInexactRepeating(long triggerTime, long interval) {
        if (mAlarmManager != null) {
            mAlarmManager.setInexactRepeating(AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerTime, interval, mAlarmIntent);
            Utils.info(mContext, "System Call: setInexactRepeating");
        }
    }

    @Override
    public void scheduleAllowWhileIdle(long triggerTime) {
        if (mAlarmManager != null) {
            mAlarmManager.setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerTime, mAlarmIntent);
            Utils.info(mContext, "System Call: setAndAllowWhileIdle");
        }
    }

    @Override
    public void scheduleExactAllowWhileIdle(long triggerTime) {
        if (mAlarmManager != null) {
            mAlarmManager.setExactAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerTime, mAlarmIntent);
            Utils.info(mContext, "System Call: setExactAndAllowWhileIdle");
        }
    }

    @Override
    public void cancel() {
        if (mAlarmManager != null && mAlarmIntent != null) {
            mAlarmManager.cancel(mAlarmIntent);
            Utils.info(mContext, "System: Alarm Canceled");
        }
    }

    @Override
    public boolean canScheduleExactAlarms() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || mAlarmManager == null) {
            return true;
        }
        return mAlarmManager.canScheduleExactAlarms();
    }
}
