package com.medicare.hospital;

import com.medicare.hospital.models.Bill;
import com.medicare.hospital.utils.DateUtils;
import com.medicare.hospital.utils.SecurityUtils;
import com.medicare.hospital.utils.ValidationUtils;

import org.junit.Test;

import static org.junit.Assert.*;

public class MediCareUnitTest {
    @Test
    public void testBillRecalculateTotal() {
        Bill b = new Bill();
        b.setConsultationCharges(1200);
        b.setMedicineCharges(340);
        b.setLaboratoryCharges(850);
        b.setRoomCharges(1500);
        b.setTreatmentCharges(200);
        b.recalculateTotal();
        assertEquals(4090.0, b.getTotalAmount(), 0.01);
    }

    @Test
    public void testPasswordHashing() {
        String salt = SecurityUtils.generateSalt();
        String hash = SecurityUtils.hashPassword("SecurePass123", salt);
        assertTrue(SecurityUtils.verifyPassword("SecurePass123", salt, hash));
        assertFalse(SecurityUtils.verifyPassword("WrongPass", salt, hash));
    }

    @Test
    public void testValidationHelpers() {
        assertTrue(ValidationUtils.isValidPhone("+91-98765-43210"));
        assertFalse(ValidationUtils.isValidPhone("12345"));
        assertTrue(ValidationUtils.isValidPassword("123456"));
        assertFalse(ValidationUtils.isValidPassword("123"));
    }

    @Test
    public void testExpiryCheck() {
        assertTrue(DateUtils.isExpired("2020-01-01"));
        assertFalse(DateUtils.isExpired("2099-12-31"));
    }
}
