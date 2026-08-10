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
package com.adam.app.demoset.camera2.data;

import android.app.Activity;
import android.content.Context;
import android.view.TextureView;

import com.adam.app.demoset.camera2.controller.ICameraController;
import com.adam.app.demoset.camera2.controller.MyCameraController;
import com.adam.app.demoset.camera2.domain.CameraRepositoryCallback;
import com.adam.app.demoset.camera2.domain.ICameraRepository;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

import javax.inject.Inject;
import javax.inject.Singleton;

/**
 * Implementation of ICameraRepository.
 */
@Singleton
public final class CameraRepositoryImpl implements ICameraRepository {

    private final ICameraController mCameraController;
    private final Map<CameraRepositoryCallback, MyCameraController.CameraCallback> mCallbackMap = 
            Collections.synchronizedMap(new WeakHashMap<>());

    @Inject
    public CameraRepositoryImpl(ICameraController cameraController) {
        this.mCameraController = cameraController;
    }

    @Override
    public void startCameraThread() {
        mCameraController.startCameraThread();
    }

    @Override
    public void stopCameraThread() {
        mCameraController.stopCameraThread();
    }

    @Override
    public void openCamera(Context context, int lensFacing) {
        mCameraController.openCamera(context, lensFacing);
    }

    @Override
    public void closeCamera() {
        mCameraController.closeCamera();
    }

    @Override
    public void capturePicture() {
        mCameraController.capturePicture();
    }

    @Override
    public void setPreviewContent(TextureView view) {
        mCameraController.setPreviewContent(view);
    }

    @Override
    public void configureTransform(int width, int height, Activity activity) {
        mCameraController.configureTransform(width, height, activity);
    }

    @Override
    public void registerCallback(CameraRepositoryCallback callback) {
        MyCameraController.CameraCallback wrapped = new MyCameraController.CameraCallback() {
            @Override
            public void onCaptureDone() {
                callback.onCaptureDone();
            }

            @Override
            public void info(String str) {
                callback.info(str);
            }

            @Override
            public void onDeviceStateError(int code) {
                callback.onDeviceStateError(code);
            }

            @Override
            public String getPath() {
                return callback.getPath();
            }

            @Override
            public void onSaveImageComplete() {
                callback.onSaveImageComplete();
            }
        };
        mCallbackMap.put(callback, wrapped);
        mCameraController.registerCallback(wrapped);
    }

    @Override
    public void unregisterCallback(CameraRepositoryCallback callback) {
        MyCameraController.CameraCallback wrapped = mCallbackMap.remove(callback);
        if (wrapped != null) {
            mCameraController.unregisterCallback(wrapped);
        }
    }
}
