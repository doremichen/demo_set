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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.verify;

import com.adam.app.demoset.alarm.domain.model.AlarmStrategy;
import com.adam.app.demoset.alarm.domain.repository.AlarmRepository;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

/**
 * Unit tests for ScheduleAlarmUseCase.
 */
public class ScheduleAlarmUseCaseTest {

    @Mock
    private AlarmRepository mAlarmRepository;

    private ScheduleAlarmUseCase mUseCase;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        mUseCase = new ScheduleAlarmUseCase(mAlarmRepository);
    }

    @Test
    public void testExecute_InvalidOffset() {
        String result = mUseCase.execute(1000L, 0L, AlarmStrategy.REPEAT);
        assertEquals("Offset must be greater than 0", result);
    }

    @Test
    public void testExecute_NullStrategy() {
        String result = mUseCase.execute(1000L, 10000L, null);
        assertEquals("Unknown strategy selected", result);
    }

    @Test
    public void testExecute_Repeat_Valid() {
        long currentTime = 1000000L;
        long offset = 60000L;
        String result = mUseCase.execute(currentTime, offset, AlarmStrategy.REPEAT);
        assertNull(result);
        verify(mAlarmRepository).scheduleRepeating(currentTime + offset, offset);
    }

    @Test
    public void testExecute_Repeat_Invalid() {
        String result = mUseCase.execute(1000L, 59999L, AlarmStrategy.REPEAT);
        assertEquals("Repeating alarm requires at least 60s", result);
    }

    @Test
    public void testExecute_InexactRepeat_Valid() {
        long currentTime = 1000000L;
        long offset = 900000L;
        String result = mUseCase.execute(currentTime, offset, AlarmStrategy.INEXACT_REPEAT);
        assertNull(result);
        verify(mAlarmRepository).scheduleInexactRepeating(currentTime + offset, offset);
    }

    @Test
    public void testExecute_AllowWhileIdle() {
        long currentTime = 1000000L;
        long offset = 10000L;
        String result = mUseCase.execute(currentTime, offset, AlarmStrategy.ALLOW_WHILE_IDLE);
        assertNull(result);
        verify(mAlarmRepository).scheduleAllowWhileIdle(currentTime + offset);
    }

    @Test
    public void testExecute_ExactAllowWhileIdle() {
        long currentTime = 1000000L;
        long offset = 20000L;
        String result = mUseCase.execute(currentTime, offset, AlarmStrategy.EXACT_ALLOW_WHILE_IDLE);
        assertNull(result);
        verify(mAlarmRepository).scheduleExactAllowWhileIdle(currentTime + offset);
    }
}
