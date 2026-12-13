package com.bizmanager.app.presentation.expenses;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bizmanager.app.data.local.entity.ExpenseEntity;
import com.bizmanager.app.databinding.ItemPaymentBinding;
import com.bizmanager.app.utils.constants.AppConstants;
import com.bizmanager.app.utils.currency.MoneyUtils;
import com.bizmanager.app.utils.date.DateUtils;

public class ExpenseListAdapter extends ListAdapter<ExpenseEntity, ExpenseListAdapter.ExpenseViewHolder> {

    public ExpenseListAdapter() {
        super(DIFF_CALLBACK);
    }

    private static final DiffUtil.ItemCallback<ExpenseEntity> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<ExpenseEntity>() {
                @Override
                public boolean areItemsTheSame(@NonNull ExpenseEntity oldItem, @NonNull ExpenseEntity newItem) {
                    return oldItem.getExpenseId().equals(newItem.getExpenseId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull ExpenseEntity oldItem, @NonNull ExpenseEntity newItem) {
                    return oldItem.getAmountMinor() == newItem.getAmountMinor()
                            && oldItem.getUpdatedAt() == newItem.getUpdatedAt();
                }
            };

    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPaymentBinding binding = ItemPaymentBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ExpenseViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    static class ExpenseViewHolder extends RecyclerView.ViewHolder {
        private final ItemPaymentBinding binding;

        ExpenseViewHolder(@NonNull ItemPaymentBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull ExpenseEntity e) {
            binding.tvPaymentParty.setText(e.getTitle());
            binding.tvPaymentMeta.setText(e.getCategory()
                    + " • " + e.getPaymentMode()
                    + " • " + DateUtils.formatDate(e.getExpenseDate()));
            binding.tvPaymentAmount.setText(
                    MoneyUtils.format(e.getAmountMinor(), AppConstants.DEFAULT_CURRENCY_CODE));
        }
    }
}
