/*
 * MIT License
 *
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

package com.adam.app.demoset.privatespace.data.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;

import androidx.annotation.NonNull;

import com.adam.app.demoset.privatespace.utils.PrivateSpaceConstants;

import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Thread-safe BroadcastReceiver listening to system profile lock and availability events.
 */
public class ProfileStateReceiver extends BroadcastReceiver {

    private final CopyOnWriteArrayList<OnProfileStateChangeListener> mListeners = new CopyOnWriteArrayList<>();
    private boolean mIsRegistered = false;

    public void addListener(@NonNull OnProfileStateChangeListener listener) {
        if (!mListeners.contains(listener)) {
            mListeners.add(listener);
        }
    }

    public void removeListener(@NonNull OnProfileStateChangeListener listener) {
        mListeners.remove(listener);
    }

    public synchronized void register(@NonNull Context context) {
        if (!mIsRegistered) {
            IntentFilter filter = new IntentFilter();
            filter.addAction(PrivateSpaceConstants.ACTION_PROFILE_AVAILABLE);
            filter.addAction(PrivateSpaceConstants.ACTION_PROFILE_UNAVAILABLE);
            filter.addAction(PrivateSpaceConstants.ACTION_MANAGED_PROFILE_AVAILABLE);
            filter.addAction(PrivateSpaceConstants.ACTION_MANAGED_PROFILE_UNAVAILABLE);
            context.getApplicationContext().registerReceiver(this, filter);
            mIsRegistered = true;
        }
    }

    public synchronized void unregister(@NonNull Context context) {
        if (mIsRegistered) {
            try {
                context.getApplicationContext().unregisterReceiver(this);
            } catch (Exception ignored) {
            }
            mIsRegistered = false;
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent != null && intent.getAction() != null) {
            String action = intent.getAction();
            for (OnProfileStateChangeListener listener : mListeners) {
                listener.onProfileStateChanged(action);
            }
        }
    }

    public interface OnProfileStateChangeListener {
        void onProfileStateChanged(@NonNull String action);
    }
}
