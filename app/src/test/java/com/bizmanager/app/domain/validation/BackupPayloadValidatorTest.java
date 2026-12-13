package com.bizmanager.app.domain.validation;

import com.bizmanager.app.domain.model.BackupPayload;

import org.junit.Test;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

public class BackupPayloadValidatorTest {

    @Test
    public void validate_matchingBusinessAndSchema_returnsNull() {
        BackupPayload payload = new BackupPayload();
        payload.schemaVersion = BackupPayload.CURRENT_SCHEMA_VERSION;
        payload.businessId = "biz_123";
        assertNull(BackupPayloadValidator.validate(payload, "biz_123"));
    }

    @Test
    public void validate_mismatchedBusinessOrSchema_returnsError() {
        BackupPayload wrongBiz = new BackupPayload();
        wrongBiz.schemaVersion = 1;
        wrongBiz.businessId = "biz_other";
        assertNotNull(BackupPayloadValidator.validate(wrongBiz, "biz_123"));

        BackupPayload futureSchema = new BackupPayload();
        futureSchema.schemaVersion = 99;
        futureSchema.businessId = "biz_123";
        assertNotNull(BackupPayloadValidator.validate(futureSchema, "biz_123"));

        assertNotNull(BackupPayloadValidator.validate(null, "biz_123"));
    }
}
