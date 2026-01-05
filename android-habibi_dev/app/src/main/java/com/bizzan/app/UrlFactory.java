package com.bizzan.app;

import com.bizzan.config.UrlConfig;

/**
 * Created by Administrator on 2018/1/29.
 */

public class UrlFactory {

    public static final String host = UrlConfig.BASE_URL;

    //获取充币地址
    public static String getChongbi() {
        return host + "/uc/asset/wallet/reset-address";
    }

    //申请成为商家
    public static String getSellerApply() {
        return host + "/uc/approve/certified/business/apply";
    }

    //    提币验证码
    public static String getCode() {
        return host + "/uc/mobile/withdraw/code";
    }

    //提币验证码-邮箱
    public static String getEmailCode() {
        return host + "/uc/email/withdraw/code";
    }

    //    提币接口
    public static String getTIBi() {
        return host + "/uc/withdraw/apply/code";
    }

    //获取保证金币种列表
    public static String getDepositList() {
        return host + "/uc/approve/business-auth-deposit/list";
    }

    //帮助中心
    public static String getHelp() {
        return host + "/uc/ancillary/more/help";
    }

    public static String getHelpXinShou() {
        return host + "/uc/ancillary/more/help/page";
    }


    //交易明细接口
    public static String getCha() {
        return host + "/uc/asset/transaction/all";
    }

    //提币明细
    public static String getChaTiBi() {
        return host + "/uc/withdraw/record";
    }

    //商家状态
    public static String getShangjia() {
        return host + "/uc/approve/certified/business/status";
    }

    // 获取汇率
    public static String getRateUrl() {
        return host + "/market/exchange-rate/usd-cny";
    }
    //注册手机号code
    public static String getPhoneCodeUrl() {
        return host + "/uc/mobile/code";
    }
    //注册邮箱code
    public static String getEmailCodeUrl() {
        return host + "/uc/reg/email/code";
    }

    //注册邮箱code
    //注册邮箱code- 新接口
    public static String getEmailCodeUrlNew() {
        return host + "/uc/reg/email/codeV2";
    }

    //注册
    public static String getSignUpByPhone() {
        return host + "/uc/register/for_phone";
    }

    public static String getSignUpByEmail() {
        return host + "/uc/register/email";
    }

    public static String getLoginUrl() {
        return host + "/uc/login";
    }

    public static String getKDataUrl() {
        return host + "/market/history";
    }

    public static String getAllCurrency() {
        return host + "/market/symbol-thumb";
    }



    /**
     * 首页获取所有的币种
     */
    public static String getAllCurrencys() {
        return host + "/market/overview";
    }

    /**
     * 得到信息，来设置输入小数点位数的限制
     */
    public static String getSymbolInfo() {
        return host + "/market/symbol-info";
    }


    public static String getFindUrl() {
        return host + "/exchange/favor/find";
    }

    public static String getDeleteUrl() {
        return host + "/exchange/favor/delete";
    }

    public static String getAddUrl() {
        return host + "/exchange/favor/add";
    }

    public static String getExChangeUrl() {
        return host + "/exchange/order/add";
    }

    public static String getWalletUrl() {
        return host + "/uc/asset/wallet/";
    }


    public static String getAllUrl() {
        return host + "/otc/coin/all";
    }

    public static String getAdvertiseUrl() {
        return host + "/otc/advertise/page";
    }

    public static String getCountryUrl() {
        return host + "/uc/support/country";
    }

    public static String getReleaseAdUrl() {
        return host + "/otc/advertise/create";
    }

    public static String getUploadPicUrl() {
        return host + "/uc/upload/oss/base64";
    }

    public static String getNameUrl() {
        return host + "/uc/approve/real/name";
    }

    public static String getAccountPwdUrl() {
        return host + "/uc/approve/transaction/password";
    }

    public static String getAllAdsUrl() {
        return host + "/otc/advertise/all";
    }

    public static String getReleaseUrl() {
        return host + "/otc/advertise/on/shelves";
    }

    public static String getDeleteAdsUrl() {
        return host + "/otc/advertise/delete";
    }

    public static String getOffShelfUrl() {
        return host + "/otc/advertise/off/shelves";
    }

    public static String getAdDetailUrl() {
        return host + "/otc/advertise/detail";
    }

    public static String getUpdateAdUrl() {
        return host + "/otc/advertise/update";
    }

    public static String getC2CInfoUrl() {
        return host + "/otc/order/pre";
    }

    public static String getC2CBuyUrl() {
        return host + "/otc/order/buy";
    }

    public static String getC2CSellUrl() {
        return host + "/otc/order/sell";
    }

    public static String getMyOrderUrl() {
        return host + "/otc/order/self";
    }

    public static String getExtractinfoUrl() {
        return host + "/uc/withdraw/support/coin/info";
    }

    public static String getExtractUrl() {
        return host + "/uc/withdraw/apply";
    }

    public static String getAllTransactionUrl2() {
        return host + "/uc/asset/transaction/all";
    }

    public static String getSafeSettingUrl() {
        return host + "/uc/approve/security/setting";
    }

    public static String getAvatarUrl() {
        return host + "/uc/approve/change/avatar";
    }

    public static String getBindPhoneUrl() {
        return host + "/uc/approve/bind/phone";
    }

    public static String getSendCodeUrl() {
        return host + "/uc/mobile/bind/code";
    }

    public static String getBindEmailUrl() {
        return host + "/uc/approve/bind/email";
    }

    public static String getSendEmailCodeUrl() {
        return host + "/uc/bind/email/code";
    }

    public static String getEditLoginPwdUrl() {
        return host + "/uc/mobile/update/password/code";
    }
    public static String getEditLoginPwdEmailUrl() {
        return host + "/uc/email/update/password/code";
    }

    public static String getEditPwdUrl() {
        return host + "/uc/approve/update/password";
    }

    public static String getPlateUrl() {
        return host + "/market/exchange-plate";
    }


    /**
     * 查询当前委托
     */
    public static String getEntrustUrl() {
        return host + "/exchange/order/personal/current";
    }

    /**
     * 获取历史委托记录
     */
    public static String getHistoryEntrus() {
        return host + "/exchange/order/personal/history";
    }

    public static String getCancleEntrustUrl() {
        return host + "/exchange/order/cancel/";
    }

    public static String getPhoneForgotPwdCodeUrl() {
        return host + "/uc/mobile/reset/code";
    }

    public static String getEmailForgotPwdCodeUrl() {
        return host + "/uc/reset/email/code";
    }

    public static String getForgotPwdUrl() {
        return host + "/uc/reset/login/password";
    }

    public static String getCaptchaUrl() {
        return host + "/uc/start/captcha";
    }

    public static String getSendChangePhoneCodeUrl() {
        return host + "/uc/mobile/change/code";
    }

    public static String getChangePhoneUrl() {
        return host + "/uc/approve/change/phone";
    }

    public static String getMessageUrl() {
        return host + "/uc/announcement/page";
    }

    public static String getMessageDetailUrl() {
        return host + "/uc/announcement/";
    }

    public static String getMessageHelpUrl() {
        return host + "/uc/ancillary/more/help/detail";
    }

    public static String getRemarkUrl() {
        return host + "/admin/feedback";
    }

    public static String getAppInfoUrl() {
        return host + "/uc/ancillary/website/info";
    }

    public static String getBannersUrl() {
        return host + "/uc/ancillary/system/advertise";
    }

    public static String getOrderDetailUrl() {
        return host + "/otc/order/detail";
    }

    public static String getCancleUrl() {
        return host + "/otc/order/cancel";
    }

    public static String getpayDoneUrl() {
        return host + "/otc/order/pay";
    }

    public static String getReleaseOrderUrl() {
        return host + "/otc/order/release";
    }

    public static String getAppealUrl() {
        return host + "/otc/order/appeal";
    }

    public static String getEditAccountPwdUrl() {
        return host + "/uc/approve/update/transaction/password";
    }

    public static String getResetAccountPwdUrl() {
        return host + "/uc/approve/reset/transaction/password";
    }

    public static String getResetAccountPwdCodeUrl() {
        return host + "/uc/mobile/transaction/code";
    }

    public static String getHistoryMessageUrl() {
        return host + "/chat/getHistoryMessage";
    }

    public static String getEntrustHistory() {
        return host + "/exchange/order/history";
    }

    public static String getCreditInfo() {
        return host + "/uc/approve/real/detail";
    }

    public static String getNewVision() {
        return host + "/uc/ancillary/system/app/version/0";
    }

    public static String getSymbolUrl() {
        return host + "/market/symbol";
    }

    public static String getAccountSettingUrl() {
        return host + "/uc/approve/account/setting";
    }

    public static String getBindBankUrl() {
        return host + "/uc/approve/bind/bank";
    }

    public static String getUpdateBankUrl() {
        return host + "/uc/approve/update/bank";
    }

    public static String getBindAliUrl() {
        return host + "/uc/approve/bind/ali";
    }

    public static String getUpdateAliUrl() {
        return host + "/uc/approve/update/ali";
    }

    public static String getBindWechatUrl() {
        return host + "/uc/approve/bind/wechat";
    }

    public static String getUpdateWechatUrl() {
        return host + "/uc/approve/update/wechat";
    }

    public static String getCheckMatchUrl() {
        return host + "/uc/asset/wallet/match-check";
    }

    public static String getStartMatchUrl() {
        return host + "/uc/asset/wallet/match";
    }

    public static String getPromotionUrl() {
        return host + "/uc/promotion/record";
    }

    public static String getPromotionRewardUrl() {
        return host + "/uc/promotion/reward/record";
    }

    public static String getDepth() {
        return host + "/market/exchange-plate-full";
    } // 获取深度图数据



    public static String getVolume() {
        return host + "/market/latest-trade";
    } // 获取成交数据



    // C2C交易接口（承兑商版）
    public static String getCtcOrderList() {
        return host + "/uc/ctc/page-query";
    }
    public static String getCtcOrderDetail() {
        return host + "/uc/ctc/detail";
    }
    public static String getCtcOrderCancel() {
        return host + "/uc/ctc/cancel-ctc-order";
    }
    public static String getCtcOrderPay() {
        return host + "/uc/ctc/pay-ctc-order";
    }
    public static String getCtcPrice() { return host + "/market/ctc-usdt"; }
    public static String getCtcNewOrder() {
        return host + "/uc/ctc/new-ctc-order";
    }
    public static String getCtcSendNewOrderPhoneCode() {
        return host + "/uc/mobile/ctc/code";
    }

    public static String getMyPromotion(){ return host + "/uc/promotion/mypromotion"; }


    //--------------合约------U本位---------
    public static String getAllCurrency_Constract() {
        return host + "/swap/symbol-thumb";
    }

    //--------------合约------币本位---------
    public static String getAllCurrency_ConstractForBi() {
        return host + "/coinswap/symbol-thumb";
    }
    //切换仓位
    public static String getSwitchPattern(){ return host + "/swap/order/switch-pattern"; }

    public static String getSwitchPatternBiBi(){ return host + "/coinswap/order/switch-pattern"; }

    public static String getDetail(){ return host + "/swap/wallet/detail"; }

    public static String getPositionDetail(){ return host + "/swap/order/position-list"; }
    public static String getDetailBiBi(){ return host + "/coinswap/wallet/detail"; }
    //修改倍数
    public static String getModifyLeverage(){ return host + "/swap/order/modify-leverage"; }
    public static String getModifyLeverageBiBi(){ return host + "/coinswap/order/modify-leverage"; }
    //买卖  开仓
    public static String getOpen() {
        return host + "/swap/order/open";
    }

    public static String getOpenBiBi() {
        return host + "/coinswap/order/open";
    }

    //买卖  平仓
    public static String getClone() {
        return host + "/swap/order/close";
    }

    public static String getCloneBiBi() {
        return host + "/coinswap/order/close";
    }

    //当前委托
    public static String getEntrust() {
        return host + "/swap/order/current";
    }

    public static String getEntrustBiBi() {
        return host + "/coinswap/order/current";
    }

    //获取历史委托记录
    public static String getHistoryEntrus_Constract() {
        return host + "/swap/order/history";
    }

    public static String getHistoryEntrus_ConstractForBi() {
        return host + "/coinswap/order/history";
    }

    //撤销委托
    public static String getCancleEntrusConstracttUrl() {
        return host + "/swap/order/cancel";
    }

    public static String getCancleEntrusConstracttUrlBiBi() {
        return host + "/coinswap/order/cancel";
    }

    // 获取合约成交数据
    public static String getVolume_Constract() {
        return host + "/swap/latest-trade";
    }

    public static String getVolume_ConstractForBi() {
        return host + "/coinswap/latest-trade";
    }


    //合约账户
    public static String getWalletUrl_Constract() {
        return host + "/swap/wallet/list";
    }

    public static String getWalletUrl_ConstractForBi() {
        return host + "/coinswap/wallet/list";
    }

    public static String coinList() {
        return host + "/uc/coin/list";
    }

    //查询盘口
    public static String getPlate_sixUrl() {
        return host + "/swap/exchange-plate-mini";
    }

    public static String getPlate_sixUrlBiBi() {
        return host + "/coinswap/exchange-plate-mini";
    }

    /**
     * 得到信息，来设置输入小数点位数的限制  合约
     */
    public static String getSymbolInfo_Constract() {
        return host + "/swap/symbol-info";
    }

    public static String getSymbolInfo_ConstractBiBi() {
        return host + "/coinswap/symbol-info";
    }

    // 获取合约深度图数据
    public static String getDepth_Constract() {
        return host + "/swap/exchange-plate-full";
    }

    public static String getDepth_ConstractFoBi() {
        return host + "/coinswap/exchange-plate-full";
    }


    //k线
    public static String getKDataUrl_Constract() {
        return host + "/swap/history";
    }

    public static String getKDataUrl_ConstractForBi() {
        return host + "/coinswap/history";
    }
    //----------资产划转-----------
    //币币账户
    public static String getWalleUsdttUrl() {
        return host + "/uc/asset/wallet/usdt";
    }
    //划转
    public static String getTransUrl() {
        return host + "/swap/wallet/trans";
    }

    public static String getTransUrlForBi() {
        return host + "/coinswap/wallet/trans";
    }
    //----------期权--------------
    //期权币种
    public static String getAllCurrency_Option() {
        return host + "/option/coin/coin-list";
    }
    //往期结果数据
    public static String getOption_History() {
        return host + "/option/option/history";
    }
    //获取历史交割数据
    public static String getOrder_History() {
        return host + "/option/order/history";
    }
    //要开始的预测
    public static String getOption_Starting() {
        return host + "/option/option/starting";
    }
    //正在进行中的预测
    public static String getOption_Opening() {
        return host + "/option/option/opening";
    }
    //获取我的开仓
    public static String getOption_Current() {
        return host + "/option/order/current";
    }
    //看涨或者看跌
    public static String getAdd() {
        return host + "/option/order/add";
    }

    //获取当前交易对持仓记录
    public static String getSecondOptionCurrent() {
        return host + "/second/order/current";
    }

    //获取可交易币种
    public static String getSecondOptionCoins() {
        return host + "/second/order/coins";
    }

    //获取周期
    public static String getSecondOptionCycles() {
        return host + "/second/order/cycles";
    }

    //获取包赔设置
    public static String getSecondOptionAllSets() {
        return host + "/second/order/getAllSets";
    }

    //获取当前交易对历史记录
    public static String getSecondOptionHistory() {
        return host + "/second/order/history";
    }

    //下单接口
    public static String getSecondOptionAdd() {
        return host + "/second/order/add";
    }

    public static String getAllCurrencySecond() {
        return host + "/second/symbol-thumb";
    }

    //查询账号
    public static String getSecondWalletList() {
        return host + "/second/wallet/list";
    }

    //查询期权账户可用余额 url拼接参数  USDT 、BTC
    public static String getSecondWalletBalance(String coinSymbol) {
        return host + "/second/wallet/balance/"+coinSymbol;
    }

    //资金划转
    public static String getSecondWalletTrans() {
        return host + "/second/wallet/trans";
    }

    //活动列表
    public static String getPageQuery() {
        return host + "/uc/activity/page-query";
    }
    //我的矿机
    public static String getMyMinings() {
        return host + "/uc/miningorder/my-minings";
    }
    //我的锁仓
    public static String getMyLocked() {
        return host + "/uc/lockedorder/my-locked";
    }
    //我参与的
    public static String getMyOrders() {
        return host + "/uc/activity/getmyorders";
    }
    //活动详情
    public static String getActivityDetail() {
        return host + "/uc/activity/detail";
    }
    //获取币种余额
    public static String getAssetWallet() {
        return host + "/uc/asset/wallet/";
    }

    public static String getMemberRecords() {
        return host + "/uc/activity/getmemberrecords";
    }

    //发送验证码
    public static String sendActivityCode() {
        return host + "/uc/mobile/activity/code";
    }

    //活动下单
    public static String activityAttend() {
        return host + "/uc/activity/attend";
    }
    //获取我的邀请奖励
    public static String getMyRecord() {
        return host + "/uc/promotion/reward/myRecord";
    }

    public static String chargeAddress() {
        return host + "/uc/address/create";
    }


    public static String coinBalance() {
        return host + "/uc/coin/balance";
    }

    public static String withdraw() {
        return host + "/uc/withdraw/create";
    }


    //生成谷歌认证码
    public static String sendgoogle() {
        return host + "/uc/google/sendgoogle";
    }

    //绑定google
    public static String googleAuth() {
        return host + "/uc/google/googleAuth";
    }

    //验证google
    public static String yzgoogle() {
        return host + "/uc/google/yzgoogle";
    }

    // google解绑
    public static String jcgoogle() {
        return host + "/uc/google/jcgoogle";
    }


    //查询收款方式记录（已创建收款方式列表）
    public static String getRecords() {
        return host + "/uc/payment/getRecords";
    }

    //获取收款方式列表 （收款方式类型）
    public static String getPaymentList() {
        return host + "/uc/payment/list";
    }

    public static String findPaymentTypeConfigById() {
        return host + "/uc/payment/findPaymentTypeConfigById";
    }

    public static String saveOrUpdate() {
        return host + "/uc/payment/saveOrUpdate";
    }

    public static String delRecordById() {
        return host + "/uc/payment/delRecordById";
    }


    //获取所有支持的币种列表
    public static String getCoins() {
        return host + "/uc/convert/getCoins";
    }


    //获取除unit以为支持的币种列表
    public static String getCoinsByUnit() {
        return host + "/uc/convert/getCoinsByUnit";
    }


    //获取兑换价格
    public static String getPrice() {
        return host + "/uc/convert/getPrice";
    }

    //兑换接口
    public static String doExchange() {
        return host + "/uc/convert/do-exchange";
    }

    //查询订单接口
    public static String orderList() {
        return host + "/uc/convert/orderList";
    }


    //获取定期活动接口
    public static String activityList() {
        return host + "/earn/locked/activity/list";
    }
    //定期活动详情
    public static String activityDetail() {
        return host + "/earn/locked/activity/Detail";
    }

    //创建定期订单
    public static String lockedAdd() {
        return host + "/earn/locked/add";
    }


    //获取定投活动接口
    public static String fixedVoteList() {
        return host + "/earn/autoInvest/activity/list";
    }
    //定投活动详情
    public static String fixedVoteDetail() {
        return host + "/earn/autoInvest/activity/Detail";
    }

    //创建定投计划
    public static String fixedVoteAdd() {
        return host + "/earn/autoInvest/plan/add";
    }


    //获取进行中定期订单
    public static String goingOrderList() {
        return host + "/earn/locked/going/order";
    }

    //获取完成的定期订单
    public static String doneOrderList() {
        return host + "/earn/locked/done/order";
    }

    //获取完成的定投订单
    public static String autoInvestOrderList() {
        return host + "/earn/autoInvest/order/list";
    }

    //获取计划列表
    public static String planList() {
        return host + "/earn/autoInvest/plan/list";
    }

    //更新定投计划状态
    public static String planUpdateStatus() {
        return host + "/earn/autoInvest/plan/updateStatus";
    }

    //获取定投计划详情
    public static String planDetail() {
        return host + "/earn/autoInvest/plan/detail";
    }

    //获取理财账户资产
    public static String assetsTotal() {
        return host + "/earn/locked/assets/total";
    }
    //获取价格
    public static String getAssetsPrice() {
        return host + "/uc/asset/price";
    }
    //获取邀请链接
    public static String getReferralsLink() {
        return host + "/uc/member/my-info";
    }
    //充值记录
    public static String getRechargeList() {
        return host + "/uc/recharge/list";
    }
    //提现记录
    public static String getWithdrawList() {
        return host + "/uc/withdraw/list";
    }
    public static String getApiKey() {
        return host + "/uc/open/get_key";
    }
    public static String deleteApiKey() {
        return host + "/uc/open/api/delete";
    }
    public static String saveApiKey() {
        return host + "/uc/open/api/save";
    }
    public static String updateApiKey() {
        return host + "/uc/open/api/update";
    }




}
