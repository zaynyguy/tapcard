// AGP 9 compiles Kotlin itself; no separate Kotlin plugin is needed.
plugins { id("com.android.application") }

android {
    namespace = "dev.zaynyguy.tapcard"
    compileSdk = 36
    defaultConfig {
        applicationId = "dev.zaynyguy.tapcard"
        minSdk = 28 // Android 9
        targetSdk = 36
        versionCode = 3
        versionName = "0.3"
    }
}

dependencies { testImplementation("junit:junit:4.13.2") }
