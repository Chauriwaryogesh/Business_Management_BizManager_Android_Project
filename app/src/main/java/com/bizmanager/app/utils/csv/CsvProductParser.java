package com.bizmanager.app.utils.csv;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bizmanager.app.domain.validation.ProductValidator;
import com.bizmanager.app.utils.currency.MoneyUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Parses and validates CSV files for bulk product import with preview support.
 * Expected CSV header:
 * productName,sku,barcode,brand,unit,purchasePrice,sellingPrice,taxRate,hsnSacCode,openingStock,minimumStock
 */
public final class CsvProductParser {

    public static class CsvImportRow {
        public final int lineNumber;
        public final String productName;
        public final String sku;
        public final String barcode;
        public final String brand;
        public final String unit;
        public final long purchasePriceMinor;
        public final long sellingPriceMinor;
        public final BigDecimal taxRate;
        public final String hsnSacCode;
        public final BigDecimal openingStock;
        public final BigDecimal minimumStock;
        @Nullable
        public final String validationError;

        public CsvImportRow(
                int lineNumber,
                String productName,
                String sku,
                String barcode,
                String brand,
                String unit,
                long purchasePriceMinor,
                long sellingPriceMinor,
                BigDecimal taxRate,
                String hsnSacCode,
                BigDecimal openingStock,
                BigDecimal minimumStock,
                @Nullable String validationError) {
            this.lineNumber = lineNumber;
            this.productName = productName;
            this.sku = sku;
            this.barcode = barcode;
            this.brand = brand;
            this.unit = unit;
            this.purchasePriceMinor = purchasePriceMinor;
            this.sellingPriceMinor = sellingPriceMinor;
            this.taxRate = taxRate;
            this.hsnSacCode = hsnSacCode;
            this.openingStock = openingStock;
            this.minimumStock = minimumStock;
            this.validationError = validationError;
        }

        public boolean isValid() {
            return validationError == null;
        }
    }

    private CsvProductParser() {
    }

    @NonNull
    public static List<CsvImportRow> parse(@NonNull InputStream inputStream) throws IOException {
        List<CsvImportRow> rows = new ArrayList<>();
        Set<String> seenSkus = new HashSet<>();
        Set<String> seenBarcodes = new HashSet<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            int lineNum = 0;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                if (lineNum == 1 && line.toLowerCase().contains("productname")) {
                    continue; // Skip header row
                }
                rows.add(parseLine(lineNum, line, seenSkus, seenBarcodes));
            }
        }
        return rows;
    }

    @NonNull
    private static CsvImportRow parseLine(
            int lineNum,
            @NonNull String line,
            @NonNull Set<String> seenSkus,
            @NonNull Set<String> seenBarcodes) {
        String[] cols = line.split(",", -1);
        String name = col(cols, 0);
        String sku = col(cols, 1);
        String barcode = col(cols, 2);
        String brand = col(cols, 3);
        String unit = col(cols, 4).isEmpty() ? "pcs" : col(cols, 4);
        String hsn = col(cols, 8);

        long purchaseMinor = 0L;
        long sellingMinor = 0L;
        BigDecimal taxRate = BigDecimal.ZERO;
        BigDecimal openingStock = BigDecimal.ZERO;
        BigDecimal minStock = BigDecimal.ZERO;
        String parseError = null;

        try {
            purchaseMinor = MoneyUtils.parseToMinorUnits(col(cols, 5).isEmpty() ? "0" : col(cols, 5));
            sellingMinor = MoneyUtils.parseToMinorUnits(col(cols, 6).isEmpty() ? "0" : col(cols, 6));
            taxRate = new BigDecimal(col(cols, 7).isEmpty() ? "0" : col(cols, 7));
            openingStock = new BigDecimal(col(cols, 9).isEmpty() ? "0" : col(cols, 9));
            minStock = new BigDecimal(col(cols, 10).isEmpty() ? "0" : col(cols, 10));
        } catch (Exception e) {
            parseError = "Invalid numeric value on row " + lineNum;
        }

        if (parseError == null) {
            parseError = ProductValidator.validate(
                    name, sku, unit, purchaseMinor, sellingMinor, taxRate, openingStock, minStock);
        }
        if (parseError == null && !sku.isEmpty() && !seenSkus.add(sku.toUpperCase())) {
            parseError = "Duplicate SKU in CSV: " + sku;
        }
        if (parseError == null && !barcode.isEmpty() && !seenBarcodes.add(barcode)) {
            parseError = "Duplicate barcode in CSV: " + barcode;
        }

        return new CsvImportRow(
                lineNum, name, sku, barcode, brand, unit,
                purchaseMinor, sellingMinor, taxRate, hsn,
                openingStock, minStock, parseError
        );
    }

    @NonNull
    private static String col(@NonNull String[] cols, int index) {
        return index < cols.length ? cols[index].trim() : "";
    }
}
