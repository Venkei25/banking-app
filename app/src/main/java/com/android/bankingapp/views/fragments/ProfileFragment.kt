package com.android.bankingapp.views.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.android.bankingapp.BaseFragment
import com.android.bankingapp.databinding.FragmentProfileBinding
import com.android.bankingapp.models.User
import com.android.bankingapp.network.EndPoints
import com.android.bankingapp.utils.Constants
import com.android.bankingapp.utils.LogUtils
import com.android.bankingapp.utils.gone
import com.android.bankingapp.utils.show
import com.android.bankingapp.utils.text
import org.json.JSONArray

class ProfileFragment : BaseFragment() {

    private val mTag ="ProfileFragment==>"
    private lateinit var mBinding: FragmentProfileBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        mBinding = FragmentProfileBinding.inflate(layoutInflater)

        init()
        return mBinding.root
    }

    private fun init(){
        fetchCustomer()
        mBinding.swipeRefresh.setOnRefreshListener { fetchCustomer() }
        mBinding.btnRetry.setOnClickListener {  fetchCustomer() }
    }

    fun fetchCustomer(){
        showLoader()
        val mParams =mapOf("" to "")
        observeApiResponse(apiCall.getApiUsers, EndPoints.GET_USERS, Constants.GET_API,mParams,{response->
            LogUtils.d(mTag,response.toString())
            val usersArray = response as? JSONArray
            if (usersArray == null || usersArray.length() == 0) {
                showError()
                return@observeApiResponse
            }

            val firstUser = usersArray.getJSONObject(0)

            val user = User(
                id = firstUser.optInt("id"),
                name = firstUser.optString("name"),
                username = firstUser.optString("username"),
                email = firstUser.optString("email")
            )

            displayCustomer(user)

        },{
            showError()
        },)
    }
    private fun displayCustomer(user: User) {
        hideLoader()
        mBinding.tvUsername.text("Username: ${user.username}")
        mBinding.tvEmail.text("Email: ${user.email}")
    }

    private fun showLoader(){
        mBinding.progressBar.show()
        mBinding.tvUsername.gone()
        mBinding.tvEmail.gone()
        mBinding.btnRetry.gone()
        mBinding.tvError.gone()
    }

    private fun hideLoader(){
        mBinding.swipeRefresh.isRefreshing = false
        mBinding.progressBar.gone()
        mBinding.tvUsername.show()
        mBinding.tvEmail.show()
        mBinding.btnRetry.gone()
        mBinding.tvError.gone()
    }

    private fun showError(){
        mBinding.swipeRefresh.isRefreshing = false
        mBinding.progressBar.gone()
        mBinding.tvUsername.gone()
        mBinding.tvEmail.gone()
        mBinding.btnRetry.show()
        mBinding.tvError.show()
        mBinding.tvError.text("Unable to load customer details. Please try again.")
    }

}