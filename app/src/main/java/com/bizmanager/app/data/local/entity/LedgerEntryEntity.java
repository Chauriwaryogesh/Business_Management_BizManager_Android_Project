package com.bizmanager.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Auditable transaction timeline entry for Customer and Supplier ledgers.
 */
@Entity(
        tableName = "ledger_entries",
        indices = {@Index(value = {"businessId", "partyType", "partyId", "createdAt"})}
)
public class LedgerEntryEntity {

    @PrimaryKey
    @NonNull
    private String entryId;

    @NonNull
    private String businessId;

    @NonNull
    private String partyType; // CUSTOMER or SUPPLIER

    @NonNull
    private String partyId;

    @NonNull
    private String entryType; // OPENING, INVOICE, PURCHASE, PAYMENT, RETURN, ADJUSTMENT

    @Nullable
    private String referenceId;

    @Nullable
    private String description;

    private long debitMinor;  // Increases receivable (customer) or payable (supplier)
    private long creditMinor; // Reduces receivable or payable
    private long balanceAfterMinor;
    private long createdAt;

    public LedgerEntryEntity(
            @NonNull String entryId,
            @NonNull String businessId,
            @NonNull String partyType,
            @NonNull String partyId,
            @NonNull String entryType,
            @Nullable String referenceId,
            @Nullable String description,
            long debitMinor,
            long creditMinor,
            long balanceAfterMinor,
            long createdAt) {
        this.entryId = entryId;
        this.businessId = businessId;
        this.partyType = partyType;
        this.partyId = partyId;
        this.entryType = entryType;
        this.referenceId = referenceId;
        this.description = description;
        this.debitMinor = debitMinor;
        this.creditMinor = creditMinor;
        this.balanceAfterMinor = balanceAfterMinor;
        this.createdAt = createdAt;
    }

    @NonNull public String getEntryId() { return entryId; }
    public void setEntryId(@NonNull String entryId) { this.entryId = entryId; }

    @NonNull public String getBusinessId() { return businessId; }
    public void setBusinessId(@NonNull String businessId) { this.businessId = businessId; }

    @NonNull public String getPartyType() { return partyType; }
    public void setPartyType(@NonNull String partyType) { this.partyType = partyType; }

    @NonNull public String getPartyId() { return partyId; }
    public void setPartyId(@NonNull String partyId) { this.partyId = partyId; }

    @NonNull public String getEntryType() { return entryType; }
    public void setEntryType(@NonNull String entryType) { this.entryType = entryType; }

    @Nullable public String getReferenceId() { return referenceId; }
    public void setReferenceId(@Nullable String referenceId) { this.referenceId = referenceId; }

    @Nullable public String getDescription() { return description; }
    public void setDescription(@Nullable String description) { this.description = description; }

    public long getDebitMinor() { return debitMinor; }
    public void setDebitMinor(long debitMinor) { this.debitMinor = debitMinor; }

    public long getCreditMinor() { return creditMinor; }
    public void setCreditMinor(long creditMinor) { this.creditMinor = creditMinor; }

    public long getBalanceAfterMinor() { return balanceAfterMinor; }
    public void setBalanceAfterMinor(long balanceAfterMinor) { this.balanceAfterMinor = balanceAfterMinor; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
