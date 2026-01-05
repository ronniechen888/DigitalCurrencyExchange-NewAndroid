package com.bizzan.ui.exchange.adapter

import com.bizzan.R
import com.bizzan.ui.exchange.data.OrderBean
import com.chad.library.adapter.base.BaseQuickAdapter
import com.chad.library.adapter.base.BaseViewHolder
import java.math.BigDecimal

class ExchangeHistoryAdapter : BaseQuickAdapter<OrderBean.ContentBean, BaseViewHolder>(R.layout.adapter_exchange_history) {
    override fun convert(helper: BaseViewHolder, item: OrderBean.ContentBean) {
        helper.setText(R.id.tv_from,BigDecimal(item.fromAmount).toPlainString() +" "+item.fromUnit)
        helper.setText(R.id.tv_to,BigDecimal(item.toAmount).toPlainString() +" "+item.toUnit)
//        helper.setText(R.id.tv_fee,mContext.resources.getString(R.string.string_fee)+" 1 "+item.fromUnit +" ≈ "+item.fee+" "+item.toUnit)
        helper.setText(R.id.tv_time,item.createTime)
    }
}