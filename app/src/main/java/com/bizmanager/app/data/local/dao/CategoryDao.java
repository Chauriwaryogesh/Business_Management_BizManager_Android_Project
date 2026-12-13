package com.bizmanager.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.bizmanager.app.data.local.entity.CategoryEntity;

import java.util.List;

@Dao
public interface CategoryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(CategoryEntity category);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertAll(List<CategoryEntity> categories);

    @Query("SELECT * FROM categories WHERE businessId = :businessId AND isActive = 1 ORDER BY categoryName ASC")
    LiveData<List<CategoryEntity>> observeActiveCategories(String businessId);

    @Query("SELECT * FROM categories WHERE businessId = :businessId AND isActive = 1 ORDER BY categoryName ASC")
    List<CategoryEntity> getActiveCategoriesSync(String businessId);

    @Query("UPDATE categories SET isActive = 0, updatedAt = :updatedAt WHERE businessId = :businessId AND categoryId = :categoryId")
    void archiveCategory(String businessId, String categoryId, long updatedAt);
}
