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
package com.adam.app.demoset.camera2.domain;

import android.app.Activity;
import android.content.Context;
import android.view.TextureView;

/**
 * Enum for Camera Use Cases.
 */
public enum CameraUseCase {
    START_THREAD {
        @Override
        public void execute(ICameraRepository repository, Object... args) {
            repository.startCameraThread();
        }
    },
    STOP_THREAD {
        @Override
        public void execute(ICameraRepository repository, Object... args) {
            repository.stopCameraThread();
        }
    },
    OPEN_CAMERA {
        @Override
        public void execute(ICameraRepository repository, Object... args) {
            repository.openCamera((Context) args[0], (Integer) args[1]);
        }
    },
    CLOSE_CAMERA {
        @Override
        public void execute(ICameraRepository repository, Object... args) {
            repository.closeCamera();
        }
    },
    CAPTURE_PICTURE {
        @Override
        public void execute(ICameraRepository repository, Object... args) {
            repository.capturePicture();
        }
    },
    SET_PREVIEW_CONTENT {
        @Override
        public void execute(ICameraRepository repository, Object... args) {
            repository.setPreviewContent((TextureView) args[0]);
        }
    },
    CONFIGURE_TRANSFORM {
        @Override
        public void execute(ICameraRepository repository, Object... args) {
            repository.configureTransform((Integer) args[0], (Integer) args[1], (Activity) args[2]);
        }
    },
    REGISTER_CALLBACK {
        @Override
        public void execute(ICameraRepository repository, Object... args) {
            repository.registerCallback((CameraRepositoryCallback) args[0]);
        }
    },
    UNREGISTER_CALLBACK {
        @Override
        public void execute(ICameraRepository repository, Object... args) {
            repository.unregisterCallback((CameraRepositoryCallback) args[0]);
        }
    };

    /**
     * Abstract execute method to be implemented by each enum constant.
     *
     * @param repository The camera repository
     * @param args       Optional arguments for the use case
     */
    public abstract void execute(ICameraRepository repository, Object... args);
}
