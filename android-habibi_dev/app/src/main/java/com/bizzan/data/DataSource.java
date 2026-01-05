package com.bizzan.data;

import java.math.BigDecimal;

/**
 * Created by Administrator on 2017/9/25.
 */

public interface DataSource {

    void phoneCode(String phone, String country, DataCallback dataCallback);

    void emailCode(String email, DataCallback dataCallback);

    void signUpByPhone(String phone, String username, String password, String country, String code, String tuijianma, String challenge, String validate, String seccode, DataCallback dataCallback);

    void signUpByEmail(String email, String password, String tuijian2, String country, String challenge, String validate, String seccode, DataCallback dataCallback);

    void login(String username, String password, String challenge, String validate, String seccode, String code,String country, DataCallback dataCallback);

    void KData(String symbol, Long from, Long to, String resolution, DataCallback dataCallback);

    void KData_Constract(String symbol, Long from, Long to, String resolution, DataCallback dataCallback);

    void KData_ConstractForBi(String symbol, Long from, Long to, String resolution, DataCallback dataCallback);

    void allCurrency(DataCallback dataCallback);

    void allHomeCurrency(DataCallback dataCallback);

    void find(String token, DataCallback dataCallback);

    void delete(String token, String symbol, DataCallback dataCallback);

    void add(String token, String symbol, DataCallback dataCallback);

    void exChange(String token, String symbol, String price, String amount, String direction, String type, DataCallback dataCallback);

    void wallet(String token, String coinName, DataCallback dataCallback);

    void all(String localCurrency,DataCallback dataCallback);

    void advertise(int pageNo, int pageSize, String advertiseType, String id,String country,String unit, DataCallback dataCallback);

    void country(DataCallback dataCallback);

    void create(String token, String price, String advertiseType, String coinId, String minLimit, String maxLimit, int timeLimit, String countryZhName, String priceType, String premiseRate, String remark, String number, String pay, String jyPassword, String auto, String autoword, DataCallback dataCallback);

    void uploadBase64Pic(String token, String base64Data, DataCallback dataCallback);

    void name(String token, String realName, String idCard, String idCardFront, String idCardBack, String handHeldIdCard, DataCallback dataCallback);

    void accountPwd(String token, String jyPassword, DataCallback dataCallback);

    void allAds(String token, DataCallback dataCallback);

    void release(String token, int id, DataCallback dataCallback);

    void deleteAds(String token, int id, DataCallback dataCallback);

    void offShelf(String token, int id, DataCallback dataCallback);

    void adDetail(String token, int id, DataCallback dataCallback);

    void updateAd(String token, int id, String price, String advertiseType, String coinId, String minLimit, String maxLimit, int timeLimit, String countryZhName, String priceType, String premiseRate, String remark, String number, String pay, String jyPassword, String auto, String autoword, DataCallback dataCallback);

    void c2cInfo(int id, DataCallback dataCallback);

    void c2cBuy(String token, String id, String coinId, String price, String money, String amount, String remark, String mode, DataCallback dataCallback);

    void c2cSell(String token, String id, String coinId, String price, String money, String amount, String remark, String mode, DataCallback dataCallback);

    void myOrder(String token, int status, int pageNo, int pageSize, DataCallback dataCallback);

    void myWallet(String token, DataCallback dataCallback);

    void myWallet_Constract(String token, DataCallback dataCallback);

    void myWallet_ConstractForBi(String token, DataCallback dataCallback);

    void coinList(String token, DataCallback dataCallback);

    void getSecondWalletList(String token, DataCallback dataCallback);

    void RequesTrans(String token, String unit, String from, String to, String fromWalletId, String toWalletId, String amount, DataCallback dataCallback);

    void RequesTransForBi(String token, String unit, String from, String to, String fromWalletId, String toWalletId, String amount, DataCallback dataCallback);

    void extractinfo(String token, DataCallback dataCallback);

    void extract(String token, String unit, String amount, String fee, String remark, String jyPassword, String address, String code, DataCallback dataCallback);

    void allTransaction(String token, int pageNo, int limit, int memberId, String startTime, String endTime, String symbol, String type, DataCallback dataCallback);

    void safeSetting(String token, DataCallback dataCallback);

    void avatar(String token, String url, DataCallback dataCallback);

    void bindPhone(String token, String phone, String code, String passwrd, String country,String countryCode,DataCallback dataCallback);

    void sendCode(String token, String phone, DataCallback dataCallback);

    void bindEmail(String token, String email, String code, String passwrd, DataCallback dataCallback);

    void sendEmailCode(String token, String email, DataCallback dataCallback);

    void sendEditLoginPwdCode(int sendType,String token, DataCallback dataCallback);

    void editPwd(String token, int codeType,String oldPassword, String newPassword, String code, DataCallback dataCallback);

    void plate(String symbol, DataCallback dataCallback);

    void entrust(String token, int pageSize, int pageNo, String symbol, DataCallback dataCallback);

    void cancleEntrust(String token, String orderId, DataCallback dataCallback);

    void phoneForgotCode(String phone, String challenge, String validate, String seccode, DataCallback dataCallback);

    void forgotPwd(String account, String code, String mode, String password, DataCallback dataCallback);

    void emailForgotCode(String phone, String challenge, String validate, String seccode, DataCallback dataCallback);

    void captch(DataCallback dataCallback);

    void sendChangePhoneCode(String token, DataCallback dataCallback);

    void changePhone(String token, String password, String phone, String code,String country,String countryCode, DataCallback dataCallback);

    void message(int pageNo, int pageSize, DataCallback dataCallback);

    void messageDetail(String id, DataCallback dataCallback);

    void remark(String token, String remark, DataCallback dataCallback);

    void appInfo(DataCallback dataCallback);

    void banners(String sysAdvertiseLocation, DataCallback dataCallback);

    void orderDetail(String token, String orderSn, DataCallback dataCallback);

    void cancle(String token, String orderSn, DataCallback dataCallback);

    void payDone(String token, String orderSn, DataCallback dataCallback);

    void releaseOrder(String token, String orderSn, String jyPassword, DataCallback dataCallback);

    void appeal(String token, String remark, String orderSn, DataCallback dataCallback);

    void editAccountPed(String token, String newPassword, String oldPassword, DataCallback dataCallback);

    void resetAccountPwd(String token, String newPassword, String code, DataCallback dataCallback);

    void resetAccountPwdCode(String token, DataCallback dataCallback);

    void getHistoryMessage(String token, String orderId, int pageNo, int pageSize, DataCallback dataCallback);

    void getEntrustHistory(String token, String symbol, int pageNo, int pageSize, DataCallback dataCallback);

    void getCreditInfo(String token, DataCallback dataCallback);

    void getNewVision(String token, DataCallback dataCallback);

    void getSymbol(DataCallback dataCallback);

    void getAccountSetting(String token, DataCallback dataCallback);

    void getBindBank(String token, String bank, String branch, String jyPassword, String realName, String cardNo, DataCallback dataCallback);

    void getUpdateBank(String token, String bank, String branch, String jyPassword, String realName, String cardNo, DataCallback dataCallback);

    void getBindWeiChat(String token, String wechat, String jyPassword, String realName, String qrCodeUrl, DataCallback dataCallback);

    void getUpdateWeiChat(String token, String wechat, String jyPassword, String realName, String qrCodeUrl, DataCallback dataCallback);

    void getBindAli(String token, String ali, String jyPassword, String realName, String qrCodeUrl, DataCallback dataCallback);

    void getUpdateAli(String token, String ali, String jyPassword, String realName, String qrCodeUrl, DataCallback dataCallback);

    void getCheckMatch(String token, DataCallback dataCallback);

    void getStartMatch(String token, String amount, DataCallback dataCallback);

    void getPromotion(String token, String page, String number, DataCallback dataCallback);

    void getPromotionReward(String token, String page, String number, DataCallback dataCallback);

    void ctcOrderList(String token, int pageNo, int pageSize, DataCallback dataCallback);

    void ctcOrderDetail(String token, Long oid, DataCallback dataCallback);

    void ctcOrderCancel(String token, Long oid, DataCallback dataCallback);

    void ctcOrderPay(String token, Long oid, DataCallback dataCallback);

    void ctcPrice(DataCallback dataCallback);

    void ctcNewOrder(String token, BigDecimal price, BigDecimal amount, String payType, int direction, String unit, String fundpwd, String code, DataCallback dataCallback);

    void ctcSendNewOrderPhoneCode(String token, DataCallback dataCallback);

    void myPromotion(String token, DataCallback dataCallback);


    void getDepositList(String token, DataCallback dataCallback);

    void commitSellerApply(String token, String coinId, String json, DataCallback dataCallback);

    void myWalletUsdt(String token, DataCallback dataCallback);

    void queryActivity(int pageNo, int pageSize,  int step,DataCallback dataCallback);

    void getMyMinings(int pageNo, int pageSize,DataCallback dataCallback);

    void getMyLock(int pageNo, int pageSize,DataCallback dataCallback);

    void getParticipated(int pageNo, int pageSize,DataCallback dataCallback);

    void getActivityDetail(String id,DataCallback dataCallback);

    void getAssetWallet(String coinName,DataCallback dataCallback);

    void getMemberRecords(String activityId,DataCallback dataCallback);

    void sendActivityCode(DataCallback dataCallback);

    void activityAttend(String amount,String activityId,String code,String aims,DataCallback dataCallback);

    void getMyRecord(int pageNo,int pageSize,DataCallback dataCallback);


    void chargeAddress(String token, String coinprotocol, DataCallback dataCallback);

    void coinBalance(String token, String coin, DataCallback dataCallback);

    // 参数：coinName 币种名称，coinprotocol 协议ID，address 提币的地址，money 提币的金额，payPwd 资金密码
    void withdraw(String token, String coinName, String coinprotocol, String address, String money, String pwd,String code,String codeType, DataCallback dataCallback);


    //生成谷歌认证码
    void sendgoogle(String token, DataCallback dataCallback);

    //绑定google
    void googleAuth(String token,String codes,String secret, DataCallback dataCallback);

    //验证google
    void yzgoogle(String token,String codes,DataCallback dataCallback);

    //google解绑
    void jcgoogle(String token,String codes,String password,DataCallback dataCallback);

    //查询收款方式记录（已创建收款方式列表）
    void getRecords(String token,DataCallback dataCallback);

    //获取收款方式列表 （收款方式类型）
    void getPaymentList(String token,DataCallback dataCallback);

    //获取收款方式配置
    void findPaymentTypeConfigById(String token,String id,DataCallback dataCallback);

    //保存收款方式
    void saveOrUpdate(String token,String id,String type,String field_1, String field_2, String field_3, String field_4, String field_5, String field_6, String field_7,DataCallback dataCallback);

    //删除收款方式记录
    void delRecordById(String token,String id,DataCallback dataCallback);

    void getCoins(String token,DataCallback dataCallback);

    void getCoinsByUnit(String token,String unit,DataCallback dataCallback);

    void getCoinBalance(String token,String coinName,DataCallback dataCallback);

    void getPrice(String token,String fromUnit,String toUnit,DataCallback dataCallback);



    //定期活动列表
    void activityList(String token,int pageNo, int pageSize, DataCallback dataCallback);

    //定期活动详情
    void activityDetail(String token,String id, DataCallback dataCallback);

    //创建定期订单
    void lockedAdd(String token,String id,String amount, DataCallback dataCallback);


    //定投活动列表
    void fixedVoteList(String token,int pageNo, int pageSize, DataCallback dataCallback);

    //定投活动详情
    void fixedVoteDetail(String token,String id, DataCallback dataCallback);

    //创建定投计划
    void fixedVoteAdd(String token,String aid,String startTime,String cycle,String amount, DataCallback dataCallback);


    //获取进行中定期订单
    void goingOrderList(String token,int pageNo, int pageSize, DataCallback dataCallback);

    //获取完成的定期订单
    void doneOrderList(String token,int pageNo, int pageSize, DataCallback dataCallback);

    //获取完成的定投订单
    void autoInvestOrderList(String token,int pageNo, int pageSize, DataCallback dataCallback);

    //获取计划列表
    void planList(String token,int pageNo, int pageSize, DataCallback dataCallback);

    //更新定投计划状态
    void planUpdateStatus(String token,String id,String status,DataCallback dataCallback);

    //获取定投计划详情
    void planDetail(String token,String id,DataCallback dataCallback);

    void assetsTotal(String token,DataCallback dataCallback);

    interface DataCallback {

        void onDataLoaded(Object obj);

        void onDataNotAvailable(Integer code, String toastMessage);
    }
}
