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

package com.adam.app.demoset.camera.presentation.viewmodel;

import android.net.Uri;

import androidx.camera.core.CameraSelector;
import androidx.camera.core.Preview;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.adam.app.demoset.camera.domain.usecase.CameraUseCaseDispatcher;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

/**
 * ViewModel for CameraX Demo.
 * Driven by State: Activity observes state changes to perform lifecycle bindings.
 */
@HiltViewModel
public class CameraXViewModel extends ViewModel {

    private final MutableLiveData<Boolean> mViewPhotoEvent = new MutableLiveData<>(false);
    
    // State-driven: The source of truth for lens facing
    private final MutableLiveData<Integer> mLensFacing = new MutableLiveData<>(CameraSelector.LENS_FACING_BACK);
    
    private final CameraUseCaseDispatcher mDispatcher;

    @Inject
    public CameraXViewModel(CameraUseCaseDispatcher dispatcher) {
        this.mDispatcher = dispatcher;
    }

    public LiveData<String> getStatusText() {
        return mDispatcher.getCameraStatus();
    }

    public LiveData<Uri> getLastPhotoUri() {
        return mDispatcher.getLastPhotoUri();
    }

    public LiveData<Boolean> getViewPhotoEvent() {
        return mViewPhotoEvent;
    }

    public LiveData<Integer> getLensFacing() {
        return mLensFacing;
    }

    /**
     * Action called by Data Binding to update the state.
     */
    public void switchCamera() {
        Integer current = mLensFacing.getValue();
        if (current != null) {
            mLensFacing.setValue(current == CameraSelector.LENS_FACING_BACK ? 
                    CameraSelector.LENS_FACING_FRONT : CameraSelector.LENS_FACING_BACK);
        }
    }

    public void initializeCamera(LifecycleOwner lifecycleOwner, Preview.SurfaceProvider surfaceProvider) {
        Integer facing = mLensFacing.getValue();
        if (facing != null) {
            mDispatcher.startCamera(lifecycleOwner, surfaceProvider, facing);
        }
    }

    public void performCapture() {
        mDispatcher.capturePhoto();
    }

    public void triggerViewPhoto() {
        if (mDispatcher.getLastPhotoUri().getValue() != null) {
            mViewPhotoEvent.setValue(true);
        }
    }

    public void onViewPhotoHandled() {
        mViewPhotoEvent.setValue(false);
    }
}
