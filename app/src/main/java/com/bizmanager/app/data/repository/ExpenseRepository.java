package com.bizmanager.app.data.repository;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.bizmanager.app.data.local.dao.ExpenseDao;
import com.bizmanager.app.data.local.dao.SyncQueueDao;
import com.bizmanager.app.data.local.entity.ExpenseEntity;
import com.bizmanager.app.data.local.entity.SyncQueueEntity;
import com.bizmanager.app.data.remote.dto.ExpenseDto;
import com.bizmanager.app.domain.validation.ExpenseValidator;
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
 * Offline-first repository for operating expenses.
 */
@Singleton
public class ExpenseRepository {

    private final FirebaseFirestore firestore;
    private final ExpenseDao expenseDao;
    private final SyncQueueDao syncQueueDao;
    private final NetworkMonitor networkMonitor;
    private final Gson gson;
    private final AppExecutors executors;

    @Inject
    public ExpenseRepository(
            @NonNull FirebaseFirestore firestore,
            @NonNull ExpenseDao expenseDao,
            @NonNull SyncQueueDao syncQueueDao,
            @NonNull NetworkMonitor networkMonitor,
            @NonNull Gson gson,
            @NonNull AppExecutors executors) {
        this.firestore = firestore;
        this.expenseDao = expenseDao;
        this.syncQueueDao = syncQueueDao;
        this.networkMonitor = networkMonitor;
        this.gson = gson;
        this.executors = executors;
    }

    @NonNull
    public LiveData<List<ExpenseEntity>> observeExpenses(@NonNull String businessId) {
        return expenseDao.observeExpenses(businessId);
    }

    public void refreshExpenses(@NonNull String businessId) {
        firestore.collection(AppConstants.COL_BUSINESSES)
                .document(businessId)
                .collection(AppConstants.SUB_EXPENSES)
                .whereEqualTo("isActive", true)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<ExpenseEntity> list = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        ExpenseDto dto = doc.toObject(ExpenseDto.class);
                        if (dto != null) {
                            list.add(toEntity(dto));
                        }
                    }
                    executors.diskIO().execute(() -> expenseDao.upsertAll(list));
                });
    }

    @NonNull
    public LiveData<Resource<ExpenseEntity>> saveExpense(@NonNull ExpenseEntity expense) {
        MutableLiveData<Resource<ExpenseEntity>> result = new MutableLiveData<>();
        result.setValue(Resource.loading(null));

        String error = ExpenseValidator.validateExpense(
                expense.getTitle(), expense.getCategory(), expense.getAmountMinor());
        if (error != null) {
            result.setValue(Resource.error(AppError.validation(error), null));
            return result;
        }

        executors.diskIO().execute(() -> {
            expenseDao.upsert(expense);
            ExpenseDto dto = toDto(expense);
            if (networkMonitor.checkCurrentConnectivity()) {
                firestore.collection(AppConstants.COL_BUSINESSES)
                        .document(expense.getBusinessId())
                        .collection(AppConstants.SUB_EXPENSES)
                        .document(expense.getExpenseId())
                        .set(dto)
                        .addOnSuccessListener(unused -> result.postValue(Resource.success(expense)))
                        .addOnFailureListener(e -> {
                            enqueueSync(expense.getBusinessId(), expense.getExpenseId(), AppConstants.OP_CREATE, dto);
                            result.postValue(Resource.offlineCached(expense));
                        });
            } else {
                enqueueSync(expense.getBusinessId(), expense.getExpenseId(), AppConstants.OP_CREATE, dto);
                result.postValue(Resource.offlineCached(expense));
            }
        });
        return result;
    }

    private void enqueueSync(String businessId, String docId, String op, ExpenseDto dto) {
        long now = System.currentTimeMillis();
        syncQueueDao.enqueue(new SyncQueueEntity(
                businessId,
                AppConstants.SUB_EXPENSES,
                docId,
                op,
                gson.toJson(dto),
                AppConstants.SUB_EXPENSES + "_" + docId + "_" + op + "_" + now,
                now,
                0,
                AppConstants.SYNC_PENDING,
                null
        ));
    }

    private static ExpenseDto toDto(ExpenseEntity e) {
        return new ExpenseDto(
                e.getExpenseId(), e.getBusinessId(), e.getCategory(), e.getTitle(),
                e.getAmountMinor(), e.getPaymentMode(), e.getExpenseDate(),
                e.getNotes(), e.isActive(), e.getCreatedBy(), e.getCreatedAt(), e.getUpdatedAt()
        );
    }

    private static ExpenseEntity toEntity(ExpenseDto d) {
        return new ExpenseEntity(
                d.expenseId, d.businessId, d.category, d.title,
                d.amountMinor, d.paymentMode, d.expenseDate,
                d.notes, d.isActive, d.createdBy, d.createdAt, d.updatedAt
        );
    }
}
