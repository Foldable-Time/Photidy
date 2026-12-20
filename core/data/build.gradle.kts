plugins {
    id("photidy.android.library")
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "app.photidy.core.data"
}

dependencies {
    api(project(":core:model"))
    implementation(project(":core:platform"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.tensorflow.lite)

    testImplementation(libs.kotlinx.coroutines.test)
}
