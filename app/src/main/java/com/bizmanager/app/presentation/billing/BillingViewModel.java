package com.bizmanager.app.presentation.billing;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.bizmanager.app.data.local.dao.BusinessDao;
import com.bizmanager.app.data.local.entity.BusinessEntity;
import com.bizmanager.app.data.local.entity.CustomerEntity;
import com.bizmanager.app.data.local.entity.InvoiceEntity;
import com.bizmanager.app.data.local.entity.InvoiceItemEntity;
import com.bizmanager.app.data.local.entity.ProductEntity;
import com.bizmanager.app.data.repository.BusinessRepository;
import com.bizmanager.app.data.repository.CustomerRepository;
import com.bizmanager.app.data.repository.InvoiceRepository;
import com.bizmanager.app.data.repository.ProductRepository;
import com.bizmanager.app.domain.billing.GstCalculator;
import com.bizmanager.app.utils.Resource;
import com.google.firebase.auth.FirebaseAuth;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class BillingViewModel extends ViewModel {

    public static final class CartItem {
        @NonNull public final ProductEntity product;
        @NonNull public BigDecimal quantity;
        public long unitPriceMinor;
        public long discountMinor;

        public CartItem(
                @NonNull ProductEntity product,
                @NonNull BigDecimal quantity,
                long unitPriceMinor,
                long discountMinor) {
            this.product = product;
            this.quantity = quantity;
            this.unitPriceMinor = unitPriceMinor;
            this.discountMinor = discountMinor;
        }
    }

    private final InvoiceRepository invoiceRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final BusinessRepository businessRepository;
    private final BusinessDao businessDao;
    private final FirebaseAuth firebaseAuth;

    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");
    private final MutableLiveData<String> statusFilter = new MutableLiveData<>("ALL");
    private final MutableLiveData<List<CartItem>> cartItems = new MutableLiveData<>(new ArrayList<>());

    @Inject
    public BillingViewModel(
            @NonNull InvoiceRepository invoiceRepository,
            @NonNull ProductRepository productRepository,
            @NonNull CustomerRepository customerRepository,
            @NonNull BusinessRepository businessRepository,
            @NonNull BusinessDao businessDao,
            @NonNull FirebaseAuth firebaseAuth) {
        this.invoiceRepository = invoiceRepository;
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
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
    public LiveData<List<InvoiceEntity>> observeFilteredInvoices() {
        return Transformations.switchMap(searchQuery, query ->
                Transformations.switchMap(statusFilter, status ->
                        Transformations.map(invoiceRepository.observeInvoices(getBusinessId()), list -> {
                            if (list == null) return new ArrayList<>();
                            String q = query != null ? query.trim().toLowerCase() : "";
                            String st = status != null ? status : "ALL";
                            List<InvoiceEntity> out = new ArrayList<>();
                            for (InvoiceEntity inv : list) {
                                boolean matchesStatus = "ALL".equals(st) || st.equalsIgnoreCase(inv.getPaymentStatus());
                                boolean matchesQuery = q.isEmpty()
                                        || inv.getInvoiceNumber().toLowerCase().contains(q)
                                        || inv.getCustomerNameSnapshot().toLowerCase().contains(q);
                                if (matchesStatus && matchesQuery) {
                                    out.add(inv);
                                }
                            }
                            return out;
                        })
                )
        );
    }

    public void setSearchQuery(@NonNull String query) {
        searchQuery.setValue(query);
    }

    public void setStatusFilter(@NonNull String status) {
        statusFilter.setValue(status);
    }

    public void refreshInvoices() {
        String id = getBusinessId();
        if (!id.isEmpty()) {
            invoiceRepository.refreshInvoices(id);
        }
    }

    @NonNull
    public LiveData<InvoiceEntity> observeInvoice(@NonNull String invoiceId) {
        return invoiceRepository.observeInvoice(getBusinessId(), invoiceId);
    }

    @NonNull
    public LiveData<List<InvoiceItemEntity>> observeInvoiceItems(@NonNull String invoiceId) {
        return invoiceRepository.observeInvoiceItems(getBusinessId(), invoiceId);
    }

    @NonNull
    public LiveData<List<ProductEntity>> observeActiveProducts() {
        return productRepository.observeProducts(getBusinessId());
    }

    @NonNull
    public LiveData<List<CustomerEntity>> observeActiveCustomers() {
        return customerRepository.observeCustomers(getBusinessId());
    }

    @NonNull
    public LiveData<List<CartItem>> observeCartItems() {
        return cartItems;
    }

    public void addOrIncrementProduct(@NonNull ProductEntity product) {
        List<CartItem> current = new ArrayList<>(
                cartItems.getValue() != null ? cartItems.getValue() : new ArrayList<>());
        for (int i = 0; i < current.size(); i++) {
            CartItem existing = current.get(i);
            if (existing.product.getProductId().equals(product.getProductId())) {
                CartItem updated = new CartItem(
                        existing.product,
                        existing.quantity.add(BigDecimal.ONE),
                        existing.unitPriceMinor,
                        existing.discountMinor
                );
                current.set(i, updated);
                cartItems.setValue(current);
                return;
            }
        }
        current.add(new CartItem(product, BigDecimal.ONE, product.getSellingPriceMinor(), 0L));
        cartItems.setValue(current);
    }

    public void updateCartQuantity(@NonNull String productId, @NonNull BigDecimal newQty) {
        List<CartItem> current = new ArrayList<>(
                cartItems.getValue() != null ? cartItems.getValue() : new ArrayList<>());
        for (int i = 0; i < current.size(); i++) {
            CartItem existing = current.get(i);
            if (existing.product.getProductId().equals(productId)) {
                if (newQty.compareTo(BigDecimal.ZERO) <= 0) {
                    current.remove(i);
                } else {
                    current.set(i, new CartItem(existing.product, newQty, existing.unitPriceMinor, existing.discountMinor));
                }
                cartItems.setValue(current);
                return;
            }
        }
    }

    public void removeCartItem(@NonNull String productId) {
        List<CartItem> current = new ArrayList<>(
                cartItems.getValue() != null ? cartItems.getValue() : new ArrayList<>());
        current.removeIf(item -> item.product.getProductId().equals(productId));
        cartItems.setValue(current);
    }

    @NonNull
    public GstCalculator.InvoiceTaxSummary calculateCartSummary(
            @Nullable BusinessEntity business,
            @Nullable CustomerEntity customer,
            @Nullable String placeOfSupplyState,
            boolean isTaxInclusive) {
        boolean isInterState = GstCalculator.isInterStateSupply(
                business != null ? business.getState() : null,
                business != null ? business.getGstin() : null,
                placeOfSupplyState,
                customer != null ? customer.getGstin() : null
        );
        List<CartItem> list = cartItems.getValue() != null ? cartItems.getValue() : new ArrayList<>();
        List<GstCalculator.LineTaxResult> lines = new ArrayList<>();
        for (CartItem ci : list) {
            lines.add(GstCalculator.calculateLine(
                    ci.quantity,
                    ci.unitPriceMinor,
                    ci.discountMinor,
                    ci.product.getTaxRate(),
                    isTaxInclusive,
                    isInterState
            ));
        }
        return GstCalculator.summarizeInvoice(lines, true);
    }

    @NonNull
    public LiveData<Resource<InvoiceEntity>> createInvoice(
            @Nullable CustomerEntity customer,
            @Nullable String placeOfSupplyState,
            boolean isTaxInclusive,
            @NonNull String paymentMode,
            long paidAmountMinor,
            @Nullable String notes) {
        List<CartItem> list = cartItems.getValue() != null ? cartItems.getValue() : new ArrayList<>();
        List<InvoiceRepository.DraftLine> draftLines = new ArrayList<>();
        for (CartItem ci : list) {
            draftLines.add(new InvoiceRepository.DraftLine(
                    ci.product, ci.quantity, ci.unitPriceMinor, ci.discountMinor));
        }
        return invoiceRepository.createInvoice(
                getBusinessId(),
                customer,
                placeOfSupplyState,
                isTaxInclusive,
                draftLines,
                paymentMode,
                paidAmountMinor,
                notes,
                getCurrentUserId()
        );
    }

    @NonNull
    public LiveData<Resource<InvoiceEntity>> cancelInvoice(@NonNull String invoiceId) {
        return invoiceRepository.cancelInvoice(getBusinessId(), invoiceId, getCurrentUserId());
    }

    public void updatePdfPath(@NonNull String invoiceId, @NonNull String pdfPath) {
        invoiceRepository.updatePdfPath(getBusinessId(), invoiceId, pdfPath);
    }
}
