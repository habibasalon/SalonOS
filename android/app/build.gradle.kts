import java.io.FileInputStream
import java.util.Properties

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.kotlin.serialization)
  alias(libs.plugins.ksp)
}

android {
    namespace = "com.habiba.salonos" // Kept original namespace to avoid breaking R imports right now
    compileSdk = 36
    
    defaultConfig {
        applicationId = "com.habiba.salonos" // Updated application ID for your phone installer profile
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0-alpha.1" // Clean semantic versioning
        
        val localProperties = Properties()
        val localPropertiesFile = rootProject.file("local.properties")
        if (localPropertiesFile.exists()) {
            localProperties.load(FileInputStream(localPropertiesFile))
        }
        
        fun localValue(name: String): String? = localProperties.getProperty(name)
            ?.trim()
            ?.removeSurrounding("\"")
            ?.removeSurrounding("'")
            ?.takeIf { it.isNotBlank() }

        fun buildConfigString(value: String): String = "\"" + value
            .replace("\\", "\\\\")
            .replace("\"", "\\\"") + "\""

        val supabaseUrl = localValue("SUPABASE_URL") ?: "PLACEHOLDER_URL"
        val supabaseAnonKey = localValue("SUPABASE_ANON_KEY")
            ?: localValue("SUPABASE_PUBLISHABLE_KEY")
            ?: "PLACEHOLDER_KEY"

        buildConfigField("String", "SUPABASE_URL", buildConfigString(supabaseUrl))
        buildConfigField("String", "SUPABASE_ANON_KEY", buildConfigString(supabaseAnonKey))
    }

    signingConfigs {
        create("release") {
            val keystoreProperties = Properties()
            val keystorePropertiesFile = rootProject.file("keystore.properties")
            check(keystorePropertiesFile.exists()) {
                "Missing release signing file: ${keystorePropertiesFile.absolutePath}"
            }
            keystoreProperties.load(FileInputStream(keystorePropertiesFile))

            fun signingValue(name: String): String = checkNotNull(
                keystoreProperties.getProperty(name)
                    ?.trim()
                    ?.removeSurrounding("\"")
                    ?.removeSurrounding("'")
                    ?.takeIf { it.isNotBlank() }
            ) {
                "Missing required release signing property: $name"
            }

            storeFile = rootProject.file(signingValue("storeFile"))
            storePassword = signingValue("storePassword")
            keyAlias = signingValue("keyAlias")
            keyPassword = signingValue("keyPassword")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false  // Enabled code shrinking and optimization
            isShrinkResources = false // Removes unused layout and string assets
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            
            signingConfig = signingConfigs.getByName("release")
        }
        
        getByName("debug") {
            applicationIdSuffix = ".debug" // Allows you to keep both the release and debug apps on your phone simultaneously
            isDebuggable = true
        }
    }
    
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    
    buildFeatures {
      compose = true
      aidl = false
      buildConfig = true
      shaders = false
    }

    packaging {
      resources {
        excludes += "/META-INF/{AL2.0,LGPL2.1}"
      }
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

kotlin {
    jvmToolchain(17)
}

dependencies {
  val composeBom = platform(libs.androidx.compose.bom)
  implementation(composeBom)
  androidTestImplementation(composeBom)

  // Core Android dependencies
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.activity.compose)
  implementation(libs.androidx.work.runtime.ktx)

  // Arch Components
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.viewmodel.compose)

  // Compose
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.material.icons.extended)
  
  // Tooling
  debugImplementation(libs.androidx.compose.ui.tooling)
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  debugImplementation(libs.androidx.compose.ui.test.manifest)

  // Local tests: jUnit, coroutines, Android runner
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)

  // Instrumented tests: jUnit rules and runners
  androidTestImplementation(libs.androidx.test.core)
  androidTestImplementation(libs.androidx.test.ext.junit)
  androidTestImplementation(libs.androidx.test.runner)
  androidTestImplementation(libs.androidx.test.espresso.core)

  // Navigation
  implementation(libs.androidx.navigation3.ui)
  implementation(libs.androidx.navigation3.runtime)
  implementation(libs.androidx.lifecycle.viewmodel.navigation3)
  
  // Room
  implementation(libs.androidx.room.runtime)
  implementation(libs.androidx.room.ktx)
  ksp(libs.androidx.room.compiler)
  
  // Supabase
  implementation(platform(libs.supabase.bom))
  implementation(libs.supabase.gotrue)
  implementation(libs.supabase.postgrest)
  
  // Ktor
  implementation(libs.ktor.client.core)
  implementation(libs.ktor.client.cio)

  // Serialization
  implementation(libs.kotlinx.serialization.json)
}
