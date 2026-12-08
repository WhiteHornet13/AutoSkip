plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "dev.whitehornet.autoskip.core.data"
}

dependencies {
    api(libs.kotlinx.coroutines.android)
}
