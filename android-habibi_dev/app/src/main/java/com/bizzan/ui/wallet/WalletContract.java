package com.bizzan.ui.wallet;


import com.bizzan.base.Contract;
import com.bizzan.entity.Coin;
import com.bizzan.entity.CoinEntity;
import com.bizzan.entity.CurrentEntrust;
import com.bizzan.entity.GccMatch;
import com.bizzan.entity.WalletConstract;
import com.bizzan.entity.WalletInfo;

import java.util.List;

/**
 * Created by Administrator on 2017/9/25.
 */

public interface WalletContract {
    interface View extends Contract.BaseView<Presenter> {

        void myWalletSuccess(List<Coin> obj);

        void myWalletFail(Integer code, String toastMessage);

        void getCheckMatchSuccess(GccMatch obj);

        void getCheckMatchFail(Integer code, String toastMessage);

        void getStartMatchSuccess(String obj);

        void getStartMatchFail(Integer code, String toastMessage);

        void myWalletSuccess_Constract(List<WalletConstract> obj);
        void myWalletSuccess_ConstractForBi(List<WalletConstract> obj);
        void onGetCoins(List<CoinEntity> datas);
    }

    interface Presenter extends Contract.BasePresenter {

        void myWallet(String token);

        void getCheckMatch(String token);

        void getStartMatch(String token, String amount);

        void myWallet_Constract(String token);

        void myWallet_ConstractForBi(String token);

        void getCoinList(String token);

    }
}
