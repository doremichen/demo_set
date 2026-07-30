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

package com.adam.app.demoset.privatespace.domain.usecase;

import androidx.annotation.NonNull;

import com.adam.app.demoset.privatespace.domain.repository.IPrivateSpaceRepository;

import javax.inject.Inject;
import javax.inject.Singleton;

/**
 * Facade class (Controller) that acts as a bridge between Hilt and the Enum-based Use Case Set.
 */
@Singleton
public class PrivateSpaceUseCaseHandler {

    /**
     * Initializes the Use Case Set with the injected repository.
     *
     * @param repository The repository implementation provided by Hilt.
     */
    @Inject
    public PrivateSpaceUseCaseHandler(@NonNull IPrivateSpaceRepository repository) {
        // Wire the repository into the static enum set
        PrivateSpaceUseCaseSet.init(repository);
    }

    /**
     * Handles the execution of a specific operation from the Use Case Set.
     *
     * @param type The desired operation type.
     * @param <R>  The expected return type.
     * @return The result of the execution.
     */
    @SuppressWarnings("unchecked")
    @NonNull
    public <R> R handle(@NonNull PrivateSpaceUseCaseSet type) {
        return (R) type.execute();
    }
}
