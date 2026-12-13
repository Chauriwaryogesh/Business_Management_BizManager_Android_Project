package com.bizmanager.app.presentation.business;

import android.os.Bundle;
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
import com.bizmanager.app.databinding.FragmentBusinessSelectionBinding;

import dagger.hilt.android.AndroidEntryPoint;

/**
 * Allows the user to switch between registered businesses or create a new one.
 */
@AndroidEntryPoint
public class BusinessSelectionFragment extends Fragment {

    private FragmentBusinessSelectionBinding binding;
    private BusinessSelectionViewModel viewModel;
    private BusinessSelectionAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentBusinessSelectionBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(BusinessSelectionViewModel.class);

        adapter = new BusinessSelectionAdapter(business -> {
            viewModel.selectBusiness(business.getBusinessId());
            NavHostFragment.findNavController(this)
                    .navigate(R.id.action_businessSelectionFragment_to_dashboardFragment);
        });
        adapter.setActiveBusinessId(viewModel.getActiveBusinessId());

        binding.rvBusinesses.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvBusinesses.setAdapter(adapter);

        viewModel.observeLocalBusinesses().observe(getViewLifecycleOwner(), businesses -> {
            adapter.submitList(businesses);
            boolean empty = businesses == null || businesses.isEmpty();
            binding.emptyState.getRoot().setVisibility(empty ? View.VISIBLE : View.GONE);
        });

        binding.swipeRefresh.setOnRefreshListener(() ->
                viewModel.refreshBusinesses().observe(getViewLifecycleOwner(), res -> {
                    if (res != null && res.getStatus() != com.bizmanager.app.utils.Resource.Status.LOADING) {
                        binding.swipeRefresh.setRefreshing(false);
                    }
                })
        );

        binding.fabAddBusiness.setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_businessSelectionFragment_to_businessSetupFragment)
        );

        viewModel.refreshBusinesses();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
