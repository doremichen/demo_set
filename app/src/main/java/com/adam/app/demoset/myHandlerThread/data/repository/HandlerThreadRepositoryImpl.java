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

package com.adam.app.demoset.myHandlerThread.data.repository;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.adam.app.demoset.myHandlerThread.data.source.MyHandlerThread;
import com.adam.app.demoset.myHandlerThread.domain.model.WorkData;
import com.adam.app.demoset.myHandlerThread.domain.repository.IHandlerThreadRepository;

/**
 * Implementation of IHandlerThreadRepository.
 */
public class HandlerThreadRepositoryImpl implements IHandlerThreadRepository, MyHandlerThread.TaskCallback {

    private final MyHandlerThread mWorkerThread;
    private final MutableLiveData<WorkData> mWorkDataLiveData = new MutableLiveData<>(new WorkData(0));
    private final MutableLiveData<Boolean> mIsActiveLiveData = new MutableLiveData<>(false);
    private boolean mIsStarted = false;

    public HandlerThreadRepositoryImpl() {
        mWorkerThread = new MyHandlerThread();
        mWorkerThread.setTaskCallback(this);
    }

    @Override
    public void start() {
        if (!mIsStarted) {
            mWorkerThread.start();
            mIsStarted = true;
        }
    }

    @Override
    public void quit() {
        mWorkerThread.quit();
        mIsStarted = false;
        mWorkDataLiveData.setValue(new WorkData(0));
        mIsActiveLiveData.setValue(false);
    }

    @Override
    public void executeTask() {
        mWorkerThread.executeTask();
    }

    @Override
    public void cancelTask() {
        mWorkerThread.cancelTask();
    }

    @Override
    public LiveData<WorkData> getWorkData() {
        return mWorkDataLiveData;
    }

    @Override
    public LiveData<Boolean> getTaskActiveState() {
        return mIsActiveLiveData;
    }

    @Override
    public void onTaskUpdated(@NonNull WorkData data) {
        mWorkDataLiveData.postValue(data);
    }

    @Override
    public void onStatusChanged(boolean isActive) {
        mIsActiveLiveData.postValue(isActive);
    }
}
