package com.bizmanager.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.bizmanager.app.data.local.entity.UserEntity;

/**
 * Data Access Object for UserEntity.
 */
@Dao
public interface UserDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(UserEntity user);

    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    LiveData<UserEntity> observeUser(String uid);

    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    UserEntity getUserSync(String uid);

    @Query("DELETE FROM users")
    void clearAll();
}
