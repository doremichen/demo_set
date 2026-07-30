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

package com.adam.app.demoset.privatespace.data.strategy;

import android.content.Context;
import android.os.Process;
import android.os.UserHandle;
import android.os.UserManager;

import androidx.annotation.NonNull;

import com.adam.app.demoset.privatespace.domain.model.ProfileSpaceInfo;
import com.adam.app.demoset.privatespace.utils.PrivateSpaceConstants;

import java.io.File;
import java.lang.reflect.Method;

/**
 * Concrete Strategy for Android 15 (API 35+) Private Space detection.
 */
public class Android15PrivateSpaceStrategy implements IProfileDetectionStrategy {

    @NonNull
    @Override
    public ProfileSpaceInfo detectProfileSpace(@NonNull Context context) {
        int userId = getUserIdProcess();
        boolean isPrivateSpace = false;
        boolean isQuietMode = false;
        String errorMessage = null;

        UserManager userManager = (UserManager) context.getSystemService(Context.USER_SERVICE);
        if (userManager != null) {
            try {
                // isPrivateProfile() is available in API 35+
                Method method = UserManager.class.getMethod(PrivateSpaceConstants.METHOD_IS_PRIVATE_PROFILE);
                Boolean result = (Boolean) method.invoke(userManager);
                isPrivateSpace = result != null && result;
            } catch (Exception e) {
                isPrivateSpace = false;
                errorMessage = context.getString(com.adam.app.demoset.privatespace.R.string.ps_error_reflection, e.getMessage());
            }

            try {
                UserHandle myUserHandle = Process.myUserHandle();
                isQuietMode = userManager.isQuietModeEnabled(myUserHandle);
            } catch (Exception e) {
                isQuietMode = false;
                if (errorMessage == null) {
                    errorMessage = context.getString(com.adam.app.demoset.privatespace.R.string.ps_error_quiet_mode, e.getMessage());
                }
            }
        } else {
            errorMessage = context.getString(com.adam.app.demoset.privatespace.R.string.ps_error_user_manager);
        }

        String storagePath = getSandboxPath(context);
        ProfileSpaceInfo.ProfileType profileType;
        String profileTypeName;

        if (isPrivateSpace) {
            profileType = ProfileSpaceInfo.ProfileType.PRIVATE_SPACE;
            profileTypeName = context.getString(com.adam.app.demoset.privatespace.R.string.ps_profile_private);
        } else if (userId == 0) {
            profileType = ProfileSpaceInfo.ProfileType.MAIN_PROFILE;
            profileTypeName = context.getString(com.adam.app.demoset.privatespace.R.string.ps_profile_main);
        } else {
            profileType = ProfileSpaceInfo.ProfileType.WORK_PROFILE;
            profileTypeName = context.getString(com.adam.app.demoset.privatespace.R.string.ps_profile_work);
        }

        return new ProfileSpaceInfo.Builder()
                .setUserId(userId)
                .setIsPrivateSpace(isPrivateSpace)
                .setIsQuietModeEnabled(isQuietMode)
                .setStorageDirectoryPath(storagePath)
                .setProfileType(profileType)
                .setProfileTypeName(profileTypeName)
                .setErrorMessage(errorMessage)
                .build();
    }

    private int getUserIdProcess() {
        try {
            UserHandle handle = Process.myUserHandle();
            return handle.hashCode();
        } catch (Exception e) {
            return 0;
        }
    }

    @NonNull
    private String getSandboxPath(@NonNull Context context) {
        File filesDir = context.getFilesDir();
        return (filesDir != null) ? filesDir.getAbsolutePath() : PrivateSpaceConstants.DEFAULT_SANDBOX_PATH_USER_0;
    }
}
