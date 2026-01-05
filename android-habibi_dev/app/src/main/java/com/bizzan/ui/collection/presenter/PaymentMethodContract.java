package com.bizzan.ui.collection.presenter;

import com.bizzan.base.Contract;
import com.bizzan.ui.collection.model.PaymentMethodBean;

import java.util.List;

public interface PaymentMethodContract {

    interface View extends Contract.BaseView<Presenter> {

        void getRecordsSuccess(List<PaymentMethodBean> paymentMethodBeanList);

        void getRecordsFail(Integer code, String toastMessage);
    }

    interface Presenter extends Contract.BasePresenter {
        void getRecords(String token);
    }
}
