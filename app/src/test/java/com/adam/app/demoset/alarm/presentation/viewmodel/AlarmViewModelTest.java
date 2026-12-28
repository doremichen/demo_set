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

package com.adam.app.demoset.alarm.presentation.viewmodel;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.os.Build;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.adam.app.demoset.R;
import com.adam.app.demoset.alarm.domain.model.AlarmStrategy;
import com.adam.app.demoset.alarm.domain.usecase.CancelAlarmUseCase;
import com.adam.app.demoset.alarm.domain.usecase.CheckAlarmPermissionUseCase;
import com.adam.app.demoset.alarm.domain.usecase.ScheduleAlarmUseCase;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * Unit tests for AlarmViewModel using Robolectric.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = Build.VERSION_CODES.P)
public class AlarmViewModelTest {

    @Rule
    public InstantTaskExecutorRule mInstantTaskExecutorRule = new InstantTaskExecutorRule();

    @Mock
    private ScheduleAlarmUseCase mScheduleAlarmUseCase;
    @Mock
    private CancelAlarmUseCase mCancelAlarmUseCase;
    @Mock
    private CheckAlarmPermissionUseCase mCheckAlarmPermissionUseCase;

    private AlarmViewModel mViewModel;
    private AutoCloseable mMocks;

    @Before
    public void setUp() {
        mMocks = MockitoAnnotations.openMocks(this);
        when(mCheckAlarmPermissionUseCase.execute(any())).thenReturn(true);
        mViewModel = new AlarmViewModel(
                mScheduleAlarmUseCase, mCancelAlarmUseCase, mCheckAlarmPermissionUseCase);
    }

    @After
    public void tearDown() throws Exception {
        if (mMocks != null) {
            mMocks.close();
        }
    }

    @Test
    public void testInitialValues() {
        assertEquals(Integer.valueOf(0), mViewModel.getAlarmCount().getValue());
        assertEquals(Boolean.FALSE, mViewModel.isRunning().getValue());
        assertEquals(Integer.valueOf(R.id.Repeat), mViewModel.getSelectedStrategyId().getValue());
        assertEquals("5", mViewModel.getInputDelay().getValue());
    }

    @Test
    public void testIncrementCount() {
        mViewModel.incrementCount();
        assertEquals(Integer.valueOf(1), mViewModel.getAlarmCount().getValue());
    }

    @Test
    public void testToggleAlarmState_Start() {
        mViewModel.toggleAlarmState();
        assertEquals(Boolean.TRUE, mViewModel.isRunning().getValue());
        verify(mScheduleAlarmUseCase).execute(anyLong(), anyLong(), any(AlarmStrategy.class));
    }

    @Test
    public void testToggleAlarmState_PermissionMissing_DoesNotSchedule() {
        when(mCheckAlarmPermissionUseCase.execute(any())).thenReturn(false);

        mViewModel.toggleAlarmState();

        assertEquals(Boolean.FALSE, mViewModel.isRunning().getValue());
        verify(mScheduleAlarmUseCase, never()).execute(anyLong(), anyLong(), any());
    }

    @Test
    public void testToggleAlarmState_Stop() {
        mViewModel.setRunning(true);
        mViewModel.toggleAlarmState();
        assertEquals(Boolean.FALSE, mViewModel.isRunning().getValue());
        verify(mCancelAlarmUseCase).execute();
    }

    @Test
    public void testRequestSchedule_InvalidInput() {
        mViewModel.getInputDelay().setValue("not_a_number");
        mViewModel.requestSchedule();
        
        assertEquals("Invalid input number", mViewModel.getErrorMessage().getValue());
        assertEquals(Boolean.FALSE, mViewModel.isRunning().getValue());
    }

    @Test
    public void testRequestSchedule_UseCaseError() {
        when(mScheduleAlarmUseCase.execute(anyLong(), anyLong(), any())).thenReturn("Error message");
        mViewModel.requestSchedule();
        
        assertEquals("Error message", mViewModel.getErrorMessage().getValue());
        assertEquals(Boolean.FALSE, mViewModel.isRunning().getValue());
    }
}
