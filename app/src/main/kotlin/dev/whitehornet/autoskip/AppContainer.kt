package dev.whitehornet.autoskip

import android.content.Context
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import dev.whitehornet.autoskip.core.data.AutoSkipRepository
import dev.whitehornet.autoskip.core.data.SystemStatusProvider
import dev.whitehornet.autoskip.feature.home.HomeViewModel
import dev.whitehornet.autoskip.feature.service.AndroidSystemStatusProvider

/** Inyección de dependencias manual (suficiente para el tamaño del proyecto). */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val repository: AutoSkipRepository = AutoSkipRepository.getInstance(appContext)
    val systemStatusProvider: SystemStatusProvider = AndroidSystemStatusProvider(appContext)

    val homeViewModelFactory: ViewModelProvider.Factory = viewModelFactory {
        initializer { HomeViewModel(repository, systemStatusProvider) }
    }
}
