package com.example.e_commercefoodordering.core.utils

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * A helper function to create a ViewModel with a custom factory in a Composable.
 */
@Suppress("UNCHECKED_CAST")
@Composable
inline fun <reified VM : ViewModel> rememberViewModel(
    crossinline factory: () -> VM
): VM {
    return viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return factory() as T
            }
        }
    )
}
