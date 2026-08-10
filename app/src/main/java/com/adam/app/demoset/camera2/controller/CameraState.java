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

/**
 * Interface for Camera States (The Visitor in Visitor Pattern).
 */
public interface CameraState {
    /**
     * Visits the controller to perform actions based on the capture result.
     * @param controller The camera controller
     * @param stateMachine The state machine handler
     * @param result The capture result
     */
    void visit(ICameraController controller, ICameraStateMachine stateMachine, CaptureResult result);
}

class PreviewState implements CameraState {
    @Override
    public void visit(ICameraController controller, ICameraStateMachine stateMachine, CaptureResult result) {
        // Do nothing in preview
    }
}

class WaitingLockState implements CameraState {
    @Override
    public void visit(ICameraController controller, ICameraStateMachine stateMachine, CaptureResult result) {
        Integer afState = result.get(CaptureResult.CONTROL_AF_STATE);
        if (afState == null) {
            controller.doCaptureStillPicture();
            return;
        }

        if (CaptureResult.CONTROL_AF_STATE_FOCUSED_LOCKED == afState ||
                CaptureResult.CONTROL_AF_STATE_NOT_FOCUSED_LOCKED == afState) {
            Integer aeState = result.get(CaptureResult.CONTROL_AE_STATE);
            if (aeState == null || aeState == CaptureResult.CONTROL_AE_STATE_CONVERGED) {
                stateMachine.transitionTo(new PictureTakenState());
                controller.doCaptureStillPicture();
            } else {
                stateMachine.transitionTo(new WaitingPrecaptureState());
                controller.doRunPrecaptureSequence();
            }
        }
    }
}

class WaitingPrecaptureState implements CameraState {
    @Override
    public void visit(ICameraController controller, ICameraStateMachine stateMachine, CaptureResult result) {
        Integer aeState = result.get(CaptureResult.CONTROL_AE_STATE);
        if (aeState == null ||
                aeState == CaptureResult.CONTROL_AE_STATE_PRECAPTURE ||
                aeState == CaptureResult.CONTROL_AE_STATE_FLASH_REQUIRED) {
            stateMachine.transitionTo(new WaitingNonPrecaptureState());
        }
    }
}

class WaitingNonPrecaptureState implements CameraState {
    @Override
    public void visit(ICameraController controller, ICameraStateMachine stateMachine, CaptureResult result) {
        Integer aeState = result.get(CaptureResult.CONTROL_AE_STATE);
        if (aeState == null || aeState != CaptureResult.CONTROL_AE_STATE_PRECAPTURE) {
            stateMachine.transitionTo(new PictureTakenState());
            controller.doCaptureStillPicture();
        }
    }
}

class PictureTakenState implements CameraState {
    @Override
    public void visit(ICameraController controller, ICameraStateMachine stateMachine, CaptureResult result) {
        // Picture already taken
    }
}
