package com.bizmanager.app.data.repository;

import android.content.Context;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.bizmanager.app.data.local.dao.BusinessDao;
import com.bizmanager.app.data.local.dao.CategoryDao;
import com.bizmanager.app.data.local.dao.CustomerDao;
import com.bizmanager.app.data.local.dao.ExpenseDao;
import com.bizmanager.app.data.local.dao.InvoiceDao;
import com.bizmanager.app.data.local.dao.MemberDao;
import com.bizmanager.app.data.local.dao.PaymentDao;
import com.bizmanager.app.data.local.dao.ProductDao;
import com.bizmanager.app.data.local.dao.PurchaseDao;
import com.bizmanager.app.data.local.dao.SupplierDao;
import com.bizmanager.app.data.local.entity.MemberEntity;
import com.bizmanager.app.domain.model.BackupPayload;
import com.bizmanager.app.domain.validation.BackupPayloadValidator;
import com.bizmanager.app.security.PermissionManager;
import com.bizmanager.app.utils.AppError;
import com.bizmanager.app.utils.AppExecutors;
import com.bizmanager.app.utils.NetworkMonitor;
import com.bizmanager.app.utils.Resource;
import com.bizmanager.app.utils.constants.AppConstants;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageMetadata;
import com.google.firebase.storage.StorageReference;
import com.google.gson.Gson;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import javax.inject.Inject;
import javax.inject.Singleton;

import dagger.hilt.android.qualifiers.ApplicationContext;

/**
 * Repository for creating local + cloud JSON backups and restoring business data.
 */
@Singleton
public class BackupRepository {

    private final Context context;
    private final FirebaseAuth firebaseAuth;
    private final FirebaseFirestore firestore;
    private final FirebaseStorage storage;
    private final BusinessDao businessDao;
    private final MemberDao memberDao;
    private final CategoryDao categoryDao;
    private final ProductDao productDao;
    private final CustomerDao customerDao;
    private final SupplierDao supplierDao;
    private final InvoiceDao invoiceDao;
    private final PurchaseDao purchaseDao;
    private final PaymentDao paymentDao;
    private final ExpenseDao expenseDao;
    private final PermissionManager permissionManager;
    private final NetworkMonitor networkMonitor;
    private final Gson gson;
    private final AppExecutors executors;

    @Inject
    public BackupRepository(
            @ApplicationContext @NonNull Context context,
            @NonNull FirebaseAuth firebaseAuth,
            @NonNull FirebaseFirestore firestore,
            @NonNull FirebaseStorage storage,
            @NonNull BusinessDao businessDao,
            @NonNull MemberDao memberDao,
            @NonNull CategoryDao categoryDao,
            @NonNull ProductDao productDao,
            @NonNull CustomerDao customerDao,
            @NonNull SupplierDao supplierDao,
            @NonNull InvoiceDao invoiceDao,
            @NonNull PurchaseDao purchaseDao,
            @NonNull PaymentDao paymentDao,
            @NonNull ExpenseDao expenseDao,
            @NonNull PermissionManager permissionManager,
            @NonNull NetworkMonitor networkMonitor,
            @NonNull Gson gson,
            @NonNull AppExecutors executors) {
        this.context = context;
        this.firebaseAuth = firebaseAuth;
        this.firestore = firestore;
        this.storage = storage;
        this.businessDao = businessDao;
        this.memberDao = memberDao;
        this.categoryDao = categoryDao;
        this.productDao = productDao;
        this.customerDao = customerDao;
        this.supplierDao = supplierDao;
        this.invoiceDao = invoiceDao;
        this.purchaseDao = purchaseDao;
        this.paymentDao = paymentDao;
        this.expenseDao = expenseDao;
        this.permissionManager = permissionManager;
        this.networkMonitor = networkMonitor;
        this.gson = gson;
        this.executors = executors;
    }

    @NonNull
    public LiveData<Resource<File>> createBackup(@NonNull String businessId, boolean uploadToCloud) {
        MutableLiveData<Resource<File>> result = new MutableLiveData<>();
        FirebaseUser user = firebaseAuth.getCurrentUser();
        if (user == null) {
            result.setValue(Resource.error(AppError.auth("User not authenticated.", null), null));
            return result;
        }
        result.setValue(Resource.loading(null));

        executors.diskIO().execute(() -> {
            MemberEntity member = memberDao.getMembershipSync(businessId, user.getUid());
            if (member == null || !permissionManager.hasPermissionFromJson(
                    member.getRole(), member.getPermissionsJson(), PermissionManager.Permission.BACKUP_RESTORE)) {
                result.postValue(Resource.error(AppError.validation("Only owners can create backups."), null));
                return;
            }

            try {
                BackupPayload payload = new BackupPayload();
                payload.schemaVersion = BackupPayload.CURRENT_SCHEMA_VERSION;
                payload.businessId = businessId;
                payload.exportedAt = System.currentTimeMillis();
                payload.business = businessDao.getBusinessByIdSync(businessId);
                payload.categories = categoryDao.getActiveCategoriesSync(businessId);
                payload.products = productDao.getActiveProductsSync(businessId);
                payload.customers = customerDao.getActiveCustomersSync(businessId);
                payload.suppliers = supplierDao.getActiveSuppliersSync(businessId);
                payload.invoices = invoiceDao.getActiveInvoicesInRangeSync(businessId, 0L, Long.MAX_VALUE);
                payload.purchases = purchaseDao.getActivePurchasesInRangeSync(businessId, 0L, Long.MAX_VALUE);
                payload.payments = paymentDao.getAllPaymentsSync(businessId);
                payload.expenses = expenseDao.getExpensesInRangeSync(businessId, 0L, Long.MAX_VALUE);

                File dir = new File(context.getFilesDir(), "backups");
                if (!dir.exists() && !dir.mkdirs()) {
                    result.postValue(Resource.error(AppError.storage("Unable to create backups directory.", null), null));
                    return;
                }
                String fileName = "bizmanager_backup_" + payload.exportedAt + ".json";
                File outFile = new File(dir, fileName);
                byte[] bytes = gson.toJson(payload).getBytes(StandardCharsets.UTF_8);
                try (FileOutputStream fos = new FileOutputStream(outFile)) {
                    fos.write(bytes);
                }

                if (uploadToCloud && networkMonitor.checkCurrentConnectivity()) {
                    StorageReference ref = storage.getReference()
                            .child(AppConstants.COL_BUSINESSES)
                            .child(businessId)
                            .child("backups")
                            .child(fileName);
                    StorageMetadata meta = new StorageMetadata.Builder()
                            .setContentType("application/json")
                            .build();
                    ref.putBytes(bytes, meta)
                            .addOnSuccessListener(taskSnapshot -> {
                                recordBackupJob(businessId, user.getUid(), ref.getPath(), payload.exportedAt);
                                result.postValue(Resource.success(outFile));
                            })
                            .addOnFailureListener(e -> result.postValue(Resource.offlineCached(outFile)));
                } else {
                    result.postValue(Resource.success(outFile));
                }
            } catch (Exception e) {
                result.postValue(Resource.error(AppError.storage("Backup failed: " + e.getMessage(), e), null));
            }
        });
        return result;
    }

    @NonNull
    public LiveData<Resource<Integer>> restoreFromUri(@NonNull String businessId, @NonNull Uri uri) {
        MutableLiveData<Resource<Integer>> result = new MutableLiveData<>();
        FirebaseUser user = firebaseAuth.getCurrentUser();
        if (user == null) {
            result.setValue(Resource.error(AppError.auth("User not authenticated.", null), null));
            return result;
        }
        result.setValue(Resource.loading(null));

        executors.diskIO().execute(() -> {
            MemberEntity member = memberDao.getMembershipSync(businessId, user.getUid());
            if (member == null || !permissionManager.hasPermissionFromJson(
                    member.getRole(), member.getPermissionsJson(), PermissionManager.Permission.BACKUP_RESTORE)) {
                result.postValue(Resource.error(AppError.validation("Only owners can restore backups."), null));
                return;
            }

            try (InputStream is = context.getContentResolver().openInputStream(uri)) {
                if (is == null) {
                    result.postValue(Resource.error(AppError.validation("Could not open selected backup file."), null));
                    return;
                }
                StringBuilder sb = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        sb.append(line);
                    }
                }
                BackupPayload payload = gson.fromJson(sb.toString(), BackupPayload.class);
                String error = BackupPayloadValidator.validate(payload, businessId);
                if (error != null) {
                    result.postValue(Resource.error(AppError.validation(error), null));
                    return;
                }

                int restoredCount = 0;
                if (payload.business != null) {
                    businessDao.upsert(payload.business);
                    restoredCount++;
                }
                if (payload.categories != null && !payload.categories.isEmpty()) {
                    categoryDao.upsertAll(payload.categories);
                    restoredCount += payload.categories.size();
                }
                if (payload.products != null && !payload.products.isEmpty()) {
                    productDao.upsertAll(payload.products);
                    restoredCount += payload.products.size();
                }
                if (payload.customers != null && !payload.customers.isEmpty()) {
                    customerDao.upsertAll(payload.customers);
                    restoredCount += payload.customers.size();
                }
                if (payload.suppliers != null && !payload.suppliers.isEmpty()) {
                    supplierDao.upsertAll(payload.suppliers);
                    restoredCount += payload.suppliers.size();
                }
                if (payload.invoices != null && !payload.invoices.isEmpty()) {
                    invoiceDao.upsertAll(payload.invoices);
                    restoredCount += payload.invoices.size();
                }
                if (payload.purchases != null && !payload.purchases.isEmpty()) {
                    purchaseDao.upsertAll(payload.purchases);
                    restoredCount += payload.purchases.size();
                }
                if (payload.payments != null && !payload.payments.isEmpty()) {
                    paymentDao.upsertAll(payload.payments);
                    restoredCount += payload.payments.size();
                }
                if (payload.expenses != null && !payload.expenses.isEmpty()) {
                    expenseDao.upsertAll(payload.expenses);
                    restoredCount += payload.expenses.size();
                }
                result.postValue(Resource.success(restoredCount));
            } catch (Exception e) {
                result.postValue(Resource.error(AppError.validation("Restore failed: " + e.getMessage()), null));
            }
        });
        return result;
    }

    private void recordBackupJob(String businessId, String uid, String filePath, long createdAt) {
        String jobId = UUID.randomUUID().toString();
        Map<String, Object> job = new HashMap<>();
        job.put("jobId", jobId);
        job.put("businessId", businessId);
        job.put("filePath", filePath);
        job.put("createdBy", uid);
        job.put("createdAt", createdAt);
        job.put("status", "COMPLETED");
        firestore.collection(AppConstants.COL_BUSINESSES)
                .document(businessId)
                .collection(AppConstants.SUB_BACKUP_JOBS)
                .document(jobId)
                .set(job);
    }
}
