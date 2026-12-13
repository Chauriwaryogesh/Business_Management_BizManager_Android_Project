package com.bizmanager.app.presentation.categories;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bizmanager.app.R;
import com.bizmanager.app.databinding.FragmentCategoriesBinding;
import com.bizmanager.app.utils.Resource;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class CategoryManagementFragment extends Fragment {

    private FragmentCategoriesBinding binding;
    private CategoryViewModel viewModel;
    private CategoryAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCategoriesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(CategoryViewModel.class);

        adapter = new CategoryAdapter();
        binding.rvCategories.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvCategories.setAdapter(adapter);

        viewModel.observeCategories().observe(getViewLifecycleOwner(), list -> {
            adapter.submitList(list);
            binding.emptyState.getRoot().setVisibility(
                    (list == null || list.isEmpty()) ? View.VISIBLE : View.GONE);
        });

        binding.fabAddCategory.setOnClickListener(v -> showCreateDialog());
    }

    private void showCreateDialog() {
        EditText input = new EditText(requireContext());
        input.setHint(R.string.hint_category_name);
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.btn_add_category)
                .setView(input)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok, (d, w) -> {
                    String name = input.getText() != null ? input.getText().toString().trim() : "";
                    viewModel.createCategory(name, null).observe(getViewLifecycleOwner(), res -> {
                        if (res != null && res.getStatus() == Resource.Status.ERROR && res.getError() != null) {
                            Snackbar.make(binding.getRoot(), res.getError().getMessage(), Snackbar.LENGTH_LONG).show();
                        }
                    });
                })
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
