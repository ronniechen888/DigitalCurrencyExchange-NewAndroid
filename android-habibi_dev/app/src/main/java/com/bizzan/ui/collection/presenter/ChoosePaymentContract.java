package com.bizzan.ui.collection.presenter;

import com.bizzan.base.Contract;
import com.bizzan.ui.collection.model.ChoosePaymentBean;
import com.bizzan.ui.collection.model.PaymentMethodBean;

import java.util.List;

public interface ChoosePaymentContract {

    interface View extends Contract.BaseView<Presenter> {

        void getPaymentListSuccess(List<ChoosePaymentBean> choosePaymentBeanList);

        void getPaymentListFail(Integer code, String toastMessage);
    }

    interface Presenter extends Contract.BasePresenter {
        void getPaymentList(String token);
    }
}
