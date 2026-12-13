package com.bizmanager.app.data.repository;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.bizmanager.app.data.local.dao.CustomerDao;
import com.bizmanager.app.data.local.dao.InvoiceDao;
import com.bizmanager.app.data.local.dao.LedgerEntryDao;
import com.bizmanager.app.data.local.dao.PaymentDao;
import com.bizmanager.app.data.local.dao.PurchaseDao;
import com.bizmanager.app.data.local.dao.SupplierDao;
import com.bizmanager.app.data.local.dao.SyncQueueDao;
import com.bizmanager.app.data.local.database.BizManagerDatabase;
import com.bizmanager.app.data.local.entity.CustomerEntity;
import com.bizmanager.app.data.local.entity.InvoiceEntity;
import com.bizmanager.app.data.local.entity.LedgerEntryEntity;
import com.bizmanager.app.data.local.entity.PaymentEntity;
import com.bizmanager.app.data.local.entity.PurchaseEntity;
import com.bizmanager.app.data.local.entity.SupplierEntity;
import com.bizmanager.app.data.local.entity.SyncQueueEntity;
import com.bizmanager.app.data.remote.dto.PaymentDto;
import com.bizmanager.app.domain.validation.PaymentValidator;
import com.bizmanager.app.utils.AppError;
import com.bizmanager.app.utils.AppExecutors;
import com.bizmanager.app.utils.NetworkMonitor;
import com.bizmanager.app.utils.Resource;
import com.bizmanager.app.utils.constants.AppConstants;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import javax.inject.Inject;
import javax.inject.Singleton;

/**
 * Offline-first repository for Customer Receipts (IN) and Supplier Payouts (OUT)
 * with atomic invoice/purchase allocation and party ledger reconciliation.
 */
@Singleton
public class PaymentRepository {

    private final BizManagerDatabase database;
    private final FirebaseFirestore firestore;
    private final PaymentDao paymentDao;
    private final CustomerDao customerDao;
    private final SupplierDao supplierDao;
    private final InvoiceDao invoiceDao;
    private final PurchaseDao purchaseDao;
    private final LedgerEntryDao ledgerEntryDao;
    private final SyncQueueDao syncQueueDao;
    private final NetworkMonitor networkMonitor;
    private final Gson gson;
    private final AppExecutors executors;

    @Inject
    public PaymentRepository(
            @NonNull BizManagerDatabase database,
            @NonNull FirebaseFirestore firestore,
            @NonNull PaymentDao paymentDao,
            @NonNull CustomerDao customerDao,
            @NonNull SupplierDao supplierDao,
            @NonNull InvoiceDao invoiceDao,
            @NonNull PurchaseDao purchaseDao,
            @NonNull LedgerEntryDao ledgerEntryDao,
            @NonNull SyncQueueDao syncQueueDao,
            @NonNull NetworkMonitor networkMonitor,
            @NonNull Gson gson,
            @NonNull AppExecutors executors) {
        this.database = database;
        this.firestore = firestore;
        this.paymentDao = paymentDao;
        this.customerDao = customerDao;
        this.supplierDao = supplierDao;
        this.invoiceDao = invoiceDao;
        this.purchaseDao = purchaseDao;
        this.ledgerEntryDao = ledgerEntryDao;
        this.syncQueueDao = syncQueueDao;
        this.networkMonitor = networkMonitor;
        this.gson = gson;
        this.executors = executors;
    }

    @NonNull
    public LiveData<List<PaymentEntity>> observePayments(@NonNull String businessId) {
        return paymentDao.observePayments(businessId);
    }

    public void refreshPayments(@NonNull String businessId) {
        firestore.collection(AppConstants.COL_BUSINESSES)
                .document(businessId)
                .collection(AppConstants.SUB_PAYMENTS)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<PaymentEntity> list = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        PaymentDto dto = doc.toObject(PaymentDto.class);
                        if (dto != null) {
                            list.add(toEntity(dto));
                        }
                    }
                    executors.diskIO().execute(() -> paymentDao.upsertAll(list));
                });
    }

    @NonNull
    public LiveData<Resource<PaymentEntity>> recordPayment(
            @NonNull String businessId,
            @NonNull String direction,
            @NonNull String partyId,
            @NonNull String partyName,
            @Nullable String referenceId,
            long amountMinor,
            @NonNull String paymentMode,
            @Nullable String referenceNumber,
            @Nullable String notes,
            @NonNull String userId) {
        MutableLiveData<Resource<PaymentEntity>> result = new MutableLiveData<>();
        result.setValue(Resource.loading(null));

        executors.diskIO().execute(() -> {
            try {
                long targetBalanceDue = Long.MAX_VALUE;
                if (referenceId != null && !referenceId.trim().isEmpty()) {
                    if (AppConstants.PAYMENT_IN.equals(direction)) {
                        InvoiceEntity inv = invoiceDao.getInvoiceByIdSync(businessId, referenceId);
                        targetBalanceDue = inv != null ? inv.getBalanceDueMinor() : 0L;
                    } else {
                        PurchaseEntity pur = purchaseDao.getPurchaseByIdSync(businessId, referenceId);
                        targetBalanceDue = pur != null ? pur.getBalanceDueMinor() : 0L;
                    }
                }

                String error = PaymentValidator.validatePayment(partyId, amountMinor, referenceId, targetBalanceDue);
                if (error != null) {
                    result.postValue(Resource.error(AppError.validation(error), null));
                    return;
                }

                long now = System.currentTimeMillis();
                String paymentId = UUID.randomUUID().toString();
                boolean isIn = AppConstants.PAYMENT_IN.equals(direction);
                String partyType = isIn ? AppConstants.PARTY_CUSTOMER : AppConstants.PARTY_SUPPLIER;
                String refType = (referenceId != null && !referenceId.trim().isEmpty())
                        ? (isIn ? "INVOICE" : "PURCHASE") : "ON_ACCOUNT";

                PaymentEntity payment = new PaymentEntity(
                        paymentId,
                        businessId,
                        direction,
                        partyType,
                        partyId,
                        partyName,
                        refType,
                        referenceId,
                        amountMinor,
                        paymentMode,
                        referenceNumber,
                        now,
                        notes,
                        userId,
                        now,
                        now
                );

                database.runInTransaction(() -> {
                    paymentDao.upsert(payment);

                    if (isIn) {
                        if (referenceId != null && !referenceId.trim().isEmpty()) {
                            InvoiceEntity inv = invoiceDao.getInvoiceByIdSync(businessId, referenceId);
                            if (inv != null) {
                                long newPaid = inv.getPaidAmountMinor() + amountMinor;
                                long newDue = Math.max(0L, inv.getGrandTotalMinor() - newPaid);
                                inv.setPaidAmountMinor(newPaid);
                                inv.setBalanceDueMinor(newDue);
                                inv.setPaymentStatus(newDue == 0L
                                        ? AppConstants.INVOICE_STATUS_PAID
                                        : AppConstants.INVOICE_STATUS_PARTIAL);
                                inv.setUpdatedAt(now);
                                invoiceDao.upsert(inv);
                            }
                        }

                        CustomerEntity cust = customerDao.getCustomerByIdSync(businessId, partyId);
                        if (cust != null) {
                            long newTotalPaid = cust.getTotalPaidMinor() + amountMinor;
                            long newBal = CustomerRepository.computeCustomerBalanceMinor(
                                    cust.getOpeningBalanceMinor(), cust.getTotalSalesMinor(), newTotalPaid);
                            cust.setTotalPaidMinor(newTotalPaid);
                            cust.setCurrentBalanceMinor(newBal);
                            cust.setUpdatedAt(now);
                            customerDao.upsert(cust);

                            ledgerEntryDao.insert(new LedgerEntryEntity(
                                    UUID.randomUUID().toString(),
                                    businessId,
                                    AppConstants.PARTY_CUSTOMER,
                                    partyId,
                                    "PAYMENT",
                                    paymentId,
                                    "Receipt (" + paymentMode + ")",
                                    0L,
                                    amountMinor,
                                    newBal,
                                    now
                            ));
                        }
                    } else {
                        if (referenceId != null && !referenceId.trim().isEmpty()) {
                            PurchaseEntity pur = purchaseDao.getPurchaseByIdSync(businessId, referenceId);
                            if (pur != null) {
                                long newPaid = pur.getPaidAmountMinor() + amountMinor;
                                long newDue = Math.max(0L, pur.getGrandTotalMinor() - newPaid);
                                pur.setPaidAmountMinor(newPaid);
                                pur.setBalanceDueMinor(newDue);
                                pur.setPaymentStatus(newDue == 0L
                                        ? AppConstants.PURCHASE_STATUS_PAID
                                        : AppConstants.PURCHASE_STATUS_PARTIAL);
                                pur.setUpdatedAt(now);
                                purchaseDao.upsert(pur);
                            }
                        }

                        SupplierEntity sup = supplierDao.getSupplierByIdSync(businessId, partyId);
                        if (sup != null) {
                            long newTotalPaid = sup.getTotalPaidMinor() + amountMinor;
                            long newBal = SupplierRepository.computeSupplierBalanceMinor(
                                    sup.getOpeningBalanceMinor(), sup.getTotalPurchasesMinor(), newTotalPaid);
                            sup.setTotalPaidMinor(newTotalPaid);
                            sup.setCurrentBalanceMinor(newBal);
                            sup.setUpdatedAt(now);
                            supplierDao.upsert(sup);

                            ledgerEntryDao.insert(new LedgerEntryEntity(
                                    UUID.randomUUID().toString(),
                                    businessId,
                                    AppConstants.PARTY_SUPPLIER,
                                    partyId,
                                    "PAYMENT",
                                    paymentId,
                                    "Payout (" + paymentMode + ")",
                                    0L,
                                    amountMinor,
                                    newBal,
                                    now
                            ));
                        }
                    }
                });

                PaymentDto dto = toDto(payment);
                if (networkMonitor.checkCurrentConnectivity()) {
                    firestore.collection(AppConstants.COL_BUSINESSES)
                            .document(businessId)
                            .collection(AppConstants.SUB_PAYMENTS)
                            .document(payment.getPaymentId())
                            .set(dto)
                            .addOnSuccessListener(unused -> result.postValue(Resource.success(payment)))
                            .addOnFailureListener(e -> {
                                enqueueSync(businessId, payment.getPaymentId(), AppConstants.OP_CREATE, dto);
                                result.postValue(Resource.offlineCached(payment));
                            });
                } else {
                    enqueueSync(businessId, payment.getPaymentId(), AppConstants.OP_CREATE, dto);
                    result.postValue(Resource.offlineCached(payment));
                }
            } catch (Exception e) {
                result.postValue(Resource.error(AppError.validation(
                        e.getMessage() != null ? e.getMessage() : "Could not record payment."), null));
            }
        });
        return result;
    }

    private void enqueueSync(String businessId, String docId, String op, PaymentDto dto) {
        long now = System.currentTimeMillis();
        syncQueueDao.enqueue(new SyncQueueEntity(
                businessId,
                AppConstants.SUB_PAYMENTS,
                docId,
                op,
                gson.toJson(dto),
                AppConstants.SUB_PAYMENTS + "_" + docId + "_" + op + "_" + now,
                now,
                0,
                AppConstants.SYNC_PENDING,
                null
        ));
    }

    private static PaymentDto toDto(PaymentEntity e) {
        return new PaymentDto(
                e.getPaymentId(), e.getBusinessId(), e.getDirection(), e.getPartyType(),
                e.getPartyId(), e.getPartyNameSnapshot(), e.getReferenceType(), e.getReferenceId(),
                e.getAmountMinor(), e.getPaymentMode(), e.getReferenceNumber(), e.getPaymentDate(),
                e.getNotes(), e.getCreatedBy(), e.getCreatedAt(), e.getUpdatedAt()
        );
    }

    private static PaymentEntity toEntity(PaymentDto d) {
        return new PaymentEntity(
                d.paymentId, d.businessId, d.direction, d.partyType,
                d.partyId, d.partyNameSnapshot, d.referenceType, d.referenceId,
                d.amountMinor, d.paymentMode, d.referenceNumber, d.paymentDate,
                d.notes, d.createdBy, d.createdAt, d.updatedAt
        );
    }
}
