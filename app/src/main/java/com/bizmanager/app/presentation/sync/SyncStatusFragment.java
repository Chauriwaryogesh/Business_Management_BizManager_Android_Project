package com.bizmanager.app.presentation.sync;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bizmanager.app.data.local.entity.SyncQueueEntity;
import com.bizmanager.app.databinding.FragmentSyncStatusBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import dagger.hilt.android.AndroidEntryPoint;

/**
 * Offline & Synchronization Center displaying connectivity status, queue KPIs,
 * manual sync triggers, and conflict resolution actions.
 */
@AndroidEntryPoint
public class SyncStatusFragment extends Fragment {

    private FragmentSyncStatusBinding binding;
    private SyncViewModel viewModel;
    private SyncQueueAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSyncStatusBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(SyncViewModel.class);

        adapter = new SyncQueueAdapter(new SyncQueueAdapter.OnSyncItemActionListener() {
            @Override
            public void onKeepLocalRetry(@NonNull SyncQueueEntity item) {
                viewModel.resolveKeepLocal(item);
                Toast.makeText(requireContext(), "Queued for force push", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onDiscardLocal(@NonNull SyncQueueEntity item) {
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle("Discard Local Change")
                        .setMessage("Discard this offline change and keep the cloud version?")
                        .setPositiveButton("Discard", (d, w) -> {
                            viewModel.resolveDiscardLocal(item);
                            Toast.makeText(requireContext(), "Local change discarded", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton(android.R.string.cancel, null)
                        .show();
            }
        });

        binding.rvSyncQueue.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvSyncQueue.setAdapter(adapter);

        binding.btnSyncNow.setOnClickListener(v -> {
            viewModel.triggerSyncNow();
            Toast.makeText(requireContext(), "Sync started", Toast.LENGTH_SHORT).show();
        });

        binding.btnRetryAllFailed.setOnClickListener(v -> {
            viewModel.retryAllFailed();
            Toast.makeText(requireContext(), "Retrying failed/conflicted items", Toast.LENGTH_SHORT).show();
        });

        binding.btnClearSynced.setOnClickListener(v -> {
            viewModel.clearSynced();
            Toast.makeText(requireContext(), "Cleared completed items", Toast.LENGTH_SHORT).show();
        });

        observeData();
    }

    private void observeData() {
        viewModel.observeIsOnline().observe(getViewLifecycleOwner(), online -> {
            boolean isOnline = online != null && online;
            binding.tvNetworkState.setText(isOnline ? "Online — Ready to Sync" : "Offline — Queuing Locally");
            binding.btnSyncNow.setEnabled(isOnline);
        });

        viewModel.observePendingCount().observe(getViewLifecycleOwner(), count ->
                binding.tvPendingCount.setText(String.valueOf(count != null ? count : 0)));

        viewModel.observeFailedCount().observe(getViewLifecycleOwner(), count ->
                binding.tvFailedCount.setText(String.valueOf(count != null ? count : 0)));

        viewModel.observeConflictCount().observe(getViewLifecycleOwner(), count ->
                binding.tvConflictCount.setText(String.valueOf(count != null ? count : 0)));

        viewModel.observeQueue().observe(getViewLifecycleOwner(), items -> {
            adapter.submitList(items);
            binding.tvEmptySync.setVisibility(items == null || items.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
