package com.bizzan.ui.innovation.presenter;

import com.bizzan.data.DataSource;
import com.bizzan.entity.QueryActivityBean;
import com.google.gson.Gson;

public class InnovationPresenter implements InnovationContract.Presenter {

    private final DataSource dataRepository;
    private final InnovationContract.View view;

    public InnovationPresenter(DataSource dataRepository, InnovationContract.View view) {
        this.dataRepository = dataRepository;
        this.view = view;
        view.setPresenter(this);
    }

    @Override
    public void getQueryActivity(int pageNo, int pageSize, int step) {
        view.displayLoadingPopup();
        dataRepository.queryActivity(pageNo, pageSize,step,new DataSource.DataCallback() {
            @Override
            public void onDataLoaded(Object obj) {
                view.hideLoadingPopup();
                Gson gson = new Gson();
                QueryActivityBean queryActivityBean = gson.fromJson(obj.toString(), QueryActivityBean.class);
                view.myActivitySuccess(queryActivityBean);
            }

            @Override
            public void onDataNotAvailable(Integer code, String toastMessage) {
                view.hideLoadingPopup();
                view.myActivityFail(code, toastMessage);
            }
        });
    }
}
