package com.bizzan.ui.innovation.presenter;

import com.bizzan.base.Contract;
import com.bizzan.entity.CoinInfoBean;
import com.bizzan.entity.MemberRecordBean;
import com.bizzan.entity.QueryActivityBean;

import java.util.List;

public interface InnovationDateilsContract {

    interface View extends Contract.BaseView<Presenter> {

        void getActivityDetailSuccess(QueryActivityBean.ContentBean contentBean);
        void getActivityDetailFail(Integer code, String toastMessage);

        void getAssetWalletSuccess(CoinInfoBean obj);
        void getAssetWalletFail(Integer code, String toastMessage);

        void getMemberRecordsSuccess(List<MemberRecordBean> obj);
        void getMemberRecordsFail(Integer code, String toastMessage);

        void sendActivityCodeSuccess();
        void sendActivityCodeFail(Integer code, String toastMessage);

        void activityAttendSuccess(String obj);
        void activityAttendFail(Integer code, String toastMessage);
    }

    interface Presenter extends Contract.BasePresenter {
        void getActivityDetail(String id);
        void getAssetWallet(String coinName);
        void getMemberRecords(String activityId);
        void sendActivityCode();
        void activityAttend(String amount, String activityId, String code, String aims);
    }
}
