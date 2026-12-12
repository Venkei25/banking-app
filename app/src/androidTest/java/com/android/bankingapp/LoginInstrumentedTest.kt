
package com.android.bankingapp

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.android.bankingapp.utils.Constants
import com.android.bankingapp.utils.MyPref
import com.android.bankingapp.views.auth.Login
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginInstrumentedTest {

    @Test
    fun emptyUsername_showsValidationError() {
        MyPref.setBooleanPref(Constants.IS_LOGGED_IN, false)

        ActivityScenario.launch(Login::class.java).use {

            onView(withId(R.id.et_email))
                .perform(replaceText(""))

            onView(withId(R.id.et_password))
                .perform(replaceText("password123"))

            onView(withId(R.id.btn_login))
                .perform(click())

            onView(withId(R.id.et_email))
                .check { view, _ ->
                    assertEquals(
                        "Enter username",
                        (view as android.widget.EditText).error
                    )
                }
        }
    }

    @Test
    fun emptyPassword_showsValidationError() {
        MyPref.setBooleanPref(Constants.IS_LOGGED_IN, false)

        ActivityScenario.launch(Login::class.java).use {

            onView(withId(R.id.et_email))
                .perform(replaceText("testuser"))

            onView(withId(R.id.et_password))
                .perform(replaceText(""))

            onView(withId(R.id.btn_login))
                .perform(click())

            onView(withId(R.id.et_password))
                .check { view, _ ->
                    assertEquals(
                        "Enter password",
                        (view as android.widget.EditText).error
                    )
                }
        }
    }

    @Test
    fun invalidCredentials_doesNotLogin() {
        MyPref.setBooleanPref(Constants.IS_LOGGED_IN, false)

        ActivityScenario.launch(Login::class.java).use { scenario ->

            onView(withId(R.id.et_email))
                .perform(replaceText("wronguser"))

            onView(withId(R.id.et_password))
                .perform(replaceText("wrongpassword"))

            onView(withId(R.id.btn_login))
                .perform(click())

            scenario.onActivity { activity ->
                assertFalse(
                    MyPref.getBooleanPref(Constants.IS_LOGGED_IN)
                )

                assertEquals(
                    Login::class.java,
                    activity.javaClass
                )
            }
        }
    }

    @Test
    fun validCredentials_setsLoggedIn() {
        MyPref.setBooleanPref(Constants.IS_LOGGED_IN, false)

        ActivityScenario.launch(Login::class.java).use {

            onView(withId(R.id.et_email))
                .perform(replaceText(Constants.USERNAME))

            onView(withId(R.id.et_password))
                .perform(replaceText(Constants.PASSWORD))

            onView(withId(R.id.btn_login))
                .perform(click())

            assertTrue(
                MyPref.getBooleanPref(Constants.IS_LOGGED_IN)
            )
        }
    }
}
