package com.bizzan.ui.collection.presenter;

import com.bizzan.data.DataSource;
import com.bizzan.ui.collection.model.ChoosePaymentBean;
import com.bizzan.ui.collection.model.PaymentMethodBean;

import java.util.List;

public class ChoosePaymentPresenter implements ChoosePaymentContract.Presenter {

    private final DataSource dataRepository;
    private final ChoosePaymentContract.View view;

    public ChoosePaymentPresenter(DataSource dataRepository, ChoosePaymentContract.View view) {
        this.dataRepository = dataRepository;
        this.view = view;
        view.setPresenter(this);
    }

    @Override
    public void getPaymentList(String token) {
        view.displayLoadingPopup();
        dataRepository.getPaymentList(token, new DataSource.DataCallback() {
            @Override
            public void onDataLoaded(Object obj) {
                view.hideLoadingPopup();
                view.getPaymentListSuccess((List<ChoosePaymentBean>) obj);
            }

            @Override
            public void onDataNotAvailable(Integer code, String toastMessage) {
                view.hideLoadingPopup();
                view.getPaymentListFail(code, toastMessage);
            }
        });
    }
}
