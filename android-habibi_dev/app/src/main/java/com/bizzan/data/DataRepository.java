package com.bizzan.data;

import java.math.BigDecimal;

/**
 * Created by Administrator on 2017/9/25.
 */
public class DataRepository implements DataSource {
    private static DataRepository INSTANCE = null;
    private final DataSource mRemoteDataSource;
    private final DataSource mLocalDataSource;
    private boolean isLocal = false;

    private DataRepository(DataSource mRemoteDataSource, DataSource mLocalDataSource) {
        this.mRemoteDataSource = mRemoteDataSource;
        this.mLocalDataSource = mLocalDataSource;
    }

    public static DataRepository getInstance(DataSource mRemoteDataSource, DataSource mLocalDataSource) {
        if (INSTANCE == null) INSTANCE = new DataRepository(mRemoteDataSource, mLocalDataSource);
        return INSTANCE;
    }

    @Override
    public void phoneCode(String phone, String country, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.phoneCode(phone, country, dataCallback);
        else mRemoteDataSource.phoneCode(phone, country, dataCallback);
    }

    @Override
    public void emailCode(String email,  DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.emailCode(email, dataCallback);
        else mRemoteDataSource.emailCode(email, dataCallback);
    }

    @Override
    public void signUpByPhone(String phone, String username, String password, String country, String code,String tuijianma,String challenge, String validate, String seccode, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.signUpByPhone(phone, username, password, country, code,tuijianma,challenge,validate,seccode, dataCallback);
        else mRemoteDataSource.signUpByPhone(phone, username, password, country, code,tuijianma, challenge,validate,seccode,dataCallback);
    }

    @Override
    public void signUpByEmail(String email,String password,String tuijian2, String country, String challenge, String validate, String seccode, DataCallback dataCallback) {
        if (isLocal)
            mLocalDataSource.signUpByEmail(email, password, tuijian2,country, challenge, validate, seccode, dataCallback);
        else mRemoteDataSource.signUpByEmail(email, password, tuijian2,country, challenge, validate, seccode, dataCallback);
    }

    @Override
    public void login(String username, String password, String challenge, String validate, String seccode, String code,String country, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.login(username, password, challenge, validate, seccode, code,country,dataCallback);
        else mRemoteDataSource.login(username, password, challenge, validate, seccode, code,country,dataCallback);
    }




    @Override
    public void KData(String symbol, Long from, Long to, String resolution, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.KData(symbol, from, to, resolution, dataCallback);
        else mRemoteDataSource.KData(symbol, from, to, resolution, dataCallback);
    }

    @Override
    public void KData_Constract(String symbol, Long from, Long to, String resolution, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.KData_Constract(symbol, from, to, resolution, dataCallback);
        else mRemoteDataSource.KData_Constract(symbol, from, to, resolution, dataCallback);
    }

    @Override
    public void KData_ConstractForBi(String symbol, Long from, Long to, String resolution, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.KData_ConstractForBi(symbol, from, to, resolution, dataCallback);
        else mRemoteDataSource.KData_ConstractForBi(symbol, from, to, resolution, dataCallback);
    }

    @Override
    public void allCurrency(DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.allCurrency(dataCallback);
        else mRemoteDataSource.allCurrency(dataCallback);
    }

    @Override
    public void allHomeCurrency(DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.allHomeCurrency(dataCallback);
        else mRemoteDataSource.allHomeCurrency(dataCallback);
    }

    @Override
    public void find(String token, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.find(token, dataCallback);
        else mRemoteDataSource.find(token, dataCallback);
    }

    @Override
    public void delete(String token, String symbol, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.delete(token, symbol, dataCallback);
        else mRemoteDataSource.delete(token, symbol, dataCallback);
    }

    @Override
    public void add(String token, String symbol, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.add(token, symbol, dataCallback);
        else mRemoteDataSource.add(token, symbol, dataCallback);
    }

    @Override
    public void exChange(String token, String symbol, String price, String amount, String direction, String type, DataCallback dataCallback) {
        if (isLocal)
            mLocalDataSource.exChange(token, symbol, price, amount, direction, type, dataCallback);
        else
            mRemoteDataSource.exChange(token, symbol, price, amount, direction, type, dataCallback);
    }

    @Override
    public void wallet(String token, String coinName, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.wallet(token, coinName, dataCallback);
        else mRemoteDataSource.wallet(token, coinName, dataCallback);
    }

    @Override
    public void all(String currency,DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.all(currency,dataCallback);
        else mRemoteDataSource.all(currency,dataCallback);
    }

    @Override
    public void advertise(int pageNo, int pageSize, String advertiseType, String id,String country,String unit, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.advertise(pageNo, pageSize, advertiseType, id, country,unit,dataCallback);
        else mRemoteDataSource.advertise(pageNo, pageSize, advertiseType, id, country,unit,dataCallback);
    }

    @Override
    public void country(DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.country(dataCallback);
        else mRemoteDataSource.country(dataCallback);
    }

    @Override
    public void create(String token, String price, String advertiseType, String coinId, String minLimit, String maxLimit, int timeLimit, String countryZhName, String priceType, String premiseRate, String remark, String number, String pay, String jyPassword, String auto, String autoword, DataCallback dataCallback) {
        if (isLocal)
            mLocalDataSource.create(token, price, advertiseType, coinId, minLimit, maxLimit, timeLimit, countryZhName
                    , priceType, premiseRate, remark, number, pay, jyPassword, auto, autoword, dataCallback);
        else
            mRemoteDataSource.create(token, price, advertiseType, coinId, minLimit, maxLimit, timeLimit, countryZhName
                    , priceType, premiseRate, remark, number, pay, jyPassword, auto, autoword, dataCallback);
    }

    @Override
    public void uploadBase64Pic(String token, String base64Data, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.uploadBase64Pic(token, base64Data, dataCallback);
        else mRemoteDataSource.uploadBase64Pic(token, base64Data, dataCallback);
    }

    @Override
    public void name(String token, String realName, String idCard, String idCardFront, String idCardBack, String handHeldIdCard, DataCallback dataCallback) {
        if (isLocal)
            mLocalDataSource.name(token, realName, idCard, idCardFront, idCardBack, handHeldIdCard, dataCallback);
        else
            mRemoteDataSource.name(token, realName, idCard, idCardFront, idCardBack, handHeldIdCard, dataCallback);
    }

    @Override
    public void accountPwd(String token, String jyPassword, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.accountPwd(token, jyPassword, dataCallback);
        else mRemoteDataSource.accountPwd(token, jyPassword, dataCallback);
    }

    @Override
    public void allAds(String token, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.allAds(token, dataCallback);
        else mRemoteDataSource.allAds(token, dataCallback);
    }

    @Override
    public void release(String token, int id, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.release(token, id, dataCallback);
        else mRemoteDataSource.release(token, id, dataCallback);
    }

    @Override
    public void deleteAds(String token, int id, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.deleteAds(token, id, dataCallback);
        else mRemoteDataSource.deleteAds(token, id, dataCallback);
    }

    @Override
    public void offShelf(String token, int id, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.offShelf(token, id, dataCallback);
        else mRemoteDataSource.offShelf(token, id, dataCallback);
    }

    @Override
    public void adDetail(String token, int id, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.adDetail(token, id, dataCallback);
        else mRemoteDataSource.adDetail(token, id, dataCallback);
    }

    @Override
    public void updateAd(String token, int id, String price, String advertiseType, String coinId, String minLimit, String maxLimit, int timeLimit, String countryZhName, String priceType, String premiseRate, String remark, String number, String pay, String jyPassword, String auto, String autoword, DataCallback dataCallback) {
        if (isLocal)
            mLocalDataSource.updateAd(token, id, price, advertiseType, coinId, minLimit, maxLimit, timeLimit, countryZhName, priceType, premiseRate, remark, number, pay, jyPassword, auto, autoword, dataCallback);
        else
            mRemoteDataSource.updateAd(token, id, price, advertiseType, coinId, minLimit, maxLimit, timeLimit, countryZhName, priceType, premiseRate, remark, number, pay, jyPassword, auto, autoword, dataCallback);
    }

    @Override
    public void c2cInfo(int id, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.c2cInfo(id, dataCallback);
        else mRemoteDataSource.c2cInfo(id, dataCallback);
    }

    @Override
    public void c2cBuy(String token, String id, String coinId, String price, String money, String amount, String remark, String mode, DataCallback dataCallback) {
        if (isLocal)
            mLocalDataSource.c2cBuy(token, id, coinId, price, money, amount, remark, mode, dataCallback);
        else
            mRemoteDataSource.c2cBuy(token, id, coinId, price, money, amount, remark, mode, dataCallback);
    }

    @Override
    public void c2cSell(String token, String id, String coinId, String price, String money, String amount, String remark, String mode, DataCallback dataCallback) {
        if (isLocal)
            mLocalDataSource.c2cSell(token, id, coinId, price, money, amount, remark, mode, dataCallback);
        else
            mRemoteDataSource.c2cSell(token, id, coinId, price, money, amount, remark, mode, dataCallback);

    }

    @Override
    public void myOrder(String token, int status, int pageNo, int pageSize, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.myOrder(token, status, pageNo, pageSize, dataCallback);
        else mRemoteDataSource.myOrder(token, status, pageNo, pageSize, dataCallback);
    }

    @Override
    public void myWallet(String token, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.myWallet(token, dataCallback);
        else mRemoteDataSource.myWallet(token, dataCallback);
    }

    @Override
    public void myWallet_Constract(String token, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.myWallet_Constract(token, dataCallback);
        else mRemoteDataSource.myWallet_Constract(token, dataCallback);
    }

    @Override
    public void myWallet_ConstractForBi(String token, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.myWallet_ConstractForBi(token, dataCallback);
        else mRemoteDataSource.myWallet_ConstractForBi(token, dataCallback);
    }

    @Override
    public void coinList(String token, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.coinList(token, dataCallback);
        else mRemoteDataSource.coinList(token, dataCallback);
    }

    @Override
    public void getSecondWalletList(String token, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.getSecondWalletList(token, dataCallback);
        else mRemoteDataSource.getSecondWalletList(token, dataCallback);
    }

    @Override
    public void RequesTrans(String token, String unit, String from, String to, String fromWalletId, String toWalletId, String amount, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.RequesTrans(token, unit,from,to,fromWalletId,toWalletId,amount,dataCallback);
        else mRemoteDataSource.RequesTrans(token, unit,from,to,fromWalletId,toWalletId,amount, dataCallback);
    }

    @Override
    public void RequesTransForBi(String token, String unit, String from, String to, String fromWalletId, String toWalletId, String amount, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.RequesTransForBi(token, unit,from,to,fromWalletId,toWalletId,amount,dataCallback);
        else mRemoteDataSource.RequesTransForBi(token, unit,from,to,fromWalletId,toWalletId,amount, dataCallback);
    }

    @Override
    public void extractinfo(String token, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.extractinfo(token, dataCallback);
        else mRemoteDataSource.extractinfo(token, dataCallback);
    }

    @Override
    public void extract(String token, String unit, String amount, String fee, String remark, String jyPassword, String address, String code,DataCallback dataCallback) {
        if (isLocal)
            mLocalDataSource.extract(token, unit, amount, fee, remark, jyPassword, address,code, dataCallback);
        else
            mRemoteDataSource.extract(token, unit, amount, fee, remark, jyPassword, address,code, dataCallback);
    }

    @Override
    public void allTransaction(String token, int pageNo, int limit,int memberId,String startTime,String endTime,String symbol,String type, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.allTransaction(token, pageNo, limit, memberId,startTime,endTime,symbol,type,dataCallback);
        else mRemoteDataSource.allTransaction(token, pageNo, limit,memberId,startTime,endTime,symbol,type, dataCallback);
    }

    @Override
    public void safeSetting(String token, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.safeSetting(token, dataCallback);
        else mRemoteDataSource.safeSetting(token, dataCallback);
    }

    @Override
    public void avatar(String token, String url, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.avatar(token, url, dataCallback);
        else mRemoteDataSource.avatar(token, url, dataCallback);
    }

    @Override
    public void bindPhone(String token, String phone, String code, String password, String country,String countryCode,DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.bindPhone(token, phone, code, password,country, countryCode,dataCallback);
        else mRemoteDataSource.bindPhone(token, phone, code, password,country, countryCode,dataCallback);
    }

    @Override
    public void sendCode(String token, String phone, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.sendCode(token, phone, dataCallback);
        else mRemoteDataSource.sendCode(token, phone, dataCallback);
    }

    @Override
    public void bindEmail(String token, String email, String code, String password, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.bindEmail(token, email, code, password, dataCallback);
        else mRemoteDataSource.bindEmail(token, email, code, password, dataCallback);
    }

    @Override
    public void sendEmailCode(String token, String email, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.sendEmailCode(token, email, dataCallback);
        else mRemoteDataSource.sendEmailCode(token, email, dataCallback);
    }

    @Override
    public void sendEditLoginPwdCode(int sendType,String token, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.sendEditLoginPwdCode(sendType,token, dataCallback);
        else mRemoteDataSource.sendEditLoginPwdCode(sendType,token, dataCallback);
    }

    @Override
    public void editPwd(String token, int codeType,String oldPassword, String newPassword, String code, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.editPwd(token,codeType, oldPassword, newPassword, code, dataCallback);
        else mRemoteDataSource.editPwd(token, codeType,oldPassword, newPassword, code, dataCallback);
    }

    @Override
    public void plate(String symbol, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.plate(symbol, dataCallback);
        else mRemoteDataSource.plate(symbol, dataCallback);
    }

    @Override
    public void entrust(String token, int pageSize, int pageNo, String symbol, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.entrust(token, pageSize, pageNo, symbol, dataCallback);
        else mRemoteDataSource.entrust(token, pageSize, pageNo, symbol, dataCallback);
    }

    @Override
    public void cancleEntrust(String token, String orderId, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.cancleEntrust(token, orderId, dataCallback);
        else mRemoteDataSource.cancleEntrust(token, orderId, dataCallback);
    }

    @Override
    public void phoneForgotCode(String phone, String challenge, String validate, String seccode, DataCallback dataCallback) {
        if (isLocal)
            mLocalDataSource.phoneForgotCode(phone, challenge, validate, seccode, dataCallback);
        else
            mRemoteDataSource.phoneForgotCode(phone, challenge, validate, seccode, dataCallback);
    }

    @Override
    public void forgotPwd(String account, String code, String mode, String password, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.forgotPwd(account, code, mode, password, dataCallback);
        else mRemoteDataSource.forgotPwd(account, code, mode, password, dataCallback);
    }

    @Override
    public void emailForgotCode(String email, String challenge, String validate, String seccode, DataCallback dataCallback) {
        if (isLocal)
            mLocalDataSource.emailForgotCode(email, challenge, validate, seccode, dataCallback);
        else
            mRemoteDataSource.emailForgotCode(email, challenge, validate, seccode, dataCallback);
    }

    @Override
    public void captch(DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.captch(dataCallback);
        else mRemoteDataSource.captch(dataCallback);
    }

    @Override
    public void sendChangePhoneCode(String token, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.sendChangePhoneCode(token, dataCallback);
        else mRemoteDataSource.sendChangePhoneCode(token, dataCallback);
    }

    @Override
    public void changePhone(String token, String password, String phone, String code, String country,String countryCode,DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.changePhone(token, password, phone, code, country,countryCode,dataCallback);
        else mRemoteDataSource.changePhone(token, password, phone, code,  country,countryCode,dataCallback);
    }

    @Override
    public void message(int pageNo, int pageSize, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.message(pageNo, pageSize, dataCallback);
        else mRemoteDataSource.message(pageNo, pageSize, dataCallback);
    }

    @Override
    public void messageDetail(String id, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.messageDetail(id, dataCallback);
        else mRemoteDataSource.messageDetail(id, dataCallback);
    }

    @Override
    public void remark(String token, String remark, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.remark(token, remark, dataCallback);
        else mRemoteDataSource.remark(token, remark, dataCallback);
    }

    @Override
    public void appInfo(DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.appInfo(dataCallback);
        else mRemoteDataSource.appInfo(dataCallback);
    }

    @Override
    public void banners(String sysAdvertiseLocation, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.banners(sysAdvertiseLocation, dataCallback);
        else mRemoteDataSource.banners(sysAdvertiseLocation, dataCallback);
    }

    @Override
    public void orderDetail(String token, String orderSn, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.orderDetail(token, orderSn, dataCallback);
        else mRemoteDataSource.orderDetail(token, orderSn, dataCallback);
    }

    @Override
    public void cancle(String token, String orderSn, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.cancle(token, orderSn, dataCallback);
        else mRemoteDataSource.cancle(token, orderSn, dataCallback);
    }

    @Override
    public void payDone(String token, String orderSn, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.payDone(token, orderSn, dataCallback);
        else mRemoteDataSource.payDone(token, orderSn, dataCallback);
    }

    @Override
    public void releaseOrder(String token, String orderSn, String jyPassword, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.releaseOrder(token, orderSn, jyPassword, dataCallback);
        else mRemoteDataSource.releaseOrder(token, orderSn, jyPassword, dataCallback);
    }

    @Override
    public void appeal(String token, String remark, String orderSn, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.appeal(token, remark, orderSn, dataCallback);
        else mRemoteDataSource.appeal(token, remark, orderSn, dataCallback);
    }

    @Override
    public void editAccountPed(String token, String newPassword, String oldPassword, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.editAccountPed(token, newPassword, oldPassword, dataCallback);
        else mRemoteDataSource.editAccountPed(token, newPassword, oldPassword, dataCallback);
    }

    @Override
    public void resetAccountPwd(String token, String newPassword, String code, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.resetAccountPwd(token, newPassword, code, dataCallback);
        else mRemoteDataSource.resetAccountPwd(token, newPassword, code, dataCallback);
    }

    @Override
    public void resetAccountPwdCode(String token, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.resetAccountPwdCode(token, dataCallback);
        else mRemoteDataSource.resetAccountPwdCode(token, dataCallback);
    }

    @Override
    public void getHistoryMessage(String token, String orderId, int pageNo, int pageSize,DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.getHistoryMessage(token,orderId, pageNo,pageSize,dataCallback);
        else mRemoteDataSource.getHistoryMessage(token,orderId,pageNo,pageSize,dataCallback);
    }

    @Override
    public void getEntrustHistory(String token, String symbol, int pageNo, int pageSize, DataCallback dataCallback) {
        if (isLocal)
            mLocalDataSource.getEntrustHistory(token, symbol, pageNo, pageSize, dataCallback);
        else mRemoteDataSource.getEntrustHistory(token, symbol, pageNo, pageSize, dataCallback);
    }

    @Override
    public void getCreditInfo(String token, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.getCreditInfo(token, dataCallback);
        else mRemoteDataSource.getCreditInfo(token, dataCallback);
    }

    @Override
    public void getNewVision(String token, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.getNewVision(token, dataCallback);
        else mRemoteDataSource.getNewVision(token, dataCallback);
    }

    @Override
    public void getSymbol(DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.getSymbol(dataCallback);
        else mRemoteDataSource.getSymbol(dataCallback);
    }

    @Override
    public void getAccountSetting(String token, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.getAccountSetting(token,dataCallback);
        else mRemoteDataSource.getAccountSetting(token,dataCallback);
    }

    @Override
    public void getBindBank(String token, String bank, String branch, String jyPassword, String realName, String cardNo, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.getBindBank(token,bank,branch,jyPassword,realName,cardNo,dataCallback);
        else mRemoteDataSource.getBindBank(token,bank,branch,jyPassword,realName,cardNo,dataCallback);
    }

    @Override
    public void getUpdateBank(String token, String bank, String branch, String jyPassword, String realName, String cardNo, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.getUpdateBank(token,bank,branch,jyPassword,realName,cardNo,dataCallback);
        else mRemoteDataSource.getUpdateBank(token,bank,branch,jyPassword,realName,cardNo,dataCallback);
    }

    @Override
    public void getBindWeiChat(String token, String wechat, String jyPassword, String realName, String qrCodeUrl, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.getBindWeiChat(token,wechat,jyPassword,realName,qrCodeUrl,dataCallback);
        else mRemoteDataSource.getBindWeiChat(token,wechat,jyPassword,realName,qrCodeUrl,dataCallback);
    }

    @Override
    public void getUpdateWeiChat(String token, String wechat, String jyPassword, String realName, String qrCodeUrl, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.getUpdateWeiChat(token,wechat,jyPassword,realName,qrCodeUrl,dataCallback);
        else mRemoteDataSource.getUpdateWeiChat(token,wechat,jyPassword,realName,qrCodeUrl,dataCallback);
    }

    @Override
    public void getBindAli(String token, String ali, String jyPassword, String realName, String qrCodeUrl, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.getBindAli(token,ali,jyPassword,realName,qrCodeUrl,dataCallback);
        else mRemoteDataSource.getBindAli(token,ali,jyPassword,realName,qrCodeUrl,dataCallback);
    }

    @Override
    public void getUpdateAli(String token, String ali, String jyPassword, String realName, String qrCodeUrl, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.getUpdateAli(token,ali,jyPassword,realName,qrCodeUrl,dataCallback);
        else mRemoteDataSource.getUpdateAli(token,ali,jyPassword,realName,qrCodeUrl,dataCallback);
    }

    @Override
    public void getCheckMatch(String token, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.getCheckMatch(token,dataCallback);
        else mRemoteDataSource.getCheckMatch(token,dataCallback);
    }

    @Override
    public void getStartMatch(String token, String amount, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.getStartMatch(token,amount,dataCallback);
        else mRemoteDataSource.getStartMatch(token,amount,dataCallback);
    }

    @Override
    public void getPromotion(String token,String page,String number, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.getPromotion(token,page,number,dataCallback);
        else mRemoteDataSource.getPromotion(token,page,number,dataCallback);
    }

    @Override
    public void getPromotionReward(String token,String page,String number, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.getPromotionReward(token,page,number,dataCallback);
        else mRemoteDataSource.getPromotionReward(token,page,number,dataCallback);
    }

    // C2C交易处理接口（承兑商版）
    @Override
    public void ctcOrderDetail(String token, Long oid, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.ctcOrderDetail(token, oid, dataCallback);
        else mRemoteDataSource.ctcOrderDetail(token, oid, dataCallback);
    }

    @Override
    public void ctcOrderList(String token, int pageNo, int pageSize, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.ctcOrderList(token, pageNo, pageSize, dataCallback);
        else mRemoteDataSource.ctcOrderList(token, pageNo, pageSize, dataCallback);
    }

    @Override
    public void ctcOrderCancel(String token, Long oid, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.ctcOrderCancel(token, oid, dataCallback);
        else mRemoteDataSource.ctcOrderCancel(token, oid, dataCallback);
    }

    @Override
    public void ctcOrderPay(String token, Long oid, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.ctcOrderPay(token, oid, dataCallback);
        else mRemoteDataSource.ctcOrderPay(token, oid, dataCallback);
    }

    @Override
    public void ctcPrice(DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.ctcPrice(dataCallback);
        else mRemoteDataSource.ctcPrice(dataCallback);
    }

    @Override
    public void ctcNewOrder(String token, BigDecimal price, BigDecimal amount, String payType, int direction, String unit, String fundpwd, String code, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.ctcNewOrder(token, price, amount, payType, direction, unit, fundpwd, code, dataCallback);
        else mRemoteDataSource.ctcNewOrder(token, price, amount, payType, direction, unit, fundpwd, code, dataCallback);
    }

    @Override
    public void ctcSendNewOrderPhoneCode(String token, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.ctcSendNewOrderPhoneCode(token, dataCallback);
        else mRemoteDataSource.ctcSendNewOrderPhoneCode(token, dataCallback);
    }

    @Override
    public void getDepositList(String token, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.getDepositList(token,  dataCallback);
        else mRemoteDataSource.getDepositList(token,  dataCallback);
    }

    @Override
    public void commitSellerApply(String token, String coinId, String json, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.commitSellerApply(token, coinId, json, dataCallback);
        else mRemoteDataSource.commitSellerApply(token, coinId, json, dataCallback);
    }

    @Override
    public void myWalletUsdt(String token, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.myWalletUsdt(token, dataCallback);
        else mRemoteDataSource.myWalletUsdt(token, dataCallback);
    }

    @Override
    public void myPromotion(String token, DataCallback dataCallback){
        if (isLocal) mLocalDataSource.myPromotion(token, dataCallback);
        else mRemoteDataSource.myPromotion(token, dataCallback);
    }

    @Override
    public void queryActivity(int pageNo, int pageSize, int step, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.queryActivity(pageNo,pageSize, step,dataCallback);
        else mRemoteDataSource.queryActivity(pageNo,pageSize, step, dataCallback);
    }

    @Override
    public void getMyMinings(int pageNo, int pageSize, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.getMyMinings(pageNo,pageSize,dataCallback);
        else mRemoteDataSource.getMyMinings(pageNo,pageSize, dataCallback);
    }

    @Override
    public void getMyLock(int pageNo, int pageSize, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.getMyLock(pageNo,pageSize,dataCallback);
        else mRemoteDataSource.getMyLock(pageNo,pageSize, dataCallback);
    }

    @Override
    public void getParticipated(int pageNo, int pageSize, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.getParticipated(pageNo,pageSize,dataCallback);
        else mRemoteDataSource.getParticipated(pageNo,pageSize, dataCallback);
    }

    @Override
    public void getActivityDetail(String id,DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.getActivityDetail(id,dataCallback);
        else mRemoteDataSource.getActivityDetail(id,dataCallback);
    }

    @Override
    public void getAssetWallet(String coinName,DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.getAssetWallet(coinName,dataCallback);
        else mRemoteDataSource.getAssetWallet(coinName,dataCallback);
    }

    @Override
    public void getMemberRecords(String activityId,DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.getMemberRecords(activityId,dataCallback);
        else mRemoteDataSource.getMemberRecords(activityId,dataCallback);
    }

    @Override
    public void sendActivityCode(DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.sendActivityCode(dataCallback);
        else mRemoteDataSource.sendActivityCode(dataCallback);
    }

    @Override
    public void activityAttend(String amount, String activityId, String code, String aims, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.activityAttend(amount, activityId, code, aims,dataCallback);
        else mRemoteDataSource.activityAttend(amount, activityId, code, aims,dataCallback);
    }

    @Override
    public void getMyRecord(int pageNo, int pageSize, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.getMyRecord(pageNo, pageSize, dataCallback);
        else mRemoteDataSource.getMyRecord(pageNo, pageSize,dataCallback);
    }

    @Override
    public void chargeAddress(String token, String coinprotocol, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.chargeAddress(token, coinprotocol, dataCallback);
        else mRemoteDataSource.chargeAddress(token, coinprotocol, dataCallback);
    }

    @Override
    public void coinBalance(String token, String coin, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.coinBalance(token, coin, dataCallback);
        else mRemoteDataSource.coinBalance(token, coin, dataCallback);
    }

    @Override
    public void withdraw(String token, String coinName, String coinprotocol, String address, String money, String pwd,String code, String codeType, DataCallback dataCallback) {
        if (isLocal)
            mLocalDataSource.withdraw(token, coinName, coinprotocol, address, money, pwd,code,codeType, dataCallback);
        else
            mRemoteDataSource.withdraw(token, coinName, coinprotocol, address, money, pwd, code,codeType,dataCallback);
    }


    @Override
    public void sendgoogle(String token, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.sendgoogle(token, dataCallback);
        else mRemoteDataSource.sendgoogle(token, dataCallback);
    }

    @Override
    public void googleAuth(String token, String codes, String secret, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.googleAuth(token, codes,secret,dataCallback);
        else mRemoteDataSource.googleAuth(token,codes,secret, dataCallback);
    }

    @Override
    public void yzgoogle(String token, String codes, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.yzgoogle(token, codes,dataCallback);
        else mRemoteDataSource.yzgoogle(token,codes, dataCallback);
    }

    @Override
    public void jcgoogle(String token, String codes, String password, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.jcgoogle(token, codes,password,dataCallback);
        else mRemoteDataSource.jcgoogle(token,codes,password, dataCallback);
    }

    @Override
    public void getRecords(String token, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.getRecords(token,dataCallback);
        else mRemoteDataSource.getRecords(token, dataCallback);
    }

    @Override
    public void getPaymentList(String token, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.getPaymentList(token,dataCallback);
        else mRemoteDataSource.getPaymentList(token, dataCallback);
    }

    @Override
    public void findPaymentTypeConfigById(String token, String id, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.findPaymentTypeConfigById(token,id,dataCallback);
        else mRemoteDataSource.findPaymentTypeConfigById(token, id,dataCallback);
    }

    @Override
    public void saveOrUpdate(String token, String id, String type, String field_1, String field_2, String field_3, String field_4, String field_5, String field_6, String field_7, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.saveOrUpdate(token,id,type,field_1,field_2,field_3,field_4,field_5,field_6,field_7,dataCallback);
        else mRemoteDataSource.saveOrUpdate(token, id,type,field_1,field_2,field_3,field_4,field_5,field_6,field_7,dataCallback);
    }

    @Override
    public void delRecordById(String token, String id, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.delRecordById(token,id,dataCallback);
        else mRemoteDataSource.delRecordById(token, id,dataCallback);
    }

    @Override
    public void getCoins(String token, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.getCoins(token,dataCallback);
        else mRemoteDataSource.getCoins(token,dataCallback);
    }

    @Override
    public void getCoinsByUnit(String token, String unit, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.getCoinsByUnit(token,unit,dataCallback);
        else mRemoteDataSource.getCoinsByUnit(token,unit,dataCallback);
    }

    @Override
    public void getCoinBalance(String token, String coinName, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.getCoinBalance(token,coinName,dataCallback);
        else mRemoteDataSource.getCoinBalance(token,coinName,dataCallback);
    }

    @Override
    public void getPrice(String token,String fromUnit, String toUnit, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.getPrice(token,fromUnit,toUnit,dataCallback);
        else mRemoteDataSource.getPrice(token,fromUnit,toUnit,dataCallback);
    }

    @Override
    public void activityList(String token, int pageNo, int pageSize, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.activityList(token,pageNo,pageSize,dataCallback);
        else mRemoteDataSource.activityList(token,pageNo,pageSize,dataCallback);
    }

    @Override
    public void activityDetail(String token, String id, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.activityDetail(token,id,dataCallback);
        else mRemoteDataSource.activityDetail(token,id,dataCallback);
    }

    @Override
    public void lockedAdd(String token, String id, String amount, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.lockedAdd(token,id,amount,dataCallback);
        else mRemoteDataSource.lockedAdd(token,id,amount,dataCallback);
    }

    @Override
    public void fixedVoteList(String token, int pageNo, int pageSize, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.fixedVoteList(token,pageNo,pageSize,dataCallback);
        else mRemoteDataSource.fixedVoteList(token,pageNo,pageSize,dataCallback);
    }

    @Override
    public void fixedVoteDetail(String token, String id, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.fixedVoteDetail(token,id,dataCallback);
        else mRemoteDataSource.fixedVoteDetail(token,id,dataCallback);
    }

    @Override
    public void fixedVoteAdd(String token, String aid, String startTime, String cycle, String amount, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.fixedVoteAdd(token,aid,startTime,cycle,amount,dataCallback);
        else mRemoteDataSource.fixedVoteAdd(token,aid,startTime,cycle,amount,dataCallback);
    }

    @Override
    public void goingOrderList(String token, int pageNo, int pageSize, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.goingOrderList(token,pageNo,pageSize,dataCallback);
        else mRemoteDataSource.goingOrderList(token,pageNo,pageSize,dataCallback);
    }

    @Override
    public void doneOrderList(String token, int pageNo, int pageSize, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.doneOrderList(token,pageNo,pageSize,dataCallback);
        else mRemoteDataSource.doneOrderList(token,pageNo,pageSize,dataCallback);
    }

    @Override
    public void autoInvestOrderList(String token, int pageNo, int pageSize, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.autoInvestOrderList(token,pageNo,pageSize,dataCallback);
        else mRemoteDataSource.autoInvestOrderList(token,pageNo,pageSize,dataCallback);
    }

    @Override
    public void planList(String token, int pageNo, int pageSize, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.planList(token,pageNo,pageSize,dataCallback);
        else mRemoteDataSource.planList(token,pageNo,pageSize,dataCallback);
    }

    @Override
    public void planUpdateStatus(String token,String id, String status, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.planUpdateStatus(token,id,status,dataCallback);
        else mRemoteDataSource.planUpdateStatus(token,id,status,dataCallback);
    }

    @Override
    public void planDetail(String token, String id, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.planDetail(token,id,dataCallback);
        else mRemoteDataSource.planDetail(token,id,dataCallback);
    }

    @Override
    public void assetsTotal(String token, DataCallback dataCallback) {
        if (isLocal) mLocalDataSource.assetsTotal(token,dataCallback);
        else mRemoteDataSource.assetsTotal(token,dataCallback);
    }
}

