package com.example.apkbooking.ui

import android.app.DatePickerDialog
import android.app.Dialog
import android.app.ProgressDialog
import android.app.TimePickerDialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.apkbooking.R
import com.example.apkbooking.adapter.BookingAdapter
import com.example.apkbooking.adapter.FormListAdapter
import com.example.apkbooking.databinding.ActivityBookingBinding
import com.example.apkbooking.model.Availability
import com.example.apkbooking.model.Booking
import com.example.apkbooking.model.Member
import com.example.apkbooking.server.Connection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.sql.SQLException
import java.util.Calendar

class BookingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBookingBinding

    private lateinit var connection: Connection
    private val bookingAdapter = BookingAdapter()
    private val formListAdapter = FormListAdapter()
    private val mBooking = mutableListOf<Booking>()
    private val mAvailability = mutableListOf<Availability>()
    private val mMember = mutableListOf<Member>()
    private lateinit var progressDialog: ProgressDialog

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBookingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        connection = Connection()
        progressDialog = ProgressDialog(this)
        progressDialog.setMessage("Loading..")
        progressDialog.setCancelable(false)
        progressDialog.setCanceledOnTouchOutside(false)

        showListBooking()

        binding.imgBackBooking.setOnClickListener {
            finish()
        }

        binding.btnAddBooking.setOnClickListener {
            formTambah(null)
        }
    }

    private fun showListBooking(){
        progressDialog.show()
        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) { getListBooking() }
            when (result) {
                "Berhasil" -> {
                    progressDialog.dismiss()

                    binding.rvListBooking.layoutManager = LinearLayoutManager(this@BookingActivity)
                    binding.rvListBooking.setHasFixedSize(true)
                    bookingAdapter.setData(mBooking, false)
                    binding.rvListBooking.adapter = bookingAdapter
                    bookingAdapter.setOnItemClickCallback(object : BookingAdapter.OnItemClickCallback {
                        override fun onItemClicked(data: Booking) {
                            formTambah(data)
                        }
                    })

                    bookingAdapter.setOnItemRemoveClickCallback(object : BookingAdapter.OnItemRemoveClickCallback {
                        override fun onItemClicked(data: Booking) {
                            lifecycleScope.launch {
                                val result = withContext(Dispatchers.IO) {
                                    deleteListBooking(data.bId!!)
                                }
                                when (result) {
                                    "Berhasil" -> {
                                        bookingAdapter.setData(mBooking, false)
                                        progressDialog.dismiss()
                                    }

                                    else -> {
                                        progressDialog.dismiss()
                                        Toast.makeText(
                                            this@BookingActivity,
                                            result.replace("java.sql.SQLException: ", ""),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            }
                        }
                    })
                }

                else -> {
                    progressDialog.dismiss()
                    Toast.makeText(
                        this@BookingActivity,
                        result.replace("java.sql.SQLException: ", ""),
                        Toast.LENGTH_SHORT
                    ).show()
                }

            }
        }

    }

    private fun deleteListBooking(bId: Int): String {
        val conn = connection.connection()
        if (conn != null) {
            try {
                val query = "DELETE B_Booking WHERE BId = ? " +
                        "SELECT B.*, M.MId, M.MName, A.AId, A.ATable FROM B_Booking B\n" +
                        "JOIN B_Member M ON B.MId = M.MId\n" +
                        "JOIN B_Availability A ON B.AId = A.AId\n" +
                        "ORDER BY BId"
                val statement = conn.prepareStatement(query)
                statement.setInt(1, bId)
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
                return "Berhasil"
            } catch (e: SQLException) {
                e.printStackTrace()
                return e.toString()
            }
        }
        return "Gagal terhubung, silahkan cek koneksi internet Anda..."
    }

    private fun formTambah(booking: Booking?) {
        val dialogAdd = Dialog(this)
        dialogAdd.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialogAdd.setContentView(R.layout.form_booking)
        dialogAdd.setCanceledOnTouchOutside(false)

        val btnBatal = dialogAdd.findViewById<ImageView>(R.id.imgCloseFormBooking)
        val btnTambah = dialogAdd.findViewById<Button>(R.id.btnAddFormBooking)
        val etTable = dialogAdd.findViewById<EditText>(R.id.etAvailabilityFormBooking)
        val etMember = dialogAdd.findViewById<EditText>(R.id.etMemberFormBooking)
        val etDate = dialogAdd.findViewById<EditText>(R.id.etDateFormBooking)
        val etTime = dialogAdd.findViewById<EditText>(R.id.etTimeFormBooking)
        val etPrice = dialogAdd.findViewById<EditText>(R.id.etPriceFormBooking)
        val etDuration = dialogAdd.findViewById<EditText>(R.id.etDurationFormBooking)
        val etTotalPembayaran = dialogAdd.findViewById<EditText>(R.id.etTotalPembayaranFormBooking)
        val tvTitle = dialogAdd.findViewById<TextView>(R.id.tvTitleFormBooking)

        val llBtnBottom = dialogAdd.findViewById<LinearLayout>(R.id.llBtnBottomFormBooking)
        val llBtnBottom2 = dialogAdd.findViewById<LinearLayout>(R.id.llBtnBottom2FormBooking)

        val btnApprove = dialogAdd.findViewById<Button>(R.id.btnApproveFormBooking)
        val btnCheckIn = dialogAdd.findViewById<Button>(R.id.btnCheckInFormBooking)
        val btnCheckOut = dialogAdd.findViewById<Button>(R.id.btnCheckOutFormBooking)
        val btnCancel = dialogAdd.findViewById<Button>(R.id.btnCancelFormBooking)

        val textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val price = etPrice.text.toString().toIntOrNull() ?: 0
                val duration = etDuration.text.toString().toIntOrNull() ?: 0
                val resultChange = price * duration
                etTotalPembayaran.setText(resultChange.toString())
            }

            override fun afterTextChanged(s: Editable?) {}
        }
        etPrice.addTextChangedListener(textWatcher)
        etDuration.addTextChangedListener(textWatcher)

        var selectTable = 0
        var selectMember = 0

        etTable.setOnClickListener {
            val dialogList = Dialog(this)
            dialogList.requestWindowFeature(Window.FEATURE_NO_TITLE)
            dialogList.setContentView(R.layout.form_list)

            val btnCloseList = dialogList.findViewById<ImageView>(R.id.imgCloseFormList)
            val rvList = dialogList.findViewById<RecyclerView>(R.id.rvFormList)

            btnCloseList.setOnClickListener {
                dialogList.dismiss()
            }

            rvList.layoutManager = LinearLayoutManager(this)
            rvList.setHasFixedSize(false)

            formListAdapter.setDataAvailability(mAvailability)
            rvList.adapter = formListAdapter
            formListAdapter.setOnItemAvailabilityClickCallback(object : FormListAdapter.OnItemAvailabilityClickCallback{
                override fun onItemClicked(availability: Availability) {
                    selectTable = availability.aId!!
                    etTable.setText(availability.aTable!!)
                    etPrice.setText(availability.aPrice!!.toString())
                    dialogList.dismiss()
                }
            })

            dialogList.show()
            dialogList.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            dialogList.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            dialogList.window?.attributes?.windowAnimations = R.style.DialogAnimation
            dialogList.window?.setGravity(Gravity.CENTER)
        }

        etMember.setOnClickListener {
            val dialogList = Dialog(this)
            dialogList.requestWindowFeature(Window.FEATURE_NO_TITLE)
            dialogList.setContentView(R.layout.form_list)

            val btnCloseList = dialogList.findViewById<ImageView>(R.id.imgCloseFormList)
            val rvList = dialogList.findViewById<RecyclerView>(R.id.rvFormList)

            btnCloseList.setOnClickListener {
                dialogList.dismiss()
            }

            rvList.layoutManager = LinearLayoutManager(this)
            rvList.setHasFixedSize(false)

            formListAdapter.setDataMember(mMember)
            rvList.adapter = formListAdapter
            formListAdapter.setOnItemMemberClickCallback(object :
                FormListAdapter.OnItemMemberClickCallback {
                override fun onItemClicked(member: Member) {
                    selectMember = member.mId!!
                    etMember.setText(member.mName!!)
                    dialogList.dismiss()
                }
            })

            dialogList.show()
            dialogList.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            dialogList.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            dialogList.window?.attributes?.windowAnimations = R.style.DialogAnimation
            dialogList.window?.setGravity(Gravity.CENTER)
        }

        if (booking != null){
            tvTitle.text = "Booking"
            etTable.setText(booking.aTable.toString())
            etTable.isFocusableInTouchMode = false
            etMember.setText(booking.mName.toString())
            etMember.isFocusableInTouchMode = false
            etDate.setText(booking.bTimeBooking!!.split(" ")[0])
            etTime.setText(booking.bTimeBooking!!.split(" ")[1])
            etPrice.setText(booking.bPrice.toString())
            etPrice.isFocusableInTouchMode = false
            etDuration.setText(booking.bDuration.toString())
            etDuration.isFocusableInTouchMode = false
            btnTambah.visibility = View.GONE

            etTotalPembayaran.setText((booking.bPrice!! * booking.bDuration!!).toString())

            llBtnBottom.visibility = View.VISIBLE
            llBtnBottom2.visibility = View.VISIBLE

            if (booking.bStatus == "Approve"){
                btnApprove.visibility = View.GONE
                btnCheckIn.visibility = View.VISIBLE
            } else if (booking.bStatus == "CheckIn"){
                llBtnBottom.visibility = View.GONE
            } else if (booking.bStatus == "CheckOut" || booking.bStatus == "Cancel"){
                llBtnBottom2.visibility = View.GONE
                llBtnBottom.visibility = View.GONE
            }

            btnApprove.setOnClickListener {

                progressDialog.show()

                val bId = if (booking != null) booking.bId!! else 0
                val mId = booking.mId!!
                val aId = booking.aId!!
                val bTimeBooking = etTime.text.toString()
                val bDate = etDate.text.toString()
                val bPrice = etPrice.text.toString().toInt()
                val bDuration = etDuration.text.toString().toInt()
                val bStatus = "Approve"

                lifecycleScope.launch {
                    val result = withContext(Dispatchers.IO) {
                        sendAddBooking(bId, mId, aId, bDate + " " + bTimeBooking, bPrice, bDuration, bStatus)
                    }
                    when (result) {
                        "Berhasil" -> {
                            bookingAdapter.setData(mBooking, false)
                            progressDialog.dismiss()
                            dialogAdd.dismiss()
                        }
                        else -> {
                            progressDialog.dismiss()
                            Toast.makeText(
                                this@BookingActivity,
                                result.replace("java.sql.SQLException: ", ""),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            }

            btnCheckIn.setOnClickListener {
                progressDialog.show()

                val bId = if (booking != null) booking.bId!! else 0
                val mId = booking.mId!!
                val aId = booking.aId!!
                val bTimeBooking = etTime.text.toString()
                val bDate = etDate.text.toString()
                val bPrice = etPrice.text.toString().toInt()
                val bDuration = etDuration.text.toString().toInt()
                val bStatus = "CheckIn"

                lifecycleScope.launch {
                    val result = withContext(Dispatchers.IO) {
                        sendAddBooking(bId, mId, aId, bDate + " " + bTimeBooking, bPrice, bDuration, bStatus)
                    }
                    when (result) {
                        "Berhasil" -> {
                            bookingAdapter.setData(mBooking, false)
                            progressDialog.dismiss()
                            dialogAdd.dismiss()
                        }
                        else -> {
                            progressDialog.dismiss()
                            Toast.makeText(
                                this@BookingActivity,
                                result.replace("java.sql.SQLException: ", ""),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            }

            btnCheckOut.setOnClickListener {
                progressDialog.show()

                val bId = if (booking != null) booking.bId!! else 0
                val mId = booking.mId!!
                val aId = booking.aId!!
                val bTimeBooking = etTime.text.toString()
                val bDate = etDate.text.toString()
                val bPrice = etPrice.text.toString().toInt()
                val bDuration = etDuration.text.toString().toInt()
                val bStatus = "CheckOut"

                lifecycleScope.launch {
                    val result = withContext(Dispatchers.IO) {
                        sendAddBooking(bId, mId, aId, bDate + " " + bTimeBooking, bPrice, bDuration, bStatus)
                    }
                    when (result) {
                        "Berhasil" -> {
                            bookingAdapter.setData(mBooking, false)
                            progressDialog.dismiss()
                            dialogAdd.dismiss()
                        }
                        else -> {
                            progressDialog.dismiss()
                            Toast.makeText(
                                this@BookingActivity,
                                result.replace("java.sql.SQLException: ", ""),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            }

            btnCancel.setOnClickListener {
                progressDialog.show()
                val bId = if (booking != null) booking.bId!! else 0
                val mId = booking.mId!!
                val aId = booking.aId!!
                val bTimeBooking = etTime.text.toString()
                val bDate = etDate.text.toString()
                val bPrice = etPrice.text.toString().toInt()
                val bDuration = etDuration.text.toString().toInt()
                val bStatus = "Cancel"

                lifecycleScope.launch {
                    val result = withContext(Dispatchers.IO) {
                        sendAddBooking(bId, mId, aId, bDate + " " + bTimeBooking, bPrice, bDuration, bStatus)
                    }
                    when (result) {
                        "Berhasil" -> {
                            bookingAdapter.setData(mBooking, false)
                            progressDialog.dismiss()
                            dialogAdd.dismiss()
                        }
                        else -> {
                            progressDialog.dismiss()
                            Toast.makeText(
                                this@BookingActivity,
                                result.replace("java.sql.SQLException: ", ""),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            }
        }else{
            etDate.setOnClickListener {
                showDatePicker { selectedDate ->
                    etDate.setText(selectedDate)
                }
            }

            etTime.setOnClickListener {
                showTimePicker { selectedTime ->
                    etTime.setText(selectedTime)
                }
            }
        }

        btnBatal.setOnClickListener {
            dialogAdd.dismiss()
        }

        btnTambah.setOnClickListener {
            val bId = if (booking != null) booking.bId!! else 0
            val mId = selectMember
            val aId = selectTable
            val bTimeBooking = etTime.text.toString()
            val bDate = etDate.text.toString()
            val bPrice = etPrice.text.toString().toInt()
            val bDuration = etDuration.text.toString().toInt()
            val bStatus = "Menunggu Pembayaran"

            if (selectTable == 0 || selectMember == 0 || bDate.isEmpty() || bTimeBooking.isEmpty() || bPrice == 0 || bDuration == 0){
                Toast.makeText(this, "Data tidak boleh kosong", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }else{
                progressDialog.show()
                lifecycleScope.launch {
                    val result = withContext(Dispatchers.IO) {
                        sendAddBooking(bId, mId, aId, bDate + " " + bTimeBooking, bPrice, bDuration, bStatus)
                    }
                    when (result) {
                        "Berhasil" -> {
                            bookingAdapter.setData(mBooking, false)
                            progressDialog.dismiss()
                            dialogAdd.dismiss()
                        }
                        else -> {
                            progressDialog.dismiss()
                            Toast.makeText(
                                this@BookingActivity,
                                result.replace("java.sql.SQLException: ", ""),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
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

    private fun getListBooking(): String {
        val conn = connection.connection()
        if (conn != null) {
            try {
                val query = "DECLARE @BId INT, @BStatus VARCHAR(50), @BCreateBooking DATETIME\n" +
                        "DECLARE GCursor CURSOR LOCAL FOR SELECT DISTINCT BId, BStatus, BCreateBooking FROM B_Booking                                    \n" +
                        "OPEN GCursor                                    \n" +
                        "FETCH FROM GCursor INTO @BId, @BStatus, @BCreateBooking                                    \n" +
                        "WHILE @@FETCH_STATUS = 0 BEGIN   \n" +
                        "  DECLARE @Selisih INT\n" +
                        "  SET @Selisih = DATEDIFF(minute, @BCreateBooking, GETDATE())\n" +
                        "\n" +
                        "  IF (@BStatus = 'Menunggu Pembayaran' AND @Selisih >= 15) BEGIN\n" +
                        "\tUPDATE B_Booking SET BStatus = 'Cancel' WHERE BId = @BId\n" +
                        "  END\n" +
                        "  \n" +
                        "  FETCH FROM GCursor INTO @BId, @BStatus, @BCreateBooking                 \n" +
                        "END                                    \n" +
                        "DEALLOCATE GCursor " +
                        " " +
                    "SELECT B.*, M.MId, M.MName, A.AId, A.ATable FROM B_Booking B\n" +
                        "JOIN B_Member M ON B.MId = M.MId\n" +
                        "JOIN B_Availability A ON B.AId = A.AId\n" +
                        "WHERE BStatus NOT IN ('Cancel', 'CheckOut')\n"
                        "ORDER BY BId"
                val statement = conn.createStatement()
                val result = statement.executeQuery(query)
                while (result.next()){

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

                val query2 = "SELECT * FROM B_Availability WHERE AStatus = 'Ready'\n" +
                        "ORDER BY AId"
                val statement2 = conn.createStatement()
                val result2 = statement2.executeQuery(query2)
                mAvailability.clear()
                while (result2.next()){
                    val availability = Availability().apply {
                        this.aId = result2.getInt("AId")
                        this.aTable = result2.getString("ATable")
                        this.aPrice = result2.getInt("APrice")
                        this.aType = result2.getString("AType")
                        this.aStatus = result2.getString("AStatus")
                    }
                    mAvailability.add(availability)
                }

                val query3 = "SELECT * FROM B_Member ORDER BY MId"
                val statement3 = conn.createStatement()
                val result3 = statement3.executeQuery(query3)
                mMember.clear()
                while (result3.next()){
                    val member = Member().apply {
                        mId = result3.getInt("MId")
                        mName = result3.getString("MName")
                        mAlamat = result3.getString("MAlamat")
                        mGender = result3.getString("MGender")
                        mPhone = result3.getString("MPhone")
                        mEmail = result3.getString("MEmail")
                    }
                    mMember.add(member)
                }
                return "Berhasil"
            }catch (e: SQLException){
                e.printStackTrace()
                return e.toString()
            }
        }
        return "Gagal terhubung, silahkan cek koneksi internet Anda..."
    }

    private fun sendAddBooking(bId: Int, mId: Int, aId: Int, bTimeBooking: String, bPrice: Int, bDuration: Int, bStatus: String): String{
        val conn = connection.connection()
        if (conn != null){
            try {
                val query = "EXEC USP_B_Booking_Update @BId = ?, @MId = ?, @AId = ?, @BTimeBooking = ?, @BPrice = ?, @BDuration = ?, @BStatus = ?\n" +
                        "SELECT B.*, M.MId, M.MName, A.AId, A.ATable FROM B_Booking B\n" +
                        "JOIN B_Member M ON B.MId = M.MId\n" +
                        "JOIN B_Availability A ON B.AId = A.AId\n" +
                        "ORDER BY BId"
                val statement = conn.prepareStatement(query)
                statement.setInt(1, bId)
                statement.setInt(2, mId)
                statement.setInt(3, aId)
                statement.setString(4, bTimeBooking)
                statement.setInt(5, bPrice)
                statement.setInt(6, bDuration)
                statement.setString(7, bStatus)
                val result = statement.executeQuery()
                mBooking.clear()
                while (result.next()){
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
                return "Berhasil"
            }catch (e: SQLException){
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

    private fun showTimePicker(onTimeSelected: (String) -> Unit) {

        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)

        val timePicker = TimePickerDialog(this, { _, h, m ->
            val selected = String.format("%02d:%02d", h, m)
            onTimeSelected(selected)
        }, hour, minute, true)

        timePicker.show()
    }
}