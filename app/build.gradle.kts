import com.google.gms.googleservices.GoogleServicesPlugin.MissingGoogleServicesStrategy

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.google.devtools.ksp)
  alias(libs.plugins.secrets)
  alias(libs.plugins.google.services)
  alias(libs.plugins.detekt)
  alias(libs.plugins.ktlint)
  alias(libs.plugins.jacoco)
}

android {
  namespace = "com.praisetechzw.aria"
  compileSdk { version = release(37) { minorApiLevel = 0 } }

  defaultConfig {
    applicationId = "com.praisetechzw.aria"
    minSdk = 24
    targetSdk = 37
    versionCode = 1
    versionName = "1.0.0"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  // Signing configs — Play Store App Signing friendly.
  // Release signing uses env vars if available (upload key). If not configured,
  // the release build still runs (unsigned) so you can upload via Play Console
  // which handles re-signing with Play App Signing.
  signingConfigs {
    create("release") {
      val keystorePath = System.getenv("KEYSTORE_PATH") ?: "${rootDir}/my-upload-key.jks"
      storeFile = file(keystorePath)
      storePassword = System.getenv("STORE_PASSWORD")
      keyAlias = "upload"
      keyPassword = System.getenv("KEY_PASSWORD")
    }
    create("debugConfig") {
      storeFile = file("${rootDir}/debug.keystore")
      storePassword = "android"
      keyAlias = "androiddebugkey"
      keyPassword = "android"
    }
  }

  buildTypes {
    release {
      isCrunchPngs = false
      isMinifyEnabled = true
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      // Use release signing if keys are available; otherwise build unsigned for Play Store upload.
      if (System.getenv("KEYSTORE_PATH") != null ||
          System.getenv("STORE_PASSWORD") != null ||
          System.getenv("KEY_PASSWORD") != null ||
          file("${rootDir}/my-upload-key.jks").exists()) {
        signingConfig = signingConfigs.getByName("release")
      }
    }
    debug {
      signingConfig = signingConfigs.getByName("debugConfig")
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
  testOptions {
    unitTests { isIncludeAndroidResources = true }
    unitTests.all {
      // Enable Jacoco coverage for unit tests
      jacoco {
        includeNoLocationClasses = true
        includeNoLocationClasses = true
      }
    }
  }
  dependenciesInfo {
    includeInApk = false
    includeInBundle = true
  }

  // Lint configuration
  lint {
    type = "html"
    isAbortOnError = false
    isDisableAllChecks = false
    checkReleaseBuilds = false
    warningsAsErrors = false
  }

  // Baseline profiles for faster startup
  buildFeatures {
    baselineProfiles = true
  }
}

// Configure the Secrets Gradle Plugin to use .env and .env.example files
secrets {
  propertiesFileName = ".env"
  defaultPropertiesFileName = ".env.example"
  ignoreList.add("FIREBASE_APPCHECK_DEBUG_TOKEN")
}

googleServices { missingGoogleServicesStrategy = MissingGoogleServicesStrategy.WARN }

// Jacoco test coverage report
tasks.named("jacocoTestReport") {
  dependsOn(":app:testDebugUnitTest")
  reports {
    html {
      isEnabled = true
      outputLocation = layout.buildDirectory.dir("reports/jacoco/html")
    }
    xml {
      isEnabled = true
      outputLocation = layout.buildDirectory.file("reports/jacoco/report.xml")
    }
    csv {
      isEnabled = false
    }
  }
}

// Detekt static analysis
tasks.register<io.gitlab.arturbosch.detekt.Detekt>("detekt") {
  description = "Run Detekt static analysis"
  input = files("src/main/java", "src/test/java")
  config = files(rootProject.file("detekt.yml"))
  reports {
    html {
      enabled = true
      destination = layout.buildDirectory.file("reports/detekt.html")
    }
    xml {
      enabled = true
      destination = layout.buildDirectory.file("reports/detekt.xml")
    }
  }
  source = files("src/main/java", "src/test/java")
  classpath = files()
  jvmArgs = listOf("-Xmx2g", "-XX:MaxMetaspaceSize=512m")
}

tasks.register<io.gitlab.arturbosch.detekt.Detekt>("detektRelease") {
  description = "Run Detekt on release sources"
  input = files("src/main/java")
  config = files(rootProject.file("detekt.yml"))
  reports {
    html {
      enabled = true
      destination = layout.buildDirectory.file("reports/detekt-release.html")
    }
  }
  source = files("src/main/java")
  classpath = files()
  jvmArgs = listOf("-Xmx2g", "-XX:MaxMetaspaceSize=512m")
}

// Ktlint formatting
tasks.register<org.jlleitschuh.gradle.ktlint.task.KtlintVerifyTask>("ktlintCheck") {
  description = "Verify Kotlin code style with ktlint"
}

tasks.register<org.jlleitschuh.gradle.ktlint.task.KtlintFormatTask>("ktlintFormat") {
  description = "Auto-format Kotlin code with ktlint"
}

// Some unused dependencies are commented out below instead of being removed.
// This makes it easy to add them back in the future if needed.
dependencies {
  implementation(platform(libs.androidx.compose.bom))
  implementation(platform(libs.firebase.bom))
  // implementation(libs.accompanist.permissions)
  implementation(libs.androidx.activity.compose)
  // implementation(libs.androidx.camera.camera2)
  // implementation(libs.androidx.camera.core)
  // implementation(libs.androidx.camera.lifecycle)
  // implementation(libs.androidx.camera.view)
  implementation(libs.androidx.compose.material.icons.core)
  implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.graphics)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.core.ktx)
  // implementation(libs.androidx.datastore.preferences)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.viewmodel.compose)
  implementation(libs.androidx.navigation.compose)
  implementation(libs.androidx.room.ktx)
  implementation(libs.androidx.room.runtime)
  // implementation(libs.coil.compose)
  // implementation(libs.converter.moshi)
  implementation(libs.firebase.ai)
  // Firestore:
  implementation(libs.firebase.firestore)

  // Firebase Crashlytics — production crash reporting
  implementation(libs.firebase.crashlytics)

  // Firebase Performance Monitoring — app startup & frame rendering
  implementation(libs.firebase.perf)

  // Firebase Cloud Messaging — push notifications for reminders/devotionals
  implementation(libs.firebase.messaging)

  // Firebase Auth and Google Sign-In via Credential Manager:
  implementation(libs.firebase.auth)
  implementation(libs.androidx.credentials)
  implementation(libs.androidx.credentials.play.services)
  implementation(libs.googleid)
  implementation(libs.firebase.appcheck.recaptcha)
  implementation(libs.firebase.appcheck.debug)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)
  // implementation(libs.logging.interceptor)
  // implementation(libs.moshi.kotlin)
  // implementation(libs.okhttp)
  // implementation(libs.play.services.location)
  // implementation(libs.retrofit)
  testImplementation(libs.androidx.compose.ui.test.junit4)
  testImplementation(libs.androidx.core)
  testImplementation(libs.androidx.junit)
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)
  androidTestImplementation(platform(libs.androidx.compose.bom))
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  androidTestImplementation(libs.androidx.espresso.core)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.runner)
  debugImplementation(libs.androidx.compose.ui.test.manifest)
  debugImplementation(libs.androidx.compose.ui.tooling)
  "ksp"(libs.androidx.room.compiler)
  // "ksp"(libs.moshi.kotlin.codegen)
}
