package com.bizmanager.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.bizmanager.app.data.local.entity.ExpenseEntity;

import java.util.List;

@Dao
public interface ExpenseDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(ExpenseEntity expense);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertAll(List<ExpenseEntity> expenses);

    @Query("SELECT * FROM expenses WHERE businessId = :businessId AND isActive = 1 ORDER BY expenseDate DESC")
    LiveData<List<ExpenseEntity>> observeExpenses(String businessId);

    @Query("SELECT * FROM expenses WHERE businessId = :businessId AND isActive = 1 AND expenseDate BETWEEN :startMs AND :endMs ORDER BY expenseDate DESC")
    List<ExpenseEntity> getExpensesInRangeSync(String businessId, long startMs, long endMs);

    @Query("UPDATE expenses SET isActive = 0, updatedAt = :updatedAt WHERE businessId = :businessId AND expenseId = :expenseId")
    void archiveExpense(String businessId, String expenseId, long updatedAt);
}
