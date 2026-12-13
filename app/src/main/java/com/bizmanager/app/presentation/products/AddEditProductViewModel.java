package com.bizmanager.app.presentation.products;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.bizmanager.app.data.local.dao.ProductDao;
import com.bizmanager.app.data.local.entity.CategoryEntity;
import com.bizmanager.app.data.local.entity.ProductEntity;
import com.bizmanager.app.data.repository.BusinessRepository;
import com.bizmanager.app.data.repository.ProductRepository;
import com.bizmanager.app.utils.AppExecutors;
import com.bizmanager.app.utils.Resource;

import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class AddEditProductViewModel extends ViewModel {

    private final ProductRepository productRepository;
    private final BusinessRepository businessRepository;
    private final ProductDao productDao;
    private final AppExecutors executors;

    @Inject
    public AddEditProductViewModel(
            @NonNull ProductRepository productRepository,
            @NonNull BusinessRepository businessRepository,
            @NonNull ProductDao productDao,
            @NonNull AppExecutors executors) {
        this.productRepository = productRepository;
        this.businessRepository = businessRepository;
        this.productDao = productDao;
        this.executors = executors;
    }

    @NonNull
    public String getBusinessId() {
        return businessRepository.getActiveBusinessId();
    }

    @NonNull
    public LiveData<List<CategoryEntity>> observeCategories() {
        return productRepository.observeCategories(getBusinessId());
    }

    @NonNull
    public LiveData<ProductEntity> loadProduct(@NonNull String productId) {
        MutableLiveData<ProductEntity> live = new MutableLiveData<>();
        executors.diskIO().execute(() ->
                live.postValue(productDao.getProductByIdSync(getBusinessId(), productId))
        );
        return live;
    }

    @NonNull
    public LiveData<Resource<ProductEntity>> saveProduct(@NonNull ProductEntity product, boolean isNew) {
        return productRepository.saveProduct(product, isNew);
    }

    @NonNull
    public LiveData<Resource<Void>> archiveProduct(@NonNull String productId) {
        return productRepository.archiveProduct(getBusinessId(), productId);
    }
}
