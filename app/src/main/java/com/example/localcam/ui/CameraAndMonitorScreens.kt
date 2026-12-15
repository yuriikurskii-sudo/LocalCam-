package com.example.localcam.ui


​import android.graphics.Bitmap


import android.widget.Toast


import androidx.compose.foundation.Image


import androidx.compose.foundation.background


import androidx.compose.foundation.clickable


import androidx.compose.foundation.layout.*


import androidx.compose.foundation.shape.CircleShape


import androidx.compose.foundation.shape.RoundedCornerShape


import androidx.compose.material.icons.Icons


import androidx.compose.material.icons.filled.*


import androidx.compose.material3.*


import androidx.compose.runtime.*


import androidx.compose.ui.Alignment


import androidx.compose.ui.Modifier


import androidx.compose.ui.draw.clip


import androidx.compose.ui.graphics.Color


import androidx.compose.ui.graphics.asImageBitmap


import androidx.compose.ui.platform.LocalContext


import androidx.compose.ui.text.font.FontWeight


import androidx.compose.ui.text.style.TextAlign


import androidx.compose.ui.unit.dp


import androidx.compose.ui.unit.sp


import androidx.compose.ui.viewinterop.AndroidView


import com.example.localcam.network.CameraSignalingServer


import com.example.localcam.network.MonitorSignalingClient


import com.example.localcam.network.SignalingListener


import com.example.localcam.utils.NetworkAndQrUtils


import com.example.localcam.webrtc.WebRtcController


import kotlinx.coroutines.delay


import org.webrtc.SurfaceViewRenderer


​@Composable


fun CameraBroadcasterScreen(onBack: () -> Unit) {


val context = LocalContext.current


val port = 8080


​var ipAddress by remember { mutableStateOf<String?>(null) }


var qrBitmap by remember { mutableStateOf<Bitmap?>(null) }


var statusText by remember { mutableStateOf("Ожидание подключения Монитора...") }


var isConnected by remember { mutableStateOf(false) }


var isPowerSaveDimmed by remember { mutableStateOf(false) }


​var webRtcController by remember { mutableStateOf<WebRtcController?>(null) }


var signalingServer by remember { mutableStateOf<CameraSignalingServer?>(null) }


​LaunchedEffect(Unit) {


val localIp = NetworkAndQrUtils.getLocalIpAddress()


ipAddress = localIp


​if (localIp != null) {


val wsUrl = "ws://$localIp:$port"


qrBitmap = NetworkAndQrUtils.generateQrCodeBitmap(wsUrl, 550)


​lateinit var rtc: WebRtcController


val server = CameraSignalingServer(port, object : SignalingListener {


override fun onClientConnected() {


isConnected = true


statusText = "Монитор подключен! Запуск видео..."


rtc.createOffer()


}


​override fun onOfferReceived(sdp: String) {}


​override fun onAnswerReceived(sdp: String) {


rtc.handleAnswer(sdp)


}


​override fun onIceCandidateReceived(sdpMid: String, sdpMLineIndex: Int, candidate: String) {


rtc.addIceCandidate(sdpMid, sdpMLineIndex, candidate)


}


​override fun onDisconnected(reason: String) {


isConnected = false


statusText = "Ожидание подключения ($reason)"


}


})


​rtc = WebRtcController(


context = context,


isCameraRole = true,


onSendSignalingMessage = { json -> server.sendMessage(json) },


onConnectionStateChanged = { state -> statusText = state }


)


​webRtcController = rtc


signalingServer = server


server.start()


} else {


statusText = "Ошибка: Подключитесь к Wi-Fi или включите Точку доступа!"


}


}


​DisposableEffect(Unit) {


onDispose {


signalingServer?.stop()


webRtcController?.release()


}


}


​Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {


if (webRtcController != null) {


AndroidView(


modifier = Modifier.fillMaxSize(),


factory = { ctx ->


SurfaceViewRenderer(ctx).also { renderer ->


webRtcController?.startCameraCapture(renderer)


}


}


)


}


​Row(


modifier = Modifier


.fillMaxWidth()


.statusBarsPadding()


.padding(16.dp),


horizontalArrangement = Arrangement.SpaceBetween,


verticalAlignment = Alignment.CenterVertically


) {


IconButton(


onClick = onBack,


modifier = Modifier.background(Color.Black.copy(alpha = 0.6f), CircleShape)


) {


Icon(Icons.Default.ArrowBack, contentDescription = "Назад", tint = Color.White)


}


​Surface(


color = if (isConnected) Color(0xFF1B5E20) else Color.Black.copy(alpha = 0.7f),


shape = RoundedCornerShape(20.dp)


) {


Text(


text = statusText,


color = Color.White,


fontSize = 13.sp,


modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)


)


}


​IconButton(


onClick = { webRtcController?.switchCamera() },


modifier = Modifier.background(Color.Black.copy(alpha = 0.6f), CircleShape)


) {


Icon(Icons.Default.Cameraswitch, contentDescription = "Сменить камеру", tint = Color.White)


}


}


​if (!isConnected && qrBitmap != null) {


Card(


modifier = Modifier


.align(Alignment.Center)


.padding(24.dp),


colors = CardDefaults.cardColors(containerColor = Color.White),


shape = RoundedCornerShape(24.dp)


) {


Column(


modifier = Modifier.padding(24.dp),


horizontalAlignment = Alignment.CenterHorizontally


) {


Text(


text = "Отсканируйте QR-код\nна телефоне-Мониторе",


color = Color.Black,


fontWeight = FontWeight.Bold,


textAlign = TextAlign.Center,


fontSize = 18.sp


)


Spacer(modifier = Modifier.height(16.dp))


Image(


bitmap = qrBitmap!!.asImageBitmap(),


contentDescription = "QR код подключения",


modifier = Modifier.size(220.dp)


)


Spacer(modifier = Modifier.height(12.dp))


Text(


text = "Адрес: ws://$ipAddress:$port",


color = Color.DarkGray,


fontSize = 13.sp


)


}


}


}


​if (isConnected) {


Button(


onClick = { isPowerSaveDimmed = true },


colors = ButtonDefaults.buttonColors(containerColor = Color.Black.copy(alpha = 0.7f)),


modifier = Modifier


.align(Alignment.BottomCenter)


.padding(bottom = 32.dp)


) {


Icon(Icons.Default.DarkMode, contentDescription = null, tint = Color.White)


Spacer(modifier = Modifier.width(8.dp))


Text("Затемнить экран (Экономия заряда)", color = Color.White)


}


}


​if (isPowerSaveDimmed) {


Box(


modifier = Modifier


.fillMaxSize()


.background(Color.Black)


.clickable { isPowerSaveDimmed = false },


contentAlignment = Alignment.Center


) {


Text(


text = "Трансляция активна\nНажмите на экран, чтобы вернуть изображение",


color = Color.DarkGray,


textAlign = TextAlign.Center


)


}


}


}


}


​@Composable


fun MonitorViewerScreen(


serverUrl: String,


onBack: () -> Unit


) {


val context = LocalContext.current


​var statusText by remember { mutableStateOf("Подключение к $serverUrl...") }


var isRecording by remember { mutableStateOf(false) }


var recordingSeconds by remember { mutableIntStateOf(0) }


​var webRtcController by remember { mutableStateOf<WebRtcController?>(null) }


var signalingClient by remember { mutableStateOf<MonitorSignalingClient?>(null) }


​LaunchedEffect(isRecording) {


if (isRecording) {


recordingSeconds = 0


while (isRecording) {


delay(1000L)


recordingSeconds++


}


}


}


​LaunchedEffect(serverUrl) {


lateinit var rtc: WebRtcController


val client = MonitorSignalingClient(serverUrl, object : SignalingListener {


override fun onClientConnected() {


statusText = "Ожидание видеопотока..."


}


​override fun onOfferReceived(sdp: String) {


rtc.handleOfferAndCreateAnswer(sdp)


}


​override fun onAnswerReceived(sdp: String) {}


​override fun onIceCandidateReceived(sdpMid: String, sdpMLineIndex: Int, candidate: String) {


rtc.addIceCandidate(sdpMid, sdpMLineIndex, candidate)


}


​override fun onDisconnected(reason: String) {


statusText = reason


}


})


​rtc = WebRtcController(


context = context,


isCameraRole = false,


onSendSignalingMessage = { json -> client.sendMessage(json) },


onConnectionStateChanged = { state -> statusText = state }


)


​webRtcController = rtc


signalingClient = client


client.connect()


}


​DisposableEffect(Unit) {


onDispose {


if (isRecording) {


webRtcController?.stopVideoRecording {}


}


signalingClient?.disconnect()


webRtcController?.release()


}


}


​Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {


if (webRtcController != null) {


AndroidView(


modifier = Modifier.fillMaxSize(),


factory = { ctx ->


SurfaceViewRenderer(ctx).also { renderer ->


webRtcController?.attachRemoteRenderer(renderer)


}


}


)


}


​Row(


modifier = Modifier


.fillMaxWidth()


.statusBarsPadding()


.padding(16.dp),


horizontalArrangement = Arrangement.SpaceBetween,


verticalAlignment = Alignment.CenterVertically


) {


IconButton(


onClick = onBack,


modifier = Modifier.background(Color.Black.copy(alpha = 0.6f), CircleShape)


) {


Icon(Icons.Default.ArrowBack, contentDescription = "Отключиться", tint = Color.White)


}


​Surface(


color = Color.Black.copy(alpha = 0.7f),


shape = RoundedCornerShape(20.dp)


) {


Text(


text = statusText,


color = Color.White,


fontSize = 13.sp,


modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)


)


}


​if (isRecording) {


Surface(


color = Color(0xFFD32F2F),


shape = RoundedCornerShape(20.dp)


) {


val mins = recordingSeconds / 60


val secs = recordingSeconds % 60


Text(


text = String.format("REC %02d:%02d", mins, secs),


color = Color.White,


fontWeight = FontWeight.Bold,


fontSize = 13.sp,


modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)


)


}


} else {


Spacer(modifier = Modifier.width(48.dp))


}


}


​Row(


modifier = Modifier


.align(Alignment.BottomCenter)


.navigationBarsPadding()


.padding(bottom = 32.dp)


.background(Color.Black.copy(alpha = 0.65f), RoundedCornerShape(36.dp))


.padding(horizontal = 28.dp, vertical = 14.dp),


horizontalArrangement = Arrangement.spacedBy(32.dp),


verticalAlignment = Alignment.CenterVertically


) {


Column(horizontalAlignment = Alignment.CenterHorizontally) {


IconButton(


onClick = {


webRtcController?.takePhoto { success ->


val msg = if (success) "Фото сохранено в галерею!" else "Не удалось сделать фото"


Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()


}


},


modifier = Modifier


.size(56.dp)


.clip(CircleShape)


.background(Color.White)


) {


Icon(


Icons.Default.PhotoCamera,


contentDescription = "Сделать фото",


tint = Color.Black,


modifier = Modifier.size(28.dp)


)


}


Spacer(modifier = Modifier.height(4.dp))


Text("Фото", color = Color.White, fontSize = 12.sp)


}


​Column(horizontalAlignment = Alignment.CenterHorizontally) {


IconButton(


onClick = {


if (!isRecording) {


val started = webRtcController?.startVideoRecording() ?: false


if (started) {


isRecording = true


Toast.makeText(context, "Запись видео начата", Toast.LENGTH_SHORT).show()


} else {


Toast.makeText(context, "Дождитесь появления картинки", Toast.LENGTH_SHORT).show()


}


} else {


isRecording = false


webRtcController?.stopVideoRecording { saved ->


val msg = if (saved) "Видео сохранено в галерею!" else "Ошибка сохранения видео"


Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()


}


}


},


modifier = Modifier


.size(56.dp)


.clip(CircleShape)


.background(if (isRecording) Color.White else Color(0xFFE53935))


) {


Icon(


imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.Videocam,


contentDescription = "Запись видео",


tint = if (isRecording) Color(0xFFE53935) else Color.White,


modifier = Modifier.size(28.dp)


)


}


Spacer(modifier = Modifier.height(4.dp))


Text(if (isRecording) "Стоп" else "Видео", color = Color.White, fontSize = 12.sp)


}


}


}


}


