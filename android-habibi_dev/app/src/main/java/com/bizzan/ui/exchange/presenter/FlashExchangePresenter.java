package com.bizzan.ui.exchange.presenter;

import android.util.Log;

import com.bizzan.R;
import com.bizzan.app.MyApplication;
import com.bizzan.app.UrlFactory;
import com.bizzan.data.DataSource;
import com.bizzan.entity.QueryActivityBean;
import com.bizzan.ui.exchange.data.ConvertCoinsBean;
import com.bizzan.ui.innovation.presenter.InnovationContract;
import com.bizzan.ui.wallet.OverturnActivity;
import com.bizzan.utils.SharedPreferenceInstance;
import com.bizzan.utils.WonderfulLogUtils;
import com.bizzan.utils.okhttp.StringCallback;
import com.bizzan.utils.okhttp.WonderfulOkhttpUtils;
import com.google.gson.Gson;

import org.json.JSONException;
import org.json.JSONObject;

import java.math.BigDecimal;

import okhttp3.Request;

public class FlashExchangePresenter implements FlashExchangeContract.Presenter {

    private final DataSource dataRepository;
    private final FlashExchangeContract.View view;

    public FlashExchangePresenter(DataSource dataRepository, FlashExchangeContract.View view) {
        this.dataRepository = dataRepository;
        this.view = view;
        view.setPresenter(this);
    }

    @Override
    public void getCoins(String token) {
        view.displayLoadingPopup();
        dataRepository.getCoins(token,new DataSource.DataCallback() {
            @Override
            public void onDataLoaded(Object obj) {
                view.hideLoadingPopup();
                Gson gson = new Gson();
                ConvertCoinsBean convertCoinsBean = gson.fromJson(obj.toString(), ConvertCoinsBean.class);
                view.getCoinsSuccess(convertCoinsBean);
            }

            @Override
            public void onDataNotAvailable(Integer code, String toastMessage) {
                view.hideLoadingPopup();
                view.getCoinsFail(code, toastMessage);
            }
        });
    }

    @Override
    public void getCoinsByUnit(String token,String unit) {
        view.displayLoadingPopup();
        dataRepository.getCoinsByUnit(token,unit,new DataSource.DataCallback() {
            @Override
            public void onDataLoaded(Object obj) {
                view.hideLoadingPopup();
                Gson gson = new Gson();
                ConvertCoinsBean convertCoinsBean = gson.fromJson(obj.toString(), ConvertCoinsBean.class);
                view.getCoinsByUnitSuccess(convertCoinsBean);
            }

            @Override
            public void onDataNotAvailable(Integer code, String toastMessage) {
                view.hideLoadingPopup();
                view.getCoinsByUnitFail(code, toastMessage);
            }
        });
    }

    @Override
    public void getCoinBalance(String token, String coinName) {
        dataRepository.getCoinBalance(token,coinName,new DataSource.DataCallback() {
            @Override
            public void onDataLoaded(Object obj) {
                view.hideLoadingPopup();
                view.getCoinBalanceSuccess(obj.toString());
            }

            @Override
            public void onDataNotAvailable(Integer code, String toastMessage) {
                view.hideLoadingPopup();
                view.getCoinBalanceFail(code, toastMessage);
            }
        });
    }

    @Override
    public void getPrice(String token,String fromUnit, String toUnit) {
        dataRepository.getPrice(token,fromUnit,toUnit,new DataSource.DataCallback() {
            @Override
            public void onDataLoaded(Object obj) {
                view.hideLoadingPopup();
                view.getPriceSuccess(obj.toString());
            }

            @Override
            public void onDataNotAvailable(Integer code, String toastMessage) {
                view.hideLoadingPopup();
                view.getPriceFail(code, toastMessage);
            }
        });
    }
}
