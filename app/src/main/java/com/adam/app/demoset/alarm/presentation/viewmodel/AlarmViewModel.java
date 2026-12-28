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

package com.adam.app.demoset.alarm.presentation.viewmodel;

import android.os.SystemClock;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.adam.app.demoset.R;
import com.adam.app.demoset.alarm.domain.model.AlarmStrategy;
import com.adam.app.demoset.alarm.domain.usecase.CancelAlarmUseCase;
import com.adam.app.demoset.alarm.domain.usecase.CheckAlarmPermissionUseCase;
import com.adam.app.demoset.alarm.domain.usecase.ScheduleAlarmUseCase;
import com.adam.app.demoset.utils.SingleLiveEvent;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

/**
 * ViewModel for Alarm module using Hilt and Clean Architecture.
 */
@HiltViewModel
public class AlarmViewModel extends ViewModel {

    private final ScheduleAlarmUseCase mScheduleAlarmUseCase;
    private final CancelAlarmUseCase mCancelAlarmUseCase;
    private final CheckAlarmPermissionUseCase mCheckAlarmPermissionUseCase;

    private final MutableLiveData<Integer> mAlarmCount = new MutableLiveData<>(0);
    private final MutableLiveData<Boolean> mIsRunning = new MutableLiveData<>(false);
    private final MutableLiveData<Integer> mSelectedStrategyId = new MutableLiveData<>(R.id.Repeat);
    private final MutableLiveData<String> mInputDelay = new MutableLiveData<>("5");
    private final MutableLiveData<String> mErrorMessage = new MutableLiveData<>();
    private final SingleLiveEvent<Void> mExactAlarmPermissionEvent = new SingleLiveEvent<>();

    @Inject
    public AlarmViewModel(ScheduleAlarmUseCase scheduleAlarmUseCase,
                          CancelAlarmUseCase cancelAlarmUseCase,
                          CheckAlarmPermissionUseCase checkAlarmPermissionUseCase) {
        mScheduleAlarmUseCase = scheduleAlarmUseCase;
        mCancelAlarmUseCase = cancelAlarmUseCase;
        mCheckAlarmPermissionUseCase = checkAlarmPermissionUseCase;
    }

    public LiveData<Integer> getAlarmCount() { return mAlarmCount; }
    public LiveData<Boolean> isRunning() { return mIsRunning; }
    public MutableLiveData<Integer> getSelectedStrategyId() { return mSelectedStrategyId; }
    public MutableLiveData<String> getInputDelay() { return mInputDelay; }
    public LiveData<String> getErrorMessage() { return mErrorMessage; }
    public LiveData<Void> getExactAlarmPermissionEvent() { return mExactAlarmPermissionEvent; }

    /**
     * Increments the alarm count.
     */
    public void incrementCount() {
        Integer current = mAlarmCount.getValue();
        mAlarmCount.postValue(current != null ? current + 1 : 1);
    }

    /**
     * Toggles between Running and Idle states.
     */
    public void toggleAlarmState() {
        Boolean current = mIsRunning.getValue();
        boolean newState = current == null || !current;
        mIsRunning.setValue(newState);
        
        if (newState) {
            requestSchedule();
        } else {
            mCancelAlarmUseCase.execute();
        }
    }

    public void setRunning(boolean running) {
        mIsRunning.setValue(running);
        if (!running) {
            mCancelAlarmUseCase.execute();
        }
    }

    /**
     * Delegates scheduling to the UseCase.
     * Stops and asks the View for the exact alarm permission if the strategy needs it.
     */
    public void requestSchedule() {
        String input = mInputDelay.getValue();
        long offsetMillis;
        try {
            offsetMillis = Long.parseLong(input != null ? input : "0") * 1000L;
        } catch (NumberFormatException e) {
            mErrorMessage.setValue("Invalid input number");
            setRunning(false);
            return;
        }

        Integer strategyId = mSelectedStrategyId.getValue();
        AlarmStrategy strategy = AlarmStrategy.fromId(strategyId != null ? strategyId : -1);

        if (!mCheckAlarmPermissionUseCase.execute(strategy)) {
            setRunning(false);
            mExactAlarmPermissionEvent.call();
            return;
        }

        String error = mScheduleAlarmUseCase.execute(SystemClock.elapsedRealtime(), offsetMillis, strategy);
        if (error != null) {
            mErrorMessage.setValue(error);
            setRunning(false);
        }
    }
}
