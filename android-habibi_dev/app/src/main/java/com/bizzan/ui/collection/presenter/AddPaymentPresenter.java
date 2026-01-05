package com.bizzan.ui.collection.presenter;

import com.bizzan.data.DataSource;
import com.bizzan.ui.collection.model.AddPaymentBean;
import com.bizzan.ui.collection.model.ChoosePaymentBean;

import java.util.List;

public class AddPaymentPresenter implements AddPaymentContract.Presenter {

    private final DataSource dataRepository;
    private final AddPaymentContract.View view;

    public AddPaymentPresenter(DataSource dataRepository, AddPaymentContract.View view) {
        this.dataRepository = dataRepository;
        this.view = view;
        view.setPresenter(this);
    }


    @Override
    public void findPaymentTypeConfigById(String token, String id) {
        view.displayLoadingPopup();
        dataRepository.findPaymentTypeConfigById(token,id, new DataSource.DataCallback() {
            @Override
            public void onDataLoaded(Object obj) {
                view.hideLoadingPopup();
                view.findPaymentTypeConfigByIdSuccess((List<AddPaymentBean>) obj);
            }

            @Override
            public void onDataNotAvailable(Integer code, String toastMessage) {
                view.hideLoadingPopup();
                view.findPaymentTypeConfigByIdFail(code, toastMessage);
            }
        });
    }



    @Override
    public void saveOrUpdate(String token, String id, String type, String field_1, String field_2, String field_3, String field_4, String field_5, String field_6, String field_7) {
        view.displayLoadingPopup();
        dataRepository.saveOrUpdate(token,id, type,field_1,field_2,field_3,field_4,field_5,field_6,field_7,new DataSource.DataCallback() {
            @Override
            public void onDataLoaded(Object obj) {
                view.hideLoadingPopup();
                view.saveOrUpdateSuccess(obj.toString());
            }

            @Override
            public void onDataNotAvailable(Integer code, String toastMessage) {
                view.hideLoadingPopup();
                view.saveOrUpdateFail(code, toastMessage);
            }
        });
    }

    @Override
    public void uploadBase64Pic(String token, String base64Data) {
        view.displayLoadingPopup();
        dataRepository.uploadBase64Pic(token, base64Data, new DataSource.DataCallback() {
            @Override
            public void onDataLoaded(Object obj) {
                view.hideLoadingPopup();
                view.uploadBase64PicSuccess((String) obj);
            }

            @Override
            public void onDataNotAvailable(Integer code, String toastMessage) {
                view.hideLoadingPopup();
                view.uploadBase64PicFail(code, toastMessage);

            }
        });
    }

    @Override
    public void delRecordById(String token, String id) {
        view.displayLoadingPopup();
        dataRepository.delRecordById(token,id,new DataSource.DataCallback() {
            @Override
            public void onDataLoaded(Object obj) {
                view.hideLoadingPopup();
                view.delRecordByIdSuccess(obj.toString());
            }

            @Override
            public void onDataNotAvailable(Integer code, String toastMessage) {
                view.hideLoadingPopup();
                view.delRecordByIdFail(code, toastMessage);
            }
        });
    }
}
