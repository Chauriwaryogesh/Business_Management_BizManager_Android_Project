package com.bizmanager.app.presentation.purchases;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bizmanager.app.data.local.entity.PurchaseEntity;
import com.bizmanager.app.databinding.ItemInvoiceBinding;
import com.bizmanager.app.utils.constants.AppConstants;
import com.bizmanager.app.utils.currency.MoneyUtils;
import com.bizmanager.app.utils.date.DateUtils;

public class PurchaseListAdapter extends ListAdapter<PurchaseEntity, PurchaseListAdapter.PurchaseViewHolder> {

    public interface OnPurchaseClickListener {
        void onPurchaseClick(@NonNull PurchaseEntity purchase);
    }

    private final OnPurchaseClickListener listener;

    public PurchaseListAdapter(@NonNull OnPurchaseClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<PurchaseEntity> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<PurchaseEntity>() {
                @Override
                public boolean areItemsTheSame(@NonNull PurchaseEntity oldItem, @NonNull PurchaseEntity newItem) {
                    return oldItem.getPurchaseId().equals(newItem.getPurchaseId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull PurchaseEntity oldItem, @NonNull PurchaseEntity newItem) {
                    return oldItem.getUpdatedAt() == newItem.getUpdatedAt()
                            && oldItem.getPaymentStatus().equals(newItem.getPaymentStatus());
                }
            };

    @NonNull
    @Override
    public PurchaseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemInvoiceBinding binding = ItemInvoiceBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new PurchaseViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull PurchaseViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class PurchaseViewHolder extends RecyclerView.ViewHolder {
        private final ItemInvoiceBinding binding;

        PurchaseViewHolder(@NonNull ItemInvoiceBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull PurchaseEntity p, @NonNull OnPurchaseClickListener listener) {
            binding.tvInvoiceNumber.setText(p.getPurchaseNumber());
            binding.tvCustomerName.setText(p.getSupplierNameSnapshot());
            binding.tvInvoiceDate.setText(DateUtils.formatDate(p.getPurchaseDate()));
            binding.tvGrandTotal.setText(MoneyUtils.format(p.getGrandTotalMinor(), AppConstants.DEFAULT_CURRENCY_CODE));
            binding.chipStatus.setText(p.getPaymentStatus());
            binding.getRoot().setOnClickListener(v -> listener.onPurchaseClick(p));
        }
    }
}
