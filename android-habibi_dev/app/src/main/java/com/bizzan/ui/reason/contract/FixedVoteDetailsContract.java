package com.bizzan.ui.reason.contract;


import com.bizzan.base.Contract;
import com.bizzan.entity.CoinInfoBean;
import com.bizzan.ui.reason.model.FixedVoteBean;
import com.bizzan.ui.reason.model.RegularBean;

/**
 * Created by Administrator on 2017/9/25.
 */

public interface FixedVoteDetailsContract {
    interface View extends Contract.BaseView<Presenter> {

        void fixedVoteDetailFail(Integer code, String toastMessage);
        void fixedVoteDetailSuccess(FixedVoteBean obj);

        void getAssetWalletSuccess(CoinInfoBean obj);
        void getAssetWalletFail(Integer code, String toastMessage);

        void fixedVoteAddFail(Integer code, String toastMessage);
        void fixedVoteAddSuccess(String obj);
    }
        
    interface Presenter extends Contract.BasePresenter {
        void fixedVoteDetail(String token, String id);
        void getAssetWallet(String coinName);
        void fixedVoteAdd(String token, String aid,String startTime, String cycle, String amount);
    }
}
