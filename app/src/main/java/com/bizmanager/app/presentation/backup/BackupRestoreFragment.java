package com.bizmanager.app.presentation.backup;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.bizmanager.app.BuildConfig;
import com.bizmanager.app.databinding.FragmentBackupRestoreBinding;
import com.bizmanager.app.utils.Resource;

import java.io.File;

import dagger.hilt.android.AndroidEntryPoint;

/**
 * Backup, Restore, and Release Readiness screen.
 */
@AndroidEntryPoint
public class BackupRestoreFragment extends Fragment {

    private FragmentBackupRestoreBinding binding;
    private BackupViewModel viewModel;
    private File lastBackupFile;

    private final ActivityResultLauncher<String[]> openBackupLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) {
                    restoreBackup(uri);
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentBackupRestoreBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(BackupViewModel.class);

        binding.tvReleaseSummary.setText(
                "App Version: " + BuildConfig.VERSION_NAME + " (" + BuildConfig.VERSION_CODE + ")\n"
                        + "App Check: Active (" + (BuildConfig.DEBUG ? "Debug" : "Play Integrity") + ")\n"
                        + "Multi-Tenant Isolation: businesses/" + viewModel.getActiveBusinessId()
        );

        binding.btnCreateBackup.setOnClickListener(v -> runBackup());
        binding.btnShareBackup.setOnClickListener(v -> shareLastBackup());
        binding.btnRestoreBackup.setOnClickListener(v ->
                openBackupLauncher.launch(new String[]{"application/json", "*/*"}));
    }

    private void runBackup() {
        boolean uploadToCloud = binding.switchCloudUpload.isChecked();
        binding.btnCreateBackup.setEnabled(false);
        viewModel.createBackup(uploadToCloud).observe(getViewLifecycleOwner(), res -> {
            if (res.status == Resource.Status.LOADING) {
                return;
            }
            binding.btnCreateBackup.setEnabled(true);
            if ((res.status == Resource.Status.SUCCESS || res.status == Resource.Status.OFFLINE_CACHED)
                    && res.data != null) {
                lastBackupFile = res.data;
                binding.btnShareBackup.setEnabled(true);
                binding.tvBackupStatus.setText("Saved: " + res.data.getName()
                        + (res.status == Resource.Status.OFFLINE_CACHED ? " (Local only — offline)" : " (Synced)"));
                Toast.makeText(requireContext(), "Backup created", Toast.LENGTH_SHORT).show();
            } else if (res.status == Resource.Status.ERROR && res.error != null) {
                Toast.makeText(requireContext(), res.error.userMessage, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void shareLastBackup() {
        if (lastBackupFile == null || !lastBackupFile.exists()) {
            return;
        }
        Uri uri = FileProvider.getUriForFile(
                requireContext(),
                requireContext().getPackageName() + ".fileprovider",
                lastBackupFile
        );
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("application/json");
        intent.putExtra(Intent.EXTRA_STREAM, uri);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(Intent.createChooser(intent, "Export Business Backup"));
    }

    private void restoreBackup(@NonNull Uri uri) {
        binding.btnRestoreBackup.setEnabled(false);
        viewModel.restoreFromUri(uri).observe(getViewLifecycleOwner(), res -> {
            if (res.status == Resource.Status.LOADING) {
                return;
            }
            binding.btnRestoreBackup.setEnabled(true);
            if (res.status == Resource.Status.SUCCESS && res.data != null) {
                binding.tvBackupStatus.setText("Restored " + res.data + " records into local database.");
                Toast.makeText(requireContext(), "Restore complete", Toast.LENGTH_SHORT).show();
            } else if (res.status == Resource.Status.ERROR && res.error != null) {
                Toast.makeText(requireContext(), res.error.userMessage, Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
