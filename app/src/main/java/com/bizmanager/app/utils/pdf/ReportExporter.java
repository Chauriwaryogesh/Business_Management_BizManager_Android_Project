package com.bizmanager.app.utils.pdf;

import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.core.content.FileProvider;

import com.bizmanager.app.domain.reports.ReportCalculator;
import com.bizmanager.app.utils.currency.MoneyUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Map;

/**
 * Exports Financial P&L and GST Summary reports to CSV and PDF in files/exports/.
 */
public final class ReportExporter {

    private ReportExporter() {
    }

    @NonNull
    public static File exportCsv(
            @NonNull Context context,
            @NonNull String businessName,
            @NonNull String periodLabel,
            @NonNull ReportCalculator.FinancialReportSummary summary,
            @NonNull String currencyCode) throws IOException {
        File dir = new File(context.getFilesDir(), "exports");
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("Could not create exports directory.");
        }
        File out = new File(dir, "BizManager_Report_" + System.currentTimeMillis() + ".csv");
        try (FileWriter fw = new FileWriter(out)) {
            fw.append("Business,").append(escapeCsv(businessName)).append("\n");
            fw.append("Period,").append(escapeCsv(periodLabel)).append("\n\n");
            fw.append("Metric,Amount\n");
            fw.append("Sales (Taxable),").append(MoneyUtils.fromMinorUnits(summary.totalSalesTaxableMinor).toPlainString()).append("\n");
            fw.append("Sales (Grand Total),").append(MoneyUtils.fromMinorUnits(summary.totalSalesGrandMinor).toPlainString()).append("\n");
            fw.append("COGS,").append(MoneyUtils.fromMinorUnits(summary.cogsMinor).toPlainString()).append("\n");
            fw.append("Gross Profit,").append(MoneyUtils.fromMinorUnits(summary.grossProfitMinor).toPlainString()).append("\n");
            fw.append("Operating Expenses,").append(MoneyUtils.fromMinorUnits(summary.totalExpensesMinor).toPlainString()).append("\n");
            fw.append("Net Profit,").append(MoneyUtils.fromMinorUnits(summary.netProfitMinor).toPlainString()).append("\n\n");
            fw.append("Output GST,").append(MoneyUtils.fromMinorUnits(summary.totalOutputGstMinor).toPlainString()).append("\n");
            fw.append("Input GST Credit,").append(MoneyUtils.fromMinorUnits(summary.totalInputGstMinor).toPlainString()).append("\n");
            fw.append("Net GST Payable,").append(MoneyUtils.fromMinorUnits(summary.netGstPayableMinor).toPlainString()).append("\n\n");
            fw.append("Expense Category,Amount (" + currencyCode + ")\n");
            for (Map.Entry<String, Long> e : summary.expenseByCategory.entrySet()) {
                fw.append(escapeCsv(e.getKey())).append(",")
                        .append(MoneyUtils.fromMinorUnits(e.getValue()).toPlainString()).append("\n");
            }
        }
        return out;
    }

    @NonNull
    public static File exportPdf(
            @NonNull Context context,
            @NonNull String businessName,
            @NonNull String periodLabel,
            @NonNull ReportCalculator.FinancialReportSummary summary,
            @NonNull String currencyCode) throws IOException {
        File dir = new File(context.getFilesDir(), "exports");
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("Could not create exports directory.");
        }
        File out = new File(dir, "BizManager_Report_" + System.currentTimeMillis() + ".pdf");

        PdfDocument doc = new PdfDocument();
        PdfDocument.PageInfo info = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = doc.startPage(info);
        Canvas c = page.getCanvas();

        Paint title = new Paint(Paint.ANTI_ALIAS_FLAG);
        title.setColor(Color.BLACK);
        title.setTextSize(16f);
        title.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));

        Paint body = new Paint(Paint.ANTI_ALIAS_FLAG);
        body.setColor(Color.DKGRAY);
        body.setTextSize(11f);

        int y = 48;
        c.drawText(businessName + " — Financial & GST Report", 36, y, title);
        y += 20;
        c.drawText("Period: " + periodLabel, 36, y, body);
        y += 28;

        String[] rows = {
                "Sales (Taxable): " + MoneyUtils.format(summary.totalSalesTaxableMinor, currencyCode),
                "Sales (Grand Total): " + MoneyUtils.format(summary.totalSalesGrandMinor, currencyCode),
                "Cost of Goods Sold (COGS): " + MoneyUtils.format(summary.cogsMinor, currencyCode),
                "Gross Profit: " + MoneyUtils.format(summary.grossProfitMinor, currencyCode),
                "Operating Expenses: " + MoneyUtils.format(summary.totalExpensesMinor, currencyCode),
                "Net Profit: " + MoneyUtils.format(summary.netProfitMinor, currencyCode),
                "Output GST: " + MoneyUtils.format(summary.totalOutputGstMinor, currencyCode),
                "Input GST Credit: " + MoneyUtils.format(summary.totalInputGstMinor, currencyCode),
                "Net GST Payable: " + MoneyUtils.format(summary.netGstPayableMinor, currencyCode)
        };
        for (String row : rows) {
            c.drawText(row, 36, y, body);
            y += 18;
        }

        doc.finishPage(page);
        try (FileOutputStream fos = new FileOutputStream(out)) {
            doc.writeTo(fos);
        } finally {
            doc.close();
        }
        return out;
    }

    public static void shareExportedFile(@NonNull Context context, @NonNull File file, @NonNull String mimeType) {
        Uri uri = FileProvider.getUriForFile(context, context.getPackageName() + ".fileprovider", file);
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType(mimeType);
        intent.putExtra(Intent.EXTRA_STREAM, uri);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        context.startActivity(Intent.createChooser(intent, "Share Report"));
    }

    @NonNull
    private static String escapeCsv(@NonNull String val) {
        return "\"" + val.replace("\"", "\"\"") + "\"";
    }
}
