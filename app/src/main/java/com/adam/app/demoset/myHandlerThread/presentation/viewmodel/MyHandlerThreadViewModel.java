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

package com.adam.app.demoset.myHandlerThread.presentation.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.adam.app.demoset.myHandlerThread.application.usecase.HandlerThreadUseCase;
import com.adam.app.demoset.myHandlerThread.domain.model.WorkData;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

/**
 * ViewModel for HandlerThread demo following MVVM and Clean Architecture.
 * Interacts exclusively with HandlerThreadUseCase (strictly respecting AS-02 and [RULE-ARCH-08]).
 */
@HiltViewModel
public class MyHandlerThreadViewModel extends ViewModel {

    private final HandlerThreadUseCase mUseCase;

    private final LiveData<String> mCounterText;
    private final LiveData<Boolean> mIsActive;
    private final MutableLiveData<String> mToastMessage = new MutableLiveData<>();

    @Inject
    public MyHandlerThreadViewModel(HandlerThreadUseCase useCase) {
        this.mUseCase = useCase;

        // Start underlying thread via UseCase
        mUseCase.execute(HandlerThreadUseCase.Action.START, null);

        LiveData<WorkData> workDataLiveData = mUseCase.execute(HandlerThreadUseCase.Action.GET_WORK_DATA, null);
        mCounterText = Transformations.map(workDataLiveData, workData -> {
            return workData != null ? String.valueOf(workData.getCounter()) : "0";
        });

        mIsActive = mUseCase.execute(HandlerThreadUseCase.Action.GET_ACTIVE_STATE, null);
    }

    public LiveData<String> getCounterText() {
        return mCounterText;
    }

    public LiveData<Boolean> getIsActive() {
        return mIsActive;
    }

    public LiveData<String> getToastMessage() {
        return mToastMessage;
    }

    public void executeTask() {
        Boolean active = mIsActive.getValue();
        if (Boolean.TRUE.equals(active)) {
            mToastMessage.setValue("Task is already active");
            return;
        }
        mUseCase.execute(HandlerThreadUseCase.Action.EXECUTE, null);
        mToastMessage.setValue("Handler Thread task started");
    }

    public void cancelTask() {
        Boolean active = mIsActive.getValue();
        if (Boolean.FALSE.equals(active)) {
            mToastMessage.setValue("Task is already idle");
            return;
        }
        mUseCase.execute(HandlerThreadUseCase.Action.CANCEL, null);
        mToastMessage.setValue("Handler Thread task cancelled");
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        mUseCase.execute(HandlerThreadUseCase.Action.QUIT, null);
    }
}
