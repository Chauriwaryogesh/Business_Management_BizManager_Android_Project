package com.bizmanager.app.presentation.billing;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bizmanager.app.databinding.ItemCartLineBinding;
import com.bizmanager.app.utils.constants.AppConstants;
import com.bizmanager.app.utils.currency.MoneyUtils;

import java.math.BigDecimal;

public class CartItemAdapter extends ListAdapter<BillingViewModel.CartItem, CartItemAdapter.CartViewHolder> {

    public interface CartActionListener {
        void onIncrement(@NonNull BillingViewModel.CartItem item);
        void onDecrement(@NonNull BillingViewModel.CartItem item);
        void onRemove(@NonNull BillingViewModel.CartItem item);
    }

    private final CartActionListener listener;

    public CartItemAdapter(@NonNull CartActionListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<BillingViewModel.CartItem> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<BillingViewModel.CartItem>() {
                @Override
                public boolean areItemsTheSame(@NonNull BillingViewModel.CartItem oldItem, @NonNull BillingViewModel.CartItem newItem) {
                    return oldItem.product.getProductId().equals(newItem.product.getProductId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull BillingViewModel.CartItem oldItem, @NonNull BillingViewModel.CartItem newItem) {
                    return oldItem.quantity.compareTo(newItem.quantity) == 0
                            && oldItem.unitPriceMinor == newItem.unitPriceMinor
                            && oldItem.discountMinor == newItem.discountMinor;
                }
            };

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCartLineBinding binding = ItemCartLineBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new CartViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class CartViewHolder extends RecyclerView.ViewHolder {
        private final ItemCartLineBinding binding;

        CartViewHolder(@NonNull ItemCartLineBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull BillingViewModel.CartItem item, @NonNull CartActionListener listener) {
            binding.tvLineProductName.setText(item.product.getProductName());
            String rateAndTax = MoneyUtils.format(item.unitPriceMinor, AppConstants.DEFAULT_CURRENCY_CODE)
                    + " • GST " + item.product.getTaxRate().toPlainString() + "%";
            binding.tvLineRateTax.setText(rateAndTax);
            binding.tvLineQty.setText(item.quantity.toPlainString());

            long lineAmount = MoneyUtils.multiplyPriceByQuantity(item.unitPriceMinor, item.quantity) - item.discountMinor;
            binding.tvLineAmount.setText(MoneyUtils.format(Math.max(0L, lineAmount), AppConstants.DEFAULT_CURRENCY_CODE));

            binding.btnQtyPlus.setOnClickListener(v -> listener.onIncrement(item));
            binding.btnQtyMinus.setOnClickListener(v -> listener.onDecrement(item));
            binding.btnRemoveLine.setOnClickListener(v -> listener.onRemove(item));
        }
    }
}
