package com.bizmanager.app.presentation.billing;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bizmanager.app.data.local.entity.InvoiceEntity;
import com.bizmanager.app.databinding.ItemInvoiceBinding;
import com.bizmanager.app.utils.constants.AppConstants;
import com.bizmanager.app.utils.currency.MoneyUtils;
import com.bizmanager.app.utils.date.DateUtils;

public class InvoiceListAdapter extends ListAdapter<InvoiceEntity, InvoiceListAdapter.InvoiceViewHolder> {

    public interface OnInvoiceClickListener {
        void onInvoiceClick(@NonNull InvoiceEntity invoice);
    }

    private final OnInvoiceClickListener listener;

    public InvoiceListAdapter(@NonNull OnInvoiceClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<InvoiceEntity> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<InvoiceEntity>() {
                @Override
                public boolean areItemsTheSame(@NonNull InvoiceEntity oldItem, @NonNull InvoiceEntity newItem) {
                    return oldItem.getInvoiceId().equals(newItem.getInvoiceId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull InvoiceEntity oldItem, @NonNull InvoiceEntity newItem) {
                    return oldItem.getUpdatedAt() == newItem.getUpdatedAt()
                            && oldItem.getPaymentStatus().equals(newItem.getPaymentStatus())
                            && oldItem.getGrandTotalMinor() == newItem.getGrandTotalMinor();
                }
            };

    @NonNull
    @Override
    public InvoiceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemInvoiceBinding binding = ItemInvoiceBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new InvoiceViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull InvoiceViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class InvoiceViewHolder extends RecyclerView.ViewHolder {
        private final ItemInvoiceBinding binding;

        InvoiceViewHolder(@NonNull ItemInvoiceBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull InvoiceEntity inv, @NonNull OnInvoiceClickListener listener) {
            binding.tvInvoiceNumber.setText(inv.getInvoiceNumber());
            binding.tvCustomerName.setText(inv.getCustomerNameSnapshot());
            binding.tvInvoiceDate.setText(DateUtils.formatDate(inv.getInvoiceDate()));
            binding.tvGrandTotal.setText(MoneyUtils.format(inv.getGrandTotalMinor(), AppConstants.DEFAULT_CURRENCY_CODE));
            binding.chipStatus.setText(inv.getPaymentStatus());
            binding.getRoot().setOnClickListener(v -> listener.onInvoiceClick(inv));
        }
    }
}
