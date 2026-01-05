package com.bizzan.ui.home.presenter;

import com.bizzan.data.DataSource;
import com.bizzan.entity.BannerEntity;
import com.bizzan.entity.Coin;
import com.bizzan.entity.Currency;
import com.bizzan.entity.Favorite;
import com.bizzan.entity.WalletConstract;
import com.bizzan.ui.home.MainContract;

import java.util.List;

/**
 * Created by Administrator on 2018/2/24.
 */

public class MarketPresenter implements MainContract.MarketPresenter {
    private MainContract.MarketView view;
    private DataSource dataRepository;

    public MarketPresenter(DataSource dataRepository, MainContract.MarketView view) {
        this.view = view;
        this.dataRepository = dataRepository;
        this.view.setPresenter(this);
    }


    @Override
    public void myWallet(String token) {
        dataRepository.myWallet(token, new DataSource.DataCallback() {
            @Override
            public void onDataLoaded(Object obj) {
                view.myWalletSuccess((List<Coin>) obj);
            }

            @Override
            public void onDataNotAvailable(Integer code, String toastMessage) {
                view.myWalletFail(code, toastMessage);
            }
        });
    }

    @Override
    public void find(String token) {
        dataRepository.find(token, new DataSource.DataCallback() {
            @Override
            public void onDataLoaded(Object obj) {
                view.findSuccess((List<Favorite>) obj);
            }

            @Override
            public void onDataNotAvailable(Integer code, String toastMessage) {
                view.findFail(code, toastMessage);
            }
        });
    }

    @Override
    public void allCurrency() {
        dataRepository.allCurrency(new DataSource.DataCallback() {
            @Override
            public void onDataLoaded(Object obj) {
                view.hideLoadingPopup();
                view.allCurrencySuccess((List<Currency>) obj);
            }
            @Override
            public void onDataNotAvailable(Integer code, String toastMessage) {
                view.hideLoadingPopup();
                view.allCurrencyFail(code, toastMessage);

            }
        });
    }

}
