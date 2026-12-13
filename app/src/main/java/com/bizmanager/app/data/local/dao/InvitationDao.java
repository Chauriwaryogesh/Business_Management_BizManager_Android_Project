package com.bizmanager.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.bizmanager.app.data.local.entity.InvitationEntity;

import java.util.List;

/**
 * Data Access Object for business staff invitations.
 */
@Dao
public interface InvitationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(InvitationEntity invitation);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertAll(List<InvitationEntity> invitations);

    @Query("SELECT * FROM invitations WHERE businessId = :businessId ORDER BY createdAt DESC")
    LiveData<List<InvitationEntity>> observeInvitationsForBusiness(String businessId);

    @Query("SELECT * FROM invitations WHERE LOWER(email) = LOWER(:email) AND status = 'PENDING' ORDER BY createdAt DESC")
    LiveData<List<InvitationEntity>> observePendingInvitationsForEmail(String email);

    @Query("SELECT * FROM invitations WHERE invitationId = :invitationId LIMIT 1")
    InvitationEntity getInvitationByIdSync(String invitationId);

    @Query("SELECT * FROM invitations WHERE UPPER(inviteCode) = UPPER(:inviteCode) AND status = 'PENDING' LIMIT 1")
    InvitationEntity getPendingByCodeSync(String inviteCode);

    @Query("SELECT * FROM invitations WHERE businessId = :businessId AND LOWER(email) = LOWER(:email) AND status = 'PENDING' LIMIT 1")
    InvitationEntity getPendingByEmailSync(String businessId, String email);
}
