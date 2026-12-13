package com.bizmanager.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.bizmanager.app.data.local.entity.LedgerEntryEntity;

import java.util.List;

@Dao
public interface LedgerEntryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(LedgerEntryEntity entry);

    @Query("SELECT * FROM ledger_entries WHERE businessId = :businessId AND partyType = :partyType AND partyId = :partyId ORDER BY createdAt DESC")
    LiveData<List<LedgerEntryEntity>> observeLedgerForParty(String businessId, String partyType, String partyId);
}
