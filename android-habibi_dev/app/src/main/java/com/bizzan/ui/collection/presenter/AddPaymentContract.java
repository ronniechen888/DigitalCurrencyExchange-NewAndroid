package com.bizzan.ui.collection.presenter;

import com.bizzan.base.Contract;
import com.bizzan.ui.collection.model.AddPaymentBean;
import com.bizzan.ui.collection.model.ChoosePaymentBean;

import java.util.List;

public interface AddPaymentContract {

    interface View extends Contract.BaseView<Presenter> {

        void findPaymentTypeConfigByIdSuccess(List<AddPaymentBean> addPaymentBeanList);

        void findPaymentTypeConfigByIdFail(Integer code, String toastMessage);


        void saveOrUpdateSuccess(String string);

        void saveOrUpdateFail(Integer code, String toastMessage);

        void delRecordByIdSuccess(String string);

        void delRecordByIdFail(Integer code, String toastMessage);

        void uploadBase64PicFail(Integer code, String toastMessage);

        void uploadBase64PicSuccess(String obj);
    }

    interface Presenter extends Contract.BasePresenter {
        void findPaymentTypeConfigById(String token,String id);

        void delRecordById(String token,String id);

        void saveOrUpdate(String token,String id,String type,String field_1,String field_2,String field_3,String field_4,String field_5,String field_6,String field_7);

        void uploadBase64Pic(String token, String base64);
    }
}
