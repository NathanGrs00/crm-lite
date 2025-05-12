package com.nmj_enterprise.crm_lite.service

import android.app.Activity
import android.content.ContentResolver
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.os.Build
import android.provider.MediaStore
import android.util.Base64
import java.io.ByteArrayOutputStream

class ImagePickerService {
    // Methode om een afbeelding te kiezen
    fun pickImage(activity: Activity) {
        // Intent om een afbeelding te kiezen
        val intent = Intent(Intent.ACTION_PICK)
        // Van type afbeelding
        intent.type = "image/*"
        // Start de activiteit om een afbeelding te kiezen, controleer of de code 1001 is.
        activity.startActivityForResult(intent, 1001)
    }

    // Methode om de afbeelding te verwerken
    fun handleImageResult(
        // contentResolver is de inhoud van de afbeelding
        contentResolver: ContentResolver,
        // Dit is de return waarde van het Intent, dit kan null zijn.
        data: Intent?,
        maxWidth: Int = 800,
        maxHeight: Int = 800,
        quality: Int = 80 // Kwaliteit van de afbeelding, om te verkleinen
        // Geeft een paar terug met de bitmap en de base64 string.
    ): Pair<Bitmap, String>? {
        // de uri is de data van de afbeelding
        val uri = data?.data ?: return null

        // Kijkt eerst of de android versie hoger is dan 9,
        val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            // Als dat zo is, gebruik dan ImageDecoder om de afbeelding te decoderen en een bitmap te maken
            ImageDecoder.decodeBitmap(ImageDecoder.createSource(contentResolver, uri))
        } else {
            // Als dat niet zo is, gebruik dan MediaStore om de afbeelding te decoderen en een bitmap te maken
            MediaStore.Images.Media.getBitmap(contentResolver, uri)
        }

        // Verklein de afbeelding naar de opgegeven breedte en hoogte en kwaliteit
        val compressedBitmap = compressBitmap(bitmap, maxWidth, maxHeight, quality)
        // Converteer de afbeelding naar een base64 string
        val base64String = convertToBase64(compressedBitmap)
        // Geef een paar terug met de bitmap en de base64 string
        return Pair(compressedBitmap, base64String)
    }

    // Methode om de afbeelding te verkleinen
    private fun compressBitmap(bitmap: Bitmap, maxWidth: Int, maxHeight: Int, quality: Int): Bitmap {
        // Krijg de breedte en hoogte van de afbeelding
        val aspectRatio = bitmap.width.toFloat() / bitmap.height.toFloat()
        // Kijkt of de breedte groter is dan de hoogte
        // Als dat zo is, gebruik dan de maximale breedte
        // Als dat niet zo is, gebruik dan de hoogte keer de aspect ratio
        val width = if (aspectRatio > 1) maxWidth else (maxHeight * aspectRatio).toInt()
        // Hier is het andersom, als de breedte groter is dan de hoogte, gebruik de hoogte keer de aspect ratio
        // Als dat niet zo is, gebruik dan de maximale hoogte
        val height = if (aspectRatio > 1) (maxWidth / aspectRatio).toInt() else maxHeight

        // Verklein de afbeelding naar de opgegeven breedte en hoogte
        val resizedBitmap = Bitmap.createScaledBitmap(bitmap, width, height, true)

        // een ByteArrayOutputStream, is een plek om de afbeelding in op te slaan
        val outputStream = ByteArrayOutputStream()
        // Compress de afbeelding naar JPEG formaat met de opgegeven kwaliteit
        resizedBitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)
        // geef de afbeelding terug
        return resizedBitmap
    }

    // Methode om de afbeelding te converteren naar een base64 string
    private fun convertToBase64(bitmap: Bitmap): String {
        // de ByteArrayOutputStream, heeft de afbeelding in bytes
        val output = ByteArrayOutputStream()
        // Compress de afbeelding naar JPEG formaat met de kwaliteit 100
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, output)
        // Zet de afbeelding van de output stream om naar een byte array
        val byteArray = output.toByteArray()
        // Die je nodig hebt om de afbeelding om te zetten naar een base64 string
        return Base64.encodeToString(byteArray, Base64.DEFAULT)
    }

    // Methode om een base64 string om te zetten naar een bitmap
    fun loadImageFromBase64(base64String: String): Bitmap? {
        // Geef of de Bitmap terug of null.
        return try {
            // Pak de base64 string en decodeer deze terug naar een byte array
            val decodedBytes = Base64.decode(base64String.substringAfter(","), Base64.DEFAULT)
            // Maak een bitmap van de byte array, offset is de positie van de afbeelding
            // size is de grootte van de afbeelding
            BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
        } catch (e: IllegalArgumentException) {
            null // Handle invalid Base64 strings
        }
    }
}