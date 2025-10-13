package com.mycompany.poepart2;

import org.json.simple.JSONObject;
import org.junit.Test;


import static org.junit.Assert.*;

public class Poepart2Test {

    @Test
    public void testValidRecipient() {
        String input = "+27831234567";
        assertEquals(input, Poepart2Helper.checkRecipient(input));
    }

    @Test
    public void testNullRecipient() {
        assertNull(Poepart2Helper.checkRecipient(null));
    }

    @Test
    public void testInvalidRecipientFormat() {
        assertNull(Poepart2Helper.checkRecipient("0831234567"));
    }

    @Test
    public void testTooLongRecipient() {
        assertNull(Poepart2Helper.checkRecipient("+27831234567890"));
    }

    @Test
    public void testSaveMessagesToFile() {
        JSONObject msg = new JSONObject();
        msg.put("MessageID", 12345678901L);
        msg.put("MessageHash", "12:1:HELLOWORLD");
        msg.put("Recipient", "+27831234567");
        msg.put("Message",
