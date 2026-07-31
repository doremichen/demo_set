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

package com.adam.app.demoset.alarm.domain.usecase;

import com.adam.app.demoset.alarm.domain.model.AlarmStrategy;
import com.adam.app.demoset.alarm.domain.repository.AlarmRepository;

import javax.inject.Inject;

/**
 * UseCase to handle scheduling an alarm with validation.
 */
public class ScheduleAlarmUseCase {

    private final AlarmRepository mAlarmRepository;

    @Inject
    public ScheduleAlarmUseCase(AlarmRepository alarmRepository) {
        mAlarmRepository = alarmRepository;
    }

    /**
     * Executes the scheduling logic.
     * @param currentTime Current system time.
     * @param offsetMillis Offset in milliseconds.
     * @param strategy The selected strategy.
     * @return Error message if scheduling failed, null otherwise.
     */
    public String execute(long currentTime, long offsetMillis, AlarmStrategy strategy) {
        if (offsetMillis <= 0) {
            return "Offset must be greater than 0";
        }

        if (strategy == null) {
            return "Unknown strategy selected";
        }

        String validationError = strategy.validate(offsetMillis);
        if (validationError != null) {
            return validationError;
        }

        long triggerTime = currentTime + offsetMillis;

        switch (strategy) {
            case REPEAT:
                mAlarmRepository.scheduleRepeating(triggerTime, offsetMillis);
                break;
            case INEXACT_REPEAT:
                mAlarmRepository.scheduleInexactRepeating(triggerTime, offsetMillis);
                break;
            case ALLOW_WHILE_IDLE:
                mAlarmRepository.scheduleAllowWhileIdle(triggerTime);
                break;
            case EXACT_ALLOW_WHILE_IDLE:
                mAlarmRepository.scheduleExactAllowWhileIdle(triggerTime);
                break;
        }

        return null;
    }
}
