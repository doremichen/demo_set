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

package com.adam.app.demoset.privatespace.utils;

/**
 * Global constants for the Private Space feature module.
 */
public final class PrivateSpaceConstants {

    // Profile Actions
    public static final String ACTION_PROFILE_AVAILABLE = "android.intent.action.PROFILE_AVAILABLE";
    public static final String ACTION_PROFILE_UNAVAILABLE = "android.intent.action.PROFILE_UNAVAILABLE";
    public static final String ACTION_MANAGED_PROFILE_AVAILABLE = "android.intent.action.MANAGED_PROFILE_AVAILABLE";
    public static final String ACTION_MANAGED_PROFILE_UNAVAILABLE = "android.intent.action.MANAGED_PROFILE_UNAVAILABLE";

    // Security & Data
    public static final String SANITIZED_PLACEHOLDER = "[DATA PURGED ON LOCK]";

    // UI Toast Keys
    public static final String TOAST_PURGE_TRIGGERED = "PURGE_TRIGGERED";
    public static final String TOAST_RESET_TRIGGERED = "RESET_TRIGGERED";

    // Reflection & System
    public static final String METHOD_IS_PRIVATE_PROFILE = "isPrivateProfile";
    public static final String DEFAULT_SANDBOX_PATH_USER_0 = "/data/user/0/com.adam.app.demoset/files";
    public static final String DEFAULT_SANDBOX_PATH_LEGACY = "/data/data/com.adam.app.demoset/files";

    // Demo Message IDs
    public static final String MSG_ID_1 = "1";
    public static final String MSG_ID_2 = "2";
    public static final String MSG_ID_3 = "3";

    // UI Delimiters
    public static final String UI_ITEM_SEPARATOR = " | ";

    private PrivateSpaceConstants() {
        // Prevent instantiation
    }
}
