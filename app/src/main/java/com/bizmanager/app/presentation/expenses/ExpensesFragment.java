package com.bizmanager.app.presentation.expenses;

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
import com.bizmanager.app.databinding.FragmentExpensesBinding;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class ExpensesFragment extends Fragment {

    private FragmentExpensesBinding binding;
    private ExpenseViewModel viewModel;
    private ExpenseListAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentExpensesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ExpenseViewModel.class);

        adapter = new ExpenseListAdapter();
        binding.rvExpenses.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvExpenses.setAdapter(adapter);

        viewModel.observeExpenses().observe(getViewLifecycleOwner(), list -> {
            adapter.submitList(list);
            binding.emptyState.getRoot().setVisibility(
                    (list == null || list.isEmpty()) ? View.VISIBLE : View.GONE);
        });

        binding.etSearchExpenses.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.setSearchQuery(s != null ? s.toString() : "");
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        binding.fabAddExpense.setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_expensesFragment_to_addExpenseFragment)
        );

        viewModel.refresh();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
