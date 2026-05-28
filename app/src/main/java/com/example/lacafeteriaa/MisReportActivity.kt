package com.example.lacafeteriaa

import android.Manifest
import android.app.DatePickerDialog
import android.content.ContentValues
import android.content.pm.PackageManager
import android.os.*
import android.provider.MediaStore
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.lacafeteriaa.database.DatabaseHelper
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.layout.Document
import com.itextpdf.layout.element.Paragraph
import java.io.File
import java.io.FileOutputStream
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.*

class MisReportActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: MISReportAdapter
    private var orderList: List<DatabaseHelper.Order> = listOf()

    private lateinit var tvTotalItemsSold: TextView
    private lateinit var tvTotalProfit: TextView
    private lateinit var tvSelectedDate: TextView
    private lateinit var recyclerViewMIS: RecyclerView
    private lateinit var btnSelectDate: Button
    private lateinit var btnExportPDF: Button
    private var selectedDate: String? = null // Nullable for handling "All Orders" case

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_mis_report)

        // Change status bar and navigation bar colors
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            window.statusBarColor = ContextCompat.getColor(this, R.color.font)
            window.navigationBarColor = ContextCompat.getColor(this, R.color.font)
        }

        dbHelper = DatabaseHelper(this)

        tvTotalItemsSold = findViewById(R.id.tvTotalItemsSold)
        tvTotalProfit = findViewById(R.id.tvTotalProfit)
        tvSelectedDate = findViewById(R.id.tvSelectedDate)
        recyclerViewMIS = findViewById(R.id.recyclerViewMIS)
        btnSelectDate = findViewById(R.id.btnSelectDate)
        btnExportPDF = findViewById(R.id.btnExportPDF)

        recyclerViewMIS.layoutManager = LinearLayoutManager(this)

        btnSelectDate.setOnClickListener { selectDate() }
        btnExportPDF.setOnClickListener { checkPermissionsAndExportPDF() }

        // Initially show all orders
        updateMISReport()
    }

    private fun updateMISReport() {
        orderList = if (selectedDate == null) {
            dbHelper.getAllOrders() // Fetch all orders if no date is selected
        } else {
            dbHelper.getOrdersByDate(selectedDate!!)
        }

        adapter = MISReportAdapter(orderList)
        recyclerViewMIS.adapter = adapter

        val totalItems = orderList.size
        val totalProfit = orderList.sumOf { it.totalPrice }

        tvTotalItemsSold.text = "Total Items Sold: $totalItems"
        tvTotalProfit.text = "Total Profit: ₹$totalProfit"
    }

    private fun selectDate() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
            val dateFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            calendar.set(selectedYear, selectedMonth, selectedDay)
            selectedDate = dateFormatter.format(calendar.time)

            tvSelectedDate.text = "Selected Date: $selectedDate"
            updateMISReport()
        }, year, month, day).show()
    }

    private fun checkPermissionsAndExportPDF() {
        if (orderList.isEmpty()) {
            Toast.makeText(this, "No data available to export", Toast.LENGTH_SHORT).show()
            return
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), 1)
            } else {
                exportToPDF()
            }
        } else {
            exportToPDF()
        }
    }


    private fun exportToPDF() {
        try {
            val filename = "MIS_Report_${selectedDate ?: "All_Orders"}.pdf"
            val outputStream = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, filename)
                    put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                }
                val uri = contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                contentResolver.openOutputStream(uri!!)!!
            } else {
                val file = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), filename)
                FileOutputStream(file)
            }

            val writer = PdfWriter(outputStream)
            val pdfDocument = PdfDocument(writer)
            val document = Document(pdfDocument)

            document.add(Paragraph("MIS Report for ${selectedDate ?: "All Orders"}"))
            document.add(Paragraph("Total Items Sold: ${orderList.size}"))
            document.add(Paragraph("Total Profit: ₹${orderList.sumOf { it.totalPrice }}"))
            document.add(Paragraph("\nOrder Details:\n"))

            for (order in orderList) {
                document.add(Paragraph("User: ${order.userEmail}, Order ID: ${order.id}, Total: ₹${order.totalPrice}"))
            }

            document.close()
            outputStream.close()

            Toast.makeText(this, "PDF saved in Downloads folder", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Error exporting PDF: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

}
