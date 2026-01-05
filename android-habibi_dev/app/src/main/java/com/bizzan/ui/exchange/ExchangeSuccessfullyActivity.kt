package com.bizzan.ui.exchange

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import com.bizzan.base.BaseActivity
import com.bizzan.databinding.ActivityExchangeSuccessfullyBinding
import com.bizzan.ui.entrust.TrustListActivity
import com.bizzan.utils.EventBusMsgType
import com.bizzan.utils.MessageEvent
import com.gyf.immersionbar.ImmersionBar
import org.greenrobot.eventbus.EventBus

class ExchangeSuccessfullyActivity:BaseActivity() {

    private lateinit var binding: ActivityExchangeSuccessfullyBinding

    private var multiply = ""
    private var toUnit = ""

    private var needAmount = ""
    private var fromUnit = ""
    private var duiHuanPrice = ""

    companion object{
        fun goExchangeSuccessfullyActivity(context: Context,multiply:String,toUnit:String,needAmount:String,fromUnit:String,duiHuanPrice:String) {
            val intent = Intent(context, ExchangeSuccessfullyActivity::class.java)
            intent.putExtra("multiply",multiply)
            intent.putExtra("toUnit",toUnit)
            intent.putExtra("needAmount",needAmount)
            intent.putExtra("fromUnit",fromUnit)
            intent.putExtra("duiHuanPrice",duiHuanPrice)
            context.startActivity(intent)
        }
    }


    override fun getContentView(): View {
        binding = ActivityExchangeSuccessfullyBinding.inflate(layoutInflater)
        return binding.root
    }

    override fun getActivityLayoutId(): Int {
        return NO_LAYOUT_ID
    }

    override fun initViews(savedInstanceState: Bundle?) {
        multiply = intent.getStringExtra("multiply")?:""
        toUnit = intent.getStringExtra("toUnit")?:""

        needAmount = intent.getStringExtra("needAmount")?:""
        fromUnit = intent.getStringExtra("fromUnit")?:""
        duiHuanPrice = intent.getStringExtra("duiHuanPrice")?:""

        binding.ibBack.setOnClickListener{finishThisActivity()}
        binding.tvBackHome.setOnClickListener { finishThisActivity() }
        binding.tvViewHistory.setOnClickListener {
            TrustListActivity.show(this,3);
//            ExchangeHistoryActivity.goExchangeHistoryActivity(this)
        }

        binding.tvReceiveCoin.text = "$multiply $toUnit"
        binding.tvTopExchange.text = "$needAmount $fromUnit"
        binding.tvBoottomRate.text = "1 $fromUnit ≈ $duiHuanPrice $toUnit"
    }


    private fun finishThisActivity(){
        EventBus.getDefault().post(MessageEvent<Any?>(EventBusMsgType.EVENT_REFRESH_DUIHUAN_PAGE))
        finish()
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

    override fun onBackPressed() {
//        super.onBackPressed()
        finishThisActivity()
    }
}