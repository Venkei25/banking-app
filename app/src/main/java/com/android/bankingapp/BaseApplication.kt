package com.android.bankingapp

import android.app.Activity
import android.app.Application
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.android.bankingapp.utils.LogUtils
import com.android.bankingapp.utils.MyPref
import com.android.bankingapp.vm.ApiVM
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class BaseApplication : Application()  {

    @Inject
    lateinit var vm: ApiVM

    private val tag = "BaseApplication==>"

    override fun onCreate() {
        super.onCreate()
        MyPref.initialize(this)



        registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {

            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {

                // Enable Edge-to-Edge for Android 14+ (API 36+ as per your condition)
                if (Build.VERSION.SDK_INT >= 36) {

                    val root: View? = activity.findViewById(android.R.id.content)

                    root?.let { view ->
                        ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
                            val bars = insets.getInsets(
                                WindowInsetsCompat.Type.systemBars() or
                                        WindowInsetsCompat.Type.displayCutout()
                            )
                            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
                            insets // don’t consume
                        }

                        // Control status/navigation bar icon contrast
                        val controller = WindowInsetsControllerCompat(
                            activity.window,
                            view
                        )

                        // true = dark icons, false = light icons
                        val topIsLight = false
                        controller.isAppearanceLightStatusBars = topIsLight
                        controller.isAppearanceLightNavigationBars = topIsLight
                    }
                }
            }

            override fun onActivityStarted(activity: Activity) {
                LogUtils.e("onActivityStarted", "onActivityStarted")
            }

            override fun onActivityResumed(activity: Activity) {

            }

            override fun onActivityPaused(activity: Activity) {
                LogUtils.e("ok", "onActivityPaused")
            }

            override fun onActivityStopped(activity: Activity) {
                LogUtils.e("ok", "onActivityStopped")
            }

            override fun onActivitySaveInstanceState(
                activity: Activity,
                outState: Bundle
            ) {
                // no-op
            }

            override fun onActivityDestroyed(activity: Activity) {
                // no-op
            }
        })

    }
}