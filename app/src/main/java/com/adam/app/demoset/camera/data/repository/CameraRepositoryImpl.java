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

package com.adam.app.demoset.camera.data.repository;

import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;

import androidx.annotation.NonNull;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageCapture;
import androidx.camera.core.ImageCaptureException;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.adam.app.demoset.R;
import com.adam.app.demoset.camera.domain.repository.CameraRepository;
import com.adam.app.demoset.utils.DemoAppConstants;
import com.google.common.util.concurrent.ListenableFuture;

import java.text.SimpleDateFormat;
import java.util.Locale;
import java.util.concurrent.ExecutionException;

import javax.inject.Inject;
import javax.inject.Singleton;

import dagger.hilt.android.qualifiers.ApplicationContext;

/**
 * Data layer implementation of CameraRepository using CameraX.
 */
@Singleton
public class CameraRepositoryImpl implements CameraRepository {

    private static final String FILENAME_FORMAT = DemoAppConstants.FILENAME_FORMAT_CAMERA;

    private final Context mContext;
    private ImageCapture mImageCapture;

    private final MutableLiveData<String> mStatusText = new MutableLiveData<>();
    private final MutableLiveData<Uri> mLastPhotoUri = new MutableLiveData<>();

    @Inject
    public CameraRepositoryImpl(@ApplicationContext Context context) {
        this.mContext = context;
    }

    @Override
    public void startCamera(LifecycleOwner lifecycleOwner, Preview.SurfaceProvider surfaceProvider, int lensFacing) {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture = ProcessCameraProvider.getInstance(mContext);

        cameraProviderFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = cameraProviderFuture.get();

                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(surfaceProvider);

                mImageCapture = new ImageCapture.Builder().build();

                CameraSelector cameraSelector = new CameraSelector.Builder()
                        .requireLensFacing(lensFacing)
                        .build();

                cameraProvider.unbindAll();
                cameraProvider.bindToLifecycle(lifecycleOwner, cameraSelector, preview, mImageCapture);

                String status = lensFacing == CameraSelector.LENS_FACING_BACK ?
                        mContext.getString(R.string.label_camera_ready_back) :
                        mContext.getString(R.string.label_camera_ready_front);
                mStatusText.postValue(mContext.getString(R.string.label_camera_state, status));

            } catch (ExecutionException | InterruptedException e) {
                mStatusText.postValue(mContext.getString(R.string.msg_camera_error, "Binding failed: " + e.getMessage()));
            }
        }, ContextCompat.getMainExecutor(mContext));
    }

    @Override
    public void takePhoto() {
        if (mImageCapture == null) return;

        String name = new SimpleDateFormat(FILENAME_FORMAT, Locale.US)
                .format(System.currentTimeMillis());
        ContentValues contentValues = new ContentValues();
        contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
        contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg");
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.P) {
            contentValues.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/CameraX-Image");
        }

        ImageCapture.OutputFileOptions outputOptions = new ImageCapture.OutputFileOptions.Builder(
                mContext.getContentResolver(),
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                contentValues)
                .build();

        mImageCapture.takePicture(
                outputOptions,
                ContextCompat.getMainExecutor(mContext),
                new ImageCapture.OnImageSavedCallback() {
                    @Override
                    public void onImageSaved(@NonNull ImageCapture.OutputFileResults output) {
                        Uri savedUri = output.getSavedUri();
                        mLastPhotoUri.postValue(savedUri);
                        String fileName = savedUri != null ? savedUri.getLastPathSegment() : DemoAppConstants.UNKNOWN_STATUS.toLowerCase();
                        mStatusText.postValue(mContext.getString(R.string.label_photo_saved, fileName));
                    }

                    @Override
                    public void onError(@NonNull ImageCaptureException exc) {
                        mStatusText.postValue(mContext.getString(R.string.msg_camera_error, "Capture failed: " + exc.getMessage()));
                    }
                }
        );
    }

    @Override
    public LiveData<String> getStatusText() {
        return mStatusText;
    }

    @Override
    public LiveData<Uri> getLastPhotoUri() {
        return mLastPhotoUri;
    }
}
