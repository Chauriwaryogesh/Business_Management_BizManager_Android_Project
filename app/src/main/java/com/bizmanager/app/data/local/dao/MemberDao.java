package com.bizmanager.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.bizmanager.app.data.local.entity.MemberEntity;

import java.util.List;

/**
 * Data Access Object for business memberships.
 */
@Dao
public interface MemberDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(MemberEntity member);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertAll(List<MemberEntity> members);

    @Query("SELECT * FROM members WHERE businessId = :businessId AND uid = :uid AND isActive = 1 LIMIT 1")
    LiveData<MemberEntity> observeMembership(String businessId, String uid);

    @Query("SELECT * FROM members WHERE businessId = :businessId ORDER BY CASE role WHEN 'OWNER' THEN 0 WHEN 'MANAGER' THEN 1 ELSE 2 END, joinedAt ASC")
    LiveData<List<MemberEntity>> observeMembersForBusiness(String businessId);

    @Query("SELECT * FROM members WHERE businessId = :businessId AND uid = :uid AND isActive = 1 LIMIT 1")
    MemberEntity getMembershipSync(String businessId, String uid);

    @Query("SELECT * FROM members WHERE businessId = :businessId AND uid = :uid LIMIT 1")
    MemberEntity getMemberAnyStatusSync(String businessId, String uid);

    @Query("SELECT * FROM members WHERE businessId = :businessId AND LOWER(email) = LOWER(:email) AND isActive = 1 LIMIT 1")
    MemberEntity getActiveMemberByEmailSync(String businessId, String email);

    @Query("SELECT * FROM members WHERE uid = :uid AND isActive = 1")
    List<MemberEntity> getMembershipsForUserSync(String uid);

    @Query("DELETE FROM members WHERE businessId = :businessId AND uid = :uid")
    void deleteMember(String businessId, String uid);

    @Query("DELETE FROM members")
    void clearAll();
}
