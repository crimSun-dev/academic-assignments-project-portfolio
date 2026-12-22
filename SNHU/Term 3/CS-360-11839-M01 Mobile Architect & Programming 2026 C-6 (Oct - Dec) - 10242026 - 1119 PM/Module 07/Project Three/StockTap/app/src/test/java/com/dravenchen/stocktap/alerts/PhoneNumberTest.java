package com.dravenchen.stocktap.alerts;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class PhoneNumberTest {

    @Test
    public void acceptsCommonFormatsAndEmulatorPorts() {
        assertTrue(SmsSender.isValidPhone("(555) 123-4567"));
        assertTrue(SmsSender.isValidPhone("+1 555.123.4567"));
        assertTrue(SmsSender.isValidPhone("5554"));
    }

    @Test
    public void rejectsBlanksAndNonNumbers() {
        assertFalse(SmsSender.isValidPhone(""));
        assertFalse(SmsSender.isValidPhone("  "));
        assertFalse(SmsSender.isValidPhone("call me"));
        assertFalse(SmsSender.isValidPhone("12"));
    }
}
