package com.example.localcam.utils


​import android.graphics.Bitmap


import android.graphics.Color


import com.google.zxing.BarcodeFormat


import com.google.zxing.EncodeHintType


import com.google.zxing.qrcode.QRCodeWriter


import java.net.Inet4Address


import java.net.NetworkInterface


​object NetworkAndQrUtils {


​fun getLocalIpAddress(): String? {


try {


val interfaces = NetworkInterface.getNetworkInterfaces() ?: return null


for (networkInterface in interfaces) {


if (!networkInterface.isUp || networkInterface.isLoopback) continue


​val addresses = networkInterface.inetAddresses


for (address in addresses) {


if (!address.isLoopbackAddress && address is Inet4Address) {


val ip = address.hostAddress


if (ip != null && (ip.startsWith("192.168.") || ip.startsWith("10.") || ip.startsWith("172."))) {


return ip


}


}


}


}


} catch (e: Exception) {


e.printStackTrace()


}


return null


}


​fun generateQrCodeBitmap(content: String, sizePx: Int = 600): Bitmap? {


return try {


val hints = mapOf(


EncodeHintType.CHARACTER_SET to "UTF-8",


EncodeHintType.MARGIN to 1


)


val bitMatrix = QRCodeWriter().encode(


content,


BarcodeFormat.QR_CODE,


sizePx,


sizePx,


hints


)


val width = bitMatrix.width


val height = bitMatrix.height


val pixels = IntArray(width * height)


​for (y in 0 until height) {


val offset = y * width


for (x in 0 until width) {


pixels[offset + x] = if (bitMatrix[x, y]) Color.BLACK else Color.WHITE


}


}


​Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {


setPixels(pixels, 0, width, 0, 0, width, height)


}


} catch (e: Exception) {


e.printStackTrace()


null


}


}


}


