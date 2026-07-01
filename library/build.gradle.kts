import com.vanniktech.maven.publish.AndroidSingleVariantLibrary

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.maven.publish)
}

group = "com.mkglobal.app"
version = "0.1.0-alpha01"

android {
    namespace = "io.debugdeck"
    compileSdk {
        version = release(37) {
            minorApiLevel = 0
        }
    }

    defaultConfig {
        minSdk = 24

        consumerProguardFiles("consumer-rules.pro")
    }

    buildTypes {
        release {
            optimization {
                enable = true
            }
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
    arg("room.generateKotlin", "true")
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigation.compose)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    api(libs.squareup.okhttp)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.coroutines.core)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}

mavenPublishing {
    configure(
        AndroidSingleVariantLibrary(
            variant = "release",
            sourcesJar = true,
            publishJavadocJar = true,
        ),
    )

    coordinates(group.toString(), "library", version.toString())

    publishToMavenCentral(automaticRelease = false)
    signAllPublications()

    pom {
        name.set("DebugDeck")
        description.set(
            "An in-app network inspector for Android: a Jetpack Compose debug drawer for " +
                "inspecting HTTP requests/responses captured via an OkHttp interceptor.",
        )
        // TODO: confirm/replace once the public GitHub repo exists under this org.
        url.set("https://github.com/MK-Global-Tech-Ventures/DebugDeck")

        licenses {
            license {
                name.set("The Apache License, Version 2.0")
                url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                distribution.set("repo")
            }
        }

        developers {
            developer {
                id.set("mkglobal")
                name.set("MK Global Tech Ventures")
                url.set("https://github.com/MK-Global-Tech-Ventures")
            }
        }

        scm {
            url.set("https://github.com/MK-Global-Tech-Ventures/DebugDeck")
            connection.set("scm:git:git://github.com/MK-Global-Tech-Ventures/DebugDeck.git")
            developerConnection.set("scm:git:ssh://git@github.com/MK-Global-Tech-Ventures/DebugDeck.git")
        }
    }
}
