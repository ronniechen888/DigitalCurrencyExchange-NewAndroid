package com.bizzan.ui.collection.presenter;

import com.bizzan.data.DataSource;
import com.bizzan.ui.collection.model.PaymentMethodBean;

import java.util.List;

public class PaymentMethodPresenter implements PaymentMethodContract.Presenter {

    private final DataSource dataRepository;
    private final PaymentMethodContract.View view;

    public PaymentMethodPresenter(DataSource dataRepository, PaymentMethodContract.View view) {
        this.dataRepository = dataRepository;
        this.view = view;
        view.setPresenter(this);
    }


    @Override
    public void getRecords(String token) {
        view.displayLoadingPopup();
        dataRepository.getRecords(token, new DataSource.DataCallback() {
            @Override
            public void onDataLoaded(Object obj) {
                view.hideLoadingPopup();
                view.getRecordsSuccess((List<PaymentMethodBean>) obj);
            }

            @Override
            public void onDataNotAvailable(Integer code, String toastMessage) {
                view.hideLoadingPopup();
                view.getRecordsFail(code, toastMessage);
            }
        });
    }
}
