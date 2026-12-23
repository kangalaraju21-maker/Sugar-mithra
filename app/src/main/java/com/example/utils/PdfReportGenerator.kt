package com.example.utils

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.core.content.FileProvider
import com.example.data.BpLogEntity
import com.example.data.EmergencyCardEntity
import com.example.data.MedicineEntity
import com.example.data.SugarLogEntity
import com.example.data.SugarMealType
import com.example.data.TestReminderEntity
import com.example.data.TestType
import com.example.data.WeightLogEntity
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

object PdfReportGenerator {

    fun generateDoctorReportPdf(
        context: Context,
        sugarLogs30: List<SugarLogEntity>,
        bpLogs30: List<BpLogEntity>,
        weightLogs30: List<WeightLogEntity>,
        medicines: List<MedicineEntity>,
        testReminders: List<TestReminderEntity>,
        card: EmergencyCardEntity
    ): Result<File> = runCatching {
        val doc = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val left = 36f

        val titlePaint = Paint().apply {
            color = Color.parseColor("#0B3D2E")
            textSize = 21f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val headingPaint = Paint().apply {
            color = Color.parseColor("#1A1A1A")
            textSize = 13.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = Color.parseColor("#2B2E34")
            textSize = 11f
            isAntiAlias = true
        }
        val mutedPaint = Paint().apply {
            color = Color.parseColor("#555555")
            textSize = 9.5f
            isAntiAlias = true
        }
        val linePaint = Paint().apply {
            color = Color.parseColor("#CCCCCC")
            strokeWidth = 1f
        }

        var pageNumber = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
        var canvas = page.canvas
        var y = 46f

        fun finishFooter() {
            canvas.drawLine(left, pageHeight - 48f, pageWidth - left, pageHeight - 48f, linePaint)
            canvas.drawText(
                "VelaCare Offline Report — Not a substitute for doctor advice. Page $pageNumber",
                left,
                pageHeight - 30f,
                mutedPaint
            )
            doc.finishPage(page)
        }

        fun ensureSpace(needed: Float) {
            if (y + needed > pageHeight - 62f) {
                finishFooter()
                pageNumber++
                page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                canvas = page.canvas
                y = 46f
            }
        }

        canvas.drawText("VelaCare — Doctor Report (Last 30 Days)", left, y, titlePaint)
        y += 18f
        canvas.drawText("Generated offline: ${HealthSafetyUtils.formatDateTime(System.currentTimeMillis())}", left, y, mutedPaint)
        y += 10f
        canvas.drawLine(left, y, pageWidth - left, y, linePaint)
        y += 20f

        // Patient Summary
        val patientName = card.name.ifBlank { "Not entered" }
        val age = card.age.ifBlank { "-" }
        val bloodGroup = card.bloodGroup.ifBlank { "-" }
        canvas.drawText("Patient: $patientName   |   Age: $age   |   Blood Group: $bloodGroup", left, y, headingPaint)
        y += 16f
        canvas.drawText("Sugar: ${if (card.hasSugar) "Yes" else "No"}   |   BP: ${if (card.hasBp) "Yes" else "No"}   |   Allergies: ${card.allergies.ifBlank { "None" }}   |   Height: ${card.heightCm.ifBlank { "-" }} cm", left, y, bodyPaint)
        y += 24f

        // Lab Test Results (HbA1c, Cholesterol, Kidney)
        canvas.drawText("Recent Lab Tests", left, y, headingPaint)
        y += 16f
        testReminders.forEach { rem ->
            val type = TestType.fromCode(rem.testType)
            val valStr = rem.lastValue.ifBlank { "-" }
            val dateStr = DateCalcUtils.formatDateOnly(rem.lastTestDateMillis)
            canvas.drawText("• ${type.titleEn}: $valStr ${if (valStr != "-") type.unitHint else ""}   (Date: $dateStr)", left + 8f, y, bodyPaint)
            y += 15f
        }
        y += 14f

        // Medicines
        ensureSpace(50f)
        canvas.drawLine(left, y, pageWidth - left, y, linePaint)
        y += 18f
        canvas.drawText("Medicines List (${medicines.size})", left, y, headingPaint)
        y += 16f
        if (medicines.isEmpty()) {
            canvas.drawText("No medicines recorded.", left + 8f, y, bodyPaint)
            y += 16f
        } else {
            medicines.forEach { med ->
                ensureSpace(20f)
                val info = "${med.category} | ${med.name} | ${med.dose.ifBlank { "-" }} | ${med.timeLabel}"
                canvas.drawText("• $info", left + 8f, y, bodyPaint)
                y += 15f
            }
        }
        y += 14f

        // 30-day Sugar Table
        ensureSpace(50f)
        canvas.drawLine(left, y, pageWidth - left, y, linePaint)
        y += 18f
        canvas.drawText("Blood Sugar Table — Last 30 Days (${sugarLogs30.size} entries)", left, y, headingPaint)
        y += 16f
        if (sugarLogs30.isEmpty()) {
            canvas.drawText("No sugar entries.", left + 8f, y, bodyPaint)
            y += 16f
        } else {
            val avg = sugarLogs30.map { it.value }.average().toInt()
            canvas.drawText("Average: $avg mg/dL   |   Min: ${sugarLogs30.minOf { it.value }}   |   Max: ${sugarLogs30.maxOf { it.value }}", left + 8f, y, bodyPaint)
            y += 15f
            sugarLogs30.sortedByDescending { it.timestamp }.take(25).forEach { e ->
                ensureSpace(18f)
                val meal = SugarMealType.fromCode(e.mealType).labelEn
                val flag = if (HealthSafetyUtils.isSugarDanger(e.value)) " [ALERT]" else ""
                canvas.drawText("${HealthSafetyUtils.formatDateTime(e.timestamp)}    ${e.value} mg/dL    ($meal)$flag", left + 8f, y, bodyPaint)
                y += 14f
            }
        }
        y += 14f

        // 30-day BP Table
        ensureSpace(50f)
        canvas.drawLine(left, y, pageWidth - left, y, linePaint)
        y += 18f
        canvas.drawText("Blood Pressure Table — Last 30 Days (${bpLogs30.size} entries)", left, y, headingPaint)
        y += 16f
        if (bpLogs30.isEmpty()) {
            canvas.drawText("No BP entries.", left + 8f, y, bodyPaint)
            y += 16f
        } else {
            val avgSys = bpLogs30.map { it.systolic }.average().toInt()
            val avgDia = bpLogs30.map { it.diastolic }.average().toInt()
            canvas.drawText("Average: $avgSys / $avgDia mmHg", left + 8f, y, bodyPaint)
            y += 15f
            bpLogs30.sortedByDescending { it.timestamp }.take(25).forEach { e ->
                ensureSpace(18f)
                val flag = if (HealthSafetyUtils.isBpDanger(e.systolic, e.diastolic)) " [ALERT]" else ""
                canvas.drawText("${HealthSafetyUtils.formatDateTime(e.timestamp)}    ${e.systolic}/${e.diastolic} mmHg$flag", left + 8f, y, bodyPaint)
                y += 14f
            }
        }
        y += 14f

        // 30-day Weight Table
        ensureSpace(50f)
        canvas.drawLine(left, y, pageWidth - left, y, linePaint)
        y += 18f
        canvas.drawText("Weight Table — Last 30 Days (${weightLogs30.size} entries)", left, y, headingPaint)
        y += 16f
        if (weightLogs30.isEmpty()) {
            canvas.drawText("No weight entries.", left + 8f, y, bodyPaint)
            y += 16f
        } else {
            weightLogs30.sortedByDescending { it.timestamp }.take(20).forEach { e ->
                ensureSpace(18f)
                val bmiText = DateCalcUtils.calculateBmi(e.weightKg, card.heightCm)
                    ?.let { String.format(java.util.Locale.US, "  (BMI: %.1f)", it) }.orEmpty()
                canvas.drawText("${HealthSafetyUtils.formatDateTime(e.timestamp)}    ${e.weightKg} kg$bmiText", left + 8f, y, bodyPaint)
                y += 14f
            }
        }

        finishFooter()

        val dir = File(context.cacheDir, "reports").apply { mkdirs() }
        val file = File(dir, "VelaCare_Doctor_Report.pdf")
        FileOutputStream(file).use { out -> doc.writeTo(out) }
        doc.close()
        file
    }

    fun printPdfFile(context: Context, pdfFile: File) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes?,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback?,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback?.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder("VelaCare_Doctor_Report.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .build()
                callback?.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor?,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback?
            ) {
                runCatching {
                    FileInputStream(pdfFile).use { input ->
                        FileOutputStream(destination?.fileDescriptor).use { output ->
                            input.copyTo(output)
                        }
                    }
                    callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                }.onFailure {
                    callback?.onWriteFailed(it.message)
                }
            }
        }
        printManager.print("VelaCare Doctor Report", adapter, PrintAttributes.Builder().build())
    }

    fun buildWhatsAppSummary(
        card: EmergencyCardEntity,
        sugarLogs30: List<SugarLogEntity>,
        bpLogs30: List<BpLogEntity>,
        weightLogs30: List<WeightLogEntity>,
        medicines: List<MedicineEntity>,
        testReminders: List<TestReminderEntity>
    ): String {
        val sb = StringBuilder()
        sb.appendLine("📄 *VelaCare Doctor Report (30 Days)*")
        sb.appendLine("Patient: ${card.name.ifBlank { "-" }} | Age: ${card.age.ifBlank { "-" }} | Blood: ${card.bloodGroup.ifBlank { "-" }}")
        if (sugarLogs30.isNotEmpty()) {
            sb.appendLine("🩸 Sugar Avg: ${sugarLogs30.map { it.value }.average().toInt()} mg/dL (${sugarLogs30.size} logs)")
        }
        if (bpLogs30.isNotEmpty()) {
            sb.appendLine("❤️ BP Avg: ${bpLogs30.map { it.systolic }.average().toInt()}/${bpLogs30.map { it.diastolic }.average().toInt()} mmHg (${bpLogs30.size} logs)")
        }
        weightLogs30.maxByOrNull { it.timestamp }?.let { w ->
            val bmi = DateCalcUtils.calculateBmi(w.weightKg, card.heightCm)
                ?.let { String.format(java.util.Locale.US, " (BMI %.1f)", it) }.orEmpty()
            sb.appendLine("⚖️ Latest Weight: ${w.weightKg} kg$bmi")
        }
        testReminders.filter { it.lastValue.isNotBlank() }.forEach { rem ->
            val t = TestType.fromCode(rem.testType)
            sb.appendLine("🧪 ${t.titleEn}: ${rem.lastValue} ${t.unitHint}")
        }
        if (medicines.isNotEmpty()) {
            sb.appendLine("💊 Medicines:")
            medicines.take(8).forEach { m ->
                sb.appendLine("- ${m.name} (${m.dose}) @ ${m.timeLabel}")
            }
        }
        sb.appendLine("_Not a substitute for doctor advice._")
        return sb.toString()
    }

    fun sharePdfFile(context: Context, pdfFile: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            pdfFile
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "VelaCare Doctor Report")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        runCatching {
            context.startActivity(
                Intent.createChooser(shareIntent, "PDF పంపండి / Share PDF")
            )
        }.onFailure {
            android.widget.Toast.makeText(
                context,
                "PDF షేర్ చేయడానికి యాప్ లేదు / No app found to share PDF",
                android.widget.Toast.LENGTH_LONG
            ).show()
        }
    }
}
