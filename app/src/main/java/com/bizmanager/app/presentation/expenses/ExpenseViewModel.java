package com.bizmanager.app.presentation.expenses;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.bizmanager.app.data.local.entity.ExpenseEntity;
import com.bizmanager.app.data.repository.BusinessRepository;
import com.bizmanager.app.data.repository.ExpenseRepository;
import com.bizmanager.app.utils.Resource;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class ExpenseViewModel extends ViewModel {

    private final ExpenseRepository expenseRepository;
    private final BusinessRepository businessRepository;
    private final FirebaseAuth firebaseAuth;
    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");

    @Inject
    public ExpenseViewModel(
            @NonNull ExpenseRepository expenseRepository,
            @NonNull BusinessRepository businessRepository,
            @NonNull FirebaseAuth firebaseAuth) {
        this.expenseRepository = expenseRepository;
        this.businessRepository = businessRepository;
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
    public LiveData<List<ExpenseEntity>> observeExpenses() {
        return Transformations.switchMap(searchQuery, query ->
                Transformations.map(expenseRepository.observeExpenses(getBusinessId()), list -> {
                    if (list == null) return new ArrayList<>();
                    String q = query != null ? query.trim().toLowerCase() : "";
                    if (q.isEmpty()) return list;
                    List<ExpenseEntity> filtered = new ArrayList<>();
                    for (ExpenseEntity e : list) {
                        if (e.getTitle().toLowerCase().contains(q)
                                || e.getCategory().toLowerCase().contains(q)) {
                            filtered.add(e);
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
            expenseRepository.refreshExpenses(id);
        }
    }

    @NonNull
    public LiveData<Resource<ExpenseEntity>> saveExpense(
            @NonNull String title,
            @NonNull String category,
            long amountMinor,
            @NonNull String paymentMode,
            @Nullable String notes) {
        long now = System.currentTimeMillis();
        ExpenseEntity entity = new ExpenseEntity(
                UUID.randomUUID().toString(),
                getBusinessId(),
                category,
                title,
                amountMinor,
                paymentMode,
                now,
                notes,
                true,
                getCurrentUserId(),
                now,
                now
        );
        return expenseRepository.saveExpense(entity);
    }
}
