package com.bizmanager.app.presentation.backup;

import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.bizmanager.app.data.repository.BackupRepository;
import com.bizmanager.app.data.repository.BusinessRepository;
import com.bizmanager.app.utils.Resource;

import java.io.File;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

/**
 * ViewModel for Backup, Restore, and Release Readiness.
 */
@HiltViewModel
public class BackupViewModel extends ViewModel {

    private final BackupRepository backupRepository;
    private final BusinessRepository businessRepository;

    @Inject
    public BackupViewModel(
            @NonNull BackupRepository backupRepository,
            @NonNull BusinessRepository businessRepository) {
        this.backupRepository = backupRepository;
        this.businessRepository = businessRepository;
    }

    @NonNull
    public String getActiveBusinessId() {
        return businessRepository.getActiveBusinessId();
    }

    @NonNull
    public LiveData<Resource<File>> createBackup(boolean uploadToCloud) {
        return backupRepository.createBackup(getActiveBusinessId(), uploadToCloud);
    }

    @NonNull
    public LiveData<Resource<Integer>> restoreFromUri(@NonNull Uri uri) {
        return backupRepository.restoreFromUri(getActiveBusinessId(), uri);
    }
}
