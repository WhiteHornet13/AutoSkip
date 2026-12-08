package dev.whitehornet.autoskip

import android.app.Application

class AutoSkipApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}
