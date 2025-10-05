# Project Setup - Business Empire: MBA Tycoon

## Initial Project Configuration

### Step 1: Create New Android Project
```
Project Configuration
Project Name: BusinessEmpireMBA
Package Name: com.businessempire.mbatycoon
Minimum SDK: API 21 (Android 5.0)
Target SDK: API 34 (Android 14)
Language: Kotlin
Build Configuration: Kotlin DSL
```

### Step 2: Project Structure
Create the following package structure:

```
com.businessempire.mbatycoon/
├── MainActivity.kt
├── MBATycoonApplication.kt
├── core/
│   ├── data/
│   │   ├── database/
│   │   │   ├── dao/
│   │   │   ├── entities/
│   │   │   └── converters/
│   │   ├── repository/
│   │   ├── network/
│   │   └── preferences/
│   ├── domain/
│   │   ├── models/
│   │   ├── usecases/
│   │   └── repository/
│   ├── utils/
│   └── di/
├── features/
│   ├── overview/
│   ├── finance/
│   ├── marketing/
│   ├── strategy/
│   ├── operations/
│   └── economics/
├── ui/
│   ├── theme/
│   ├── components/
│   └── navigation/
└── game/
    ├── engine/
    ├── events/
    └── goals/
```

### Step 3: Dependencies (app/build.gradle.kts)
```kotlin
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("kotlin-kapt")
    id("dagger.hilt.android.plugin")
    id("kotlin-parcelize")
}

android {
    namespace = "com.businessempire.mbatycoon"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.businessempire.mbatycoon"
        minSdk = 21
        targetSdk = 34
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }

        javaCompileOptions {
            annotationProcessorOptions {
                arguments += mapOf("room.schemaLocation" to "$projectDir/schemas")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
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

    buildFeatures {
        compose = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.8"
        }
}

dependencies {
    // Core Android
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
    implementation("androidx.activity:activity-compose:1.8.2")

    // Jetpack Compose
    implementation(platform("androidx.compose:compose-bom:2024.02.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.navigation:navigation-compose:2.7.7")

    // Architecture Components
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")
    implementation("androidx.hilt:hilt-navigation-compose:1.1.0")

    // Dependency Injection
    implementation("com.google.dagger:hilt-android:2.48")
    kapt("com.google.dagger:hilt-compiler:2.48")

    // Database
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    kapt("androidx.room:room-compiler:2.6.1")

    // Networking
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

    // DataStore
    implementation("androidx.datastore:datastore-preferences:1.0.0")

    // Charts
    implementation("com.patrykandpatrick.vico:compose:1.13.1")

    // JSON
    implementation("com.google.code.gson:gson:2.10.1")

    // DateTime
    implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.5.0")

    // Big Decimal Math
    implementation("com.ionspin.kotlin:bignum:0.3.9")

    // Testing
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}

### Step 4: Application Class
```kotlin
// MBATycoonApplication.kt
package com.businessempire.mbatycoon

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class MBATycoonApplication : Application() {
        super.onCreate()
        // Initialize any app-wide configurations
    }
}

### Step 5: MainActivity
```kotlin
// MainActivity.kt
package com.businessempire.mbatycoon

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.businessempire.mbatycoon.ui.navigation.MBATycoonNavigation
import com.businessempire.mbatycoon.ui.theme.MBATycoonTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MBATycoonTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MBATycoonNavigation()
                }
            }
        }
}
}

### Step 6: Dependency Injection Module
```kotlin
// core/di/AppModule.kt
package com.businessempire.mbatycoon.core.di

import android.content.Context
import androidx.room.Room
import com.businessempire.mbatycoon.core.data.database.GameDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideGameDatabase(
        @ApplicationContext context: Context
    ): GameDatabase {
        return Room.databaseBuilder(
            context,
            GameDatabase::class.java,
            "game_database"
        ).build()
    }

    // Add other app-wide dependencies here
}

### Step 7: ProGuard Rules
```proguard
# proguard-rules.pro
-keep class com.businessempire.mbatycoon.core.domain.models.** { *; }
-keepattributes Signature
-keepattributes Annotation

# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Retrofit
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}

# Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
```

### Required Files to Create:
1. `AndroidManifest.xml` with proper permissions
2. `ui/theme/Theme.kt` for Material Design 3
3. `ui/navigation/NavigationGraph.kt` for navigation
4. `.gitignore` file
5. `README.md` with project description

### Next Steps:
After setup is complete, proceed to:
1. DATABASE_IMPLEMENTATION.md
2. GAME_ENGINE.md
3. UI_SCREENS.md