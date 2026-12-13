package com.bizmanager.app.presentation.payments;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bizmanager.app.data.local.entity.PaymentEntity;
import com.bizmanager.app.databinding.ItemPaymentBinding;
import com.bizmanager.app.utils.constants.AppConstants;
import com.bizmanager.app.utils.currency.MoneyUtils;
import com.bizmanager.app.utils.date.DateUtils;

public class PaymentListAdapter extends ListAdapter<PaymentEntity, PaymentListAdapter.PaymentViewHolder> {

    public PaymentListAdapter() {
        super(DIFF_CALLBACK);
    }

    private static final DiffUtil.ItemCallback<PaymentEntity> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<PaymentEntity>() {
                @Override
                public boolean areItemsTheSame(@NonNull PaymentEntity oldItem, @NonNull PaymentEntity newItem) {
                    return oldItem.getPaymentId().equals(newItem.getPaymentId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull PaymentEntity oldItem, @NonNull PaymentEntity newItem) {
                    return oldItem.getAmountMinor() == newItem.getAmountMinor()
                            && oldItem.getUpdatedAt() == newItem.getUpdatedAt();
                }
            };

    @NonNull
    @Override
    public PaymentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPaymentBinding binding = ItemPaymentBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new PaymentViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull PaymentViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    static class PaymentViewHolder extends RecyclerView.ViewHolder {
        private final ItemPaymentBinding binding;

        PaymentViewHolder(@NonNull ItemPaymentBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull PaymentEntity p) {
            boolean isIn = AppConstants.PAYMENT_IN.equals(p.getDirection());
            binding.tvPaymentParty.setText(p.getPartyNameSnapshot());
            binding.tvPaymentMeta.setText((isIn ? "Receipt • " : "Payout • ")
                    + p.getPaymentMode() + " • " + DateUtils.formatDate(p.getPaymentDate()));
            String prefix = isIn ? "+" : "-";
            binding.tvPaymentAmount.setText(prefix + MoneyUtils.format(p.getAmountMinor(), AppConstants.DEFAULT_CURRENCY_CODE));
        }
    }
}
