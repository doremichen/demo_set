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

import android.hardware.camera2.CaptureResult;

import javax.inject.Inject;
import javax.inject.Singleton;

/**
 * Implementation of Camera State Machine Handler.
 */
@Singleton
public final class CameraStateMachineImpl implements ICameraStateMachine {

    private ICameraController mController;
    private CameraState mState = new PreviewState();

    @Inject
    public CameraStateMachineImpl() {}

    @Override
    public void setController(ICameraController controller) {
        this.mController = controller;
    }

    @Override
    public void processResult(CaptureResult result) {
        if (mController != null) {
            mController.accept(mState, result);
        }
    }

    @Override
    public void transitionTo(CameraState state) {
        this.mState = state;
    }

    @Override
    public void reset() {
        this.mState = new PreviewState();
        if (mController != null) {
            mController.doUnlockFocus();
        }
    }
}
