package com.bizzan.adapter;

import android.text.Editable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bizzan.R;
import com.bizzan.entity.IPAddressEntity;

import java.util.List;
public class IPAddressAdapter extends RecyclerView.Adapter<IPAddressAdapter.ViewHolder> {
    private final List<IPAddressEntity> dataList;
    private DeleteCallback deleteCallback;
    public IPAddressAdapter(List<IPAddressEntity> dataList) {
        this.dataList = dataList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.adapter_ip_address, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        //先解绑旧监听（防止复用导致错乱）
        if (holder.textWatcher != null) {
            holder.et.removeTextChangedListener(holder.textWatcher);
        }
        //正确回填数据（非常关键）
        IPAddressEntity entity = dataList.get(position);
        holder.et.setText(entity.getBindIp());
        //重新绑定监听（使用 adapterPosition）
        holder.textWatcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                int pos = holder.getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    dataList.get(pos).setBindIp(s.toString());
                }
            }
        };
        holder.et.addTextChangedListener(holder.textWatcher);
        //删除按钮
        holder.imgDelete.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                if (deleteCallback != null) {
                    deleteCallback.deleteApi(dataList.get(pos));
                }
                removeItem(pos);
            }
        });
    }

    @Override
    public int getItemCount() {
        return dataList == null ? 0 : dataList.size();
    }

    // ================== 对外方法 ==================
    public List<IPAddressEntity> getData() {
        return dataList;
    }

    public void addItem(IPAddressEntity entity) {
        int position = dataList.size();
        dataList.add(entity);
        notifyItemInserted(position);
    }
    public void removeItem(int position) {
        if (position < 0 || position >= dataList.size()) return;
        dataList.remove(position);
        notifyItemRemoved(position);
    }
    public void setDeleteCallback(DeleteCallback deleteCallback) {
        this.deleteCallback = deleteCallback;
    }

    // ================== ViewHolder ==================
    static class ViewHolder extends RecyclerView.ViewHolder {
        EditText et;
        ImageView imgDelete;
        TextWatcher textWatcher;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            et = itemView.findViewById(R.id.etIp);
            imgDelete = itemView.findViewById(R.id.imgDelete);
        }
    }

    public interface DeleteCallback {
        void deleteApi(IPAddressEntity item);
    }
}