package com.bizmanager.app.presentation.products;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.bizmanager.app.data.local.entity.CategoryEntity;
import com.bizmanager.app.data.local.entity.ProductEntity;
import com.bizmanager.app.data.repository.BusinessRepository;
import com.bizmanager.app.data.repository.ProductRepository;
import com.bizmanager.app.utils.Resource;
import com.bizmanager.app.utils.csv.CsvProductParser;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class ProductListViewModel extends ViewModel {

    private final ProductRepository productRepository;
    private final BusinessRepository businessRepository;
    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");

    @Inject
    public ProductListViewModel(
            @NonNull ProductRepository productRepository,
            @NonNull BusinessRepository businessRepository) {
        this.productRepository = productRepository;
        this.businessRepository = businessRepository;
    }

    @NonNull
    public String getBusinessId() {
        return businessRepository.getActiveBusinessId();
    }

    @NonNull
    public LiveData<List<ProductEntity>> observeProducts() {
        return Transformations.switchMap(searchQuery, query ->
                Transformations.map(productRepository.observeProducts(getBusinessId()), list -> {
                    if (list == null) {
                        return new ArrayList<>();
                    }
                    String q = query != null ? query.trim().toLowerCase() : "";
                    if (q.isEmpty()) {
                        return list;
                    }
                    List<ProductEntity> filtered = new ArrayList<>();
                    for (ProductEntity p : list) {
                        boolean matchName = p.getProductName().toLowerCase().contains(q);
                        boolean matchSku = p.getSku() != null && p.getSku().toLowerCase().contains(q);
                        boolean matchBarcode = p.getBarcode() != null && p.getBarcode().toLowerCase().contains(q);
                        if (matchName || matchSku || matchBarcode) {
                            filtered.add(p);
                        }
                    }
                    return filtered;
                })
        );
    }

    @NonNull
    public LiveData<List<CategoryEntity>> observeCategories() {
        return productRepository.observeCategories(getBusinessId());
    }

    public void setSearchQuery(@NonNull String query) {
        searchQuery.setValue(query);
    }

    public void refresh() {
        String id = getBusinessId();
        if (!id.isEmpty()) {
            productRepository.refreshProducts(id);
            productRepository.refreshCategories(id);
        }
    }

    @NonNull
    public LiveData<Resource<ProductEntity>> findByBarcode(@NonNull String barcode) {
        return productRepository.findByBarcode(getBusinessId(), barcode);
    }

    @NonNull
    public LiveData<Resource<Integer>> importCsvRows(@NonNull List<CsvProductParser.CsvImportRow> rows) {
        return productRepository.importCsvRows(getBusinessId(), rows);
    }
}
