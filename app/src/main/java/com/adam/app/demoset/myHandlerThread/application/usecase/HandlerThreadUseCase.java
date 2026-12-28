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

package com.adam.app.demoset.myHandlerThread.application.usecase;

import com.adam.app.demoset.myHandlerThread.domain.repository.IHandlerThreadRepository;

import javax.inject.Inject;

/**
 * Enum-based UseCase for HandlerThread operations in the Application Layer following [RULE-PAT-01].
 */
public final class HandlerThreadUseCase {

    private final IHandlerThreadRepository mRepository;

    public enum Action {
        START {
            @Override
            public <T> T handle(IHandlerThreadRepository repo, Object data) {
                repo.start();
                return null;
            }
        },
        QUIT {
            @Override
            public <T> T handle(IHandlerThreadRepository repo, Object data) {
                repo.quit();
                return null;
            }
        },
        EXECUTE {
            @Override
            public <T> T handle(IHandlerThreadRepository repo, Object data) {
                repo.executeTask();
                return null;
            }
        },
        CANCEL {
            @Override
            public <T> T handle(IHandlerThreadRepository repo, Object data) {
                repo.cancelTask();
                return null;
            }
        },
        GET_WORK_DATA {
            @Override
            public <T> T handle(IHandlerThreadRepository repo, Object data) {
                return (T) repo.getWorkData();
            }
        },
        GET_ACTIVE_STATE {
            @Override
            public <T> T handle(IHandlerThreadRepository repo, Object data) {
                return (T) repo.getTaskActiveState();
            }
        };

        public abstract <T> T handle(IHandlerThreadRepository repo, Object data);
    }

    @Inject
    public HandlerThreadUseCase(IHandlerThreadRepository repository) {
        this.mRepository = repository;
    }

    public <T> T execute(Action action, Object data) {
        return action.handle(mRepository, data);
    }
}
