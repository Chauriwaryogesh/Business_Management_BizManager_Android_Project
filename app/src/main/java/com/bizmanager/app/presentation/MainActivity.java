package com.bizmanager.app.presentation;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.splashscreen.SplashScreen;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.bizmanager.app.R;
import com.bizmanager.app.databinding.ActivityMainBinding;
import com.bizmanager.app.workers.SyncScheduler;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;

/**
 * Single-activity host for BizManager.
 * Manages NavController, MaterialToolbar, BottomNavigationView, auth/business gating,
 * offline banner, and background sync scheduling.
 */
@AndroidEntryPoint
public class MainActivity extends AppCompatActivity {

    @Inject
    SyncScheduler syncScheduler;

    private ActivityMainBinding binding;
    private MainViewModel viewModel;
    private NavController navController;
    private boolean wasOffline = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SplashScreen.installSplashScreen(this);
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);
        syncScheduler.schedulePeriodicSync();

        setupNavigation();
        observeSystemState();
    }

    private void setupNavigation() {
        setSupportActionBar(binding.toolbar);

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);
        if (navHostFragment == null) {
            return;
        }
        navController = navHostFragment.getNavController();

        AppBarConfiguration appBarConfiguration = new AppBarConfiguration.Builder(
                R.id.dashboardFragment,
                R.id.productsFragment,
                R.id.billingFragment,
                R.id.customersFragment,
                R.id.moreFragment,
                R.id.loginFragment,
                R.id.businessSelectionFragment
        ).build();

        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);
        NavigationUI.setupWithNavController(binding.bottomNavigation, navController);

        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
            int id = destination.getId();
            boolean hideChrome = (id == R.id.loginFragment
                    || id == R.id.businessSetupFragment
                    || id == R.id.businessSelectionFragment);

            binding.bottomNavigation.setVisibility(hideChrome ? View.GONE : View.VISIBLE);
            if (getSupportActionBar() != null) {
                if (id == R.id.loginFragment) {
                    getSupportActionBar().hide();
                } else {
                    getSupportActionBar().show();
                }
            }
            viewModel.refreshActiveBusinessId();
        });
    }

    private void observeSystemState() {
        viewModel.getIsOnline().observe(this, online -> {
            boolean isOffline = online == null || !online;
            binding.offlineBanner.getRoot().setVisibility(isOffline ? View.VISIBLE : View.GONE);
            if (!isOffline && wasOffline) {
                syncScheduler.triggerImmediateSync();
            }
            wasOffline = isOffline;
        });

        viewModel.observeActiveBusiness().observe(this, business -> {
            if (business != null && getSupportActionBar() != null) {
                getSupportActionBar().setSubtitle(business.getBusinessName());
            } else if (getSupportActionBar() != null) {
                getSupportActionBar().setSubtitle(null);
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        return (navController != null && navController.navigateUp()) || super.onSupportNavigateUp();
    }
}
