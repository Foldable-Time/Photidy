plugins {
    id("photidy.android.compose")
}

android {
    namespace = "app.photidy.feature.organizer"
}

dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:data"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:localization"))
    implementation(project(":core:platform"))
    implementation(libs.androidx.activity.compose)
}
