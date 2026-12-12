
package com.android.bankingapp

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.Intents.intended
import androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.android.bankingapp.utils.Constants
import com.android.bankingapp.utils.MyPref
import com.android.bankingapp.views.auth.Login
import com.android.bankingapp.views.auth.Splash
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SplashInstrumentedTest {

    @Test
    fun loggedOutUser_opensLoginActivity() {

        MyPref.setBooleanPref(
            Constants.IS_LOGGED_IN, false
        )

        Intents.init()

        try {
            ActivityScenario.launch(Splash::class.java).use {

                Thread.sleep(Constants.SPLASH_DELAY + 1000L)

                intended(
                    hasComponent(Login::class.java.name)
                )
            }
        } finally {
            Intents.release()
        }
    }

    @Test
    fun loggedInUser_opensMainActivity() {

        MyPref.setBooleanPref(
            Constants.IS_LOGGED_IN, true
        )

        Intents.init()

        try {
            ActivityScenario.launch(Splash::class.java).use {

                Thread.sleep(Constants.SPLASH_DELAY + 1000L)

                intended(
                    hasComponent(MainActivity::class.java.name)
                )
            }
        } finally {
            Intents.release()
        }
    }
}
