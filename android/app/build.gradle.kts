plugins { id("com.android.application") }
android {
    namespace = "io.github.kayowillian.touchofcthulhu"
    compileSdk = 36
    sourceSets.getByName("main").assets.directories.add("../../assets/branding")
    androidResources.ignoreAssetsPatterns.addAll(listOf("README.md", "toc-wordmark.svg"))
    sourceSets.getByName("test").resources.directories.add("../../experiments/04-manual-controller/testdata")
    defaultConfig {
        applicationId = "io.github.kayowillian.touchofcthulhu"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.0.1-experimental"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
}
