package com.example.apkbooking.ui

import android.app.AlertDialog
import android.app.Dialog
import android.app.ProgressDialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.apkbooking.R
import com.example.apkbooking.adapter.AvailabilityAdapter
import com.example.apkbooking.databinding.ActivityAvailabilityBinding
import com.example.apkbooking.model.Availability
import com.example.apkbooking.model.Member
import com.example.apkbooking.server.Connection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.sql.SQLException
import kotlin.math.PI

class AvailabilityActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAvailabilityBinding

    private lateinit var connection: Connection
    private val availabilityAdapter = AvailabilityAdapter()
    private val mAvailability = mutableListOf<Availability>()
    private lateinit var progressDialog : ProgressDialog

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAvailabilityBinding.inflate(layoutInflater)
        setContentView(binding.root)

        connection = Connection()
        progressDialog = ProgressDialog(this)
        progressDialog.setMessage("Loading...")
        progressDialog.setCancelable(false)
        progressDialog.setCanceledOnTouchOutside(false)

        showListAvailability()

        binding.imgBackAvailability.setOnClickListener {
            finish()
        }

        binding.btnAddAvailability.setOnClickListener {
            formTambah(null)
        }
    }

    private fun showListAvailability(){
        progressDialog.show()
        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) {getListAvailability()}
            when (result) {
                "Berhasil" -> {
                    progressDialog.dismiss()
                    binding.rvListAvailability.layoutManager = LinearLayoutManager(this@AvailabilityActivity)
                    binding.rvListAvailability.setHasFixedSize(true)
                    availabilityAdapter.setData(mAvailability)
                    binding.rvListAvailability.adapter = availabilityAdapter
                    availabilityAdapter.setOnItemClickCallback(object : AvailabilityAdapter.OnItemClickCallback{
                        override fun onItemClicked(data: Availability) {
                            formTambah(data)
                        }
                    })
                    availabilityAdapter.setOnItemRemoveClickCallback(object : AvailabilityAdapter.OnItemRemoveClickCallback{
                        override fun onItemClicked(data: Availability) {
                            lifecycleScope.launch {
                                val result = withContext(Dispatchers.IO) {
                                    deleteListAvailability(data.aId!!)
                                }
                                when (result) {
                                    "Berhasil" -> {
                                        availabilityAdapter.setData(mAvailability)
                                        progressDialog.dismiss()
                                    }
                                    else -> {
                                        progressDialog.dismiss()
                                        Toast.makeText(
                                            this@AvailabilityActivity,
                                            result.replace("java.sql.SQLException: ", ""),
                                            Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        }
                    })

                }
                else -> {
                    progressDialog.dismiss()
                    Toast.makeText(this@AvailabilityActivity, result.replace("java.sql.SQLException: ", ""), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun formTambah(availability: Availability?){
        val dialogAdd = Dialog(this)
        dialogAdd.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialogAdd.setContentView(R.layout.form_availability)
        dialogAdd.setCanceledOnTouchOutside(false)

        val btnBatal = dialogAdd.findViewById<ImageView>(R.id.imgCloseFormAvailability)
        val btnTambah = dialogAdd.findViewById<Button>(R.id.btnAddFormAvailability)
        val etTable = dialogAdd.findViewById<EditText>(R.id.etTableFormAvailability)
        val etType = dialogAdd.findViewById<EditText>(R.id.etTypeFormAvailability)
        val etPrice = dialogAdd.findViewById<EditText>(R.id.etPriceFormAvailability)
        val etStatus = dialogAdd.findViewById<EditText>(R.id.etStatusFormAvailability)

        etStatus.setOnClickListener{
            val dialogStatus = AlertDialog.Builder(this)
            dialogStatus.setTitle("Silahkan pilih status..")
            val arrayStatus = arrayOf("Ready", "Not Ready")
            dialogStatus.setItems(arrayStatus){_, p ->
                when(p){
                    0 -> {
                        etStatus.setText("Ready")
                    }
                    1 -> {
                        etStatus.setText("Not Ready")
                    }
                }
            }
            dialogStatus.show()
        }


        if (availability != null){
            btnTambah.text = "UPDATE"
            etTable.setText(availability.aTable.toString())
            etType.setText(availability.aType)
            etPrice.setText(availability.aPrice.toString())
            etStatus.setText(availability.aStatus)
        }

        btnBatal.setOnClickListener {
            dialogAdd.dismiss()
        }

        btnTambah.setOnClickListener {
            val getTable = etTable.text.toString()
            val getType = etType.text.toString()
            val getPrice = etPrice.text.toString()
            val getStatus = etStatus.text.toString()
            if (getTable.isEmpty() || getType.isEmpty() || getPrice.isEmpty() || getStatus.isEmpty()){
                Toast.makeText(this@AvailabilityActivity, "Semua Wajib Diisi!!", Toast.LENGTH_SHORT).show()
            }else{
                progressDialog.show()
                val result = sendAddAvailability(aId = if (availability != null) availability.aId!! else 0, aTable = getTable, aPrice = getPrice.toInt(), aType = getType, aStatus = getStatus)
                when (result){
                    "Berhasil" -> {
                        availabilityAdapter.setData(mAvailability)
                        dialogAdd.dismiss()
                        progressDialog.dismiss()
                    }
                    else -> {
                        progressDialog.dismiss()
                        Toast.makeText(this@AvailabilityActivity, result.replace("java.sql.SQLException: ", ""), Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        dialogAdd.show()
        dialogAdd.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        dialogAdd.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialogAdd.window?.attributes?.windowAnimations = R.style.DialogAnimation
        dialogAdd.window?.setGravity(Gravity.CENTER)
    }

    private fun deleteListAvailability(aId: Int): String{
        val conn = connection.connection()
        if (conn != null){
            try {
                val query = "DELETE B_Availability WHERE AId = ? " +
                        "Select * From B_Availability Order By AId"
                val statement = conn.prepareStatement(query)
                statement.setInt(1, aId)
                val result = statement.executeQuery()
                mAvailability.clear()
                while (result.next()){
                    val availability = Availability().apply {
                        this.aId = result.getInt("AId")
                        this.aTable = result.getString("ATable")
                        this.aPrice = result.getInt("APrice")
                        this.aType = result.getString("AType")
                    }
                    mAvailability.add(availability)
                }
                return "Berhasil"
            }
            catch (e: SQLException){
                e.printStackTrace()
                return e.toString()
            }
        }
        return "Gagal terhubung, silahkan cek koneksi internet Anda..."
    }

    private fun getListAvailability(): String{
        val conn = connection.connection()
        if (conn != null){
            try {
                val query = "SELECT * FROM B_Availability ORDER BY AId"
                val statement = conn.createStatement()
                val result = statement.executeQuery(query)
                mAvailability.clear()
                while (result.next()){
                    val availability = Availability().apply {
                        this.aId = result.getInt("AId")
                        this.aTable = result.getString("ATable")
                        this.aPrice = result.getInt("APrice")
                        this.aType = result.getString("AType")
                        this.aStatus = result.getString("AStatus")
                    }
                    mAvailability.add(availability)
                }
                return "Berhasil"
            }catch (e: SQLException){
                e.printStackTrace()
                return e.toString()
            }
        }
        return "Gagal terhubung, silahkan cek koneksi internet Anda..."
    }

    private fun sendAddAvailability(aId: Int, aTable: String, aPrice: Int, aType: String, aStatus: String): String{
        val conn = connection.connection()
        if (conn != null){
            try {
                val query = "EXEC USP_B_Availability_Update @AId = ?, @ATable = ?, @APrice = ?, @AType = ?, @AStatus = ?"
                val statement = conn.prepareStatement(query)
                statement.setInt(1, aId)
                statement.setString(2, aTable)
                statement.setInt(3, aPrice)
                statement.setString(4, aType)
                statement.setString(5, aStatus)
                val result = statement.executeQuery()
                mAvailability.clear()
                while (result.next()){
                    val availability = Availability().apply {
                        this.aId = result.getInt("AId")
                        this.aTable = result.getString("ATable")
                        this.aPrice = result.getInt("APrice")
                        this.aType = result.getString("AType")
                        this.aStatus = result.getString("AStatus")
                    }
                    mAvailability.add(availability)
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