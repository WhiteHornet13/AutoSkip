plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "dev.whitehornet.autoskip.feature.detection"
}

dependencies {
    implementation(project(":core:common"))
    testImplementation(libs.junit)
}
