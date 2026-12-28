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
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.when;

import com.adam.app.demoset.alarm.domain.model.AlarmStrategy;
import com.adam.app.demoset.alarm.domain.repository.AlarmRepository;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

/**
 * Unit tests for CheckAlarmPermissionUseCase.
 */
public class CheckAlarmPermissionUseCaseTest {

    @Mock
    private AlarmRepository mAlarmRepository;

    private CheckAlarmPermissionUseCase mUseCase;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        mUseCase = new CheckAlarmPermissionUseCase(mAlarmRepository);
    }

    @Test
    public void testExecute_PermissionMissing_OnlyBlocksExactStrategy() {
        when(mAlarmRepository.canScheduleExactAlarms()).thenReturn(false);
        for (AlarmStrategy strategy : AlarmStrategy.values()) {
            boolean isExact = strategy == AlarmStrategy.EXACT_ALLOW_WHILE_IDLE;
            assertEquals(strategy.name(), !isExact, mUseCase.execute(strategy));
        }
    }

    @Test
    public void testExecute_PermissionGranted_AllowsExactStrategy() {
        when(mAlarmRepository.canScheduleExactAlarms()).thenReturn(true);
        assertTrue(mUseCase.execute(AlarmStrategy.EXACT_ALLOW_WHILE_IDLE));
    }
}
