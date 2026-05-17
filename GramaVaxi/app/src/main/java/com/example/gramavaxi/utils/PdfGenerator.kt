package com.example.gramavaxi.utils

import android.content.Context
import android.graphics.pdf.PdfDocument
import android.graphics.Paint
import java.io.File
import java.io.FileOutputStream

class PdfGenerator {

    fun generateReport(context: Context): File {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val pref = context.getSharedPreferences(
            "GramaVaxiOfflineData",
            Context.MODE_PRIVATE
        )
        val canvas = page.canvas
        val paint = Paint()

        paint.textSize = 24f
        canvas.drawText("Grama-Vaxi Livestock Health Report", 50f, 60f, paint)

        paint.textSize = 16f
        canvas.drawText("Farmer Name: Ramesh", 50f, 110f, paint)
        canvas.drawText("Village: Hulikere", 50f, 140f, paint)
        canvas.drawText("Animal Name: Ganga", 50f, 190f, paint)
        canvas.drawText("Type: Goat", 50f, 220f, paint)
        canvas.drawText("Breed: Jamunapari", 50f, 250f, paint)
        canvas.drawText("Vaccine: PPR Vaccine", 50f, 300f, paint)
        canvas.drawText("Next Due: 01-08-2025", 50f, 330f, paint)

        pdfDocument.finishPage(page)

        val file = File(context.getExternalFilesDir(null), "GramaVaxi_Report.pdf")
        pdfDocument.writeTo(FileOutputStream(file))
        pdfDocument.close()

        return file
    }
}