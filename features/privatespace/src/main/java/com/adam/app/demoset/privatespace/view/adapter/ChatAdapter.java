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

package com.adam.app.demoset.privatespace.view.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.adam.app.demoset.privatespace.databinding.ItemChatMessageBinding;
import com.adam.app.demoset.privatespace.domain.model.ChatMessage;

/**
 * Adapter for displaying chat messages using ListAdapter and View Binding.
 */
public class ChatAdapter extends ListAdapter<ChatMessage, ChatAdapter.ChatViewHolder> {

    /**
     * DiffCallback for calculating differences between ChatMessage lists.
     */
    private static final DiffUtil.ItemCallback<ChatMessage> DIFF_CALLBACK = new DiffUtil.ItemCallback<ChatMessage>() {
        @Override
        public boolean areItemsTheSame(@NonNull ChatMessage oldItem, @NonNull ChatMessage newItem) {
            return oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull ChatMessage oldItem, @NonNull ChatMessage newItem) {
            return oldItem.getContent().equals(newItem.getContent())
                    && oldItem.isConfidential() == newItem.isConfidential();
        }
    };

    public ChatAdapter() {
        super(DIFF_CALLBACK);
    }

    @NonNull
    @Override
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        ItemChatMessageBinding binding = ItemChatMessageBinding.inflate(inflater, parent, false);
        return new ChatViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    /**
     * ViewHolder class using View Binding to avoid findViewById.
     */
    static class ChatViewHolder extends RecyclerView.ViewHolder {
        private final ItemChatMessageBinding mBinding;

        ChatViewHolder(@NonNull ItemChatMessageBinding binding) {
            super(binding.getRoot());
            this.mBinding = binding;
        }

        void bind(@NonNull ChatMessage message) {
            mBinding.tvSender.setText(message.getSenderName());
            mBinding.tvContent.setText(message.getContent());

            Context context = mBinding.getRoot().getContext();
            if (message.isConfidential()) {
                mBinding.tvContent.setTextColor(ContextCompat.getColor(context,
                        com.google.android.material.R.color.design_default_color_error));
            } else {
                mBinding.tvContent.setTextColor(ContextCompat.getColor(context,
                        android.R.color.darker_gray));
            }
        }
    }
}
