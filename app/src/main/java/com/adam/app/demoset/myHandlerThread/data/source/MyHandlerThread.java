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

package com.adam.app.demoset.myHandlerThread.data.source;

import android.os.Handler;
import android.os.HandlerThread;

import com.adam.app.demoset.myHandlerThread.domain.model.WorkData;
import com.adam.app.demoset.utils.Utils;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Underlying HandlerThread worker implementation.
 */
public class MyHandlerThread extends HandlerThread {

    public interface TaskCallback {
        void onTaskUpdated(WorkData data);
        void onStatusChanged(boolean isActive);
    }

    private final AtomicBoolean mIsCancel = new AtomicBoolean(false);
    private Handler mHandler;
    private final WorkTask mTask = new WorkTask();
    private boolean mIsActive;
    private TaskCallback mCallback;

    public MyHandlerThread() {
        super("MyHandlerThread");
    }

    public void setTaskCallback(TaskCallback callback) {
        this.mCallback = callback;
    }

    @Override
    protected void onLooperPrepared() {
        super.onLooperPrepared();
        mHandler = new Handler(getLooper());
    }

    public void executeTask() {
        Utils.info(this, "[executeTask] enter");
        if (mIsActive) {
            statusCallback(true);
            return;
        }
        mIsCancel.set(false);
        if (mHandler != null) {
            mHandler.post(mTask);
        }
        mIsActive = true;
        statusCallback(true);
        Utils.info(this, "[executeTask] exit");
    }

    public void cancelTask() {
        Utils.info(this, "[cancelTask] enter");
        if (!mIsActive) {
            statusCallback(false);
            return;
        }
        if (mHandler != null) {
            mHandler.removeCallbacks(mTask);
        }
        mIsCancel.set(true);
        mIsActive = false;
        statusCallback(false);
        Utils.info(this, "[cancelTask] exit");
    }

    private void statusCallback(boolean isActive) {
        if (mCallback != null) {
            mCallback.onStatusChanged(isActive);
        }
    }

    /**
     * Runnable work task posting periodically.
     */
    private class WorkTask implements Runnable {

        public static final long TIME = 1000L;
        private int mCounter;

        @Override
        public void run() {
            if (mIsCancel.get()) {
                statusCallback(false);
                return;
            }

            WorkData data = new WorkData(mCounter++);
            if (mCallback != null) {
                mCallback.onTaskUpdated(data);
            }

            if (mHandler != null) {
                mHandler.postDelayed(this, TIME);
            }
            Utils.info(MyHandlerThread.this, "counter: " + data.getCounter());
        }
    }
}
