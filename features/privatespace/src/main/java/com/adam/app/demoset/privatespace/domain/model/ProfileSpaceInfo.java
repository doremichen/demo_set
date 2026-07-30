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

package com.adam.app.demoset.privatespace.domain.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Domain model representing profile space and sandbox environment information.
 */
public class ProfileSpaceInfo {

    private final int mUserId;
    private final boolean mIsPrivateSpace;
    private final boolean mIsQuietModeEnabled;
    @NonNull
    private final String mStorageDirectoryPath;
    @NonNull
    private final ProfileType mProfileType;
    @NonNull
    private final String mProfileTypeName;
    @Nullable
    private final String mErrorMessage;
    private ProfileSpaceInfo(Builder builder) {
        this.mUserId = builder.mUserId;
        this.mIsPrivateSpace = builder.mIsPrivateSpace;
        this.mIsQuietModeEnabled = builder.mIsQuietModeEnabled;
        this.mStorageDirectoryPath = builder.mStorageDirectoryPath;
        this.mProfileType = builder.mProfileType;
        this.mProfileTypeName = builder.mProfileTypeName;
        this.mErrorMessage = builder.mErrorMessage;
    }

    public int getUserId() {
        return mUserId;
    }

    public boolean isPrivateSpace() {
        return mIsPrivateSpace;
    }

    public boolean isQuietModeEnabled() {
        return mIsQuietModeEnabled;
    }

    @NonNull
    public String getStorageDirectoryPath() {
        return mStorageDirectoryPath;
    }

    @NonNull
    public ProfileType getProfileType() {
        return mProfileType;
    }

    @NonNull
    public String getProfileTypeName() {
        return mProfileTypeName;
    }

    @Nullable
    public String getErrorMessage() {
        return mErrorMessage;
    }

    public boolean hasError() {
        return mErrorMessage != null;
    }

    /**
     * Enum defining different types of Android profiles/sandboxes.
     */
    public enum ProfileType {
        MAIN_PROFILE,
        PRIVATE_SPACE,
        WORK_PROFILE,
        LEGACY_MAIN,
        MANAGED_PROFILE_LEGACY,
        UNKNOWN
    }

    /**
     * Builder for {@link ProfileSpaceInfo}.
     */
    public static class Builder {
        private int mUserId;
        private boolean mIsPrivateSpace;
        private boolean mIsQuietModeEnabled;
        private String mStorageDirectoryPath = "";
        private ProfileType mProfileType = ProfileType.UNKNOWN;
        private String mProfileTypeName = "";
        private String mErrorMessage;

        public Builder setUserId(int userId) {
            this.mUserId = userId;
            return this;
        }

        public Builder setIsPrivateSpace(boolean isPrivateSpace) {
            this.mIsPrivateSpace = isPrivateSpace;
            return this;
        }

        public Builder setIsQuietModeEnabled(boolean isQuietModeEnabled) {
            this.mIsQuietModeEnabled = isQuietModeEnabled;
            return this;
        }

        public Builder setStorageDirectoryPath(@NonNull String storageDirectoryPath) {
            this.mStorageDirectoryPath = storageDirectoryPath;
            return this;
        }

        public Builder setProfileType(@NonNull ProfileType profileType) {
            this.mProfileType = profileType;
            return this;
        }

        public Builder setProfileTypeName(@NonNull String profileTypeName) {
            this.mProfileTypeName = profileTypeName;
            return this;
        }

        public Builder setErrorMessage(@Nullable String errorMessage) {
            this.mErrorMessage = errorMessage;
            return this;
        }

        public ProfileSpaceInfo build() {
            return new ProfileSpaceInfo(this);
        }
    }
}
