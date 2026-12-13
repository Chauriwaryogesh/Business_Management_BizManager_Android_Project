package com.bizmanager.app.presentation.inventory;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.bizmanager.app.data.local.entity.ProductEntity;
import com.bizmanager.app.data.local.entity.StockMovementEntity;
import com.bizmanager.app.data.repository.BusinessRepository;
import com.bizmanager.app.data.repository.InventoryRepository;
import com.bizmanager.app.data.repository.ProductRepository;
import com.bizmanager.app.utils.Resource;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class InventoryViewModel extends ViewModel {

    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;
    private final BusinessRepository businessRepository;

    @Inject
    public InventoryViewModel(
            @NonNull InventoryRepository inventoryRepository,
            @NonNull ProductRepository productRepository,
            @NonNull BusinessRepository businessRepository) {
        this.inventoryRepository = inventoryRepository;
        this.productRepository = productRepository;
        this.businessRepository = businessRepository;
    }

    @NonNull
    public String getBusinessId() {
        return businessRepository.getActiveBusinessId();
    }

    @NonNull
    public LiveData<List<ProductEntity>> observeProducts() {
        return productRepository.observeProducts(getBusinessId());
    }

    @NonNull
    public LiveData<List<StockMovementEntity>> observeMovements() {
        return inventoryRepository.observeMovements(getBusinessId());
    }

    @NonNull
    public LiveData<Resource<StockMovementEntity>> adjustStock(
            @NonNull String productId,
            @NonNull String movementType,
            @NonNull BigDecimal quantity,
            boolean isDeduction,
            @Nullable String notes) {
        return inventoryRepository.adjustStock(
                getBusinessId(),
                productId,
                movementType,
                quantity,
                isDeduction,
                "MANUAL",
                UUID.randomUUID().toString(),
                notes,
                false
        );
    }
}
