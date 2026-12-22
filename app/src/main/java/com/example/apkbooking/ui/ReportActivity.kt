package com.example.apkbooking.ui

import android.app.DatePickerDialog
import android.app.ProgressDialog
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.apkbooking.R
import com.example.apkbooking.adapter.BookingAdapter
import com.example.apkbooking.databinding.ActivityReportBinding
import com.example.apkbooking.model.Booking
import com.example.apkbooking.server.Connection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

class ReportActivity : AppCompatActivity() {

    private lateinit var binding: ActivityReportBinding

    private lateinit var connection: Connection
    private val bookingAdapter = BookingAdapter()

    private val mBooking = mutableListOf<Booking>()
    private lateinit var progressDialog : ProgressDialog

    private var totalBooking = 0
    private var totalPendapatan = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReportBinding.inflate(layoutInflater)
        setContentView(binding.root)

        connection = Connection()

        progressDialog = ProgressDialog(this)
        progressDialog.setMessage("Loading..")
        progressDialog.setCancelable(false)
        progressDialog.setCanceledOnTouchOutside(false)

        binding.imgBackReport.setOnClickListener {
            finish()
        }

        binding.tvTextStartDate.setOnClickListener {
            showDatePicker { selectedDate ->
                binding.tvTextStartDate.setText(selectedDate)
                if (binding.tvTextEndPeriode.text.toString() != "End"){
                    showListBooking(binding.tvTextStartDate.text.toString(), binding.tvTextEndPeriode.text.toString())
                }
            }
        }

        binding.tvTextEndPeriode.setOnClickListener {
            showDatePicker { selectedDate ->
                binding.tvTextEndPeriode.setText(selectedDate)
                if (binding.tvTextStartDate.text.toString() != "Start"){
                    showListBooking(binding.tvTextStartDate.text.toString(), binding.tvTextEndPeriode.text.toString())
                }
            }
        }
    }

    private fun showListBooking(startDate: String, endDate: String){
        progressDialog.show()
        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) { getListBooking(startDate, endDate) }
            when (result) {
                "Berhasil" -> {
                    progressDialog.dismiss()
                    binding.rvListReport.layoutManager = LinearLayoutManager(this@ReportActivity)
                    binding.rvListReport.setHasFixedSize(true)
                    bookingAdapter.setData(mBooking, true)
                    binding.rvListReport.adapter = bookingAdapter

                    binding.tvTotalBookingReport.text = totalBooking.toString()
                    binding.tvTotalPendapatanReport.text = totalPendapatan
                }
                else -> {
                    progressDialog.dismiss()
                    Toast.makeText(this@ReportActivity, result.replace("java.sql.SQLException: ", ""), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun getListBooking(startDate: String, endDate: String): String {
        val conn = connection.connection()
        if (conn != null) {
            try {
                val query = "SELECT B.*, M.MId, M.MName, A.AId, A.ATable FROM B_Booking B\n" +
                        "JOIN B_Member M ON B.MId = M.MId\n" +
                        "JOIN B_Availability A ON B.AId = A.AId\n" +
                        "WHERE FORMAT(B.BTimeBooking, 'yyyy-MM-dd') BETWEEN '${startDate}' AND '${endDate}' AND B.BStatus = 'CheckOut'\n" +
                        "ORDER BY BId"
                val statement = conn.prepareStatement(query)
                val result = statement.executeQuery()
                mBooking.clear()
                while (result.next()) {
                    val booking = Booking().apply {
                        this.bId = result.getInt("BId")
                        this.mId = result.getInt("MId")
                        this.mName = result.getString("MName")
                        this.aId = result.getInt("AId")
                        this.aTable = result.getString("ATable")
                        this.bTimeBooking = result.getString("BTimeBooking")
                        this.bPrice = result.getInt("BPrice")
                        this.bDuration = result.getInt("BDuration")
                        this.bStatus = result.getString("BStatus")
                    }
                    mBooking.add(booking)
                }

                val query2 = "DECLARE @TotalBooking INT, @TotalPendapatan VARCHAR(50)\n" +
                        "SELECT @TotalBooking = COUNT(*), @TotalPendapatan = FORMAT(SUM(BPrice * BDuration), 'C', 'id-ID') FROM B_Booking\n" +
                        "WHERE FORMAT(BTimeBooking, 'yyyy-MM-dd') BETWEEN '${startDate}' AND '${endDate}' AND BStatus = 'CheckOut'\n" +
                        "SELECT @TotalBooking TotalBooking, @TotalPendapatan TotalPendapatan"

                val statement2 = conn.prepareStatement(query2)
                val result2 = statement2.executeQuery()
                while (result2.next()){
                    totalBooking = result2.getInt("TotalBooking")
                    totalPendapatan = result2.getString("TotalPendapatan")
                }

                return "Berhasil"
            }catch (e: Exception){
                e.printStackTrace()
                return e.toString()
            }
        }
        return "Gagal terhubung, silahkan cek koneksi internet Anda..."
    }

    private fun showDatePicker(onDateSelected: (String) -> Unit) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePicker = DatePickerDialog(this, { _, y, m, d ->
            val selected = String.format("%d-%02d-%02d", y, m + 1, d)
            onDateSelected(selected)
        }, year, month, day)

        datePicker.show()
    }
}