package com.bizmanager.app.utils.csv;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class CsvProductParserTest {

    @Test
    public void parse_validAndDuplicateSkuRows_flagsErrors() throws Exception {
        String csv = "productName,sku,barcode,brand,unit,purchasePrice,sellingPrice,taxRate,hsnSacCode,openingStock,minimumStock\n"
                + "Sugar 1kg,SUG1,890123456,Madhur,kg,38.00,45.00,5,1701,50,10\n"
                + "Sugar Duplicate,SUG1,890999999,Madhur,kg,38.00,45.00,5,1701,20,5\n";

        List<CsvProductParser.CsvImportRow> rows = CsvProductParser.parse(
                new ByteArrayInputStream(csv.getBytes(StandardCharsets.UTF_8))
        );
        assertEquals(2, rows.size());
        assertTrue(rows.get(0).isValid());
        assertEquals(4500L, rows.get(0).sellingPriceMinor);
        assertFalse(rows.get(1).isValid());
    }
}
