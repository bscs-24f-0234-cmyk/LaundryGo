package com.laundrygo;

import com.laundrygo.models.User;
import com.laundrygo.utils.Constants;
import com.laundrygo.utils.ValidationUtils;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for Member 1 input validation and shared User model.
 */
public class ValidationUtilsTest {

    @Test
    public void validEmails_returnTrue() {
        assertTrue(ValidationUtils.isValidEmail("hasan@example.com"));
        assertTrue(ValidationUtils.isValidEmail("user.name+tag@domain.pk"));
    }

    @Test
    public void invalidEmails_returnFalse() {
        assertFalse(ValidationUtils.isValidEmail(""));
        assertFalse(ValidationUtils.isValidEmail(null));
        assertFalse(ValidationUtils.isValidEmail("not-an-email"));
        assertFalse(ValidationUtils.isValidEmail("user@domain"));
    }

    @Test
    public void validPhones_returnTrue() {
        assertTrue(ValidationUtils.isValidPhone("+92 300 1234567"));
        assertTrue(ValidationUtils.isValidPhone("03001234567"));
        assertTrue(ValidationUtils.isValidPhone("(300) 123-4567"));
    }

    @Test
    public void invalidPhones_returnFalse() {
        assertFalse(ValidationUtils.isValidPhone(""));
        assertFalse(ValidationUtils.isValidPhone("12345"));
        assertFalse(ValidationUtils.isValidPhone("abc1234567"));
    }

    @Test
    public void passwordStrengthAndMatching_workCorrectly() {
        assertFalse(ValidationUtils.isStrongPassword("12345"));
        assertFalse(ValidationUtils.isStrongPassword("abcdef"));
        assertFalse(ValidationUtils.isStrongPassword("123456"));
        assertTrue(ValidationUtils.isStrongPassword("Wash123"));

        assertTrue(ValidationUtils.passwordsMatch("Wash123", "Wash123"));
        assertFalse(ValidationUtils.passwordsMatch("Wash123", "Wash124"));
    }

    @Test
    public void extractInitials_handlesSingleAndMultiWordNames() {
        assertEquals("HI", ValidationUtils.extractInitials("Hasan Imran"));
        assertEquals("HA", ValidationUtils.extractInitials("Hasan"));
        assertEquals("LG", ValidationUtils.extractInitials(""));
    }

    @Test
    public void userModel_storesFieldsWithoutPassword() {
        User user = new User("uid123", "Hasan Imran", "hasan@example.com", "03001234567", "Islamabad", Constants.ROLE_CUSTOMER, 1000L, 1000L);
        assertEquals("uid123", user.getUid());
        assertEquals("Hasan Imran", user.getFullName());
        assertEquals(Constants.ROLE_CUSTOMER, user.getRole());
    }
}
