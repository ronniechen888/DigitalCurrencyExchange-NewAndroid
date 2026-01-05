package com.bizzan.ui.exchange.view

import android.app.Activity
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.os.CountDownTimer
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.FragmentManager
import com.bizzan.R
import com.bizzan.app.MyApplication
import com.bizzan.app.UrlFactory
import com.bizzan.data.DataSource
import com.bizzan.databinding.DialogConfirmExchangeBinding
import com.bizzan.ui.exchange.ExchangeSuccessfullyActivity
import com.bizzan.utils.BigDecimalUtil
import com.bizzan.utils.WonderfulLogUtils
import com.bizzan.utils.WonderfulToastUtils
import com.bizzan.utils.okhttp.StringCallback
import com.bizzan.utils.okhttp.WonderfulOkhttpUtils
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import okhttp3.Request
import org.json.JSONException
import org.json.JSONObject
import java.math.BigDecimal

class ConfirmExchangeDialog : BottomSheetDialogFragment(), View.OnClickListener {

    private var rootView: View? = null
    private lateinit var binding: DialogConfirmExchangeBinding
    private var mBehavior: BottomSheetBehavior<*>? = null
    private lateinit var mContext: Activity
    private var timer: CountDownTimer? = null

    //兑换的源币种
    private var fromUnit = ""

    //兑换的目标币种
    private var toUnit = ""

    //源币种数量
    private var needAmount = ""

    //兑换价格 （汇率）
    private var duiHuanPrice = ""

    private var multiply = ""

    //是否可以直接下单-- 15秒限制， 超过时间刷新重置
    private var isCanExchange: Boolean = true


    override fun onStart() {
        super.onStart()
        (view?.parent as View).setBackgroundColor(Color.TRANSPARENT)
        //默认全屏展开showIt
        mBehavior?.state = BottomSheetBehavior.STATE_EXPANDED
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DialogConfirmExchangeBinding.inflate(layoutInflater)
        rootView = binding.root
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        return rootView
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        mBehavior = BottomSheetBehavior.from(rootView?.parent as View)
        initView()
    }

    private fun initView() {
        binding.ivClose.setOnClickListener(this::onClick)
        binding.tvBack.setOnClickListener(this::onClick)
        binding.tvExchange.setOnClickListener(this::onClick)
        setInfo()
        fillCodeView(15L * 1000)
    }


    private fun setInfo(){
        multiply = BigDecimalUtil.multiply(BigDecimal(needAmount), BigDecimal(duiHuanPrice), 6)
            .toPlainString()
        binding.tvReceiveCoin.text = "$multiply $toUnit"
        binding.tvTopExchange.text = "$needAmount $fromUnit"
        binding.tvBoottomRate.text = "1 $fromUnit ≈ $duiHuanPrice $toUnit"
    }


    override fun onClick(p0: View?) {
        when (p0?.id) {
            R.id.iv_close -> dismiss()
            R.id.tv_back -> dismiss()
            R.id.tv_exchange -> {
                if (isCanExchange) {
                    //下单
                    doExchange()
                } else {
                    //刷新重置
                    getPrice(fromUnit, toUnit)
                }
            }
        }
    }


    private fun doExchange() {
        WonderfulOkhttpUtils.post().url(UrlFactory.doExchange())
            .addHeader("x-auth-token", MyApplication.getApp().currentUser.token)
            .addParams("fromUnit", fromUnit)
            .addParams("toUnit", toUnit)
            .addParams("needAmount", needAmount)
            .build().execute(object : StringCallback() {
                override fun onError(request: Request, e: Exception) {
                    super.onError(request, e)
                    Toast.makeText(context,e.toString(),Toast.LENGTH_SHORT).show()
                    dismiss()
                }

                override fun onResponse(response: String) {
                    try {
                        val jsonObject = JSONObject(response)
                        val code = jsonObject.optInt("code")
                        if (code == 0) {
                            WonderfulToastUtils.showToast(mContext.resources.getString(R.string.exchange_successfully))
                            dismiss()
                            ExchangeSuccessfullyActivity.goExchangeSuccessfullyActivity(
                                mContext,
                                multiply,
                                toUnit,
                                needAmount,
                                fromUnit,
                                duiHuanPrice
                            )
                        }else{
                            val optString = jsonObject.optString("message")
                            Toast.makeText(context,optString,Toast.LENGTH_SHORT).show()
                            dismiss()
                        }
                    } catch (e: JSONException) {
                        e.printStackTrace()
                    }
                }
            })
    }

    private fun fillCodeView(time: Long) {
        if (timer != null) {
            timer!!.cancel()
            timer = null
        }
        timer = object : CountDownTimer(time, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                binding.tvExchange.text =
                    resources.getString(R.string.string_exchange) + "(" + millisUntilFinished / 1000 + "S)"
            }

            override fun onFinish() {
                isCanExchange = false
                timer?.cancel()
                timer = null
                binding.tvExchange.text = resources.getString(R.string.refresh_reset)
                binding.tvTimeHint.visibility = View.VISIBLE
            }
        }
        timer?.start()
    }

    companion object {
        fun newInstance(): ConfirmExchangeDialog {
            val args = Bundle()
            val fragment = ConfirmExchangeDialog()
            fragment.arguments = args
            return fragment
        }
    }


    fun showIt(
        fm: FragmentManager,
        context: Activity,
        coinUnitFrom: String,
        coinUnitTo: String,
        fromNum: String,
        price: String
    ) {
        mContext = context
        fromUnit = coinUnitFrom
        toUnit = coinUnitTo
        needAmount = fromNum
        duiHuanPrice = price
        show(fm, "dialog")
    }


    fun getPrice(fromUnit: String, toUnit: String) {
        WonderfulOkhttpUtils.post().url(UrlFactory.getPrice())
            .addHeader("x-auth-token", MyApplication.getApp().currentUser.token)
            .addParams("fromUnit", fromUnit)
            .addParams("toUnit", toUnit)
            .build().execute(object : StringCallback() {
                override fun onError(request: Request, e: java.lang.Exception) {
                    super.onError(request, e)
                }

                override fun onResponse(response: String) {
                    try {
                        val jsonObject = JSONObject(response)
                        val code = jsonObject.optInt("code")
                        if (code == 0) {
                            isCanExchange = true
                            binding.tvExchange.text = resources.getString(R.string.string_exchange)
                            binding.tvTimeHint.visibility = View.GONE
                            duiHuanPrice = BigDecimal(jsonObject.optString("data")).toPlainString()
                            setInfo()
                            fillCodeView(15L * 1000)
                        }
                    } catch (e: JSONException) {
                        e.printStackTrace()
                    }
                }
            })
    }


    override fun onDestroyView() {
        super.onDestroyView()
        if (timer != null) {
            timer!!.cancel()
            timer = null
        }
    }
}