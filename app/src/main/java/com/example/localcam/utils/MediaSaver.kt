package com.example.localcam.utils


​import android.content.ContentValues


import android.content.Context


import android.graphics.Bitmap


import android.os.Build


import android.os.Environment


import android.provider.MediaStore


import java.io.File


import java.io.FileInputStream


import java.text.SimpleDateFormat


import java.util.Date


import java.util.Locale


​object MediaSaver {


​fun savePhotoToGallery(context: Context, bitmap: Bitmap): Boolean {


val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())


val filename = "LocalCam_IMG_$timestamp.jpg"


​val contentValues = ContentValues().apply {


put(MediaStore.MediaColumns.DISPLAY_NAME, filename)


put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")


if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {


put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/LocalCam")


put(MediaStore.MediaColumns.IS_PENDING, 1)


}


}


​val resolver = context.contentResolver


val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)


?: return false


​return try {


resolver.openOutputStream(uri)?.use { out ->


bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)


}


if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {


contentValues.clear()


contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)


resolver.update(uri, contentValues, null, null)


}


true


} catch (e: Exception) {


e.printStackTrace()


resolver.delete(uri, null, null)


false


}


}


​fun saveVideoFileToGallery(context: Context, tempVideoFile: File): Boolean {


if (!tempVideoFile.exists() || tempVideoFile.length() == 0L) return false


​val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())


val filename = "LocalCam_VID_$timestamp.mp4"


​val contentValues = ContentValues().apply {


put(MediaStore.MediaColumns.DISPLAY_NAME, filename)


put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4")


if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {


put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/LocalCam")


put(MediaStore.MediaColumns.IS_PENDING, 1)


}


}


​val resolver = context.contentResolver


val uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, contentValues)


?: return false


​return try {


resolver.openOutputStream(uri)?.use { out ->


FileInputStream(tempVideoFile).use { input ->


input.copyTo(out)


}


}


if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {


contentValues.clear()


contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)


resolver.update(uri, contentValues, null, null)


}


tempVideoFile.delete()


true


} catch (e: Exception) {


e.printStackTrace()


resolver.delete(uri, null, null)


false


}


}


}


