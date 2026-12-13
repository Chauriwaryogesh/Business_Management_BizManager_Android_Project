package com.bizmanager.app.presentation.purchases;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.bizmanager.app.data.local.dao.BusinessDao;
import com.bizmanager.app.data.local.entity.BusinessEntity;
import com.bizmanager.app.data.local.entity.ProductEntity;
import com.bizmanager.app.data.local.entity.PurchaseEntity;
import com.bizmanager.app.data.local.entity.PurchaseItemEntity;
import com.bizmanager.app.data.local.entity.SupplierEntity;
import com.bizmanager.app.data.repository.BusinessRepository;
import com.bizmanager.app.data.repository.ProductRepository;
import com.bizmanager.app.data.repository.PurchaseRepository;
import com.bizmanager.app.data.repository.SupplierRepository;
import com.bizmanager.app.domain.billing.GstCalculator;
import com.bizmanager.app.presentation.billing.BillingViewModel;
import com.bizmanager.app.utils.Resource;
import com.google.firebase.auth.FirebaseAuth;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class PurchaseViewModel extends ViewModel {

    private final PurchaseRepository purchaseRepository;
    private final ProductRepository productRepository;
    private final SupplierRepository supplierRepository;
    private final BusinessRepository businessRepository;
    private final BusinessDao businessDao;
    private final FirebaseAuth firebaseAuth;

    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");
    private final MutableLiveData<List<BillingViewModel.CartItem>> cartItems = new MutableLiveData<>(new ArrayList<>());

    @Inject
    public PurchaseViewModel(
            @NonNull PurchaseRepository purchaseRepository,
            @NonNull ProductRepository productRepository,
            @NonNull SupplierRepository supplierRepository,
            @NonNull BusinessRepository businessRepository,
            @NonNull BusinessDao businessDao,
            @NonNull FirebaseAuth firebaseAuth) {
        this.purchaseRepository = purchaseRepository;
        this.productRepository = productRepository;
        this.supplierRepository = supplierRepository;
        this.businessRepository = businessRepository;
        this.businessDao = businessDao;
        this.firebaseAuth = firebaseAuth;
    }

    @NonNull
    public String getBusinessId() {
        return businessRepository.getActiveBusinessId();
    }

    @NonNull
    public String getCurrentUserId() {
        return firebaseAuth.getCurrentUser() != null ? firebaseAuth.getCurrentUser().getUid() : "local_user";
    }

    @NonNull
    public LiveData<BusinessEntity> observeActiveBusiness() {
        return businessDao.observeBusinessById(getBusinessId());
    }

    @NonNull
    public LiveData<List<PurchaseEntity>> observePurchases() {
        return Transformations.switchMap(searchQuery, query ->
                Transformations.map(purchaseRepository.observePurchases(getBusinessId()), list -> {
                    if (list == null) return new ArrayList<>();
                    String q = query != null ? query.trim().toLowerCase() : "";
                    if (q.isEmpty()) return list;
                    List<PurchaseEntity> filtered = new ArrayList<>();
                    for (PurchaseEntity p : list) {
                        if (p.getPurchaseNumber().toLowerCase().contains(q)
                                || p.getSupplierNameSnapshot().toLowerCase().contains(q)) {
                            filtered.add(p);
                        }
                    }
                    return filtered;
                })
        );
    }

    public void setSearchQuery(@NonNull String query) {
        searchQuery.setValue(query);
    }

    public void refresh() {
        String id = getBusinessId();
        if (!id.isEmpty()) {
            purchaseRepository.refreshPurchases(id);
        }
    }

    @NonNull
    public LiveData<PurchaseEntity> observePurchase(@NonNull String purchaseId) {
        return purchaseRepository.observePurchase(getBusinessId(), purchaseId);
    }

    @NonNull
    public LiveData<List<PurchaseItemEntity>> observePurchaseItems(@NonNull String purchaseId) {
        return purchaseRepository.observePurchaseItems(getBusinessId(), purchaseId);
    }

    @NonNull
    public LiveData<List<ProductEntity>> observeActiveProducts() {
        return productRepository.observeProducts(getBusinessId());
    }

    @NonNull
    public LiveData<List<SupplierEntity>> observeActiveSuppliers() {
        return supplierRepository.observeSuppliers(getBusinessId());
    }

    @NonNull
    public LiveData<List<BillingViewModel.CartItem>> observeCartItems() {
        return cartItems;
    }

    public void addOrIncrementProduct(@NonNull ProductEntity product) {
        List<BillingViewModel.CartItem> current = new ArrayList<>(
                cartItems.getValue() != null ? cartItems.getValue() : new ArrayList<>());
        for (int i = 0; i < current.size(); i++) {
            BillingViewModel.CartItem existing = current.get(i);
            if (existing.product.getProductId().equals(product.getProductId())) {
                current.set(i, new BillingViewModel.CartItem(
                        existing.product,
                        existing.quantity.add(BigDecimal.ONE),
                        existing.unitPriceMinor,
                        0L
                ));
                cartItems.setValue(current);
                return;
            }
        }
        long cost = product.getPurchasePriceMinor() > 0L
                ? product.getPurchasePriceMinor()
                : product.getSellingPriceMinor();
        current.add(new BillingViewModel.CartItem(product, BigDecimal.ONE, cost, 0L));
        cartItems.setValue(current);
    }

    public void updateCartQuantity(@NonNull String productId, @NonNull BigDecimal qty) {
        List<BillingViewModel.CartItem> current = new ArrayList<>(
                cartItems.getValue() != null ? cartItems.getValue() : new ArrayList<>());
        for (int i = 0; i < current.size(); i++) {
            BillingViewModel.CartItem existing = current.get(i);
            if (existing.product.getProductId().equals(productId)) {
                if (qty.compareTo(BigDecimal.ZERO) <= 0) {
                    current.remove(i);
                } else {
                    current.set(i, new BillingViewModel.CartItem(
                            existing.product, qty, existing.unitPriceMinor, 0L));
                }
                cartItems.setValue(current);
                return;
            }
        }
    }

    public void removeCartItem(@NonNull String productId) {
        List<BillingViewModel.CartItem> current = new ArrayList<>(
                cartItems.getValue() != null ? cartItems.getValue() : new ArrayList<>());
        current.removeIf(item -> item.product.getProductId().equals(productId));
        cartItems.setValue(current);
    }

    @NonNull
    public GstCalculator.InvoiceTaxSummary calculateSummary(
            @Nullable BusinessEntity business,
            @Nullable SupplierEntity supplier) {
        boolean isInterState = GstCalculator.isInterStateSupply(
                business != null ? business.getState() : null,
                business != null ? business.getGstin() : null,
                null,
                supplier != null ? supplier.getGstin() : null
        );
        List<BillingViewModel.CartItem> list = cartItems.getValue() != null ? cartItems.getValue() : new ArrayList<>();
        List<GstCalculator.LineTaxResult> lines = new ArrayList<>();
        for (BillingViewModel.CartItem ci : list) {
            lines.add(GstCalculator.calculateLine(
                    ci.quantity,
                    ci.unitPriceMinor,
                    0L,
                    ci.product.getTaxRate(),
                    false,
                    isInterState
            ));
        }
        return GstCalculator.summarizeInvoice(lines, false);
    }

    @NonNull
    public LiveData<Resource<PurchaseEntity>> createPurchase(
            @NonNull SupplierEntity supplier,
            @Nullable String supplierBillNumber,
            @NonNull String paymentMode,
            long paidAmountMinor,
            @Nullable String notes) {
        List<BillingViewModel.CartItem> list = cartItems.getValue() != null ? cartItems.getValue() : new ArrayList<>();
        List<PurchaseRepository.DraftPurchaseLine> draftLines = new ArrayList<>();
        for (BillingViewModel.CartItem ci : list) {
            draftLines.add(new PurchaseRepository.DraftPurchaseLine(
                    ci.product, ci.quantity, ci.unitPriceMinor));
        }
        return purchaseRepository.createPurchase(
                getBusinessId(),
                supplier,
                supplierBillNumber,
                draftLines,
                paymentMode,
                paidAmountMinor,
                notes,
                getCurrentUserId()
        );
    }

    @NonNull
    public LiveData<Resource<PurchaseEntity>> returnPurchase(@NonNull String purchaseId) {
        return purchaseRepository.returnPurchase(getBusinessId(), purchaseId, getCurrentUserId());
    }
}
