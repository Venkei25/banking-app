
package com.android.bankingapp

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityInstrumentedTest {

    @Test
    fun launchActivity_showsHomeTab() {
        ActivityScenario.launch(MainActivity::class.java).use {

            onView(withId(R.id.tvToolbarTitle))
                .check(matches(withText("Home")))

            onView(withId(R.id.bottomNavigation))
                .check(matches(isDisplayed()))

            onView(withId(R.id.fragmentContainer))
                .check(matches(isDisplayed()))
        }
    }

    @Test
    fun clickPayments_showsPaymentsTab() {
        ActivityScenario.launch(MainActivity::class.java).use {

            onView(withId(R.id.nav_payments))
                .perform(click())

            onView(withId(R.id.tvToolbarTitle))
                .check(matches(withText("Payments")))
        }
    }

    @Test
    fun clickCards_showsCardsTab() {
        ActivityScenario.launch(MainActivity::class.java).use {

            onView(withId(R.id.nav_cards))
                .perform(click())

            onView(withId(R.id.tvToolbarTitle))
                .check(matches(withText("Cards")))
        }
    }

    @Test
    fun clickProfile_showsProfileTab() {
        ActivityScenario.launch(MainActivity::class.java).use {

            onView(withId(R.id.nav_profile))
                .perform(click())

            onView(withId(R.id.tvToolbarTitle))
                .check(matches(withText("Profile")))
        }
    }

    @Test
    fun switchingTabs_returnsToHome() {
        ActivityScenario.launch(MainActivity::class.java).use {

            onView(withId(R.id.nav_profile))
                .perform(click())

            onView(withId(R.id.nav_home))
                .perform(click())

            onView(withId(R.id.tvToolbarTitle))
                .check(matches(withText("Home")))
        }
    }

    @Test
    fun cardsFragment_isVisible() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->

            onView(withId(R.id.nav_cards))
                .perform(click())

            scenario.onActivity { activity ->
                val fragment = activity.supportFragmentManager
                    .findFragmentByTag("CARDS_FRAGMENT")

                assertNotNull(fragment)
                assertTrue(fragment!!.isVisible)
            }
        }
    }

    @Test
    fun paymentsFragment_isVisible() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->

            onView(withId(R.id.nav_payments))
                .perform(click())

            scenario.onActivity { activity ->
                val fragment = activity.supportFragmentManager
                    .findFragmentByTag("PAYMENTS_FRAGMENT")

                assertNotNull(fragment)
                assertTrue(fragment!!.isVisible)
            }
        }
    }
}
