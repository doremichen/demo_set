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

import androidx.camera.core.Preview;
import androidx.lifecycle.LifecycleOwner;

/**
 * Enum-based Use Cases for Camera operations.
 * Encapsulates all domain actions into a single type-safe enumeration.
 */
public enum CameraUseCase {
    START_CAMERA {
        @Override
        public <T> T execute(CameraBridge bridge, Object... args) {
            bridge.getRepository().startCamera(
                    (LifecycleOwner) args[0],
                    (Preview.SurfaceProvider) args[1],
                    (Integer) args[2]
            );
            return null;
        }
    },
    CAPTURE_PHOTO {
        @Override
        public <T> T execute(CameraBridge bridge, Object... args) {
            bridge.getRepository().takePhoto();
            return null;
        }
    },
    GET_STATUS {
        @SuppressWarnings("unchecked")
        @Override
        public <T> T execute(CameraBridge bridge, Object... args) {
            return (T) bridge.getRepository().getStatusText();
        }
    },
    GET_LAST_PHOTO {
        @SuppressWarnings("unchecked")
        @Override
        public <T> T execute(CameraBridge bridge, Object... args) {
            return (T) bridge.getRepository().getLastPhotoUri();
        }
    };

    /**
     * Executes the use case logic.
     *
     * @param bridge The bridge to access dependencies.
     * @param args   Variable arguments for the action.
     * @param <T>    Return type.
     * @return The result of the use case execution.
     */
    public abstract <T> T execute(CameraBridge bridge, Object... args);
}
