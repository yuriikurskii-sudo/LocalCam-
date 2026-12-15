package com.example.localcam


​import android.Manifest


import android.content.pm.PackageManager


import android.os.Build


import android.os.Bundle


import android.view.WindowManager


import android.widget.Toast


import androidx.activity.ComponentActivity


import androidx.activity.compose.rememberLauncherForActivityResult


import androidx.activity.compose.setContent


import androidx.activity.result.contract.ActivityResultContracts


import androidx.compose.foundation.layout.*


import androidx.compose.foundation.shape.RoundedCornerShape


import androidx.compose.material.icons.Icons


import androidx.compose.material.icons.filled.Monitor


import androidx.compose.material.icons.filled.Videocam


import androidx.compose.material3.*


import androidx.compose.runtime.*


import androidx.compose.ui.Alignment


import androidx.compose.ui.Modifier


import androidx.compose.ui.graphics.Color


import androidx.compose.ui.platform.LocalContext


import androidx.compose.ui.text.font.FontWeight


import androidx.compose.ui.text.style.TextAlign


import androidx.compose.ui.unit.dp


import androidx.compose.ui.unit.sp


import androidx.core.content.ContextCompat


import com.example.localcam.ui.CameraBroadcasterScreen


import com.example.localcam.ui.MonitorViewerScreen


import com.example.localcam.ui.QrScannerScreen


​enum class AppScreen {


HOME,


CAMERA_MODE,


QR_SCANNER,


MONITOR_MODE


}


​class MainActivity : ComponentActivity() {


override fun onCreate(savedInstanceState: Bundle?) {


super.onCreate(savedInstanceState)


window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)


​setContent {


MaterialTheme(colorScheme = darkColorScheme()) {


Surface(


modifier = Modifier.fillMaxSize(),


color = MaterialTheme.colorScheme.background


) {


LocalCamApp()


}


}


}


}


}


​@Composable


fun LocalCamApp() {


val context = LocalContext.current


var currentScreen by remember { mutableStateOf(AppScreen.HOME) }


var scannedWsUrl by remember { mutableStateOf("") }


var pendingScreenAfterPermission by remember { mutableStateOf<AppScreen?>(null) }


​val requiredPermissions = remember {


if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {


arrayOf(Manifest.permission.CAMERA, Manifest.permission.WRITE_EXTERNAL_STORAGE)


} else {


arrayOf(Manifest.permission.CAMERA)


}


}


​val permissionLauncher = rememberLauncherForActivityResult(


contract = ActivityResultContracts.RequestMultiplePermissions()


) { permissions ->


val cameraGranted = permissions[Manifest.permission.CAMERA] == true


if (cameraGranted) {


pendingScreenAfterPermission?.let { target ->


currentScreen = target


pendingScreenAfterPermission = null


}


} else {


Toast.makeText(context, "Для работы приложения нужно разрешение на камеру", Toast.LENGTH_LONG).show()


}


}


​fun navigateWithPermissionCheck(target: AppScreen) {


val hasCamera = ContextCompat.checkSelfPermission(


context, Manifest.permission.CAMERA


) == PackageManager.PERMISSION_GRANTED


​if (hasCamera) {


currentScreen = target


} else {


pendingScreenAfterPermission = target


permissionLauncher.launch(requiredPermissions)


}


}


​when (currentScreen) {


AppScreen.HOME -> {


HomeRoleSelectionScreen(


onSelectCamera = { navigateWithPermissionCheck(AppScreen.CAMERA_MODE) },


onSelectMonitor = { navigateWithPermissionCheck(AppScreen.QR_SCANNER) }


)


}


​AppScreen.CAMERA_MODE -> {


CameraBroadcasterScreen(


onBack = { currentScreen = AppScreen.HOME }


)


}


​AppScreen.QR_SCANNER -> {


QrScannerScreen(


onQrCodeScanned = { url ->


scannedWsUrl = url


currentScreen = AppScreen.MONITOR_MODE


},


onCancel = { currentScreen = AppScreen.HOME }


)


}


​AppScreen.MONITOR_MODE -> {


MonitorViewerScreen(


serverUrl = scannedWsUrl,


onBack = { currentScreen = AppScreen.HOME }


)


}


}


}


​@Composable


fun HomeRoleSelectionScreen(


onSelectCamera: () -> Unit,


onSelectMonitor: () -> Unit


) {


Column(


modifier = Modifier


.fillMaxSize()


.padding(24.dp),


verticalArrangement = Arrangement.Center,


horizontalAlignment = Alignment.CenterHorizontally


) {


Text(


text = "LocalCam",


fontSize = 36.sp,


fontWeight = FontWeight.Bold,


color = Color.White


)


Spacer(modifier = Modifier.height(8.dp))


Text(


text = "Локальная видеосвязь без интернета\nс минимальной задержкой",


fontSize = 15.sp,


color = Color.LightGray,


textAlign = TextAlign.Center


)


​Spacer(modifier = Modifier.height(48.dp))


​Button(


onClick = onSelectCamera,


modifier = Modifier


.fillMaxWidth()


.height(84.dp),


shape = RoundedCornerShape(20.dp),


colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E88E5))


) {


Icon(Icons.Default.Videocam, contentDescription = null, modifier = Modifier.size(32.dp))


Spacer(modifier = Modifier.width(16.dp))


Column(horizontalAlignment = Alignment.Start) {


Text("1. Режим КАМЕРЫ (Connect)", fontSize = 18.sp, fontWeight = FontWeight.Bold)


Text("Показать QR-код и транслировать видео", fontSize = 12.sp, color = Color.White.copy(alpha = 0.85f))


}


}


​Spacer(modifier = Modifier.height(20.dp))


​Button(


onClick = onSelectMonitor,


modifier = Modifier


.fillMaxWidth()


.height(84.dp),


shape = RoundedCornerShape(20.dp),


colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00897B))


) {


Icon(Icons.Default.Monitor, contentDescription = null, modifier = Modifier.size(32.dp))


Spacer(modifier = Modifier.width(16.dp))


Column(horizontalAlignment = Alignment.Start) {


Text("2. Режим МОНИТОРА", fontSize = 18.sp, fontWeight = FontWeight.Bold)


Text("Сканировать QR-код, смотреть, фото/видео", fontSize = 12.sp, color = Color.White.copy(alpha = 0.85f))


}


}


}


}


