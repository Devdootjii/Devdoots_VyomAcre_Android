package com.devdoots.vyomacre.data

import android.content.Context
import android.net.Uri
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

/**
 * Uploads a photo or video straight to Cloudinary with the unsigned preset the
 * backend hands out from `GET /api/roofs/media-config`. The file never passes
 * through our own server — the app then posts the returned URL to
 * `POST /api/roofs/{id}/media`.
 */
object MediaUploader {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(120, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .build()

    suspend fun upload(
        context: Context,
        cloudName: String,
        uploadPreset: String,
        uri: Uri,
        isVideo: Boolean
    ): String? = withContext(Dispatchers.IO) {
        try {
            val resolver = context.contentResolver
            val mime = resolver.getType(uri)
                ?: if (isVideo) "video/mp4" else "image/jpeg"
            val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return@withContext null

            val filePart = MultipartBody.Part.createFormData(
                "file",
                if (isVideo) "upload.mp4" else "upload.jpg",
                bytes.toRequestBody(mime.toMediaTypeOrNull())
            )
            val presetPart = MultipartBody.Part.createFormData("upload_preset", uploadPreset)
            val body = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addPart(presetPart)
                .addPart(filePart)
                .build()

            val kind = if (isVideo) "video" else "image"
            val request = Request.Builder()
                .url("https://api.cloudinary.com/v1_1/$cloudName/$kind/upload")
                .post(body)
                .build()

            client.newCall(request).execute().use { response ->
                val text = response.body?.string() ?: return@withContext null
                if (!response.isSuccessful) return@withContext null
                val json = JsonParser.parseString(text).asJsonObject
                json.get("secure_url")?.asString
            }
        } catch (e: Exception) {
            null
        }
    }
}
