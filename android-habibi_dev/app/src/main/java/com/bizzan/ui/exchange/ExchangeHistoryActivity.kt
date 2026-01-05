package com.bizzan.ui.exchange

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.bizzan.app.UrlFactory
import com.bizzan.base.BaseActivity
import com.bizzan.databinding.ActivityExchangeHistoryBinding
import com.bizzan.ui.exchange.adapter.ExchangeHistoryAdapter
import com.bizzan.ui.exchange.data.OrderBean
import com.bizzan.utils.LogUtil
import com.bizzan.utils.okhttp.StringCallback
import com.bizzan.utils.okhttp.WonderfulOkhttpUtils
import com.google.gson.Gson
import com.gyf.immersionbar.ImmersionBar
import okhttp3.Request
import org.json.JSONException
import org.json.JSONObject

/**
 * 兑换历史
 */
class ExchangeHistoryActivity : BaseActivity() {

    private lateinit var binding: ActivityExchangeHistoryBinding

    private val adapter by lazy { ExchangeHistoryAdapter() }
    private val historyList: MutableList<OrderBean.ContentBean> = ArrayList()

    private var pageNo = 0
    private var pageSize = 20

    companion object{
        fun goExchangeHistoryActivity(context: Context) {
            val intent = Intent(context, ExchangeHistoryActivity::class.java)
            context.startActivity(intent)
        }
    }

    override fun getContentView(): View {
        binding = ActivityExchangeHistoryBinding.inflate(layoutInflater)
        return binding.root
    }

    override fun getActivityLayoutId(): Int {
        return NO_LAYOUT_ID
    }

    override fun initViews(savedInstanceState: Bundle?) {
        binding.ibBack.setOnClickListener{finish()}
        binding.recycleView.adapter = adapter



        binding.SwipeRefreshLayout.setOnRefreshListener(SwipeRefreshLayout.OnRefreshListener {
            binding.SwipeRefreshLayout.isRefreshing = false
            pageNo = 1
            getOrderList(token)
        })

        adapter.setOnLoadMoreListener({
            pageNo++
            getOrderList(token)
        }, binding.recycleView)
        getOrderList(token)
    }


    private fun getOrderList(token: String) {
        WonderfulOkhttpUtils.post().url(UrlFactory.orderList())
            .addHeader("x-auth-token", token)
            .addParams("pageNo", pageNo.toString())
            .addParams("pageSize", pageSize.toString())
            .build().execute(object : StringCallback() {
                override fun onError(request: Request, e: Exception) {
                    LogUtil.printE("getOrderList Exception==>${e.message}")
                    super.onError(request, e)
                }

                override fun onResponse(response: String) {
                    try {
                        getOrderListSuccess(response)
                    } catch (e: JSONException) {
                        e.printStackTrace()
                    }
                }
            })
    }

    private fun  getOrderListSuccess(response:String){
        LogUtil.printE("response==>$response")
        val jsonObject = JSONObject(response)
        val code = jsonObject.optInt("code")
        if (code == 0) {
            var gson = Gson()
            val da = jsonObject.optJSONObject("data").toString();
            LogUtil.printE("da=========>$da")
            val orderBean = gson.fromJson(jsonObject.optJSONObject("data").toString(), OrderBean::class.java)
            if (pageNo == 0) {
                historyList.clear()
            }
            historyList.addAll(orderBean.content)
            adapter.setNewData(historyList)

            if (orderBean.content.size < pageSize) {
                LogUtil.printE("orderBean.content.size==>${orderBean.content.size}")
                adapter.loadMoreEnd()
                adapter.setEnableLoadMore(false)
            } else {
                adapter.loadMoreComplete()
            }
        }else{
            val optString = jsonObject.optString("message")
            Toast.makeText(this,optString, Toast.LENGTH_SHORT).show()
        }
    }



    override fun obtainData() {

    }

    override fun fillWidget() {

    }

    override fun loadData() {

    }

    override fun initImmersionBar() {
        super.initImmersionBar()
        if (!isSetTitle) {
            ImmersionBar.setTitleBar(this, binding.llTitle)
            isSetTitle = true
        }
    }
}