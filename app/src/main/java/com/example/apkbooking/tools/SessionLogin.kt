package com.example.apkbooking.tools

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import com.example.apkbooking.ui.LoginActivity

class SessionLogin(var context: Context) {
    var pref: SharedPreferences
    var editor: SharedPreferences.Editor
    var PRIVATE_MODE = 0

    fun createLoginSession(userId: Int, userName: String, fullName: String, gendre: String) {
        editor.putBoolean(IS_LOGIN, true)
        editor.putInt(KEY_USERID, userId)
        editor.putString(KEY_USERNAME, userName)
        editor.putString(KEY_FULLNAME, fullName)
        editor.putString(KEY_GENDRE, gendre)
        editor.commit()
    }

    fun createLoginSessionMember(mId: Int, mName: String) {
        editor.putBoolean(IS_LOGIN_MEMBER, true)
        editor.putInt(KEY_MID, mId)
        editor.putString(KEY_MNAME, mName)
        editor.commit()
    }

    fun checkLogin() {
        if (!isLoggedIn()) {
            val intent = Intent(context, LoginActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            context.startActivity(intent)
        }
    }

    fun logoutUser() {
        editor.clear()
        editor.commit()
        val intent = Intent(context, LoginActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        context.startActivity(intent)
    }

    fun isLoggedIn(): Boolean = pref.getBoolean(IS_LOGIN, false)
    fun getUserId(): Int = pref.getInt(KEY_USERID, 0)
    fun getUserName(): String = pref.getString(KEY_USERNAME, "").toString()
    fun getFullName(): String = pref.getString(KEY_FULLNAME, "").toString()
    fun getGendre(): String = pref.getString(KEY_GENDRE, "").toString()

    fun isLoggedInMember(): Boolean = pref.getBoolean(IS_LOGIN_MEMBER, false)
    fun getMId(): Int = pref.getInt(KEY_MID, 0)
    fun getMName(): String = pref.getString(KEY_MNAME, "").toString()

    companion object {
        private const val PREF_NAME = "Prefrence"
        private const val IS_LOGIN = "IsLoggedIn"
        const val KEY_USERID = "userId"
        const val KEY_USERNAME = "userName"
        const val KEY_FULLNAME = "fullName"
        const val KEY_GENDRE = "gendre"

        private const val IS_LOGIN_MEMBER = "IsLoginMember"
        const val KEY_MID = "mId"
        const val KEY_MNAME = "mName"
    }

    init {
        pref = context.getSharedPreferences(PREF_NAME, PRIVATE_MODE)
        editor = pref.edit()
    }
}