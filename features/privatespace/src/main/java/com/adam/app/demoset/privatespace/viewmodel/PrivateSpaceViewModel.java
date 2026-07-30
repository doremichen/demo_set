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

package com.adam.app.demoset.privatespace.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.adam.app.demoset.privatespace.R;
import com.adam.app.demoset.privatespace.domain.model.ChatMessage;
import com.adam.app.demoset.privatespace.domain.model.ProfileSpaceInfo;
import com.adam.app.demoset.privatespace.domain.usecase.PrivateSpaceUseCaseHandler;
import com.adam.app.demoset.privatespace.domain.usecase.PrivateSpaceUseCaseSet;

import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

/**
 * ViewModel for Private Space demo, managing UI state and delegating business logic
 * to the Enum-integrated Strategy Facade.
 */
@HiltViewModel
public class PrivateSpaceViewModel extends ViewModel {

    private final PrivateSpaceUseCaseHandler mUseCaseHandler;

    private final MutableLiveData<Boolean> mFlagSecureEnabled = new MutableLiveData<>(false);
    private final MutableLiveData<Integer> mToastMessageResId = new MutableLiveData<>();

    @Inject
    public PrivateSpaceViewModel(@NonNull PrivateSpaceUseCaseHandler useCaseHandler) {
        this.mUseCaseHandler = useCaseHandler;

        // Start monitoring profile changes through the handler
        mUseCaseHandler.handle(PrivateSpaceUseCaseSet.REGISTER_MONITOR);
    }

    @NonNull
    public LiveData<ProfileSpaceInfo> getProfileInfoLiveData() {
        return mUseCaseHandler.handle(PrivateSpaceUseCaseSet.OBSERVE_STATUS);
    }

    /**
     * Helper for DataBinding access in XML.
     */
    public ProfileSpaceInfo getProfileInfo() {
        return mUseCaseHandler.handle(PrivateSpaceUseCaseSet.GET_STATUS);
    }

    @NonNull
    public LiveData<List<ChatMessage>> getChatMessages() {
        return mUseCaseHandler.handle(PrivateSpaceUseCaseSet.GET_CHAT_MESSAGES);
    }

    public MutableLiveData<Boolean> getFlagSecureEnabled() {
        return mFlagSecureEnabled;
    }

    public LiveData<Integer> getToastMessageResId() {
        return mToastMessageResId;
    }

    /**
     * Executes sensitive data purging and updates UI notification state.
     */
    public void purgeData() {
        mUseCaseHandler.handle(PrivateSpaceUseCaseSet.PURGE_DATA);
        mToastMessageResId.setValue(R.string.ps_toast_memory_purged);
    }

    /**
     * Resets demo data and updates UI notification state.
     */
    public void resetData() {
        mUseCaseHandler.handle(PrivateSpaceUseCaseSet.RESET_DATA);
        mToastMessageResId.setValue(R.string.ps_toast_data_reset);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        // Prevent memory leaks by stopping monitoring via the handler
        mUseCaseHandler.handle(PrivateSpaceUseCaseSet.UNREGISTER_MONITOR);
    }
}
