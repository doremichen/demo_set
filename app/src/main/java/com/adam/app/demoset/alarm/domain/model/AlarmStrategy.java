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

package com.adam.app.demoset.alarm.domain.model;

import com.adam.app.demoset.R;

import java.util.Arrays;

/**
 * Enum defining different alarm strategies and their validation rules.
 */
public enum AlarmStrategy {
    REPEAT(R.id.Repeat) {
        @Override
        public String validate(long offset) {
            if (offset < 60000) {
                return "Repeating alarm requires at least 60s";
            }
            return null;
        }
    },
    INEXACT_REPEAT(R.id.inexactRepeat) {
        @Override
        public String validate(long offset) {
            if (offset < 900000) { // 15 mins
                return "Inexact repeating requires at least 15 mins";
            }
            return null;
        }
    },
    ALLOW_WHILE_IDLE(R.id.allWhileIdle),
    EXACT_ALLOW_WHILE_IDLE(R.id.exectAllowWhileIde) {
        @Override
        public boolean requiresExactAlarm() {
            return true;
        }
    };

    private final int mId;

    AlarmStrategy(int id) {
        mId = id;
    }

    public int getId() {
        return mId;
    }

    /**
     * Validates if the given offset meets the business rules for this strategy.
     * @return Error message if invalid, null if valid.
     */
    public String validate(long offset) {
        return null; // Default no-op validation
    }

    /**
     * Checks whether this strategy needs the exact alarm permission.
     */
    public boolean requiresExactAlarm() {
        return false;
    }

    /**
     * Finds the strategy matching the provided resource ID.
     */
    public static AlarmStrategy fromId(int id) {
        return Arrays.stream(values())
                .filter(s -> s.mId == id)
                .findFirst()
                .orElse(null);
    }
}
