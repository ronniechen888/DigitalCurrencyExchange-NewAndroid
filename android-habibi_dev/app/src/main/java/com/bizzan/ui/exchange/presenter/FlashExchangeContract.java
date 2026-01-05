package com.bizzan.ui.exchange.presenter;

import com.bizzan.base.Contract;
import com.bizzan.ui.exchange.data.ConvertCoinsBean;

public interface FlashExchangeContract {

    interface View extends Contract.BaseView<Presenter> {

        void getCoinsSuccess(ConvertCoinsBean obj);
        void getCoinsFail(Integer code, String toastMessage);

        void getCoinsByUnitSuccess(ConvertCoinsBean obj);
        void getCoinsByUnitFail(Integer code, String toastMessage);

        void getCoinBalanceSuccess(String obj);
        void getCoinBalanceFail(Integer code, String toastMessage);


        void getPriceSuccess(String obj);
        void getPriceFail(Integer code, String toastMessage);
    }

    interface Presenter extends Contract.BasePresenter {
        void getCoins(String token);
        void getCoinsByUnit(String token,String unit);
        void getCoinBalance(String token,String coinName);
        void getPrice(String token,String fromUnit,String toUnit);
    }
}
