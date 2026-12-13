package com.bizmanager.app.utils.pdf;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.ParcelFileDescriptor;
import android.print.PageRange;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintDocumentInfo;
import android.print.PrintManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;

import com.bizmanager.app.data.local.entity.BusinessEntity;
import com.bizmanager.app.data.local.entity.InvoiceEntity;
import com.bizmanager.app.data.local.entity.InvoiceItemEntity;
import com.bizmanager.app.utils.currency.MoneyUtils;
import com.bizmanager.app.utils.date.DateUtils;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;

/**
 * Generates GST-compliant A4 tax invoice PDFs using Android's native PdfDocument API
 * and supports sharing (WhatsApp / Email / Apps) and system PrintManager printing.
 */
public final class InvoicePdfGenerator {

    private static final int PAGE_WIDTH = 595;  // A4 in points (72 dpi)
    private static final int PAGE_HEIGHT = 842;
    private static final int MARGIN = 36;

    private InvoicePdfGenerator() {
    }

    @NonNull
    public static File generateInvoicePdf(
            @NonNull Context context,
            @Nullable BusinessEntity business,
            @NonNull InvoiceEntity invoice,
            @NonNull List<InvoiceItemEntity> items) throws IOException {
        File invoicesDir = new File(context.getCacheDir(), "invoices");
        if (!invoicesDir.exists() && !invoicesDir.mkdirs()) {
            throw new IOException("Could not create invoices cache directory.");
        }
        String safeNumber = invoice.getInvoiceNumber().replaceAll("[^a-zA-Z0-9_-]", "_");
        File outFile = new File(invoicesDir, "Invoice_" + safeNumber + ".pdf");

        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        Paint titlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        titlePaint.setColor(Color.BLACK);
        titlePaint.setTextSize(16f);
        titlePaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));

        Paint headerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        headerPaint.setColor(Color.BLACK);
        headerPaint.setTextSize(11f);
        headerPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));

        Paint bodyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bodyPaint.setColor(Color.DKGRAY);
        bodyPaint.setTextSize(9.5f);

        Paint linePaint = new Paint();
        linePaint.setColor(Color.LTGRAY);
        linePaint.setStrokeWidth(1f);

        String currency = business != null ? business.getCurrencyCode() : "INR";
        int y = MARGIN + 10;

        // Business Header
        String bizName = business != null ? business.getBusinessName() : "BizManager";
        canvas.drawText(bizName, MARGIN, y, titlePaint);
        y += 16;
        if (business != null && business.getAddress() != null) {
            canvas.drawText(business.getAddress() + ", " + safe(business.getCity()) + ", " + safe(business.getState()), MARGIN, y, bodyPaint);
            y += 13;
        }
        if (business != null && business.getGstin() != null && !business.getGstin().isEmpty()) {
            canvas.drawText("GSTIN: " + business.getGstin(), MARGIN, y, bodyPaint);
            y += 13;
        }

        // Right-aligned TAX INVOICE label
        canvas.drawText("TAX INVOICE", PAGE_WIDTH - MARGIN - 95, MARGIN + 10, titlePaint);
        canvas.drawText("No: " + invoice.getInvoiceNumber(), PAGE_WIDTH - MARGIN - 115, MARGIN + 26, headerPaint);
        canvas.drawText("Date: " + DateUtils.formatDate(invoice.getInvoiceDate()), PAGE_WIDTH - MARGIN - 115, MARGIN + 40, bodyPaint);

        y = Math.max(y + 8, MARGIN + 55);
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, linePaint);
        y += 16;

        // Bill To
        canvas.drawText("Bill To: " + invoice.getCustomerNameSnapshot(), MARGIN, y, headerPaint);
        y += 13;
        if (invoice.getCustomerGstinSnapshot() != null && !invoice.getCustomerGstinSnapshot().isEmpty()) {
            canvas.drawText("Customer GSTIN: " + invoice.getCustomerGstinSnapshot(), MARGIN, y, bodyPaint);
            y += 13;
        }
        String supplyType = invoice.isInterState() ? "Inter-State (IGST)" : "Intra-State (CGST + SGST)";
        canvas.drawText("Place of Supply: " + safe(invoice.getPlaceOfSupplyState()) + " | " + supplyType, MARGIN, y, bodyPaint);
        y += 14;
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, linePaint);
        y += 16;

        // Table Header
        canvas.drawText("Item", MARGIN, y, headerPaint);
        canvas.drawText("Qty", 250, y, headerPaint);
        canvas.drawText("Rate", 310, y, headerPaint);
        canvas.drawText("Tax", 390, y, headerPaint);
        canvas.drawText("Total", 485, y, headerPaint);
        y += 6;
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, linePaint);
        y += 14;

        // Line Items
        for (InvoiceItemEntity item : items) {
            if (y > PAGE_HEIGHT - 160) {
                break; // Keep single-page summary clean
            }
            String name = item.getProductNameSnapshot();
            if (name.length() > 30) {
                name = name.substring(0, 27) + "...";
            }
            long itemTax = item.getCgstMinor() + item.getSgstMinor() + item.getIgstMinor();
            canvas.drawText(name, MARGIN, y, bodyPaint);
            canvas.drawText(item.getQuantity().toPlainString() + " " + item.getUnitSnapshot(), 250, y, bodyPaint);
            canvas.drawText(MoneyUtils.format(item.getUnitPriceMinor(), currency), 310, y, bodyPaint);
            canvas.drawText(MoneyUtils.format(itemTax, currency), 390, y, bodyPaint);
            canvas.drawText(MoneyUtils.format(item.getTotalAmountMinor(), currency), 485, y, bodyPaint);
            y += 16;
        }

        y += 6;
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, linePaint);
        y += 16;

        // Totals Block
        int labelX = 350;
        int valX = 485;
        canvas.drawText("Taxable Amount:", labelX, y, bodyPaint);
        canvas.drawText(MoneyUtils.format(invoice.getTaxableAmountMinor(), currency), valX, y, bodyPaint);
        y += 14;

        if (invoice.isInterState()) {
            canvas.drawText("IGST:", labelX, y, bodyPaint);
            canvas.drawText(MoneyUtils.format(invoice.getIgstMinor(), currency), valX, y, bodyPaint);
            y += 14;
        } else {
            canvas.drawText("CGST:", labelX, y, bodyPaint);
            canvas.drawText(MoneyUtils.format(invoice.getCgstMinor(), currency), valX, y, bodyPaint);
            y += 14;
            canvas.drawText("SGST:", labelX, y, bodyPaint);
            canvas.drawText(MoneyUtils.format(invoice.getSgstMinor(), currency), valX, y, bodyPaint);
            y += 14;
        }

        if (invoice.getRoundOffMinor() != 0L) {
            canvas.drawText("Round Off:", labelX, y, bodyPaint);
            canvas.drawText(MoneyUtils.format(invoice.getRoundOffMinor(), currency), valX, y, bodyPaint);
            y += 14;
        }

        canvas.drawText("Grand Total:", labelX, y, headerPaint);
        canvas.drawText(MoneyUtils.format(invoice.getGrandTotalMinor(), currency), valX, y, headerPaint);
        y += 16;

        canvas.drawText("Paid (" + invoice.getPaymentMode() + "):", labelX, y, bodyPaint);
        canvas.drawText(MoneyUtils.format(invoice.getPaidAmountMinor(), currency), valX, y, bodyPaint);
        y += 14;

        canvas.drawText("Balance Due:", labelX, y, headerPaint);
        canvas.drawText(MoneyUtils.format(invoice.getBalanceDueMinor(), currency), valX, y, headerPaint);

        document.finishPage(page);
        try (FileOutputStream fos = new FileOutputStream(outFile)) {
            document.writeTo(fos);
        } finally {
            document.close();
        }
        return outFile;
    }

    public static void sharePdf(@NonNull Context context, @NonNull File pdfFile, @NonNull String invoiceNumber) {
        Uri uri = FileProvider.getUriForFile(context, context.getPackageName() + ".fileprovider", pdfFile);
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("application/pdf");
        intent.putExtra(Intent.EXTRA_STREAM, uri);
        intent.putExtra(Intent.EXTRA_SUBJECT, "Tax Invoice " + invoiceNumber);
        intent.putExtra(Intent.EXTRA_TEXT, "Please find attached Tax Invoice " + invoiceNumber + ".");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        context.startActivity(Intent.createChooser(intent, "Share Invoice PDF"));
    }

    public static void printPdf(@NonNull Activity activity, @NonNull File pdfFile, @NonNull String invoiceNumber) {
        PrintManager printManager = (PrintManager) activity.getSystemService(Context.PRINT_SERVICE);
        if (printManager == null) {
            return;
        }
        PrintDocumentAdapter adapter = new PrintDocumentAdapter() {
            @Override
            public void onLayout(
                    PrintAttributes oldAttributes,
                    PrintAttributes newAttributes,
                    CancellationSignal cancellationSignal,
                    LayoutResultCallback callback,
                    Bundle extras) {
                if (cancellationSignal.isCanceled()) {
                    callback.onLayoutCancelled();
                    return;
                }
                PrintDocumentInfo info = new PrintDocumentInfo.Builder("Invoice_" + invoiceNumber + ".pdf")
                        .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                        .build();
                callback.onLayoutFinished(info, true);
            }

            @Override
            public void onWrite(
                    PageRange[] pages,
                    ParcelFileDescriptor destination,
                    CancellationSignal cancellationSignal,
                    WriteResultCallback callback) {
                try (InputStream in = new FileInputStream(pdfFile);
                     OutputStream out = new FileOutputStream(destination.getFileDescriptor())) {
                    byte[] buf = new byte[4096];
                    int len;
                    while ((len = in.read(buf)) > 0) {
                        out.write(buf, 0, len);
                    }
                    callback.onWriteFinished(new PageRange[]{PageRange.ALL_PAGES});
                } catch (IOException e) {
                    callback.onWriteFailed(e.getMessage());
                }
            }
        };
        printManager.print("BizManager_Invoice_" + invoiceNumber, adapter, null);
    }

    @NonNull
    private static String safe(@Nullable String val) {
        return val == null || val.trim().isEmpty() ? "-" : val.trim();
    }
}
