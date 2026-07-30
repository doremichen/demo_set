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

package com.adam.app.demoset.privatespace.domain.usecase;

import androidx.annotation.NonNull;

import com.adam.app.demoset.privatespace.domain.repository.IPrivateSpaceRepository;

import java.util.Objects;

/**
 * Enum Set that encapsulates all business logic operations for Private Space.
 * Each constant represents a specific Use Case strategy.
 */
public enum PrivateSpaceUseCaseSet {

    /**
     * Retrieves a current snapshot of profile info.
     */
    GET_STATUS {
        @Override
        public Object execute() {
            return getRepository().getProfileSpaceInfo();
        }
    },

    /**
     * Retrieves the reactive stream for profile info.
     */
    OBSERVE_STATUS {
        @Override
        public Object execute() {
            return getRepository().getProfileSpaceLiveData();
        }
    },

    /**
     * Retrieves the reactive stream for chat messages.
     */
    GET_CHAT_MESSAGES {
        @Override
        public Object execute() {
            return getRepository().getChatMessagesLiveData();
        }
    },

    /**
     * Triggers a memory purge of sensitive data.
     */
    PURGE_DATA {
        @Override
        public Object execute() {
            getRepository().purgeSensitiveMemoryCache();
            return null;
        }
    },

    /**
     * Resets the demo chat data to its initial state.
     */
    RESET_DATA {
        @Override
        public Object execute() {
            getRepository().resetDemoMessages();
            return null;
        }
    },

    /**
     * Registers the profile state broadcast receiver.
     */
    REGISTER_MONITOR {
        @Override
        public Object execute() {
            getRepository().registerProfileStateReceiver();
            return null;
        }
    },

    /**
     * Unregisters the profile state broadcast receiver.
     */
    UNREGISTER_MONITOR {
        @Override
        public Object execute() {
            getRepository().unregisterProfileStateReceiver();
            return null;
        }
    };

    /**
     * Static reference to the repository, initialized via the Handler (Hilt bridge).
     */
    private static IPrivateSpaceRepository sRepository;

    /**
     * Initializes the shared repository for all use cases in the set.
     *
     * @param repository The repository implementation provided by Hilt.
     */
    public static void init(@NonNull IPrivateSpaceRepository repository) {
        sRepository = repository;
    }

    /**
     * Internal helper to ensure the repository is ready before execution.
     */
    @NonNull
    protected IPrivateSpaceRepository getRepository() {
        return Objects.requireNonNull(sRepository, "PrivateSpaceUseCaseSet not initialized. Call init() first.");
    }

    /**
     * Executes the specific logic associated with the enum constant.
     *
     * @return The result of the operation.
     */
    public abstract Object execute();
}
