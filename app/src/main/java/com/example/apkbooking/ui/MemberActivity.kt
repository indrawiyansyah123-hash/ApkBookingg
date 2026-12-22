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
import com.example.apkbooking.adapter.MemberAdapter
import com.example.apkbooking.databinding.ActivityMemberBinding
import com.example.apkbooking.model.Member
import com.example.apkbooking.server.Connection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.sql.SQLException

class MemberActivity : AppCompatActivity() {

    private lateinit var binding : ActivityMemberBinding

    private val memberAdapter = MemberAdapter()
    private lateinit var connection: Connection
    private val mMember = mutableListOf<Member>()

    private lateinit var progressDialog : ProgressDialog

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMemberBinding.inflate(layoutInflater)
        setContentView(binding.root)

        connection = Connection()

        progressDialog = ProgressDialog(this)
        progressDialog.setMessage("Loading...")
        progressDialog.setCancelable(false)
        progressDialog.setCanceledOnTouchOutside(false)

        showListMember()

        binding.imgBackMember.setOnClickListener {
            finish()
        }

        binding.btnAddMember.setOnClickListener {
            formTambah(null)
        }
    }
    private fun formTambah(member: Member?){
        val dialogAdd = Dialog(this)
        dialogAdd.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialogAdd.setContentView(R.layout.form_member)
        dialogAdd.setCanceledOnTouchOutside(false)

        val btnBatal = dialogAdd.findViewById<ImageView>(R.id.imgCloseFormMember)
        val btnTambah = dialogAdd.findViewById<Button>(R.id.btnAddFormMember)
        val etName = dialogAdd.findViewById<EditText>(R.id.etNameFormMember)
        val etAlamat = dialogAdd.findViewById<EditText>(R.id.etAlamatFormMember)
        val etGender = dialogAdd.findViewById<EditText>(R.id.etGenderFormMember)
        val etPhone = dialogAdd.findViewById<EditText>(R.id.etPhoneFormMember)
        val etEmail = dialogAdd.findViewById<EditText>(R.id.etEmailFormMember)

        if (member != null){
            btnTambah.text = "UPDATE"
            etName.setText(member.mName)
            etAlamat.setText(member.mAlamat)
            etGender.setText(member.mGender)
            etPhone.setText(member.mPhone)
            etEmail.setText(member.mEmail)
        }

        etGender.setOnClickListener{
            val dialogGender = AlertDialog.Builder(this)
            dialogGender.setTitle("Silahkan pilih kelamin..")
            val arrayGender = arrayOf("Laki-Laki", "Perempuan")
            dialogGender.setItems(arrayGender){_, p ->
                when(p){
                    0 -> {
                        etGender.setText("Laki-Laki")
                    }
                    1 -> {
                        etGender.setText("Perempuan")
                    }
                }
            }
            dialogGender.show()
        }

        btnTambah.setOnClickListener {
            val getName = etName.text.toString()
            val getAlamat = etAlamat.text.toString()
            val getGender = etGender.text.toString()
            val getPhone = etPhone.text.toString()
            val getEmail = etEmail.text.toString()

            if (getName.isEmpty() || getAlamat.isEmpty() || getGender.isEmpty() || getPhone.isEmpty() || getEmail.isEmpty()){
                Toast.makeText(this@MemberActivity, "Semua Wajib Diisi!!", Toast.LENGTH_SHORT).show()
            }else{
                progressDialog.show()
                lifecycleScope.launch {
                    val result = withContext(Dispatchers.IO){
                        sendAddMember(mId = if (member != null) member.mId!! else 0, name = getName, alamat = getAlamat, gender = getGender, phone = getPhone, email = getEmail, password = "")
                    }
                    when (result){
                        "Berhasil" -> {
                            memberAdapter.setData(mMember)
                            dialogAdd.dismiss()
                            progressDialog.dismiss()
                        }
                        else -> {
                            progressDialog.dismiss()
                            Toast.makeText(this@MemberActivity, result.replace("java.sql.SQLException: ", ""), Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }

        btnBatal.setOnClickListener {
            dialogAdd.dismiss()
        }

        dialogAdd.show()
        dialogAdd.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        dialogAdd.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialogAdd.window?.attributes?.windowAnimations = R.style.DialogAnimation
        dialogAdd.window?.setGravity(Gravity.CENTER)
    }

    private fun showListMember(){
        progressDialog.show()
        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO){
                getListMember()
            }
            when (result) {
                "Berhasil" -> {
                    progressDialog.dismiss()
                    binding.rvListMember.layoutManager = LinearLayoutManager(this@MemberActivity)
                    binding.rvListMember.setHasFixedSize(true)
                    memberAdapter.setData(mMember)
                    binding.rvListMember.adapter = memberAdapter
                    memberAdapter.setOnItemClickCallback(object : MemberAdapter.OnItemClickCallback{
                        override fun onItemClicked(data: Member) {
                            formTambah(data)
                        }
                    })
                    memberAdapter.setOnItemRemoveClickCallback(object : MemberAdapter.OnItemRemoveClickCallback{
                        override fun onItemClicked(data: Member) {
                            lifecycleScope.launch {
                                val result = withContext(Dispatchers.IO){
                                    deleteListMember(data.mId!!)
                                }
                                when(result){
                                    "Berhasil" -> {
                                        memberAdapter.setData(mMember)
                                        progressDialog.dismiss()
                                    }
                                    else -> {
                                        progressDialog.dismiss()
                                        Toast.makeText(this@MemberActivity, result.replace("java.sql.SQLException: ", ""), Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        }
                    })
                }

                else -> {
                    progressDialog.dismiss()
                    Toast.makeText(this@MemberActivity, result.replace("java.sql.SQLException: ", ""), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun getListMember(): String{
        val conn = connection.connection()
        if (conn != null){
            try {
                val query = "SELECT * FROM B_Member ORDER BY MId"
                val statement = conn.createStatement()
                val result = statement.executeQuery(query)
                mMember.clear()
                while (result.next()){
                    val member = Member().apply {
                        mId = result.getInt("MId")
                        mName = result.getString("MName")
                        mAlamat = result.getString("MAlamat")
                        mGender = result.getString("MGender")
                        mPhone = result.getString("MPhone")
                        mEmail = result.getString("MEmail")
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

    private fun deleteListMember(mId: Int): String{
        val conn = connection.connection()
        if (conn != null){
            try {
                val query = "DELETE B_Member WHERE MId = ? " +
                        "Select * From B_Member Order By MId"
                val statement = conn.prepareStatement(query)
                statement.setInt(1, mId)
                val result = statement.executeQuery()
                mMember.clear()
                while (result.next()){
                    val member = Member().apply {
                        this.mId = result.getInt("MId")
                        mName = result.getString("MName")
                        mAlamat = result.getString("MAlamat")
                        mGender = result.getString("MGender")
                        mPhone = result.getString("MPhone")
                        mEmail = result.getString("MEmail")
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

    private fun sendAddMember(mId: Int,name: String, alamat: String, gender: String, phone: String, email: String, password: String): String{
        val conn = connection.connection()
        if (conn != null){
            try {
                val query = "EXEC USP_B_Member_Update @MId = ?, @MName = ?, @MAlamat = ?, @MGender = ?, @MPhone = ?, @MEmail = ?, @MPassword = ? " +
                        "SELECT * FROM B_Member ORDER BY MId"
                val statement = conn.prepareStatement(query)
                statement.setInt(1, mId)
                statement.setString(2, name)
                statement.setString(3, alamat)
                statement.setString(4, gender)
                statement.setString(5, phone)
                statement.setString(6, email)
                statement.setString(7, password)
                val result = statement.executeQuery()
                mMember.clear()
                while (result.next()){
                    val member = Member().apply {
                        this.mId = result.getInt("MId")
                        mName = result.getString("MName")
                        mAlamat = result.getString("MAlamat")
                        mGender = result.getString("MGender")
                        mPhone = result.getString("MPhone")
                        mEmail = result.getString("MEmail")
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
}