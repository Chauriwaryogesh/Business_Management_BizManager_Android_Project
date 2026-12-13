package com.bizmanager.app.presentation.suppliers;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bizmanager.app.data.local.entity.SupplierEntity;
import com.bizmanager.app.databinding.ItemPartyBinding;
import com.bizmanager.app.utils.constants.AppConstants;
import com.bizmanager.app.utils.currency.MoneyUtils;

public class SupplierAdapter extends ListAdapter<SupplierEntity, SupplierAdapter.SupplierViewHolder> {

    public interface OnSupplierClickListener {
        void onSupplierClick(@NonNull SupplierEntity supplier);
    }

    private final OnSupplierClickListener listener;

    public SupplierAdapter(@NonNull OnSupplierClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    @NonNull
    @Override
    public SupplierViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPartyBinding binding = ItemPartyBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new SupplierViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull SupplierViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class SupplierViewHolder extends RecyclerView.ViewHolder {
        private final ItemPartyBinding binding;

        SupplierViewHolder(@NonNull ItemPartyBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull SupplierEntity item) {
            binding.tvPartyName.setText(item.getSupplierName());
            String contact = item.getContactPerson() != null && !item.getContactPerson().isEmpty()
                    ? item.getContactPerson() + " • " : "";
            binding.tvPartyMeta.setText(contact + item.getMobileNumber());
            binding.tvPartyBalance.setText(
                    MoneyUtils.format(item.getCurrentBalanceMinor(), AppConstants.DEFAULT_CURRENCY_CODE)
            );
            binding.getRoot().setOnClickListener(v -> listener.onSupplierClick(item));
        }
    }

    private static final DiffUtil.ItemCallback<SupplierEntity> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<SupplierEntity>() {
                @Override
                public boolean areItemsTheSame(@NonNull SupplierEntity oldItem, @NonNull SupplierEntity newItem) {
                    return oldItem.getSupplierId().equals(newItem.getSupplierId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull SupplierEntity oldItem, @NonNull SupplierEntity newItem) {
                    return oldItem.getSupplierName().equals(newItem.getSupplierName())
                            && oldItem.getCurrentBalanceMinor() == newItem.getCurrentBalanceMinor()
                            && oldItem.getUpdatedAt() == newItem.getUpdatedAt();
                }
            };
}
