package org.bangkkuser.bakafy.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import org.bangkkuser.bakafy.AppContainer
import org.bangkkuser.bakafy.BakafyApplication

@Composable
inline fun <reified VM : ViewModel> bakafyViewModel(
    crossinline create: (AppContainer) -> VM,
): VM {
    val container = (LocalContext.current.applicationContext as BakafyApplication).container
    return viewModel(
        factory = viewModelFactory {
            initializer { create(container) }
        },
    )
}
