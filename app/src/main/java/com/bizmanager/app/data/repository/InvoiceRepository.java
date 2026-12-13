package com.bizmanager.app.data.repository;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.bizmanager.app.data.local.dao.BusinessDao;
import com.bizmanager.app.data.local.dao.CustomerDao;
import com.bizmanager.app.data.local.dao.InvoiceDao;
import com.bizmanager.app.data.local.dao.InvoiceItemDao;
import com.bizmanager.app.data.local.dao.LedgerEntryDao;
import com.bizmanager.app.data.local.dao.ProductDao;
import com.bizmanager.app.data.local.dao.StockMovementDao;
import com.bizmanager.app.data.local.dao.SyncQueueDao;
import com.bizmanager.app.data.local.database.BizManagerDatabase;
import com.bizmanager.app.data.local.entity.BusinessEntity;
import com.bizmanager.app.data.local.entity.CustomerEntity;
import com.bizmanager.app.data.local.entity.InvoiceEntity;
import com.bizmanager.app.data.local.entity.InvoiceItemEntity;
import com.bizmanager.app.data.local.entity.LedgerEntryEntity;
import com.bizmanager.app.data.local.entity.ProductEntity;
import com.bizmanager.app.data.local.entity.StockMovementEntity;
import com.bizmanager.app.data.local.entity.SyncQueueEntity;
import com.bizmanager.app.data.remote.dto.InvoiceDto;
import com.bizmanager.app.data.remote.dto.InvoiceItemDto;
import com.bizmanager.app.domain.billing.GstCalculator;
import com.bizmanager.app.domain.validation.InvoiceValidator;
import com.bizmanager.app.utils.AppError;
import com.bizmanager.app.utils.AppExecutors;
import com.bizmanager.app.utils.NetworkMonitor;
import com.bizmanager.app.utils.Resource;
import com.bizmanager.app.utils.constants.AppConstants;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.gson.Gson;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import javax.inject.Inject;
import javax.inject.Singleton;

/**
 * Offline-first transactional repository for GST sales invoices, stock deduction,
 * customer ledger updates, and invoice cancellation.
 */
@Singleton
public class InvoiceRepository {

    public static final class DraftLine {
        @NonNull public final ProductEntity product;
        @NonNull public final BigDecimal quantity;
        public final long unitPriceMinor;
        public final long discountMinor;

        public DraftLine(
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

    private final BizManagerDatabase database;
    private final FirebaseFirestore firestore;
    private final InvoiceDao invoiceDao;
    private final InvoiceItemDao invoiceItemDao;
    private final BusinessDao businessDao;
    private final ProductDao productDao;
    private final StockMovementDao stockMovementDao;
    private final CustomerDao customerDao;
    private final LedgerEntryDao ledgerEntryDao;
    private final SyncQueueDao syncQueueDao;
    private final NetworkMonitor networkMonitor;
    private final Gson gson;
    private final AppExecutors executors;

    @Inject
    public InvoiceRepository(
            @NonNull BizManagerDatabase database,
            @NonNull FirebaseFirestore firestore,
            @NonNull InvoiceDao invoiceDao,
            @NonNull InvoiceItemDao invoiceItemDao,
            @NonNull BusinessDao businessDao,
            @NonNull ProductDao productDao,
            @NonNull StockMovementDao stockMovementDao,
            @NonNull CustomerDao customerDao,
            @NonNull LedgerEntryDao ledgerEntryDao,
            @NonNull SyncQueueDao syncQueueDao,
            @NonNull NetworkMonitor networkMonitor,
            @NonNull Gson gson,
            @NonNull AppExecutors executors) {
        this.database = database;
        this.firestore = firestore;
        this.invoiceDao = invoiceDao;
        this.invoiceItemDao = invoiceItemDao;
        this.businessDao = businessDao;
        this.productDao = productDao;
        this.stockMovementDao = stockMovementDao;
        this.customerDao = customerDao;
        this.ledgerEntryDao = ledgerEntryDao;
        this.syncQueueDao = syncQueueDao;
        this.networkMonitor = networkMonitor;
        this.gson = gson;
        this.executors = executors;
    }

    @NonNull
    public LiveData<List<InvoiceEntity>> observeInvoices(@NonNull String businessId) {
        return invoiceDao.observeInvoices(businessId);
    }

    @NonNull
    public LiveData<InvoiceEntity> observeInvoice(@NonNull String businessId, @NonNull String invoiceId) {
        return invoiceDao.observeInvoiceById(businessId, invoiceId);
    }

    @NonNull
    public LiveData<List<InvoiceItemEntity>> observeInvoiceItems(@NonNull String businessId, @NonNull String invoiceId) {
        return invoiceItemDao.observeItemsForInvoice(businessId, invoiceId);
    }

    public void updatePdfPath(@NonNull String businessId, @NonNull String invoiceId, @NonNull String pdfPath) {
        executors.diskIO().execute(() ->
                invoiceDao.updatePdfPath(businessId, invoiceId, pdfPath, System.currentTimeMillis()));
    }

    public void refreshInvoices(@NonNull String businessId) {
        firestore.collection(AppConstants.COL_BUSINESSES)
                .document(businessId)
                .collection(AppConstants.SUB_INVOICES)
                .get()
                .addOnSuccessListener(snapshot -> executors.diskIO().execute(() -> {
                    List<InvoiceEntity> invoices = new ArrayList<>();
                    List<InvoiceItemEntity> allItems = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        InvoiceDto dto = doc.toObject(InvoiceDto.class);
                        if (dto != null) {
                            invoices.add(toEntity(dto));
                            if (dto.items != null) {
                                for (InvoiceItemDto itemDto : dto.items) {
                                    allItems.add(toItemEntity(itemDto));
                                }
                            }
                        }
                    }
                    database.runInTransaction(() -> {
                        invoiceDao.upsertAll(invoices);
                        if (!allItems.isEmpty()) {
                            invoiceItemDao.insertAll(allItems);
                        }
                    });
                }));
    }

    @NonNull
    public LiveData<Resource<InvoiceEntity>> createInvoice(
            @NonNull String businessId,
            @Nullable CustomerEntity customer,
            @Nullable String placeOfSupplyState,
            boolean isTaxInclusive,
            @NonNull List<DraftLine> draftLines,
            @NonNull String paymentMode,
            long paidAmountMinor,
            @Nullable String notes,
            @NonNull String userId) {
        MutableLiveData<Resource<InvoiceEntity>> result = new MutableLiveData<>();
        result.setValue(Resource.loading(null));

        executors.diskIO().execute(() -> {
            try {
                BusinessEntity business = businessDao.getBusinessByIdSync(businessId);
                if (business == null) {
                    result.postValue(Resource.error(AppError.validation("Active business not found."), null));
                    return;
                }

                boolean isInterState = GstCalculator.isInterStateSupply(
                        business.getState(),
                        business.getGstin(),
                        placeOfSupplyState,
                        customer != null ? customer.getGstin() : null
                );

                List<InvoiceValidator.LineInput> validatorLines = new ArrayList<>();
                List<GstCalculator.LineTaxResult> taxResults = new ArrayList<>();
                for (DraftLine d : draftLines) {
                    validatorLines.add(new InvoiceValidator.LineInput(
                            d.product.getProductId(),
                            d.product.getProductName(),
                            d.quantity,
                            d.unitPriceMinor,
                            d.discountMinor
                    ));
                    taxResults.add(GstCalculator.calculateLine(
                            d.quantity,
                            d.unitPriceMinor,
                            d.discountMinor,
                            d.product.getTaxRate(),
                            isTaxInclusive,
                            isInterState
                    ));
                }

                GstCalculator.InvoiceTaxSummary summary = GstCalculator.summarizeInvoice(taxResults, true);
                String validationError = InvoiceValidator.validateInvoice(
                        validatorLines,
                        customer != null ? customer.getCustomerId() : null,
                        paymentMode,
                        paidAmountMinor,
                        summary.grandTotalMinor
                );
                if (validationError != null) {
                    result.postValue(Resource.error(AppError.validation(validationError), null));
                    return;
                }

                long now = System.currentTimeMillis();
                String invoiceId = UUID.randomUUID().toString();

                final InvoiceEntity[] createdHolder = new InvoiceEntity[1];
                final List<InvoiceItemEntity> itemEntities = new ArrayList<>();

                database.runInTransaction(() -> {
                    BusinessEntity txBiz = businessDao.getBusinessByIdSync(businessId);
                    long seq = txBiz != null ? Math.max(1L, txBiz.getNextInvoiceNumber()) : 1L;
                    String prefix = (txBiz != null && !txBiz.getInvoicePrefix().isEmpty())
                            ? txBiz.getInvoicePrefix() : "INV-";
                    String invoiceNumber = prefix + String.format("%04d", seq);
                    if (txBiz != null) {
                        txBiz.setNextInvoiceNumber(seq + 1L);
                        txBiz.setUpdatedAt(now);
                        businessDao.upsert(txBiz);
                    }

                    // Deduct stock atomically
                    for (int i = 0; i < draftLines.size(); i++) {
                        DraftLine dl = draftLines.get(i);
                        GstCalculator.LineTaxResult tr = taxResults.get(i);
                        ProductEntity prod = productDao.getProductByIdSync(businessId, dl.product.getProductId());
                        if (prod == null) {
                            throw new IllegalStateException("Product no longer exists: " + dl.product.getProductName());
                        }
                        if (prod.isTrackInventory()) {
                            BigDecimal prevStock = prod.getCurrentStock();
                            BigDecimal newStock = prevStock.subtract(dl.quantity);
                            if (newStock.compareTo(BigDecimal.ZERO) < 0) {
                                throw new IllegalStateException("Insufficient stock for " + prod.getProductName()
                                        + " (available: " + prevStock.toPlainString() + ")");
                            }
                            prod.setCurrentStock(newStock);
                            prod.setUpdatedAt(now);
                            productDao.upsert(prod);

                            if (stockMovementDao.countByReference(businessId, "INVOICE", invoiceId, prod.getProductId()) == 0) {
                                stockMovementDao.insert(new StockMovementEntity(
                                        UUID.randomUUID().toString(),
                                        businessId,
                                        prod.getProductId(),
                                        prod.getProductName(),
                                        AppConstants.MOVEMENT_SALE,
                                        dl.quantity.negate(),
                                        prevStock,
                                        newStock,
                                        "INVOICE",
                                        invoiceId,
                                        "Invoice " + invoiceNumber,
                                        userId,
                                        now
                                ));
                            }
                        }

                        itemEntities.add(new InvoiceItemEntity(
                                UUID.randomUUID().toString(),
                                invoiceId,
                                businessId,
                                prod.getProductId(),
                                prod.getProductName(),
                                prod.getHsnSacCode(),
                                prod.getUnit(),
                                dl.quantity,
                                dl.unitPriceMinor,
                                tr.discountMinor,
                                tr.taxableAmountMinor,
                                prod.getTaxRate(),
                                tr.cgstMinor,
                                tr.sgstMinor,
                                tr.igstMinor,
                                tr.lineTotalMinor
                        ));
                    }

                    long balanceDue = summary.grandTotalMinor - paidAmountMinor;
                    String paymentStatus;
                    if (balanceDue == 0L) {
                        paymentStatus = AppConstants.INVOICE_STATUS_PAID;
                    } else if (paidAmountMinor > 0L) {
                        paymentStatus = AppConstants.INVOICE_STATUS_PARTIAL;
                    } else {
                        paymentStatus = AppConstants.INVOICE_STATUS_UNPAID;
                    }

                    InvoiceEntity invoice = new InvoiceEntity(
                            invoiceId,
                            businessId,
                            invoiceNumber,
                            customer != null ? customer.getCustomerId() : null,
                            customer != null ? customer.getCustomerName() : "Walk-in Customer",
                            customer != null ? customer.getGstin() : null,
                            placeOfSupplyState,
                            business.getState(),
                            isInterState,
                            isTaxInclusive,
                            now,
                            now,
                            summary.subtotalMinor,
                            summary.discountMinor,
                            summary.taxableAmountMinor,
                            summary.cgstMinor,
                            summary.sgstMinor,
                            summary.igstMinor,
                            summary.totalTaxMinor,
                            summary.roundOffMinor,
                            summary.grandTotalMinor,
                            paidAmountMinor,
                            balanceDue,
                            paymentStatus,
                            paymentMode,
                            notes,
                            null,
                            userId,
                            now,
                            now
                    );
                    invoiceDao.upsert(invoice);
                    invoiceItemDao.insertAll(itemEntities);
                    createdHolder[0] = invoice;

                    // Update customer balance & ledger if customer attached
                    if (customer != null) {
                        CustomerEntity txCust = customerDao.getCustomerByIdSync(businessId, customer.getCustomerId());
                        if (txCust != null) {
                            long newSales = txCust.getTotalSalesMinor() + summary.grandTotalMinor;
                            long newPaid = txCust.getTotalPaidMinor() + paidAmountMinor;
                            long balanceAfterSale = CustomerRepository.computeCustomerBalanceMinor(
                                    txCust.getOpeningBalanceMinor(), newSales, txCust.getTotalPaidMinor());
                            long finalBalance = CustomerRepository.computeCustomerBalanceMinor(
                                    txCust.getOpeningBalanceMinor(), newSales, newPaid);

                            txCust.setTotalSalesMinor(newSales);
                            txCust.setTotalPaidMinor(newPaid);
                            txCust.setCurrentBalanceMinor(finalBalance);
                            txCust.setUpdatedAt(now);
                            customerDao.upsert(txCust);

                            ledgerEntryDao.insert(new LedgerEntryEntity(
                                    UUID.randomUUID().toString(),
                                    businessId,
                                    AppConstants.PARTY_CUSTOMER,
                                    txCust.getCustomerId(),
                                    "SALE",
                                    invoiceId,
                                    "Invoice " + invoiceNumber,
                                    summary.grandTotalMinor,
                                    0L,
                                    balanceAfterSale,
                                    now
                            ));

                            if (paidAmountMinor > 0L) {
                                ledgerEntryDao.insert(new LedgerEntryEntity(
                                        UUID.randomUUID().toString(),
                                        businessId,
                                        AppConstants.PARTY_CUSTOMER,
                                        txCust.getCustomerId(),
                                        "PAYMENT",
                                        invoiceId,
                                        "Payment (" + paymentMode + ") for " + invoiceNumber,
                                        0L,
                                        paidAmountMinor,
                                        finalBalance,
                                        now + 1L
                                ));
                            }
                        }
                    }
                });

                InvoiceEntity created = createdHolder[0];
                InvoiceDto dto = toDto(created, itemEntities);
                if (networkMonitor.checkCurrentConnectivity()) {
                    firestore.collection(AppConstants.COL_BUSINESSES)
                            .document(businessId)
                            .collection(AppConstants.SUB_INVOICES)
                            .document(created.getInvoiceId())
                            .set(dto)
                            .addOnSuccessListener(unused -> result.postValue(Resource.success(created)))
                            .addOnFailureListener(e -> {
                                enqueueSync(businessId, created.getInvoiceId(), AppConstants.OP_CREATE, dto);
                                result.postValue(Resource.offlineCached(created));
                            });
                } else {
                    enqueueSync(businessId, created.getInvoiceId(), AppConstants.OP_CREATE, dto);
                    result.postValue(Resource.offlineCached(created));
                }
            } catch (Exception e) {
                result.postValue(Resource.error(AppError.validation(
                        e.getMessage() != null ? e.getMessage() : "Could not create invoice."), null));
            }
        });
        return result;
    }

    @NonNull
    public LiveData<Resource<InvoiceEntity>> cancelInvoice(
            @NonNull String businessId,
            @NonNull String invoiceId,
            @NonNull String userId) {
        MutableLiveData<Resource<InvoiceEntity>> result = new MutableLiveData<>();
        result.setValue(Resource.loading(null));

        executors.diskIO().execute(() -> {
            try {
                long now = System.currentTimeMillis();
                final InvoiceEntity[] updatedHolder = new InvoiceEntity[1];
                final List<InvoiceItemEntity> items = invoiceItemDao.getItemsForInvoiceSync(businessId, invoiceId);

                database.runInTransaction(() -> {
                    InvoiceEntity inv = invoiceDao.getInvoiceByIdSync(businessId, invoiceId);
                    if (inv == null) {
                        throw new IllegalStateException("Invoice not found.");
                    }
                    if (AppConstants.INVOICE_STATUS_CANCELLED.equals(inv.getPaymentStatus())) {
                        throw new IllegalStateException("Invoice is already cancelled.");
                    }

                    // Restore stock for tracked items
                    for (InvoiceItemEntity item : items) {
                        ProductEntity prod = productDao.getProductByIdSync(businessId, item.getProductId());
                        if (prod != null && prod.isTrackInventory()) {
                            BigDecimal prev = prod.getCurrentStock();
                            BigDecimal restored = prev.add(item.getQuantity());
                            prod.setCurrentStock(restored);
                            prod.setUpdatedAt(now);
                            productDao.upsert(prod);

                            stockMovementDao.insert(new StockMovementEntity(
                                    UUID.randomUUID().toString(),
                                    businessId,
                                    prod.getProductId(),
                                    prod.getProductName(),
                                    AppConstants.MOVEMENT_ADJUSTMENT,
                                    item.getQuantity(),
                                    prev,
                                    restored,
                                    "INVOICE_CANCEL",
                                    invoiceId,
                                    "Cancelled " + inv.getInvoiceNumber(),
                                    userId,
                                    now
                            ));
                        }
                    }

                    // Reverse customer ledger & totals
                    if (inv.getCustomerId() != null) {
                        CustomerEntity cust = customerDao.getCustomerByIdSync(businessId, inv.getCustomerId());
                        if (cust != null) {
                            long newSales = Math.max(0L, cust.getTotalSalesMinor() - inv.getGrandTotalMinor());
                            long newPaid = Math.max(0L, cust.getTotalPaidMinor() - inv.getPaidAmountMinor());
                            long newBalance = CustomerRepository.computeCustomerBalanceMinor(
                                    cust.getOpeningBalanceMinor(), newSales, newPaid);
                            cust.setTotalSalesMinor(newSales);
                            cust.setTotalPaidMinor(newPaid);
                            cust.setCurrentBalanceMinor(newBalance);
                            cust.setUpdatedAt(now);
                            customerDao.upsert(cust);

                            ledgerEntryDao.insert(new LedgerEntryEntity(
                                    UUID.randomUUID().toString(),
                                    businessId,
                                    AppConstants.PARTY_CUSTOMER,
                                    cust.getCustomerId(),
                                    "CANCEL",
                                    invoiceId,
                                    "Cancelled Invoice " + inv.getInvoiceNumber(),
                                    0L,
                                    inv.getBalanceDueMinor(),
                                    newBalance,
                                    now
                            ));
                        }
                    }

                    inv.setPaymentStatus(AppConstants.INVOICE_STATUS_CANCELLED);
                    inv.setBalanceDueMinor(0L);
                    inv.setUpdatedAt(now);
                    invoiceDao.upsert(inv);
                    updatedHolder[0] = inv;
                });

                InvoiceEntity cancelled = updatedHolder[0];
                InvoiceDto dto = toDto(cancelled, items);
                if (networkMonitor.checkCurrentConnectivity()) {
                    firestore.collection(AppConstants.COL_BUSINESSES)
                            .document(businessId)
                            .collection(AppConstants.SUB_INVOICES)
                            .document(cancelled.getInvoiceId())
                            .set(dto)
                            .addOnSuccessListener(unused -> result.postValue(Resource.success(cancelled)))
                            .addOnFailureListener(e -> {
                                enqueueSync(businessId, cancelled.getInvoiceId(), AppConstants.OP_UPDATE, dto);
                                result.postValue(Resource.offlineCached(cancelled));
                            });
                } else {
                    enqueueSync(businessId, cancelled.getInvoiceId(), AppConstants.OP_UPDATE, dto);
                    result.postValue(Resource.offlineCached(cancelled));
                }
            } catch (Exception e) {
                result.postValue(Resource.error(AppError.validation(
                        e.getMessage() != null ? e.getMessage() : "Could not cancel invoice."), null));
            }
        });
        return result;
    }

    private void enqueueSync(String businessId, String docId, String op, InvoiceDto dto) {
        long now = System.currentTimeMillis();
        syncQueueDao.enqueue(new SyncQueueEntity(
                businessId,
                AppConstants.SUB_INVOICES,
                docId,
                op,
                gson.toJson(dto),
                AppConstants.SUB_INVOICES + "_" + docId + "_" + op + "_" + now,
                now,
                0,
                AppConstants.SYNC_PENDING,
                null
        ));
    }

    private static InvoiceDto toDto(InvoiceEntity e, List<InvoiceItemEntity> items) {
        List<InvoiceItemDto> itemDtos = new ArrayList<>();
        for (InvoiceItemEntity it : items) {
            itemDtos.add(new InvoiceItemDto(
                    it.getItemId(), it.getInvoiceId(), it.getBusinessId(),
                    it.getProductId(), it.getProductNameSnapshot(), it.getHsnSacCode(),
                    it.getUnitSnapshot(), it.getQuantity().toPlainString(),
                    it.getUnitPriceMinor(), it.getDiscountMinor(), it.getTaxableAmountMinor(),
                    it.getTaxRate().toPlainString(), it.getCgstMinor(), it.getSgstMinor(),
                    it.getIgstMinor(), it.getTotalAmountMinor()
            ));
        }
        return new InvoiceDto(
                e.getInvoiceId(), e.getBusinessId(), e.getInvoiceNumber(), e.getCustomerId(),
                e.getCustomerNameSnapshot(), e.getCustomerGstinSnapshot(), e.getPlaceOfSupplyState(),
                e.getBusinessStateSnapshot(), e.isInterState(), e.isTaxInclusive(),
                e.getInvoiceDate(), e.getDueDate(), e.getSubtotalMinor(), e.getDiscountMinor(),
                e.getTaxableAmountMinor(), e.getCgstMinor(), e.getSgstMinor(), e.getIgstMinor(),
                e.getTotalTaxMinor(), e.getRoundOffMinor(), e.getGrandTotalMinor(),
                e.getPaidAmountMinor(), e.getBalanceDueMinor(), e.getPaymentStatus(),
                e.getPaymentMode(), e.getNotes(), e.getCreatedBy(), e.getCreatedAt(),
                e.getUpdatedAt(), itemDtos
        );
    }

    private static InvoiceEntity toEntity(InvoiceDto d) {
        return new InvoiceEntity(
                d.invoiceId, d.businessId, d.invoiceNumber, d.customerId,
                d.customerNameSnapshot, d.customerGstinSnapshot, d.placeOfSupplyState,
                d.businessStateSnapshot, d.isInterState, d.isTaxInclusive,
                d.invoiceDate, d.dueDate, d.subtotalMinor, d.discountMinor,
                d.taxableAmountMinor, d.cgstMinor, d.sgstMinor, d.igstMinor,
                d.totalTaxMinor, d.roundOffMinor, d.grandTotalMinor,
                d.paidAmountMinor, d.balanceDueMinor, d.paymentStatus,
                d.paymentMode, d.notes, null, d.createdBy, d.createdAt, d.updatedAt
        );
    }

    private static InvoiceItemEntity toItemEntity(InvoiceItemDto d) {
        return new InvoiceItemEntity(
                d.itemId, d.invoiceId, d.businessId, d.productId,
                d.productNameSnapshot, d.hsnSacCode, d.unitSnapshot,
                new BigDecimal(d.quantity != null ? d.quantity : "1"),
                d.unitPriceMinor, d.discountMinor, d.taxableAmountMinor,
                new BigDecimal(d.taxRate != null ? d.taxRate : "0"),
                d.cgstMinor, d.sgstMinor, d.igstMinor, d.totalAmountMinor
        );
    }
}
