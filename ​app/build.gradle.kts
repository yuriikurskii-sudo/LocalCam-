plugins {


id("com.android.application")


id("org.jetbrains.kotlin.android")


}


​android {


namespace = "com.example.localcam"


compileSdk = 34


​defaultConfig {


applicationId = "com.example.localcam"


minSdk = 24


targetSdk = 34


versionCode = 1


versionName = "1.0"


​vectorDrawables {


useSupportLibrary = true


}


}


​buildTypes {


release {


isMinifyEnabled = false


proguardFiles(


getDefaultProguardFile("proguard-android-optimize.txt"),


"proguard-rules.pro"


)


}


}


​compileOptions {


sourceCompatibility = JavaVersion.VERSION_17


targetCompatibility = JavaVersion.VERSION_17


}


​kotlinOptions {


jvmTarget = "17"


}


​buildFeatures {


compose = true


}


​composeOptions {


kotlinCompilerExtensionVersion = "1.5.8"


}


​packaging {


resources {


excludes += "/META-INF/{AL2.0,LGPL2.1}"


excludes += "/META-INF/INDEX.LIST"


excludes += "/META-INF/io.netty.versions.properties"


}


}


}


​dependencies {


implementation("androidx.core:core-ktx:1.12.0")


implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")


implementation("androidx.activity:activity-compose:1.8.2")


implementation(platform("androidx.compose:compose-bom:2024.02.00"))


implementation("androidx.compose.ui:ui")


implementation("androidx.compose.ui:ui-graphics")


implementation("androidx.compose.ui:ui-tooling-preview")


implementation("androidx.compose.material3:material3")


implementation("androidx.compose.material:material-icons-extended")


​// WebRTC для передачи видео с минимальной задержкой и записи в файл


implementation("io.getstream:stream-webrtc-android:1.1.3")


​// Ktor Server (CIO) - встроенный WebSocket-сервер для телефона-камеры


val ktorVersion = "2.3.8"


implementation("io.ktor:ktor-server-core:$ktorVersion")


implementation("io.ktor:ktor-server-cio:$ktorVersion")


implementation("io.ktor:ktor-server-websockets:$ktorVersion")


​// OkHttp - WebSocket-клиент для телефона-монитора


implementation("com.squareup.okhttp3:okhttp:4.12.0")


​// ZXing - 100% автономная генерация и сканирование QR-кодов без интернета


implementation("com.google.zxing:core:3.5.3")


​// CameraX - работа камеры для сканера QR-кодов


val cameraxVersion = "1.3.1"


implementation("androidx.camera:camera-core:$cameraxVersion")


implementation("androidx.camera:camera-camera2:$cameraxVersion")


implementation("androidx.camera:camera-lifecycle:$cameraxVersion")


implementation("androidx.camera:camera-view:$cameraxVersion")


​// Корутины и JSON


implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")


implementation("org.json:json:20231013")


}


