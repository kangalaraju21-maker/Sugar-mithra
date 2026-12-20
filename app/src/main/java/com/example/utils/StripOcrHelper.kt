package com.example.utils

import android.graphics.Bitmap
import com.example.data.MedicineCatalog
import com.example.data.MedicineCategory
import com.example.data.MedicineOption
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

data class StripScanMatch(
    val category: MedicineCategory,
    val option: MedicineOption,
    val matchedTerm: String,
    val rawText: String
)

object StripOcrHelper {

    suspend fun scanStripAndMatch(bitmap: Bitmap): Pair<String, StripScanMatch?> {
        val rawText = recognizeTextOffline(bitmap)
        if (rawText.isBlank()) return "" to null
        val match = findBestMedicineMatch(rawText)
        return rawText to match
    }

    private suspend fun recognizeTextOffline(bitmap: Bitmap): String =
        suspendCancellableCoroutine { cont ->
            val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            val image = InputImage.fromBitmap(bitmap, 0)
            recognizer.process(image)
                .addOnSuccessListener { result ->
                    val text = result.text.orEmpty()
                    recognizer.close()
                    if (cont.isActive) cont.resume(text)
                }
                .addOnFailureListener {
                    recognizer.close()
                    if (cont.isActive) cont.resume("")
                }
        }

    fun findBestMedicineMatch(rawText: String): StripScanMatch? {
        val normalized = rawText.lowercase().replace(Regex("[^a-z0-9+ ]"), " ")
        var bestMatch: StripScanMatch? = null
        var bestScore = 0

        MedicineCategory.entries.forEach { category ->
            MedicineCatalog.listFor(category)
                .filter { !it.isOther }
                .forEach { option ->
                    val terms = buildList {
                        // English generic parts (e.g., "Metformin + Glimepiride")
                        option.englishName.split("+").forEach { part ->
                            val clean = part.trim().lowercase()
                            if (clean.length >= 4) add(clean)
                        }
                        // Also full combined generic
                        val fullEn = option.englishName.trim().lowercase()
                        if (fullEn.length >= 4) add(fullEn)
                        // Brand names (e.g., "Glycomet GP", "Lantus")
                        option.brands.split(",").forEach { brand ->
                            val clean = brand.trim().lowercase()
                            if (clean.length >= 4) add(clean)
                        }
                    }.distinct()

                    terms.forEach { term ->
                        if (normalized.contains(term)) {
                            // Prefer longer specific matches (e.g., "Glycomet GP" > "Glycomet", combo names)
                            val score = term.length + if (option.englishName.contains("+")) 4 else 0
                            if (score > bestScore) {
                                bestScore = score
                                bestMatch = StripScanMatch(
                                    category = category,
                                    option = option,
                                    matchedTerm = term,
                                    rawText = rawText
                                )
                            }
                        }
                    }
                }
        }
        return bestMatch
    }
}
