package com.bizzan.ui.option

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.bizzan.app.UrlFactory
import com.bizzan.entity.*
import com.bizzan.utils.WonderfulLogUtils
import com.bizzan.utils.okhttp.StringCallback
import com.bizzan.utils.okhttp.WonderfulOkhttpUtils
import com.google.gson.reflect.TypeToken
import okhttp3.Request
import org.json.JSONObject

class OptionViewModel : ViewModel() {
    companion object {
        val TAG = "OptionViewModel"
    }

    val compensationBeanS = MutableLiveData<List<CompensationBean>>()
    val cycleBeans = MutableLiveData<List<CycleBean>>()
    val coins = MutableLiveData<List<OptionBean.DataBean>>()
    val sureCoins = MutableLiveData<List<String>>()
    val currentSortInfo = MutableLiveData<List<OptionDetailInfo>>()
    val historySortInfo = MutableLiveData<List<OptionDetailInfo>>()
    val addResult = MutableLiveData<Boolean>()
    val last= arrayListOf<OptionDetailInfo>()

    fun getSecondOptionCurrent(token:String,symbol: String?) {
        WonderfulLogUtils.logi(TAG, "获取当前交易对持仓记录 symbol=$symbol")
        WonderfulOkhttpUtils.post().url(UrlFactory.getSecondOptionCurrent())
            .addHeader("x-auth-token", token)
                .addParams("symbol", symbol)//交易对 例如 BTC/USDT
                .build()
                .execute(object : StringCallback() {
                    override fun onError(request: Request, e: Exception) {
                        super.onError(request, e)
                        WonderfulLogUtils.logi(TAG, "获取当前交易对持仓记录 onError" + e.message)
                    }

                    override fun onResponse(response: String) {
                        WonderfulLogUtils.logi(TAG, "获取当前交易对持仓记录$response")
                        try {
                            val data = JSONObject(response)
                            if (data.optInt("code") == 0) {
                                WonderfulLogUtils.logi(TAG, "获取当前交易对持仓记录 code=0")
                                val obj = gson.fromJson<OptionCurrentInfo>(response, object : TypeToken<OptionCurrentInfo?>() {}.type)
                                obj.content.forEach {
                                    val time = last.find { itt -> it.id == itt.id }?.countDownTime?:-1
                                    it.countDownTime = if (time >=0) time else it.cycleLength
                                }
                                currentSortInfo.value = obj.content
                                WonderfulLogUtils.logi(TAG, "获取当前交易对持仓记录 ${obj.size}")
                            }
                        } catch (e: java.lang.Exception) {
                            e.printStackTrace()
                        }
                    }
                })
    }

    fun getSecondOptionCoins(token: String) {
        WonderfulOkhttpUtils.post().url(UrlFactory.getSecondOptionCoins())
            .addHeader("x-auth-token", token).build()
                .execute(object : StringCallback() {
                    override fun onError(request: Request, e: Exception) {
                        super.onError(request, e)
                        WonderfulLogUtils.logi(TAG, "获取可交易的币种 onError" + e.message)
                    }

                    override fun onResponse(response: String) {
                        WonderfulLogUtils.logi(TAG, "获取可交易的币种$response")
                        try {
                            val `object` = JSONObject(response)
                            if (`object`.optInt("code") == 0) {
                                val obj = gson.fromJson<List<String>>(`object`.getJSONArray("data").toString(), object : TypeToken<List<String?>?>() {}.type)
                                sureCoins.value = obj
                                val arr = arrayListOf<OptionBean.DataBean>()
                                obj.forEach {
                                    val data = OptionBean.DataBean()
                                    data.coinSymbol = it
                                    arr.add(data)
                                }
                                coins.value = arr
                            }
                        } catch (e: java.lang.Exception) {
                            e.printStackTrace()
                        }
                    }
                })
    }

    fun getSecondOptionCycles(token: String) {
        WonderfulOkhttpUtils.post().url(UrlFactory.getSecondOptionCycles())
            .addHeader("x-auth-token", token).build()
                .execute(object : StringCallback() {
                    override fun onError(request: Request, e: Exception) {
                        super.onError(request, e)
                        WonderfulLogUtils.logi(TAG, "获取周期 onError" + e.message)
                    }

                    override fun onResponse(response: String) {
                        WonderfulLogUtils.logi(TAG, "获取周期$response")
                        try {
                            val `object` = JSONObject(response)
                            if (`object`.optInt("code") == 0) {
                                val obj = gson.fromJson<List<CycleBean>>(`object`.getJSONArray("data").toString(), object : TypeToken<List<CycleBean?>?>() {}.type)
                                cycleBeans.value = obj
                            }
                        } catch (e: java.lang.Exception) {
                            e.printStackTrace()
                        }
                    }
                })
    }

    fun getSecondOptionAllSets(token: String) {
        WonderfulOkhttpUtils.post().url(UrlFactory.getSecondOptionAllSets())
            .addHeader("x-auth-token", token).build()
                .execute(object : StringCallback() {
                    override fun onError(request: Request, e: Exception) {
                        super.onError(request, e)
                        WonderfulLogUtils.logi(TAG, "获取包赔设置 onError" + e.message)
                    }

                    override fun onResponse(response: String) {
                        WonderfulLogUtils.logi(TAG, "获取包赔设置$response")
                        try {
                            val `object` = JSONObject(response)
                            if (`object`.optInt("code") == 0) {
                                val obj = gson.fromJson<List<CompensationBean>>(`object`.getJSONArray("data").toString(), object : TypeToken<List<CompensationBean?>?>() {}.type)
                                compensationBeanS.value = obj
                            }
                        } catch (e: java.lang.Exception) {
                            e.printStackTrace()
                        }
                    }
                })
    }

    fun getSecondOptionHistory(token: String,symbol: String?, pageNo: String?, pageSize: String?) {
        WonderfulOkhttpUtils.post().url(UrlFactory.getSecondOptionHistory())
            .addHeader("x-auth-token", token)
                .addParams("symbol", symbol)//交易对 例如 BTC/USDT
                .addParams("pageNo", pageNo)// 当前页数
                .addParams("pageSize", pageSize)//每页条数
                .build()
                .execute(object : StringCallback() {
                    override fun onError(request: Request, e: Exception) {
                        super.onError(request, e)
                        WonderfulLogUtils.logi(TAG, "获取当前交易对历史记录 onError" + e.message)
                    }

                    override fun onResponse(response: String) {
                        WonderfulLogUtils.logi(TAG, "获取当前交易对历史记录$response")
                        try {
                            val data = JSONObject(response)
                            if (data.optInt("code") == 0) {
                                val obj = gson.fromJson<OptionInfo>(response, object : TypeToken<OptionInfo?>() {}.type)
                                historySortInfo.value = obj.content
                            }
                        } catch (e: java.lang.Exception) {
                            e.printStackTrace()
                        }
                    }
                })
    }

    //下单接口
    fun add(token: String,symbol: String?, direction: String?, cycleId: String?, amount: String?, coinSymbol: String?) {
        WonderfulLogUtils.logi(TAG, "下单接口 symbol=$symbol direction=$direction " +
                "cycleId=$cycleId amount=$amount coinSymbol=$coinSymbol")
        WonderfulOkhttpUtils.post().url(UrlFactory.getSecondOptionAdd())
            .addHeader("x-auth-token", token)
                .addParams("symbol", symbol)//交易对 例如 BTC/USDT
                .addParams("coinSymbol", coinSymbol)// 交易币种 例如 BTC ETH USDT
                .addParams("direction", direction)//购买方向 0看涨  1看跌
                .addParams("cycleId", cycleId)//周期id
                .addParams("amount", amount)//参与金额
                .build().execute(object : StringCallback() {
                    override fun onError(request: Request, e: java.lang.Exception) {
                        super.onError(request, e)
                        WonderfulLogUtils.logi(TAG, "下单接口 onError" + e.message)

                    }

                    override fun onResponse(response: String) {
                        WonderfulLogUtils.logi(TAG, "下单接口:$response")
                        val data = JSONObject(response)
                        addResult.postValue(data.optInt("code") == 0)
                    }
                })
    }
}