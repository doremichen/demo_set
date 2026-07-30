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

package com.adam.app.demoset.privatespace.domain.model;

import androidx.annotation.NonNull;

/**
 * Domain model representing an in-memory sensitive chat message in SecureChat.
 */
public class ChatMessage {

    private final String mId;
    private final String mSenderName;
    private final long mTimestamp;
    private final boolean mIsConfidential;
    private String mContent;

    /**
     * Constructs a new {@link ChatMessage}.
     *
     * @param id             Unique message identifier.
     * @param senderName     Name of the sender.
     * @param content        Text content of the message.
     * @param timestamp      Unix timestamp in milliseconds.
     * @param isConfidential True if message contains sensitive confidential data.
     */
    public ChatMessage(
            @NonNull String id,
            @NonNull String senderName,
            @NonNull String content,
            long timestamp,
            boolean isConfidential) {
        this.mId = id;
        this.mSenderName = senderName;
        this.mContent = content;
        this.mTimestamp = timestamp;
        this.mIsConfidential = isConfidential;
    }

    @NonNull
    public String getId() {
        return mId;
    }

    @NonNull
    public String getSenderName() {
        return mSenderName;
    }

    @NonNull
    public String getContent() {
        return mContent;
    }

    public long getTimestamp() {
        return mTimestamp;
    }

    public boolean isConfidential() {
        return mIsConfidential;
    }

    /**
     * Overwrites confidential message content with sanitized placeholder text.
     *
     * @param sanitizedText Content to replace sensitive data with.
     */
    public void sanitizeContent(@NonNull String sanitizedText) {
        if (mIsConfidential) {
            this.mContent = sanitizedText;
        }
    }
}
