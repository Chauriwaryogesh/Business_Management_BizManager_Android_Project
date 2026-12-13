package com.bizmanager.app.presentation.business;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bizmanager.app.data.local.entity.BusinessEntity;
import com.bizmanager.app.databinding.ItemBusinessBinding;
import com.bizmanager.app.domain.model.BusinessType;

/**
 * RecyclerView adapter displaying businesses owned by or shared with the user.
 */
public class BusinessSelectionAdapter extends ListAdapter<BusinessEntity, BusinessSelectionAdapter.BusinessViewHolder> {

    public interface OnBusinessClickListener {
        void onBusinessClick(@NonNull BusinessEntity business);
    }

    private final OnBusinessClickListener listener;
    private String activeBusinessId = "";

    public BusinessSelectionAdapter(@NonNull OnBusinessClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    public void setActiveBusinessId(@NonNull String activeBusinessId) {
        this.activeBusinessId = activeBusinessId;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BusinessViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemBusinessBinding binding = ItemBusinessBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new BusinessViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull BusinessViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class BusinessViewHolder extends RecyclerView.ViewHolder {
        private final ItemBusinessBinding binding;

        BusinessViewHolder(@NonNull ItemBusinessBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull BusinessEntity item) {
            binding.tvBusinessName.setText(item.getBusinessName());
            String typeLabel = BusinessType.fromCode(item.getBusinessType()).getDisplayName();
            String location = item.getCity() != null ? item.getCity() : "";
            binding.tvBusinessMeta.setText(
                    location.isEmpty() ? typeLabel : typeLabel + " • " + location
            );
            boolean isActive = item.getBusinessId().equals(activeBusinessId);
            binding.chipActiveBusiness.setVisibility(isActive ? View.VISIBLE : View.GONE);
            binding.getRoot().setOnClickListener(v -> listener.onBusinessClick(item));
        }
    }

    private static final DiffUtil.ItemCallback<BusinessEntity> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<BusinessEntity>() {
                @Override
                public boolean areItemsTheSame(@NonNull BusinessEntity oldItem, @NonNull BusinessEntity newItem) {
                    return oldItem.getBusinessId().equals(newItem.getBusinessId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull BusinessEntity oldItem, @NonNull BusinessEntity newItem) {
                    return oldItem.getBusinessName().equals(newItem.getBusinessName())
                            && oldItem.getUpdatedAt() == newItem.getUpdatedAt();
                }
            };
}
