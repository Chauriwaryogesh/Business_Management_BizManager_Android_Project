package com.bizmanager.app.presentation.customers;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bizmanager.app.data.local.entity.CustomerEntity;
import com.bizmanager.app.databinding.ItemPartyBinding;
import com.bizmanager.app.utils.constants.AppConstants;
import com.bizmanager.app.utils.currency.MoneyUtils;

public class CustomerAdapter extends ListAdapter<CustomerEntity, CustomerAdapter.CustomerViewHolder> {

    public interface OnCustomerClickListener {
        void onCustomerClick(@NonNull CustomerEntity customer);
    }

    private final OnCustomerClickListener listener;

    public CustomerAdapter(@NonNull OnCustomerClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    @NonNull
    @Override
    public CustomerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPartyBinding binding = ItemPartyBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new CustomerViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CustomerViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class CustomerViewHolder extends RecyclerView.ViewHolder {
        private final ItemPartyBinding binding;

        CustomerViewHolder(@NonNull ItemPartyBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull CustomerEntity item) {
            binding.tvPartyName.setText(item.getCustomerName());
            binding.tvPartyMeta.setText(item.getMobileNumber() + " • " + item.getCustomerType());
            binding.tvPartyBalance.setText(
                    MoneyUtils.format(item.getCurrentBalanceMinor(), AppConstants.DEFAULT_CURRENCY_CODE)
            );
            binding.getRoot().setOnClickListener(v -> listener.onCustomerClick(item));
        }
    }

    private static final DiffUtil.ItemCallback<CustomerEntity> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<CustomerEntity>() {
                @Override
                public boolean areItemsTheSame(@NonNull CustomerEntity oldItem, @NonNull CustomerEntity newItem) {
                    return oldItem.getCustomerId().equals(newItem.getCustomerId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull CustomerEntity oldItem, @NonNull CustomerEntity newItem) {
                    return oldItem.getCustomerName().equals(newItem.getCustomerName())
                            && oldItem.getCurrentBalanceMinor() == newItem.getCurrentBalanceMinor()
                            && oldItem.getUpdatedAt() == newItem.getUpdatedAt();
                }
            };
}
