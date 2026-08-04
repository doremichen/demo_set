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

package com.adam.app.demoset.demoService.viewmodel;

import android.os.Message;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.adam.app.demoset.demoService.model.ServiceEvent;
import com.adam.app.demoset.demoService.service.LocalService;
import com.adam.app.demoset.demoService.service.RemoteService;
import com.adam.app.demoset.demoService.service.ServiceHelper;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class ServiceMonitorViewModel extends ViewModel {

    // live date: DemoUIState
    private final MutableLiveData<DemoUIState> mDemoUIState = new MutableLiveData<>(DemoUIState.INIT);
    // live data: service status
    private final MutableLiveData<List<ServiceEvent>> mLogs =
            new MutableLiveData<>(new ArrayList<>());
    // live data: service mode
    private final MutableLiveData<Boolean> mRemoteMode = new MutableLiveData<>(false);

    // live data: bind request
    private final MutableLiveData<Boolean> mBindRequest = new MutableLiveData<>(false);
    // live data: start service
    private final MutableLiveData<Boolean> mStartService = new MutableLiveData<>(false);

    private final ServiceHelper mServiceHelper;

    @Inject
    public ServiceMonitorViewModel(@NonNull ServiceHelper serviceHelper) {
        mServiceHelper = serviceHelper;
    }

    public LiveData<DemoUIState> getDemoUIState() {
        return mDemoUIState;
    }

    public LiveData<Boolean> getRemoteMode() {
        return mRemoteMode;
    }

    public LiveData<List<ServiceEvent>> getLogs() {
        return mLogs;
    }

    public LiveData<Boolean> getBindRequest() {
        return mBindRequest;
    }

    public LiveData<Boolean> getStartService() {
        return mStartService;
    }


    /**
     * addLog
     *
     * @param event String
     */
    public void addLog(String event) {
        List<ServiceEvent> logs = mLogs.getValue();
        if (logs == null) {
            logs = new ArrayList<>();
        }
        // Create a new list to ensure observer is triggered if using LiveData with same list reference
        List<ServiceEvent> newList = new ArrayList<>(logs);
        newList.add(new ServiceEvent(event));
        // update
        mLogs.setValue(newList);
    }

    /**
     * startService
     */
    public void startService() {
        // update start service request
        mStartService.setValue(true);

        // update ui status
        mDemoUIState.setValue(DemoUIState.START_SERVICE);
    }

    /**
     * stopService
     *
     */
    public void stopService() {
        // update stop service request
        mStartService.setValue(false);

        // update ui status
        mDemoUIState.setValue(DemoUIState.INIT);
    }

    /**
     * bindService
     *
     */
    public void bindService() {
        // update bind service request
        mBindRequest.setValue(true);

        // update ui status
        mDemoUIState.setValue(DemoUIState.BIND_SERVICE);
    }

    /**
     * unbindService
     *
     */
    public void unbindService() {
        // update bind service request
        mBindRequest.setValue(false);

        // update ui status
        mDemoUIState.setValue(DemoUIState.INIT);
    }

    /**
     * sendRequest
     */
    public void sendRequest() {
        // check whether service is bound
        if (!mServiceHelper.isBound()) {
            // log
            addLog("service is not bound");
            return;
        }

        // remote service mode
        if (mServiceHelper.isRemoteServiceMode()) {
            try {
                // mesage
                Message msg = Message.obtain(null, RemoteService.ACTION_ONE);
                // send
                mServiceHelper.getRemoteMessenger().send(msg);
                // log
                addLog("send request");
            } catch (Exception e) {
                // log
                addLog("send request failed");
            }
        } else {
            LocalService service = mServiceHelper.getLocalService();
            if (service == null) {
                // log
                addLog("local service is null");
                return;
            }
            service.action1();
            // log
            addLog("send request");
        }
    }

    /**
     * switchServiceMode
     *
     * @param isRemote boolean
     */
    public void switchServiceMode(boolean isRemote) {

        mServiceHelper.setRemoteServiceMode(isRemote);

        mRemoteMode.setValue(isRemote);

        addLog(isRemote
                ? "Switch to Remote Service"
                : "Switch to Local Service");
    }

    /**
     * getStartEnabled
     *
     * @return LiveData<Boolean>
     */
    public LiveData<Boolean> getStartEnabled() {
        return Transformations.map(mDemoUIState,
                state -> state == DemoUIState.INIT);
    }

    /**
     * getBindEnabled
     *
     * @return LiveData<Boolean>
     */
    public LiveData<Boolean> getBindEnabled() {
        return Transformations.map(mDemoUIState,
                state -> state == DemoUIState.INIT);

    }

    /**
     * getSwitchEnabled
     *
     * @return LiveData<Boolean>
     */
    public LiveData<Boolean> getSwitchEnabled() {
        return Transformations.map(mDemoUIState,
                state -> state == DemoUIState.INIT);
    }

    /**
     * getStopEnabled
     *
     * @return LiveData<Boolean>
     */
    public LiveData<Boolean> getStopEnabled() {
        return Transformations.map(mDemoUIState,
                state -> state == DemoUIState.START_SERVICE);
    }

    /**
     * getUnbindEnabled
     *
     * @return LiveData<Boolean>
     */
    public LiveData<Boolean> getUnbindEnabled() {
        return Transformations.map(mDemoUIState,
                state -> state == DemoUIState.BIND_SERVICE);
    }


    /**
     * getSendEnabled
     *
     * @return LiveData<Boolean>
     */
    public LiveData<Boolean> getSendEnabled() {
        return Transformations.map(mDemoUIState,
                state -> state == DemoUIState.BIND_SERVICE);
    }

    /**
     * Demo UI State
     */
    public enum DemoUIState {
        INIT,
        START_SERVICE,
        BIND_SERVICE
    }

}
