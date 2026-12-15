package com.example.localcam.ui


​import android.util.Size


import androidx.camera.core.CameraSelector


import androidx.camera.core.ImageAnalysis


import androidx.camera.core.ImageProxy


import androidx.camera.core.Preview


import androidx.camera.lifecycle.ProcessCameraProvider


import androidx.camera.view.PreviewView


import androidx.compose.foundation.border


import androidx.compose.foundation.layout.*


import androidx.compose.foundation.shape.RoundedCornerShape


import androidx.compose.material3.Button


import androidx.compose.material3.MaterialTheme


import androidx.compose.material3.Text


import androidx.compose.runtime.*


import androidx.compose.ui.Alignment


import androidx.compose.ui.Modifier


import androidx.compose.ui.graphics.Color


import androidx.compose.ui.platform.LocalContext


import androidx.compose.ui.platform.LocalLifecycleOwner


import androidx.compose.ui.text.style.TextAlign


import androidx.compose.ui.unit.dp


import androidx.compose.ui.viewinterop.AndroidView


import androidx.core.content.ContextCompat


import com.google.zxing.BarcodeFormat


import com.google.zxing.BinaryBitmap


import com.google.zxing.DecodeHintType


import com.google.zxing.MultiFormatReader


import com.google.zxing.PlanarYUVLuminanceSource


import com.google.zxing.common.HybridBinarizer


import java.util.concurrent.Executors


​@Composable


fun QrScannerScreen(


onQrCodeScanned: (String) -> Unit,


onCancel: () -> Unit


) {


val context = LocalContext.current


val lifecycleOwner = LocalLifecycleOwner.current


var isScanned by remember { mutableStateOf(false) }


​Box(modifier = Modifier.fillMaxSize()) {


AndroidView(


modifier = Modifier.fillMaxSize(),


factory = { ctx ->


val previewView = PreviewView(ctx)


val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)


val executor = Executors.newSingleThreadExecutor()


​val reader = MultiFormatReader().apply {


setHints(


mapOf(


DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE),


DecodeHintType.TRY_HARDER to true


)


)


}


​cameraProviderFuture.addListener({


val cameraProvider = cameraProviderFuture.get()


val preview = Preview.Builder().build().also {


it.setSurfaceProvider(previewView.surfaceProvider)


}


​val imageAnalysis = ImageAnalysis.Builder()


.setTargetResolution(Size(1280, 720))


.setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)


.build()


​imageAnalysis.setAnalyzer(executor) { imageProxy ->


decodeQrWithZxing(reader, imageProxy) { rawValue ->


if (!isScanned && rawValue.startsWith("ws://")) {


isScanned = true


ContextCompat.getMainExecutor(ctx).execute {


cameraProvider.unbindAll()


onQrCodeScanned(rawValue)


}


}


}


}


​try {


cameraProvider.unbindAll()


cameraProvider.bindToLifecycle(


lifecycleOwner,


CameraSelector.DEFAULT_BACK_CAMERA,


preview,


imageAnalysis


)


} catch (e: Exception) {


e.printStackTrace()


}


}, ContextCompat.getMainExecutor(ctx))


​previewView


}


)


​Box(


modifier = Modifier


.size(260.dp)


.align(Alignment.Center)


.border(3.dp, Color(0xFF00E676), RoundedCornerShape(16.dp))


)


​Text(


text = "Наведите камеру на QR-код,\nотображаемый на телефоне-камере",


color = Color.White,


style = MaterialTheme.typography.titleMedium,


textAlign = TextAlign.Center,


modifier = Modifier


.align(Alignment.TopCenter)


.padding(top = 48.dp, start = 24.dp, end = 24.dp)


)


​Button(


onClick = onCancel,


modifier = Modifier


.align(Alignment.BottomCenter)


.padding(bottom = 36.dp)


) {


Text("Отмена")


}


}


}


​private fun decodeQrWithZxing(


reader: MultiFormatReader,


imageProxy: ImageProxy,


onResult: (String) -> Unit


) {


try {


val plane = imageProxy.planes[0]


val buffer = plane.buffer


val data = ByteArray(buffer.remaining())


buffer.get(data)


​val width = imageProxy.width


val height = imageProxy.height


val rowStride = plane.rowStride


​val yData = if (rowStride == width) {


data


} else {


ByteArray(width * height).also { clean ->


for (row in 0 until height) {


System.arraycopy(data, row * rowStride, clean, row * width, width)


}


}


}


​val source = PlanarYUVLuminanceSource(


yData, width, height, 0, 0, width, height, false


)


val bitmap = BinaryBitmap(HybridBinarizer(source))


val result = reader.decodeWithState(bitmap)


if (result != null && result.text.isNotEmpty()) {


onResult(result.text)


}


} catch (_: Exception) {


} finally {


reader.reset()


imageProxy.close()


}


}


