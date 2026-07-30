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

package com.adam.app.demoset.privatespace.data.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.adam.app.demoset.privatespace.data.receiver.ProfileStateReceiver;
import com.adam.app.demoset.privatespace.data.strategy.IProfileDetectionStrategy;
import com.adam.app.demoset.privatespace.domain.model.ChatMessage;
import com.adam.app.demoset.privatespace.domain.model.ProfileSpaceInfo;
import com.adam.app.demoset.privatespace.domain.repository.IPrivateSpaceRepository;
import com.adam.app.demoset.privatespace.utils.PrivateSpaceConstants;

import dagger.hilt.android.qualifiers.ApplicationContext;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

/**
 * Thread-safe implementation of {@link IPrivateSpaceRepository} using strategy pattern
 * and broadcast receivers for profile awareness.
 */
@Singleton
public class PrivateSpaceRepositoryImpl implements IPrivateSpaceRepository, ProfileStateReceiver.OnProfileStateChangeListener {

    private final Context mContext;
    private final IProfileDetectionStrategy mDetectionStrategy;
    private final ProfileStateReceiver mProfileReceiver;
    private final Handler mMainHandler;

    private final MutableLiveData<ProfileSpaceInfo> mProfileStatusLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<ChatMessage>> mChatMessagesLiveData = new MutableLiveData<>();

    private final List<ChatMessage> mCachedMessages = new ArrayList<>();

    @Inject
    public PrivateSpaceRepositoryImpl(
            @ApplicationContext @NonNull Context context,
            @NonNull IProfileDetectionStrategy strategy,
            @NonNull ProfileStateReceiver receiver) {
        this.mContext = context.getApplicationContext();
        this.mDetectionStrategy = strategy;
        this.mProfileReceiver = receiver;
        this.mMainHandler = new Handler(Looper.getMainLooper());

        initializeData();
    }

    private void initializeData() {
        mProfileStatusLiveData.setValue(mDetectionStrategy.detectProfileSpace(mContext));
        resetDemoMessages();
    }

    @NonNull
    @Override
    public ProfileSpaceInfo getProfileSpaceInfo() {
        return mDetectionStrategy.detectProfileSpace(mContext);
    }

    @NonNull
    @Override
    public LiveData<ProfileSpaceInfo> getProfileSpaceLiveData() {
        return mProfileStatusLiveData;
    }

    @NonNull
    @Override
    public LiveData<List<ChatMessage>> getChatMessagesLiveData() {
        return mChatMessagesLiveData;
    }

    @Override
    public synchronized void purgeSensitiveMemoryCache() {
        for (ChatMessage message : mCachedMessages) {
            message.sanitizeContent(PrivateSpaceConstants.SANITIZED_PLACEHOLDER);
        }
        notifyChatUpdated();
    }

    @Override
    public synchronized void resetDemoMessages() {
        mCachedMessages.clear();
        mCachedMessages.add(new ChatMessage(
                PrivateSpaceConstants.MSG_ID_1,
                mContext.getString(com.adam.app.demoset.privatespace.R.string.ps_chat_sender_alice),
                mContext.getString(com.adam.app.demoset.privatespace.R.string.ps_chat_msg_normal),
                System.currentTimeMillis() - 600000,
                false));
        mCachedMessages.add(new ChatMessage(
                PrivateSpaceConstants.MSG_ID_2,
                mContext.getString(com.adam.app.demoset.privatespace.R.string.ps_chat_sender_server),
                mContext.getString(com.adam.app.demoset.privatespace.R.string.ps_chat_msg_token),
                System.currentTimeMillis() - 300000,
                true));
        mCachedMessages.add(new ChatMessage(
                PrivateSpaceConstants.MSG_ID_3,
                mContext.getString(com.adam.app.demoset.privatespace.R.string.ps_chat_sender_bob),
                mContext.getString(com.adam.app.demoset.privatespace.R.string.ps_chat_msg_secret),
                System.currentTimeMillis() - 100000,
                true));
        notifyChatUpdated();
    }

    private void notifyChatUpdated() {
        mMainHandler.post(() -> mChatMessagesLiveData.setValue(new ArrayList<>(mCachedMessages)));
    }

    @Override
    public void registerProfileStateReceiver() {
        mProfileReceiver.addListener(this);
        mProfileReceiver.register(mContext);
    }

    @Override
    public void unregisterProfileStateReceiver() {
        mProfileReceiver.removeListener(this);
        mProfileReceiver.unregister(mContext);
    }

    @Override
    public void onProfileStateChanged(@NonNull String action) {
        // Refresh profile info on any change
        ProfileSpaceInfo info = mDetectionStrategy.detectProfileSpace(mContext);
        mMainHandler.post(() -> mProfileStatusLiveData.setValue(info));

        // Security logic: Purge memory if profile is becoming unavailable (Locked)
        if (PrivateSpaceConstants.ACTION_PROFILE_UNAVAILABLE.equals(action) || PrivateSpaceConstants.ACTION_MANAGED_PROFILE_UNAVAILABLE.equals(action)) {
            purgeSensitiveMemoryCache();
        }
    }
}
