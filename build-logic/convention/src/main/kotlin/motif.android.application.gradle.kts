plugins {
    id("com.android.application")
}

configureAndroid()

android {
    namespace = "dev.taiphuong.motif"
    defaultConfig {
        targetSdk = 37
    }
}
