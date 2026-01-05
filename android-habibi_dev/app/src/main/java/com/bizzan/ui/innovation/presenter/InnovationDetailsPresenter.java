package com.bizzan.ui.innovation.presenter;

import com.bizzan.data.DataSource;
import com.bizzan.entity.CoinInfoBean;
import com.bizzan.entity.MemberRecordBean;
import com.bizzan.entity.QueryActivityBean;
import com.google.gson.Gson;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;

public class InnovationDetailsPresenter implements InnovationDateilsContract.Presenter {

    private final DataSource dataRepository;
    private final InnovationDateilsContract.View view;

    public InnovationDetailsPresenter(DataSource dataRepository, InnovationDateilsContract.View view) {
        this.dataRepository = dataRepository;
        this.view = view;
        view.setPresenter(this);
    }

    @Override
    public void getActivityDetail(String id) {
        view.displayLoadingPopup();
        dataRepository.getActivityDetail(id,new DataSource.DataCallback() {
            @Override
            public void onDataLoaded(Object obj) {
                view.hideLoadingPopup();
                Gson gson = new Gson();
                QueryActivityBean.ContentBean contentBean = gson.fromJson(obj.toString(), QueryActivityBean.ContentBean.class);
                view.getActivityDetailSuccess(contentBean);
            }

            @Override
            public void onDataNotAvailable(Integer code, String toastMessage) {
                view.hideLoadingPopup();
                view.getActivityDetailFail(code, toastMessage);
            }
        });
    }

    @Override
    public void getAssetWallet(String coinName) {
        view.displayLoadingPopup();
        dataRepository.getAssetWallet(coinName,new DataSource.DataCallback() {
            @Override
            public void onDataLoaded(Object obj) {
                view.hideLoadingPopup();
                Gson gson = new Gson();
                CoinInfoBean coinInfoBean = gson.fromJson(obj.toString(), CoinInfoBean.class);
                view.getAssetWalletSuccess(coinInfoBean);
            }

            @Override
            public void onDataNotAvailable(Integer code, String toastMessage) {
                view.hideLoadingPopup();
                view.getAssetWalletFail(code, toastMessage);
            }
        });
    }

    @Override
    public void getMemberRecords(String activityId) {
        view.displayLoadingPopup();
        dataRepository.getMemberRecords(activityId,new DataSource.DataCallback() {
            @Override
            public void onDataLoaded(Object obj) {
                view.hideLoadingPopup();
                List<MemberRecordBean> list = new ArrayList<>();
                try {
                    JSONArray jsonArray = new JSONArray(obj.toString());
                    Gson gson = new Gson();
                    for (int i = 0; i < jsonArray.length(); i++) {
                        MemberRecordBean bean = gson.fromJson(jsonArray.get(i).toString(),MemberRecordBean.class);
                        list.add(bean);
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
                view.getMemberRecordsSuccess(list);
            }

            @Override
            public void onDataNotAvailable(Integer code, String toastMessage) {
                view.hideLoadingPopup();
                view.getMemberRecordsFail(code, toastMessage);
            }
        });
    }

    @Override
    public void sendActivityCode() {
        view.displayLoadingPopup();
        dataRepository.sendActivityCode(new DataSource.DataCallback() {
            @Override
            public void onDataLoaded(Object obj) {
                view.hideLoadingPopup();
                view.sendActivityCodeSuccess();
            }

            @Override
            public void onDataNotAvailable(Integer code, String toastMessage) {
                view.hideLoadingPopup();
                view.sendActivityCodeFail(code, toastMessage);
            }
        });
    }

    @Override
    public void activityAttend(String amount, String activityId, String code, String aims) {
        view.displayLoadingPopup();
        dataRepository.activityAttend(amount, activityId, code, aims,new DataSource.DataCallback() {
            @Override
            public void onDataLoaded(Object obj) {
                view.hideLoadingPopup();
                view.activityAttendSuccess(obj.toString());
            }

            @Override
            public void onDataNotAvailable(Integer code, String toastMessage) {
                view.hideLoadingPopup();
                view.activityAttendFail(code, toastMessage);
            }
        });
    }

}
