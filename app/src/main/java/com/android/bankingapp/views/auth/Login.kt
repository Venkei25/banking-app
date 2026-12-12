package com.android.bankingapp.views.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.android.bankingapp.BaseActivity
import com.android.bankingapp.MainActivity
import com.android.bankingapp.R
import com.android.bankingapp.databinding.ActivityLoginBinding
import com.android.bankingapp.utils.Constants
import com.android.bankingapp.utils.MyPref

class Login : BaseActivity() {
    private lateinit var mBinding: ActivityLoginBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        mBinding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(mBinding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

   fun onLoginClick(view: View){

       val usernameStr = mBinding.etEmail.text
           .toString()
           .trim()

       val passwordStr = mBinding.etPassword.text
           .toString()

       when {
           usernameStr.isBlank() -> {
               mBinding.etEmail.error = "Enter username"
               mBinding.etEmail.requestFocus()
           }

           passwordStr.isBlank() -> {
               mBinding.etPassword.error = "Enter password"
               mBinding.etPassword.requestFocus()
           }

           !isValidCredentials(usernameStr, passwordStr) -> {
               showToast("Invalid username or password")
           }

           else -> {
               openDashboard()
           }
       }



    }

    private fun isValidCredentials(
        usernameStr: String,
        passwordStr: String
    ): Boolean {
        return usernameStr == Constants.USERNAME &&
                passwordStr == Constants.PASSWORD
    }


    private fun openDashboard() {
        MyPref.setBooleanPref(Constants.IS_LOGGED_IN, true)

        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }

}