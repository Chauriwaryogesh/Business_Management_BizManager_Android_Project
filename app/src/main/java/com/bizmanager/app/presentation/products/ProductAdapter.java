package com.bizmanager.app.presentation.products;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bizmanager.app.data.local.entity.ProductEntity;
import com.bizmanager.app.databinding.ItemProductBinding;
import com.bizmanager.app.utils.constants.AppConstants;
import com.bizmanager.app.utils.currency.MoneyUtils;

public class ProductAdapter extends ListAdapter<ProductEntity, ProductAdapter.ProductViewHolder> {

    public interface OnProductClickListener {
        void onProductClick(@NonNull ProductEntity product);
    }

    private final OnProductClickListener listener;
    private String currencyCode = AppConstants.DEFAULT_CURRENCY_CODE;

    public ProductAdapter(@NonNull OnProductClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    public void setCurrencyCode(@NonNull String currencyCode) {
        this.currencyCode = currencyCode;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemProductBinding binding = ItemProductBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ProductViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class ProductViewHolder extends RecyclerView.ViewHolder {
        private final ItemProductBinding binding;

        ProductViewHolder(@NonNull ItemProductBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull ProductEntity item) {
            binding.tvProductName.setText(item.getProductName());
            String skuPart = item.getSku() != null && !item.getSku().isEmpty() ? "SKU: " + item.getSku() + " • " : "";
            binding.tvProductMeta.setText(skuPart + "Stock: " + item.getCurrentStock().toPlainString() + " " + item.getUnit());
            binding.tvSellingPrice.setText(MoneyUtils.format(item.getSellingPriceMinor(), currencyCode));
            binding.chipLowStock.setVisibility(item.isLowStock() ? View.VISIBLE : View.GONE);
            binding.getRoot().setOnClickListener(v -> listener.onProductClick(item));
        }
    }

    private static final DiffUtil.ItemCallback<ProductEntity> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<ProductEntity>() {
                @Override
                public boolean areItemsTheSame(@NonNull ProductEntity oldItem, @NonNull ProductEntity newItem) {
                    return oldItem.getProductId().equals(newItem.getProductId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull ProductEntity oldItem, @NonNull ProductEntity newItem) {
                    return oldItem.getProductName().equals(newItem.getProductName())
                            && oldItem.getSellingPriceMinor() == newItem.getSellingPriceMinor()
                            && oldItem.getCurrentStock().compareTo(newItem.getCurrentStock()) == 0
                            && oldItem.getUpdatedAt() == newItem.getUpdatedAt();
                }
            };
}
