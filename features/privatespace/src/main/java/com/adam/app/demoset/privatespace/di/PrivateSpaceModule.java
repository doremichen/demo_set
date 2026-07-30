/*
 * MIT License
 *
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

package com.adam.app.demoset.privatespace.di;

import android.os.Build;

import com.adam.app.demoset.privatespace.data.receiver.ProfileStateReceiver;
import com.adam.app.demoset.privatespace.data.repository.PrivateSpaceRepositoryImpl;
import com.adam.app.demoset.privatespace.data.strategy.Android15PrivateSpaceStrategy;
import com.adam.app.demoset.privatespace.data.strategy.IProfileDetectionStrategy;
import com.adam.app.demoset.privatespace.data.strategy.LegacyProfileStrategy;
import com.adam.app.demoset.privatespace.domain.repository.IPrivateSpaceRepository;

import javax.inject.Singleton;

import dagger.Binds;
import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.components.SingletonComponent;

/**
 * Hilt module for providing Private Space feature dependencies.
 */
@Module
@InstallIn(SingletonComponent.class)
public abstract class PrivateSpaceModule {

    @Provides
    @Singleton
    public static IProfileDetectionStrategy provideDetectionStrategy() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            return new Android15PrivateSpaceStrategy();
        } else {
            return new LegacyProfileStrategy();
        }
    }

    @Provides
    @Singleton
    public static ProfileStateReceiver provideProfileStateReceiver() {
        return new ProfileStateReceiver();
    }

    @Binds
    @Singleton
    public abstract IPrivateSpaceRepository bindRepository(PrivateSpaceRepositoryImpl impl);
}
