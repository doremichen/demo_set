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
package com.adam.app.demoset.camera2.di;

import com.adam.app.demoset.camera2.controller.CameraStateMachineImpl;
import com.adam.app.demoset.camera2.controller.ICameraController;
import com.adam.app.demoset.camera2.controller.ICameraStateMachine;
import com.adam.app.demoset.camera2.controller.MyCameraController;
import com.adam.app.demoset.camera2.data.CameraRepositoryImpl;
import com.adam.app.demoset.camera2.domain.ICameraRepository;

import javax.inject.Singleton;

import dagger.Binds;
import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.components.SingletonComponent;

/**
 * Hilt module for Camera related dependencies.
 */
@Module
@InstallIn(SingletonComponent.class)
public abstract class CameraModule {

    @Binds
    @Singleton
    public abstract ICameraRepository bindCameraRepository(CameraRepositoryImpl impl);

    @Binds
    @Singleton
    public abstract ICameraController bindCameraController(MyCameraController impl);

    @Binds
    @Singleton
    public abstract ICameraStateMachine bindCameraStateMachine(CameraStateMachineImpl impl);
}
