package com.android.bankingapp.views.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.android.bankingapp.BaseFragment
import com.android.bankingapp.databinding.FragmentHomeBinding
import com.android.bankingapp.databinding.ItemAccountBinding
import com.android.bankingapp.models.Account
import com.android.bankingapp.models.User
import com.android.bankingapp.network.EndPoints
import com.android.bankingapp.utils.Constants
import com.android.bankingapp.utils.LogUtils
import com.android.bankingapp.utils.Utilities
import com.android.bankingapp.utils.gone
import com.android.bankingapp.utils.show
import com.android.bankingapp.utils.text
import com.android.bankingapp.views.adapters.BaseAdapter
import org.json.JSONArray

class HomeFragment : BaseFragment() {

    private val mTag ="HomeFragment==>"
    private lateinit var mBinding: FragmentHomeBinding

    private var mList = Utilities.accounts

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        mBinding = FragmentHomeBinding.inflate(inflater)
        accountsAdapter.setData(mList)
        mBinding.rvAccounts.adapter = accountsAdapter
        init()
        return mBinding.root
    }

    private fun init(){
        mBinding.swipeRefresh.setOnRefreshListener {
            fetchCustomer()
        }
        fetchCustomer()
        mBinding.btnRetry.setOnClickListener {  fetchCustomer()}
    }

    var accountsAdapter = BaseAdapter<Account, ItemAccountBinding>(

        { i, ii, iii -> ItemAccountBinding.inflate(i, ii, iii) },

        { bind, item, pos ->

            bind.tvAccountType.text(item.accountType)
            bind.tvAccountNumber.text(item.accountNumber)
            bind.tvAccountBalance.text(item.balance)
        }
    )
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
        mBinding.tvCustomerName.text(user.name)
        mBinding.tvUsername.text("Username: ${user.username}")
        mBinding.tvEmail.text("Email: ${user.email}")
    }

    private fun showLoader(){
        mBinding.progressBar.show()
        mBinding.tvCustomerName.gone()
        mBinding.tvUsername.gone()
        mBinding.tvEmail.gone()
        mBinding.btnRetry.gone()
        mBinding.tvError.gone()
    }

    private fun hideLoader(){
        mBinding.swipeRefresh.isRefreshing = false
        mBinding.progressBar.gone()
        mBinding.tvCustomerName.show()
        mBinding.tvUsername.show()
        mBinding.tvEmail.show()
        mBinding.btnRetry.gone()
        mBinding.tvError.gone()
    }

    private fun showError(){
        mBinding.swipeRefresh.isRefreshing = false
        mBinding.progressBar.gone()
        mBinding.tvCustomerName.gone()
        mBinding.tvUsername.gone()
        mBinding.tvEmail.gone()
        mBinding.btnRetry.show()
        mBinding.tvError.show()
        mBinding.tvError.text("Unable to load customer details. Please try again.")
    }
}