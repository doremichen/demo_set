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

package com.adam.app.demoset.privatespace.domain.repository;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

import com.adam.app.demoset.privatespace.domain.model.ChatMessage;
import com.adam.app.demoset.privatespace.domain.model.ProfileSpaceInfo;

import java.util.List;

/**
 * Repository interface for Private Space and sandbox isolation management.
 */
public interface IPrivateSpaceRepository {

    /**
     * Retrieves current profile space and sandbox environment information.
     *
     * @return {@link ProfileSpaceInfo} instance.
     */
    @NonNull
    ProfileSpaceInfo getProfileSpaceInfo();

    /**
     * Returns LiveData observing profile space status changes (e.g., lock / unlock events).
     *
     * @return LiveData containing updated {@link ProfileSpaceInfo}.
     */
    @NonNull
    LiveData<ProfileSpaceInfo> getProfileSpaceLiveData();

    /**
     * Returns LiveData observing in-memory sensitive chat messages.
     *
     * @return LiveData containing list of {@link ChatMessage}.
     */
    @NonNull
    LiveData<List<ChatMessage>> getChatMessagesLiveData();

    /**
     * Purges and sanitizes in-memory confidential chat messages and session tokens.
     */
    void purgeSensitiveMemoryCache();

    /**
     * Resets demo chat messages to default state.
     */
    void resetDemoMessages();

    /**
     * Registers system broadcast receivers for profile state changes.
     */
    void registerProfileStateReceiver();

    /**
     * Unregisters system broadcast receivers to prevent memory leaks.
     */
    void unregisterProfileStateReceiver();
}
