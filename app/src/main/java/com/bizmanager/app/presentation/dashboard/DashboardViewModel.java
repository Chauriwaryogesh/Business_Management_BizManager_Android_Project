package com.bizmanager.app.presentation.dashboard;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.bizmanager.app.data.local.dao.BusinessDao;
import com.bizmanager.app.data.local.dao.CustomerDao;
import com.bizmanager.app.data.local.dao.ExpenseDao;
import com.bizmanager.app.data.local.dao.InvoiceDao;
import com.bizmanager.app.data.local.dao.ProductDao;
import com.bizmanager.app.data.local.dao.SupplierDao;
import com.bizmanager.app.data.local.entity.BusinessEntity;
import com.bizmanager.app.data.local.entity.CustomerEntity;
import com.bizmanager.app.data.local.entity.ExpenseEntity;
import com.bizmanager.app.data.local.entity.InvoiceEntity;
import com.bizmanager.app.data.local.entity.ProductEntity;
import com.bizmanager.app.data.local.entity.SupplierEntity;
import com.bizmanager.app.data.repository.BusinessRepository;
import com.bizmanager.app.utils.AppExecutors;

import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class DashboardViewModel extends ViewModel {

    public static final class DashboardKpis {
        public final long totalSalesMinor;
        public final long totalExpensesMinor;
        public final long totalReceivablesMinor;
        public final long totalPayablesMinor;
        public final int lowStockCount;

        public DashboardKpis(
                long totalSalesMinor,
                long totalExpensesMinor,
                long totalReceivablesMinor,
                long totalPayablesMinor,
                int lowStockCount) {
            this.totalSalesMinor = totalSalesMinor;
            this.totalExpensesMinor = totalExpensesMinor;
            this.totalReceivablesMinor = totalReceivablesMinor;
            this.totalPayablesMinor = totalPayablesMinor;
            this.lowStockCount = lowStockCount;
        }
    }

    private final BusinessRepository businessRepository;
    private final BusinessDao businessDao;
    private final InvoiceDao invoiceDao;
    private final ExpenseDao expenseDao;
    private final CustomerDao customerDao;
    private final SupplierDao supplierDao;
    private final ProductDao productDao;
    private final AppExecutors executors;

    private final MutableLiveData<DashboardKpis> kpis = new MutableLiveData<>();

    @Inject
    public DashboardViewModel(
            @NonNull BusinessRepository businessRepository,
            @NonNull BusinessDao businessDao,
            @NonNull InvoiceDao invoiceDao,
            @NonNull ExpenseDao expenseDao,
            @NonNull CustomerDao customerDao,
            @NonNull SupplierDao supplierDao,
            @NonNull ProductDao productDao,
            @NonNull AppExecutors executors) {
        this.businessRepository = businessRepository;
        this.businessDao = businessDao;
        this.invoiceDao = invoiceDao;
        this.expenseDao = expenseDao;
        this.customerDao = customerDao;
        this.supplierDao = supplierDao;
        this.productDao = productDao;
        this.executors = executors;
    }

    @NonNull
    public LiveData<BusinessEntity> observeActiveBusiness() {
        return businessDao.observeBusinessById(businessRepository.getActiveBusinessId());
    }

    @NonNull
    public LiveData<DashboardKpis> observeKpis() {
        return kpis;
    }

    public void loadKpis() {
        String businessId = businessRepository.getActiveBusinessId();
        if (businessId.isEmpty()) return;

        executors.diskIO().execute(() -> {
            long now = System.currentTimeMillis();
            List<InvoiceEntity> invoices = invoiceDao.getActiveInvoicesInRangeSync(businessId, 0L, now);
            long sales = 0L;
            for (InvoiceEntity inv : invoices) {
                sales += inv.getGrandTotalMinor();
            }

            List<ExpenseEntity> expenses = expenseDao.getExpensesInRangeSync(businessId, 0L, now);
            long expTotal = 0L;
            for (ExpenseEntity e : expenses) {
                expTotal += e.getAmountMinor();
            }

            // Use synchronous product check for low stock count
            List<ProductEntity> products = productDao.getActiveProductsSync(businessId);
            int lowStock = 0;
            for (ProductEntity p : products) {
                if (p.isTrackInventory() && p.getCurrentStock().compareTo(p.getMinimumStock()) <= 0) {
                    lowStock++;
                }
            }

            // Receivables & payables from customer/supplier lists if available via LiveData or 0 fallback
            long receivables = 0L;
            for (InvoiceEntity inv : invoices) {
                receivables += inv.getBalanceDueMinor();
            }

            kpis.postValue(new DashboardKpis(sales, expTotal, receivables, 0L, lowStock));
        });
    }

    @NonNull
    public LiveData<List<CustomerEntity>> observeCustomers() {
        return customerDao.observeActiveCustomers(businessRepository.getActiveBusinessId());
    }

    @NonNull
    public LiveData<List<SupplierEntity>> observeSuppliers() {
        return supplierDao.observeActiveSuppliers(businessRepository.getActiveBusinessId());
    }
}
