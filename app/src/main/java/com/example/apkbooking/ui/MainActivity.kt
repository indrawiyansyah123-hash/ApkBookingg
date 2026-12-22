package com.example.apkbooking.ui

import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.apkbooking.databinding.ActivityMainBinding
import com.example.apkbooking.server.Connection
import com.example.apkbooking.tools.SessionLogin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.sql.SQLException
import kotlin.text.replace

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private lateinit var sessionLogin: SessionLogin
    private lateinit var connection: Connection

    private lateinit var progressDialog: ProgressDialog

    private var dMember = 0
    private var dAvailability = 0
    private var dPenjualan = ""
    private var dBooking = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionLogin = SessionLogin(this)
        connection = Connection()

        progressDialog = ProgressDialog(this)
        progressDialog.setMessage("Loading..")
        progressDialog.setCancelable(false)
        progressDialog.setCanceledOnTouchOutside(false)
        progressDialog.show()

        binding.tvNameUser.text = sessionLogin.getFullName()

        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) { getData() }
            when(result){
                "Berhasil" -> {
                    progressDialog.dismiss()
                    binding.tvTextNilaiPenjualanMain.text = dPenjualan.toString()
                    binding.tvMemberDasboardMain.text = dMember.toString()
                    binding.tvAvailabilityDasboardMain.text = dAvailability.toString()
                    binding.tvBookingDasboardMain.text = dBooking.toString()
                }
                else -> {
                    progressDialog.dismiss()
                    Toast.makeText(this@MainActivity, result.replace("java.sql.SQLException: ", ""), Toast.LENGTH_SHORT).show()
                }
            }
        }

        binding.imgBookingMain.setOnClickListener {
            val intent = Intent(this, BookingActivity::class.java)
            startActivity(intent)
        }

        binding.imgMemberMain.setOnClickListener {
            val intent = Intent(this, MemberActivity::class.java)
            startActivity(intent)
        }

        binding.imgStatusMain.setOnClickListener {
            val intent = Intent(this, AvailabilityActivity::class.java)
            startActivity(intent)
        }

        binding.imgLogoutMain.setOnClickListener {
            sessionLogin.logoutUser()
            finish()
        }

        binding.imgReportMain.setOnClickListener {
            val intent = Intent(this, ReportActivity::class.java)
            startActivity(intent)
        }
    }
    private fun getData(): String{
        val conn = connection.connection()
        if (conn != null) {
            try {
                val query = "EXEC USP_B_Dasboard"
                val statement = conn.createStatement()
                val result = statement.executeQuery(query)
                while (result.next()){
                    dPenjualan = result.getString("Penjualan")
                    dMember = result.getInt("Member")
                    dAvailability = result.getInt("Availability")
                    dBooking = result.getInt("Booking")
                }
                return "Berhasil"
            }catch (e: SQLException){
                e.printStackTrace()
                return e.toString()
            }
        }
        return "Gagal terhubung, silahkan cek koneksi internet Anda..."
    }
}