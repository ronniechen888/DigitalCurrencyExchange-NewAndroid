package com.bizzan.ui.reason.contract;


import com.bizzan.base.Contract;
import com.bizzan.entity.CoinInfoBean;
import com.bizzan.ui.reason.model.RegularBean;

import java.util.List;

/**
 * Created by Administrator on 2017/9/25.
 */

public interface RegularDetailsContract {
    interface View extends Contract.BaseView<Presenter> {

        void activityDetailFail(Integer code, String toastMessage);
        void activityDetailSuccess(RegularBean obj);

        void getAssetWalletSuccess(CoinInfoBean obj);
        void getAssetWalletFail(Integer code, String toastMessage);

        void lockedAddFail(Integer code, String toastMessage);
        void lockedAddSuccess(String obj);
    }
        
    interface Presenter extends Contract.BasePresenter {
        void activityDetail(String token, String id);
        void getAssetWallet(String coinName);
        void lockedAdd(String token, String aid, String amount);
    }
}
