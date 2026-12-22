import java.net.URL
import java.util.zip.GZIPInputStream

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.liquidglass.keyboard"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.liquidglass.keyboard"
        minSdk = 26
        targetSdk = 34
        versionCode = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 3
        versionName = "2.1.0-mozera"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

// Download the openly licensed, frequency-ranked Arabic and English word lists
// and package a compact top-50k offline index in the APK.
val mozeraDictionaryAssets = layout.buildDirectory.dir("generated/mozera-dictionary-assets")
android.sourceSets.getByName("main").assets.srcDir(mozeraDictionaryAssets)

val prepareMozeraDictionaries by tasks.registering {
    outputs.dir(mozeraDictionaryAssets)
    doLast {
        val outputDir = File(mozeraDictionaryAssets.get().asFile, "dictionary")
        outputDir.mkdirs()
        val sources = listOf(
            "ar_words.txt" to "https://raw.githubusercontent.com/wasi-master/wmkeyboard-data/master/data/ar/ar_full.txt.gz",
            "en_words.txt" to "https://raw.githubusercontent.com/wasi-master/wmkeyboard-data/master/data/en/en_full.txt.gz"
        )
        sources.forEach { (outputName, sourceUrl) ->
            val outputFile = File(outputDir, outputName)
            if (!outputFile.exists() || outputFile.length() == 0L) {
                val temporaryFile = File(outputDir, "$outputName.tmp")
                URL(sourceUrl).openConnection().apply {
                    connectTimeout = 20_000
                    readTimeout = 90_000
                }.getInputStream().use { raw ->
                    GZIPInputStream(raw).bufferedReader(Charsets.UTF_8).useLines { lines ->
                        temporaryFile.bufferedWriter(Charsets.UTF_8).use { writer ->
                            lines.take(50_000).forEach { line ->
                                val word = line.substringBefore(' ').trim()
                                if (word.isNotEmpty() && word.any { it.isLetter() }) {
                                    writer.append(word)
                                    writer.newLine()
                                }
                            }
                        }
                    }
                }
                if (!temporaryFile.renameTo(outputFile)) {
                    temporaryFile.copyTo(outputFile, overwrite = true)
                    temporaryFile.delete()
                }
            }
        }
    }
}

tasks.named("preBuild").configure {
    dependsOn(prepareMozeraDictionaries)
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("com.google.mlkit:translate:17.0.3")
    testImplementation("junit:junit:4.13.2")
}
