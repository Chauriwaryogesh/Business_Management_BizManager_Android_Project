package com.bizmanager.app.presentation.categories;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.bizmanager.app.data.local.entity.CategoryEntity;
import com.bizmanager.app.data.repository.BusinessRepository;
import com.bizmanager.app.data.repository.ProductRepository;
import com.bizmanager.app.utils.Resource;

import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class CategoryViewModel extends ViewModel {

    private final ProductRepository productRepository;
    private final BusinessRepository businessRepository;

    @Inject
    public CategoryViewModel(
            @NonNull ProductRepository productRepository,
            @NonNull BusinessRepository businessRepository) {
        this.productRepository = productRepository;
        this.businessRepository = businessRepository;
    }

    @NonNull
    public LiveData<List<CategoryEntity>> observeCategories() {
        return productRepository.observeCategories(businessRepository.getActiveBusinessId());
    }

    @NonNull
    public LiveData<Resource<CategoryEntity>> createCategory(@NonNull String name, @Nullable String description) {
        return productRepository.saveCategory(businessRepository.getActiveBusinessId(), name, description);
    }
}
