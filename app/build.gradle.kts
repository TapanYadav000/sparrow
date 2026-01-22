plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android") version "1.9.24"
    id("com.google.gms.google-services")
//    id("kotlin-kapt")
    id("com.google.dagger.hilt.android")
    id("com.google.devtools.ksp")
    id ("kotlin-parcelize")
}
configurations.all{
   exclude(group="com.intellij", module = "annotations")
}
android {
    namespace = "com.opensociety.sparrow"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.opensociety.sparrow"
        minSdk = 26
        targetSdk = 35
        versionCode = 19
        versionName = "1.9.02"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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

    kotlinOptions {
        jvmTarget = "1.8"
    }
    buildFeatures {
        viewBinding = true
        dataBinding = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
}

dependencies {
    //Core Ktx
    implementation("androidx.core:core-ktx:1.15.0")
    implementation(libs.androidx.viewpager2)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.material3.android)
    implementation(libs.firebase.auth.ktx)

    testImplementation("junit:junit:4.13.2")
    // For Android instrumented tests
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")



//    val appcompat_version = "1.7.0"
//    implementation("androidx.appcompat:appcompat:$appcompat_version")

    //Activity
    val activity_version = "1.9.3"
    implementation("androidx.activity:activity-ktx:$activity_version")

    //Layout
    implementation("androidx.constraintlayout:constraintlayout:2.2.0")

    // Lifecycle
    val lifecycle_version = "2.8.7"
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:$lifecycle_version")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:$lifecycle_version")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:$lifecycle_version")
    ksp("androidx.lifecycle:lifecycle-compiler:$lifecycle_version")


    //Navigation
    val nav_version = "2.8.4"
    implementation("androidx.navigation:navigation-fragment:$nav_version")
    implementation("androidx.navigation:navigation-ui:$nav_version")

    //Recycler View
    implementation("androidx.recyclerview:recyclerview:1.3.2")

    //Fragment Ktx
    val fragment_version = "1.8.5"
    implementation("androidx.fragment:fragment-ktx:$fragment_version")

    //Room
    val room_version = "2.6.1"
    implementation("androidx.room:room-runtime:$room_version")
    implementation("androidx.room:room-ktx:$room_version")
//    implementation("androidx.room:room-compiler:$room_version")
    ksp("androidx.room:room-compiler:$room_version")

    //Firebase
    implementation(platform("com.google.firebase:firebase-bom:33.4.0"))
//    implementation("com.google.firebase:firebase-auth-ktx")
//    implementation("com.google.firebase:firebase-firestore-ktx")
//    implementation("com.google.firebase:firebase-storage-ktx")
    implementation ("com.google.firebase:firebase-messaging:23.1.0")

    //AppCompact
    implementation("androidx.appcompat:appcompat:1.6.1")

    //Material
    implementation("com.google.android.material:material:1.11.0")

    // Retrofit
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")

    //okhttp
    implementation("com.squareup.okhttp3:okhttp:4.12.0")

    // Hilt
    implementation("com.google.dagger:hilt-android:2.51.1")
    ksp("com.google.dagger:hilt-android-compiler:2.51.1")
//    ksp("com.google.dagger:hilt-compiler:2.51.1")
//    ksp ("com.google.dagger:dagger-compiler:2.51.1")


    // Glide
    implementation("com.github.bumptech.glide:glide:4.16.0")
    ksp("com.github.bumptech.glide:compiler:4.16.0")
    implementation ("de.hdodenhof:circleimageview:3.1.0")
    implementation ("com.squareup.picasso:picasso:2.8")
    implementation ("com.makeramen:roundedimageview:2.3.0")

    //Otp
    implementation ("io.github.chaosleung:pinview:1.4.4")

    //Jwt Crypto
    implementation ("androidx.security:security-crypto-ktx:1.1.0-alpha06")

    //Socket.io
    implementation ("io.socket:socket.io-client:2.1.1")

    //WebRtc
    implementation("io.getstream:stream-webrtc-android:1.2.0")

    //FlexBox
    implementation ("com.google.android.flexbox:flexbox:3.0.0")

    //Billing
    val billing_version = "7.1.1"

    implementation("com.android.billingclient:billing-ktx:$billing_version")

    implementation ("androidx.cardview:cardview:1.0.0")

    implementation ("com.arthenica:mobile-ffmpeg-full:4.4")

    implementation("androidx.media3:media3-exoplayer:1.5.1")
    implementation("androidx.media3:media3-exoplayer-dash:1.5.1")
    implementation("androidx.media3:media3-ui:1.5.1")
    implementation ("com.facebook.shimmer:shimmer:0.5.0")

    implementation ("com.github.chrisbanes:PhotoView:2.3.0")
}


