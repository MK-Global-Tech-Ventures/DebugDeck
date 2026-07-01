import com.vanniktech.maven.publish.AndroidSingleVariantLibrary

plugins {
    alias(libs.plugins.android.library)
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
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    api(libs.squareup.okhttp)
}

mavenPublishing {
    configure(
        AndroidSingleVariantLibrary(
            variant = "release",
            sourcesJar = true,
            publishJavadocJar = true,
        ),
    )

    coordinates(group.toString(), "library-no-op", version.toString())

    publishToMavenCentral(automaticRelease = false)
    signAllPublications()

    pom {
        name.set("DebugDeck (No-Op)")
        description.set(
            "No-op drop-in replacement for the DebugDeck network inspector, sharing the same " +
                "public API but doing nothing. Depend on this in release builds so DebugDeck's " +
                "UI and storage never ship to production.",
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
