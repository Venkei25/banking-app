package com.android.bankingapp.views.auth

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.android.bankingapp.MainActivity
import com.android.bankingapp.R
import com.android.bankingapp.utils.Constants
import com.android.bankingapp.utils.MyPref

class Splash : AppCompatActivity() {
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_splash)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        handler.postDelayed(
            navigateRunnable,
            Constants.SPLASH_DELAY
        )
    }

    private val navigateRunnable = Runnable {
        if (!isFinishing && !isDestroyed) {

            val isLoggedIn = MyPref.getBooleanPref(
                Constants.IS_LOGGED_IN
            )

            val intent = if (isLoggedIn) {
                Intent(this, MainActivity::class.java)
            } else {
                Intent(this, Login::class.java)
            }

            startActivity(intent)
            finish()
        }
    }

    override fun onDestroy() {
        handler.removeCallbacks(navigateRunnable)
        super.onDestroy()
    }
}