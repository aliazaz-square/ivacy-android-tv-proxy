package com.ivacy

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ivacy.uiTV.authentication.signup.SignUpTVViewModel

class ViewModelFactory<T> constructor(private val viewModel: T): ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel?> create(modelClass: Class<T>): T = viewModel as T
}