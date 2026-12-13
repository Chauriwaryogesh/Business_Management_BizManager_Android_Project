package com.bizmanager.app.presentation.suppliers;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bizmanager.app.R;
import com.bizmanager.app.databinding.FragmentPartiesBinding;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class SuppliersFragment extends Fragment {

    private FragmentPartiesBinding binding;
    private SupplierViewModel viewModel;
    private SupplierAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentPartiesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(SupplierViewModel.class);

        adapter = new SupplierAdapter(supplier -> {
            Bundle args = new Bundle();
            args.putString("supplierId", supplier.getSupplierId());
            NavHostFragment.findNavController(this)
                    .navigate(R.id.action_suppliersFragment_to_supplierDetailFragment, args);
        });

        binding.rvParties.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvParties.setAdapter(adapter);

        viewModel.observeSuppliers().observe(getViewLifecycleOwner(), list -> {
            adapter.submitList(list);
            binding.emptyState.getRoot().setVisibility(
                    (list == null || list.isEmpty()) ? View.VISIBLE : View.GONE);
        });

        binding.etSearchParties.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.setSearchQuery(s != null ? s.toString() : "");
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        binding.fabAddParty.setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_suppliersFragment_to_addEditSupplierFragment)
        );

        viewModel.refresh();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
