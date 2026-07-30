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

package com.adam.app.demoset.privatespace.view;

import android.os.Bundle;
import android.view.WindowManager;
import android.widget.Toast;

import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.adam.app.demoset.privatespace.R;
import com.adam.app.demoset.privatespace.databinding.ActivityPrivateSpaceBinding;
import com.adam.app.demoset.privatespace.view.adapter.ChatAdapter;
import com.adam.app.demoset.privatespace.viewmodel.PrivateSpaceViewModel;

import dagger.hilt.android.AndroidEntryPoint;

/**
 * Activity demonstrating Android 15 Private Space and sandbox isolation awareness.
 * Uses View Binding and a Facade-driven ViewModel.
 */
@AndroidEntryPoint
public class PrivateSpaceActivity extends AppCompatActivity {

    private ActivityPrivateSpaceBinding mBinding;
    private PrivateSpaceViewModel mViewModel;
    private ChatAdapter mChatAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mBinding = DataBindingUtil.setContentView(this, R.layout.activity_private_space);
        mViewModel = new ViewModelProvider(this).get(PrivateSpaceViewModel.class);
        mBinding.setViewModel(mViewModel);
        mBinding.setLifecycleOwner(this);

        setupToolbar();
        setupChatList();
        observeViewModel();
    }

    private void setupToolbar() {
        setSupportActionBar(mBinding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        mBinding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupChatList() {
        mChatAdapter = new ChatAdapter();
        mBinding.rvChat.setLayoutManager(new LinearLayoutManager(this));
        mBinding.rvChat.setAdapter(mChatAdapter);
    }

    private void observeViewModel() {
        mViewModel.getProfileInfoLiveData().observe(this, info -> {
            mBinding.invalidateAll(); // Refresh DataBinding for Profile Info
        });

        mViewModel.getChatMessages().observe(this, messages -> {
            if (messages != null) {
                mChatAdapter.submitList(messages);
            }
        });

        mViewModel.getFlagSecureEnabled().observe(this, enabled -> {
            if (enabled) {
                getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            } else {
                getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
            }
        });

        mViewModel.getToastMessageResId().observe(this, this::showToast);
    }

    /**
     * Displays a system toast message using the provided string resource ID.
     *
     * @param resId The resource ID of the string to display.
     */
    private void showToast(@StringRes int resId) {
        Toast.makeText(this, resId, Toast.LENGTH_SHORT).show();
    }
}
