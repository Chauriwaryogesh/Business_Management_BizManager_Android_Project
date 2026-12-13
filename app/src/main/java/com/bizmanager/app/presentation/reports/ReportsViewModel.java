package com.bizmanager.app.presentation.reports;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.bizmanager.app.data.local.dao.BusinessDao;
import com.bizmanager.app.data.local.dao.ExpenseDao;
import com.bizmanager.app.data.local.dao.InvoiceDao;
import com.bizmanager.app.data.local.dao.InvoiceItemDao;
import com.bizmanager.app.data.local.dao.ProductDao;
import com.bizmanager.app.data.local.dao.PurchaseDao;
import com.bizmanager.app.data.local.entity.BusinessEntity;
import com.bizmanager.app.data.local.entity.ExpenseEntity;
import com.bizmanager.app.data.local.entity.InvoiceEntity;
import com.bizmanager.app.data.local.entity.InvoiceItemEntity;
import com.bizmanager.app.data.local.entity.ProductEntity;
import com.bizmanager.app.data.local.entity.PurchaseEntity;
import com.bizmanager.app.data.repository.BusinessRepository;
import com.bizmanager.app.domain.reports.ReportCalculator;
import com.bizmanager.app.utils.AppExecutors;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class ReportsViewModel extends ViewModel {

    public static final int RANGE_THIS_MONTH = 0;
    public static final int RANGE_LAST_30_DAYS = 1;
    public static final int RANGE_ALL_TIME = 2;

    private final BusinessRepository businessRepository;
    private final BusinessDao businessDao;
    private final InvoiceDao invoiceDao;
    private final InvoiceItemDao invoiceItemDao;
    private final ProductDao productDao;
    private final PurchaseDao purchaseDao;
    private final ExpenseDao expenseDao;
    private final AppExecutors executors;

    private final MutableLiveData<ReportCalculator.FinancialReportSummary> reportSummary = new MutableLiveData<>();

    @Inject
    public ReportsViewModel(
            @NonNull BusinessRepository businessRepository,
            @NonNull BusinessDao businessDao,
            @NonNull InvoiceDao invoiceDao,
            @NonNull InvoiceItemDao invoiceItemDao,
            @NonNull ProductDao productDao,
            @NonNull PurchaseDao purchaseDao,
            @NonNull ExpenseDao expenseDao,
            @NonNull AppExecutors executors) {
        this.businessRepository = businessRepository;
        this.businessDao = businessDao;
        this.invoiceDao = invoiceDao;
        this.invoiceItemDao = invoiceItemDao;
        this.productDao = productDao;
        this.purchaseDao = purchaseDao;
        this.expenseDao = expenseDao;
        this.executors = executors;
    }

    @NonNull
    public LiveData<BusinessEntity> observeActiveBusiness() {
        return businessDao.observeBusinessById(businessRepository.getActiveBusinessId());
    }

    @NonNull
    public LiveData<ReportCalculator.FinancialReportSummary> observeReportSummary() {
        return reportSummary;
    }

    public void loadReport(int rangePreset) {
        String businessId = businessRepository.getActiveBusinessId();
        if (businessId.isEmpty()) return;

        long endMs = System.currentTimeMillis();
        long startMs;
        if (rangePreset == RANGE_THIS_MONTH) {
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.DAY_OF_MONTH, 1);
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            startMs = cal.getTimeInMillis();
        } else if (rangePreset == RANGE_LAST_30_DAYS) {
            startMs = endMs - (30L * 24L * 60L * 60L * 1000L);
        } else {
            startMs = 0L;
        }

        executors.diskIO().execute(() -> {
            List<InvoiceEntity> invoices = invoiceDao.getActiveInvoicesInRangeSync(businessId, startMs, endMs);
            List<InvoiceItemEntity> soldItems = new ArrayList<>();
            for (InvoiceEntity inv : invoices) {
                soldItems.addAll(invoiceItemDao.getItemsForInvoiceSync(businessId, inv.getInvoiceId()));
            }
            List<ProductEntity> products = productDao.getActiveProductsSync(businessId);
            Map<String, ProductEntity> productMap = new HashMap<>();
            for (ProductEntity p : products) {
                productMap.put(p.getProductId(), p);
            }
            List<PurchaseEntity> purchases = purchaseDao.getActivePurchasesInRangeSync(businessId, startMs, endMs);
            List<ExpenseEntity> expenses = expenseDao.getExpensesInRangeSync(businessId, startMs, endMs);

            reportSummary.postValue(ReportCalculator.computeSummary(
                    invoices, soldItems, productMap, purchases, expenses));
        });
    }
}
