package com.bizmanager.app.presentation.billing;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bizmanager.app.data.local.entity.InvoiceItemEntity;
import com.bizmanager.app.databinding.ItemInvoiceDetailLineBinding;
import com.bizmanager.app.utils.constants.AppConstants;
import com.bizmanager.app.utils.currency.MoneyUtils;

public class InvoiceItemDetailAdapter extends ListAdapter<InvoiceItemEntity, InvoiceItemDetailAdapter.LineViewHolder> {

    public InvoiceItemDetailAdapter() {
        super(DIFF_CALLBACK);
    }

    private static final DiffUtil.ItemCallback<InvoiceItemEntity> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<InvoiceItemEntity>() {
                @Override
                public boolean areItemsTheSame(@NonNull InvoiceItemEntity oldItem, @NonNull InvoiceItemEntity newItem) {
                    return oldItem.getItemId().equals(newItem.getItemId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull InvoiceItemEntity oldItem, @NonNull InvoiceItemEntity newItem) {
                    return oldItem.getTotalAmountMinor() == newItem.getTotalAmountMinor()
                            && oldItem.getQuantity().compareTo(newItem.getQuantity()) == 0;
                }
            };

    @NonNull
    @Override
    public LineViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemInvoiceDetailLineBinding binding = ItemInvoiceDetailLineBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new LineViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull LineViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    static class LineViewHolder extends RecyclerView.ViewHolder {
        private final ItemInvoiceDetailLineBinding binding;

        LineViewHolder(@NonNull ItemInvoiceDetailLineBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull InvoiceItemEntity item) {
            binding.tvDetailProductName.setText(item.getProductNameSnapshot());
            String meta = item.getQuantity().toPlainString() + " " + item.getUnitSnapshot()
                    + " × " + MoneyUtils.format(item.getUnitPriceMinor(), AppConstants.DEFAULT_CURRENCY_CODE)
                    + " (GST " + item.getTaxRate().toPlainString() + "%)";
            binding.tvDetailMeta.setText(meta);
            binding.tvDetailTotal.setText(MoneyUtils.format(item.getTotalAmountMinor(), AppConstants.DEFAULT_CURRENCY_CODE));
        }
    }
}
