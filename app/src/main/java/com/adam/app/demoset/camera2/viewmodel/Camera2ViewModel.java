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
package com.adam.app.demoset.camera2.viewmodel;

import android.app.Application;
import android.content.Context;
import android.hardware.camera2.CameraCharacteristics;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.adam.app.demoset.R;
import com.adam.app.demoset.camera2.domain.CameraRepositoryCallback;
import com.adam.app.demoset.camera2.domain.CameraUseCase;
import com.adam.app.demoset.camera2.domain.CameraUseCaseBridge;
import com.adam.app.demoset.utils.Utils;

import java.io.File;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

/**
 * ViewModel for Camera2 Demo.
 */
@HiltViewModel
public class Camera2ViewModel extends AndroidViewModel implements CameraRepositoryCallback {

    private final CameraUseCaseBridge mUseCaseBridge;

    private final MutableLiveData<Integer> mLensFacing = new MutableLiveData<>(CameraCharacteristics.LENS_FACING_BACK);
    private final MutableLiveData<Boolean> mCaptureDone = new MutableLiveData<>(false);
    private final MutableLiveData<String> mFilePath = new MutableLiveData<>();
    
    // UI Notification Events
    private final MutableLiveData<Integer> mToastEvent = new MutableLiveData<>();
    private final MutableLiveData<Integer> mErrorEvent = new MutableLiveData<>();
    private final MutableLiveData<Boolean> mShowResultRequest = new MutableLiveData<>();

    @Inject
    public Camera2ViewModel(@NonNull Application application, CameraUseCaseBridge bridge) {
        super(application);
        this.mUseCaseBridge = bridge;
        mUseCaseBridge.execute(CameraUseCase.REGISTER_CALLBACK, this);
    }

    // --- Actions for Activity to call ---

    public void startCameraThread() { 
        mUseCaseBridge.execute(CameraUseCase.START_THREAD); 
    }
    
    public void stopCameraThread() { 
        mUseCaseBridge.execute(CameraUseCase.STOP_THREAD); 
    }

    public void openCamera(Context context, int facing) {
        mLensFacing.setValue(facing);
        mUseCaseBridge.execute(CameraUseCase.OPEN_CAMERA, context, facing);
    }

    public void closeCamera() { 
        mUseCaseBridge.execute(CameraUseCase.CLOSE_CAMERA); 
    }
    
    public void capturePicture() { 
        mUseCaseBridge.execute(CameraUseCase.CAPTURE_PICTURE); 
    }
    
    public void performShowResult() { mShowResultRequest.setValue(true); }

    public void setPreviewContent(android.view.TextureView view) {
        mUseCaseBridge.execute(CameraUseCase.SET_PREVIEW_CONTENT, view);
    }

    public void configureTransform(int width, int height, android.app.Activity activity) {
        mUseCaseBridge.execute(CameraUseCase.CONFIGURE_TRANSFORM, width, height, activity);
    }

    public void switchCamera(Context context, boolean isFront) {
        int facing = isFront ? CameraCharacteristics.LENS_FACING_FRONT : CameraCharacteristics.LENS_FACING_BACK;
        mLensFacing.setValue(facing);
        mUseCaseBridge.execute(CameraUseCase.CLOSE_CAMERA);
        mUseCaseBridge.execute(CameraUseCase.OPEN_CAMERA, context, facing);
    }

    // --- LiveData for Activity to observe ---

    public LiveData<Integer> getLensFacing() { return mLensFacing; }
    public LiveData<Boolean> getCaptureDone() { return mCaptureDone; }
    public LiveData<String> getFilePath() { return mFilePath; }
    public LiveData<Integer> getToastEvent() { return mToastEvent; }
    public LiveData<Integer> getErrorEvent() { return mErrorEvent; }
    public LiveData<Boolean> getShowResultRequest() { return mShowResultRequest; }

    public void resetShowResultRequest() { mShowResultRequest.setValue(false); }

    // --- Repository Callbacks ---

    @Override
    public void onCaptureDone() {
        mCaptureDone.postValue(true);
        mToastEvent.postValue(R.string.demo_camera2_capture_done_toast);
    }

    @Override
    public void info(String str) {
        Utils.info(this, "Camera Info: " + str);
    }

    @Override
    public void onDeviceStateError(int code) { mErrorEvent.postValue(code); }

    @Override
    public String getPath() {
        File outputDir = new File(getApplication().getFilesDir(), "images");
        if (!outputDir.exists() && !outputDir.mkdirs()) {
            Utils.error(this, "Failed to create images directory");
        }
        File outputFile = new File(outputDir, System.currentTimeMillis() + ".jpg");
        String path = outputFile.getAbsolutePath();
        mFilePath.postValue(path);
        return path;
    }

    @Override
    public void onSaveImageComplete() {
        mToastEvent.postValue(R.string.demo_camera2_save_complete_toast);
    }

    public void resetCaptureDone() { mCaptureDone.setValue(false); }

    @Override
    protected void onCleared() {
        super.onCleared();
        mUseCaseBridge.execute(CameraUseCase.UNREGISTER_CALLBACK, this);
    }
}
