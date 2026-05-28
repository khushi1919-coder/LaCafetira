package com.example.lacafeteriaa

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.DisplayMetrics
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.lacafeteriaa.database.DatabaseHelper
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PrintBillActivity : AppCompatActivity() {

    private lateinit var tvBillDetails: TextView
    private lateinit var btnPrint: Button
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_print_bill)

        tvBillDetails = findViewById(R.id.tvBillDetails)
        btnPrint = findViewById(R.id.btnPrint)
        dbHelper = DatabaseHelper(this)

        val userName = intent.getStringExtra("USER_NAME") ?: "Unknown"
        val userEmail = intent.getStringExtra("USER_EMAIL") ?: "Unknown"
        val itemsDetails = intent.getStringExtra("ITEMS_DETAILS") ?: "No Items"
        val totalPrice = intent.getDoubleExtra("TOTAL_PRICE", 0.0)
        val date = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())

        val billText = generateBillText(userName, userEmail, itemsDetails, totalPrice, date)
        tvBillDetails.text = billText

        btnPrint.setOnClickListener {
            generatePDF(billText)
            dbHelper.insertBill(userName, userEmail, itemsDetails, totalPrice, date)
            Toast.makeText(this, "Bill Saved in admin side & Printed", Toast.LENGTH_SHORT).show()

        }
    }

    private fun generateBillText(userName: String, userEmail: String, items: String, totalPrice: Double, date: String): String {
        return """
La Cafeteria
---------------------------------------------------
Date: $date
Customer: $userName
Email: $userEmail
---------------------------------------------------
Items Ordered:
$items
----------------------------------------------------
Total Amount: ₹$totalPrice
---------------------------------------------------
Thank you for visiting!
        """.trimIndent()
    }

    private fun generatePDF(text: String) {
        val document = PdfDocument()

        val displayMetrics = DisplayMetrics()
        windowManager.defaultDisplay.getMetrics(displayMetrics)
        val pageWidth = displayMetrics.widthPixels
        val pageHeight = displayMetrics.heightPixels

        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = document.startPage(pageInfo)
        val canvas: Canvas = page.canvas
        val paint = Paint().apply {
            textSize = 18f
            isAntiAlias = true
        }

        val xPos = 50f
        var yPos = 100f
        val lineSpacing = 30f

        text.split("\n").forEach { line ->
            canvas.drawText(line, xPos, yPos, paint)
            yPos += lineSpacing
        }

        document.finishPage(page)
        savePDFToDownloads(this, document)
    }

    private fun savePDFToDownloads(context: Context, document: PdfDocument) {
        val fileName = "Bill_${System.currentTimeMillis()}.pdf"
        val outputStream: OutputStream?

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val contentValues = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }

            val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
            outputStream = uri?.let { context.contentResolver.openOutputStream(it) }

        } else {
            val directory = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val file = File(directory, fileName)
            outputStream = FileOutputStream(file)
        }

        try {
            outputStream?.use {
                document.writeTo(it)
                document.close()
                Toast.makeText(context, "Bill saved in Downloads folder", Toast.LENGTH_LONG).show()
                startActivity(Intent(this, screen1::class.java))
            }
        } catch (e: IOException) {
            Toast.makeText(context, "Error saving bill", Toast.LENGTH_SHORT).show()
        }
    }
}
