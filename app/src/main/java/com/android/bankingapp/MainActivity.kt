package com.android.bankingapp

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.android.bankingapp.databinding.ActivityMainBinding
import com.android.bankingapp.views.fragments.CardsFragment
import com.android.bankingapp.views.fragments.HomeFragment
import com.android.bankingapp.views.fragments.PaymentsFragment
import com.android.bankingapp.views.fragments.ProfileFragment

class MainActivity : BaseActivity() {

    private lateinit var mBinding: ActivityMainBinding

    companion object {
        private const val TAB_HOME = "HOME_FRAGMENT"
        private const val TAB_PAYMENTS = "PAYMENTS_FRAGMENT"
        private const val TAB_CARDS = "CARDS_FRAGMENT"
        private const val TAB_PROFILE = "PROFILE_FRAGMENT"

        private const val KEY_SELECTED_TAB = "selected_tab"
    }

    private var selectedTab = R.id.nav_home


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        mBinding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(mBinding.root)


        selectedTab = savedInstanceState?.getInt(KEY_SELECTED_TAB)
            ?: R.id.nav_home

        if (savedInstanceState == null) {
            showFragment(
                HomeFragment(),
                TAB_HOME
            )
        } else {
            updateVisibleFragment()
        }

        setupBottomNavigation()

        mBinding.bottomNavigation.selectedItemId = selectedTab
        updateToolbarTitle(selectedTab)

        mBinding.logout.setOnClickListener { logout() }


    }


    private fun setupBottomNavigation() {

        mBinding.bottomNavigation.setOnItemSelectedListener { item ->

            selectedTab = item.itemId
            updateToolbarTitle(item.itemId)
            when (item.itemId) {

                R.id.nav_home -> {
                    showFragment(HomeFragment(), TAB_HOME)
                }

                R.id.nav_payments -> {
                    showFragment(PaymentsFragment(), TAB_PAYMENTS)
                }

                R.id.nav_cards -> {
                    showFragment(CardsFragment(),TAB_CARDS)
                }

                R.id.nav_profile -> {
                    showFragment(ProfileFragment(), TAB_PROFILE)
                }
            }

            true
        }
    }

    private fun showFragment(
        fragment: Fragment,
        tag: String
    ) {

        val fragmentManager = supportFragmentManager

        val transaction = fragmentManager.beginTransaction()

        // Hide currently visible fragments
        fragmentManager.fragments.forEach {
            transaction.hide(it)
        }

        // Find existing fragment or create a new one
        var targetFragment = fragmentManager.findFragmentByTag(tag)

        if (targetFragment == null) {
            targetFragment = fragment

            transaction.add(
                R.id.fragmentContainer,
                targetFragment,
                tag
            )
        } else {
            transaction.show(targetFragment)
        }

        transaction.commit()
    }


    private fun updateVisibleFragment() {
        val currentTag = when (selectedTab) {
            R.id.nav_home -> TAB_HOME
            R.id.nav_payments -> TAB_PAYMENTS
            R.id.nav_cards -> TAB_CARDS
            R.id.nav_profile -> TAB_PROFILE
            else -> TAB_HOME
        }

        val transaction = supportFragmentManager.beginTransaction()

        supportFragmentManager.fragments.forEach { fragment ->
            if (fragment.tag == currentTag) {
                transaction.show(fragment)
            } else {
                transaction.hide(fragment)
            }
        }

        transaction.commit()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt(KEY_SELECTED_TAB, selectedTab)
        super.onSaveInstanceState(outState)
    }

    private fun updateToolbarTitle(itemId: Int) {
        mBinding.tvToolbarTitle.text = when (itemId) {
            R.id.nav_home -> "Home"
            R.id.nav_payments -> "Payments"
            R.id.nav_cards -> "Cards"
            R.id.nav_profile -> "Profile"
            else -> "Home"
        }
    }


}