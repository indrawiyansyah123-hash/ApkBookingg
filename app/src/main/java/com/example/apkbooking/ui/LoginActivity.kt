package com.example.apkbooking.ui

import android.app.Activity
import android.app.AlertDialog
import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.apkbooking.R
import com.example.apkbooking.databinding.ActivityLoginBinding
import com.example.apkbooking.server.Connection
import com.example.apkbooking.tools.SessionLogin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.sql.SQLException
import java.util.Base64
import kotlin.toString

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    private lateinit var sessionLogin: SessionLogin
    private lateinit var connection: Connection

    private var mResult = 0
    private var mId = 0
    private var mName = ""

    private var uId = 0
    private var uName = ""
    private var uFullName = ""
    private var uGender = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionLogin = SessionLogin(this)
        connection = Connection()

        if (sessionLogin.isLoggedIn()){
            intentClass(MainActivity())
        }

        if (sessionLogin.isLoggedInMember()){
            intentClass(MemberHomeActivity())
        }

        if (false){
            binding.cvLoginMember.visibility = View.VISIBLE
            binding.cvRegistrasi.visibility = View.GONE
            binding.cvLogin.visibility = View.GONE
        }else{
            binding.cvLoginMember.visibility = View.GONE
            binding.cvRegistrasi.visibility = View.GONE
            binding.cvLogin.visibility = View.VISIBLE
        }

        binding.tvLogin.setOnClickListener {
            binding.etUsernameLogin.setText("")
            binding.etPassLogin.setText("")
            binding.cvLogin.visibility = View.VISIBLE
            binding.cvRegistrasi.visibility = View.GONE
        }

        binding.tvRegistrasi.setOnClickListener {
            binding.etNamaLengkapRegistrasi.setText("")
            binding.etUsernameRegistrasi.setText("")
            binding.etKelaminRegistrasi.setText("")
            binding.etNomorHpRegistrasi.setText("")
            binding.etEmailRegistrasi.setText("")
            binding.etPassRegistrasi.setText("")
            binding.cvLogin.visibility = View.GONE
            binding.cvRegistrasi.visibility = View.VISIBLE
        }

        val progressBar = ProgressDialog(this)
        progressBar.setMessage("Loading..")
        progressBar.setCancelable(false)
        progressBar.setCanceledOnTouchOutside(false)

        var getPhoneMember = ""

        binding.etKelaminRegistrasi.setOnClickListener{
            val dialogGender = AlertDialog.Builder(this)
            dialogGender.setTitle("Silahkan pilih kelamin anda..")
            val arrayGender = arrayOf("Laki-Laki", "Perempuan")
            dialogGender.setItems(arrayGender){_, p ->
                when(p){
                    0 -> {
                        binding.etKelaminRegistrasi.setText("Laki-Laki")
                    }
                    1 -> {
                        binding.etKelaminRegistrasi.setText("Perempuan")
                    }
                }
            }
            dialogGender.show()
        }

        binding.tvLogin.setOnClickListener {
            binding.etUsernameLogin.setText("")
            binding.etPassLogin.setText("")
            binding.lottieLogin.visibility = View.VISIBLE
            binding.cvLogin.visibility = View.VISIBLE
            binding.cvRegistrasi.visibility = View.GONE
        }

        binding.tvRegistrasi.setOnClickListener {
            binding.etNamaLengkapRegistrasi.setText("")
            binding.etUsernameRegistrasi.setText("")
            binding.etKelaminRegistrasi.setText("")
            binding.etNomorHpRegistrasi.setText("")
            binding.etEmailRegistrasi.setText("")
            binding.etPassRegistrasi.setText("")
            binding.lottieLogin.visibility = View.GONE
            binding.cvLogin.visibility = View.GONE
            binding.cvRegistrasi.visibility = View.VISIBLE
        }

        binding.btnCheckMember.setOnClickListener {
            progressBar.show()
            getPhoneMember = binding.etPhoneLoginMember.text.toString()
            if (getPhoneMember.isEmpty()){
                binding.tvErrorLoginMember.visibility = View.VISIBLE
                binding.tvErrorLoginMember.text = "Nomor HP tidak boleh kosong!!"
            }else{
                binding.tvErrorLoginMember.visibility = View.GONE
                lifecycleScope.launch {
                    progressBar.show()
                    val resultSql = withContext(Dispatchers.IO) {
                        loginMember(getPhoneMember, "", "CheckMember")
                    }
                    when(resultSql){
                        "Berhasil" -> {
                            when(mResult){
                                1 -> {
                                    progressBar.dismiss()
                                    binding.tvErrorLoginMember.visibility = View.VISIBLE
                                    binding.tvErrorLoginMember.text = "Nomor Hp Belum terdaftar..."
                                }
                                2 -> {
                                    progressBar.dismiss()

                                    binding.btnCheckMember.visibility = View.GONE
                                    binding.btnLoginMember.visibility = View.VISIBLE

                                    binding.tvTextRegistrasiMember.visibility = View.GONE
                                    binding.tvRegistrasiMember.visibility = View.GONE

                                    binding.llPaswordLoginMember.visibility = View.VISIBLE
                                    binding.llPhoneLogin.visibility = View.GONE

                                    binding.tvTextLoginMember.text = "CREATE PASSWORD"

                                    binding.tvErrorLoginMember.visibility = View.VISIBLE
                                    binding.tvErrorLoginMember.text = "Silahkan buat password terlebih dahulu.."
                                }
                                3 -> {
                                    progressBar.dismiss()

                                    binding.btnCheckMember.visibility = View.GONE
                                    binding.btnLoginMember.visibility = View.VISIBLE

                                    binding.tvTextRegistrasiMember.visibility = View.GONE
                                    binding.tvRegistrasiMember.visibility = View.GONE

                                    binding.llPaswordLoginMember.visibility = View.VISIBLE
                                    binding.llPhoneLogin.visibility = View.GONE

                                    binding.tvTextLoginMember.text = "PASSWORD MEMBER"

                                    binding.tvErrorLoginMember.visibility = View.VISIBLE
                                    binding.tvErrorLoginMember.text = "Silahkan Masukan Password..."
                                }
                            }
                        }
                        else -> {
                            progressBar.dismiss()
                            binding.tvErrorLoginMember.visibility = View.VISIBLE
                            binding.tvErrorLoginMember.text = resultSql.replace("java.sql.SQLException: ", "")
                        }
                    }
                }
            }
        }

        binding.btnLoginMember.setOnClickListener {
            progressBar.show()
            getPhoneMember = binding.etPhoneLoginMember.text.toString()
            val getPassword = binding.etPassLoginMember.text.toString()

            if (getPassword.isEmpty()){
                binding.tvErrorLoginMember.visibility = View.VISIBLE
                binding.tvErrorLoginMember.text = "Password tidak boleh kosong!!"
            }else{
                binding.tvErrorLoginMember.visibility = View.GONE
                lifecycleScope.launch {
                    progressBar.show()
                    val resultSql = withContext(Dispatchers.IO) {
                        loginMember(getPhoneMember, getPassword, "Login")
                    }
                    when(resultSql){
                        "Berhasil" -> {
                            progressBar.dismiss()
                            binding.tvErrorLoginMember.visibility = View.GONE
                            sessionLogin.createLoginSessionMember(mId, mName)
                            intentClass(MemberHomeActivity())
                            finish()
                        }
                        else -> {
                            progressBar.dismiss()
                            binding.tvErrorLoginMember.visibility = View.VISIBLE
                            binding.tvErrorLoginMember.text = resultSql.replace("java.sql.SQLException: ", "")
                        }
                    }
                }
            }
        }

        binding.btnRegistrasi.setOnClickListener {
            progressBar.show()
            val etNamaLengkap = binding.etNamaLengkapRegistrasi.text
            val etUsername = binding.etUsernameRegistrasi.text
            val etKelamin = binding.etKelaminRegistrasi.text
            val etNoHp = binding.etNomorHpRegistrasi.text
            val etEmail = binding.etEmailRegistrasi.text
            val etPassword = binding.etPassRegistrasi.text
            if (etNamaLengkap.isEmpty() || etUsername.isEmpty() || etKelamin.isEmpty() || etNoHp.isEmpty() || etEmail.isEmpty() || etPassword.isEmpty()){
                binding.tvErrorRegistrasi.visibility = View.VISIBLE
                binding.tvErrorRegistrasi.text = "Semua data wajib dilengkapi!!"
                progressBar.dismiss()
            }else{
                binding.tvErrorRegistrasi.visibility = View.GONE
                lifecycleScope.launch {
                    val resultSql = withContext(Dispatchers.IO){
                        registrasiUser(etNamaLengkap.toString(), etUsername.toString(), etKelamin.toString(), etNoHp.toString(), etEmail.toString(), etPassword.toString())
                    }
                    when (resultSql){
                        "Berhasil" -> {
                            progressBar.dismiss()
                            binding.etNamaLengkapRegistrasi.setText("")
                            binding.etUsernameRegistrasi.setText("")
                            binding.etKelaminRegistrasi.setText("")
                            binding.etNomorHpRegistrasi.setText("")
                            binding.etEmailRegistrasi.setText("")
                            binding.etPassRegistrasi.setText("")

                            binding.cvLogin.visibility = View.VISIBLE
                            binding.cvRegistrasi.visibility = View.GONE
                        }
                        else -> {
                            progressBar.dismiss()
                            binding.tvErrorRegistrasi.visibility = View.VISIBLE
                            binding.tvErrorRegistrasi.text = resultSql.replace("java.sql.SQLException: ", "")
                        }
                    }
                }
            }
        }

        binding.btnLogin.setOnClickListener {
            if (binding.etUsernameLogin.text.toString().isEmpty() || binding.etPassLogin.text.toString().isEmpty()){
                binding.tvErrorLogin.visibility = View.VISIBLE
                binding.tvErrorLogin.text = "Semua wajib diisi!!"
            }else{
                binding.tvErrorLogin.visibility = View.GONE
                lifecycleScope.launch {
                    progressBar.show()
                    val resultSql = withContext(Dispatchers.IO){
                        checkLogin(binding.etUsernameLogin.text.toString(), binding.etPassLogin.text.toString())
                    }
                    when (resultSql){
                        "Berhasil" -> {
                            progressBar.dismiss()
                            binding.tvErrorLogin.visibility = View.GONE
                            sessionLogin.createLoginSession(uId, uName, uFullName, uGender)
                            intentClass(MainActivity())
                            finish()
                        }
                        else -> {
                            progressBar.dismiss()
                            binding.tvErrorLogin.visibility = View.VISIBLE
                            binding.tvErrorLogin.text = resultSql.replace("java.sql.SQLException: ", "")
                        }
                    }
                }
            }
        }
    }

    private fun loginMember(mPhone: String, mPassword: String, action: String): String{
        val connect = connection.connection()
        if (connect != null){
            return try {
                val query = "EXEC USP_B_Member_Login @MPhone = ?, @MPassword = ?, @Action = ?"
                val preparedStatement = connect.prepareStatement(query)
                preparedStatement.setString(1, mPhone)
                preparedStatement.setString(2, encryptPassword(mPassword))
                preparedStatement.setString(3, action)
                val resultSet = preparedStatement.executeQuery()
                while (resultSet.next()){
                    mResult = resultSet.getInt("Result")
                    mId = resultSet.getInt("MId")
                    mName = resultSet.getString("MName")
                }
                "Berhasil"
            }catch (e: SQLException){
                e.toString()
            }
        }
        return "Gagal terhubung, silahkan cek koneksi internet Anda..."
    }

    private fun checkLogin(userName: String, password: String): String{
        val connect = connection.connection()
        if (connect != null){
            return try {
                val query = "EXEC USP_S_User_Login @UserName = ?, @Password = ?"
                val preparedStatement = connect.prepareStatement(query)
                preparedStatement.setString(1, userName)
                preparedStatement.setString(2, encryptPassword(password))
                val resultSet = preparedStatement.executeQuery()
                while (resultSet.next()){
                    uId = resultSet.getInt("UId")
                    uName = resultSet.getString("UName")
                    uFullName = resultSet.getString("UFullName")
                    uGender = resultSet.getString("UGender")
                }
                "Berhasil"
            }catch (e: SQLException){
                e.toString()
            }
        }
        return "Gagal terhubung, silahkan cek koneksi internet Anda..."
    }

    private fun registrasiUser(fullName: String, userName: String, kelamin: String, noHp: String, email:String, password: String): String{
        val connect = connection.connection()
        if (connect != null){
            try {
                val query = "EXEC USP_S_User_Update @FullName = ?, @UserName = ?, @Gender = ?, @Phone = ?, @Email = ?, @Password = ?"
                val preparedStatement = connect.prepareStatement(query)
                preparedStatement.setString(1, fullName)
                preparedStatement.setString(2, userName)
                preparedStatement.setString(3, kelamin)
                preparedStatement.setString(4, noHp)
                preparedStatement.setString(5, email)
                preparedStatement.setString(6, encryptPassword(password))
                preparedStatement.execute()
                return "Berhasil"
            }catch (e: SQLException){
                e.printStackTrace()
                return e.toString()
            }
        }
        return "Gagal terhubung, silahkan cek koneksi internet Anda..."
    }

    private fun encryptPassword(password: String): String = Base64.getEncoder().encodeToString(password.toByteArray())

    private fun intentClass(activity: Activity){
        val intent = Intent(this, activity::class.java)
        startActivity(intent)
        finish()
    }
}