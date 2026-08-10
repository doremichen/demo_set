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
package com.adam.app.demoset.camera2.controller;

import android.app.Activity;
import android.content.Context;
import android.hardware.camera2.CaptureResult;
import android.view.TextureView;

/**
 * Interface for Camera Controller (The Element in Visitor Pattern).
 */
public interface ICameraController {
    void startCameraThread();
    void stopCameraThread();
    void openCamera(Context context, int lensFacing);
    void closeCamera();
    void capturePicture();
    void setPreviewContent(TextureView view);
    void configureTransform(int width, int height, Activity activity);
    void registerCallback(MyCameraController.CameraCallback callback);
    void unregisterCallback(MyCameraController.CameraCallback callback);

    // --- Element methods ---
    
    /**
     * Accepts a state visitor to perform actions on the controller.
     * @param visitor The state visitor
     * @param result The capture result to process
     */
    void accept(CameraState visitor, CaptureResult result);
    
    // Hard actions that visitor can trigger
    void doCaptureStillPicture();
    void doRunPrecaptureSequence();
    void doUnlockFocus();
}
