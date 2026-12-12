package com.jeyssonperez.fittrackgym.data.firebase

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import java.io.ByteArrayOutputStream

class FirebaseStorageDataSource(
    private val context: Context,
    private val storage: FirebaseStorage = FirebaseStorage.getInstance()
) {
    // Intenta subir a Firebase Storage; si el proyecto esta en Plan Spark gratuito,
    // comprime la foto y la sincroniza en Cloud Firestore en Base64 sin costo.
    suspend fun subirFotoProgreso(userId: String, entrenamientoId: String, localUriString: String): String {
        val uri = Uri.parse(localUriString)
        return try {
            val bytes = comprimirImagen(uri, maxDim = 1080, calidad = 80)
            storage.maxUploadRetryTimeMillis = 4000L
            withTimeout(5000L) {
                val ref = storage.reference.child("progreso/$userId/$entrenamientoId.jpg")
                ref.putBytes(bytes).await()
                ref.downloadUrl.await().toString()
            }
        } catch (_: Exception) {
            val bytesCompactos = comprimirImagen(uri, maxDim = 600, calidad = 60)
            val base64 = Base64.encodeToString(bytesCompactos, Base64.NO_WRAP)
            "data:image/jpeg;base64,$base64"
        }
    }

    private fun comprimirImagen(uri: Uri, maxDim: Int, calidad: Int): ByteArray {
        val inputStream = context.contentResolver.openInputStream(uri)
            ?: throw IllegalStateException("No se pudo abrir la imagen seleccionada.")
        val bitmap = inputStream.use { BitmapFactory.decodeStream(it) }
            ?: throw IllegalStateException("Formato de imagen no valido.")

        val ratio = minOf(maxDim.toFloat() / bitmap.width, maxDim.toFloat() / bitmap.height, 1f)
        val scaled = if (ratio < 1f) {
            Bitmap.createScaledBitmap(
                bitmap,
                (bitmap.width * ratio).toInt(),
                (bitmap.height * ratio).toInt(),
                true
            )
        } else {
            bitmap
        }

        val output = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, calidad, output)
        return output.toByteArray()
    }
}