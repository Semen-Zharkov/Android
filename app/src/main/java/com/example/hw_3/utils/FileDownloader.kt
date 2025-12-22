package com.example.hw_3.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream

class FileDownloader(private val context: Context) {
    private val client = OkHttpClient()

    suspend fun downloadAndOpenFile(url: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val request = Request.Builder().url(url).build()
                val response = client.newCall(request).execute()
                
                if (!response.isSuccessful) {
                    return@withContext false
                }

                val body = response.body ?: return@withContext false
                
                // Создаем файл в Downloads или cache директории
                val fileName = url.substringAfterLast("/").takeIf { it.isNotEmpty() && it.contains(".") } 
                    ?: "resume_${System.currentTimeMillis()}.pdf"
                
                val file = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    // Для Android 10+ используем cache директорию
                    File(context.cacheDir, fileName)
                } else {
                    // Для старых версий используем Downloads
                    val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                    val file = File(downloadsDir, fileName)
                    // Если файл существует, добавляем timestamp
                    if (file.exists()) {
                        File(downloadsDir, "${System.currentTimeMillis()}_$fileName")
                    } else {
                        file
                    }
                }

                body.byteStream().use { input ->
                    FileOutputStream(file).use { output ->
                        input.copyTo(output)
                    }
                }

                // Открываем файл
                withContext(Dispatchers.Main) {
                    openFile(file)
                }
                true
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }
    }

    private fun openFile(file: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        
        if (intent.resolveActivity(context.packageManager) != null) {
            context.startActivity(intent)
        }
    }
}

