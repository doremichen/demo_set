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

package com.adam.app.demoset.camera.domain.usecase;

import android.net.Uri;

import androidx.camera.core.Preview;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.LiveData;

import com.adam.app.demoset.camera.domain.repository.CameraRepository;

import javax.inject.Inject;
import javax.inject.Singleton;

/**
 * Dispatcher class that acts as a Bridge between the Presentation layer and the Enum-based Use Cases.
 * Implements the Bridge interface to provide Repository access to Use Cases.
 */
@Singleton
public class CameraUseCaseDispatcher implements CameraBridge {

    private final CameraRepository mRepository;

    @Inject
    public CameraUseCaseDispatcher(CameraRepository repository) {
        this.mRepository = repository;
    }

    @Override
    public CameraRepository getRepository() {
        return mRepository;
    }

    public void startCamera(LifecycleOwner lifecycleOwner, Preview.SurfaceProvider surfaceProvider, int lensFacing) {
        CameraUseCase.START_CAMERA.execute(this, lifecycleOwner, surfaceProvider, lensFacing);
    }

    public void capturePhoto() {
        CameraUseCase.CAPTURE_PHOTO.execute(this);
    }

    public LiveData<String> getCameraStatus() {
        return CameraUseCase.GET_STATUS.execute(this);
    }

    public LiveData<Uri> getLastPhotoUri() {
        return CameraUseCase.GET_LAST_PHOTO.execute(this);
    }
}
