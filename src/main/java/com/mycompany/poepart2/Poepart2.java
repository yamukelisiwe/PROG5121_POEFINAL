package com.mycompany.poepart2;

import javax.swing.JOptionPane;
import java.util.*;
import java.io.*;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

public class Poepart2 {

    private static boolean exit;
    private static int totalMessages = 0;
    private static int messageCount = 0;
    private static JSONArray messageStorage = new JSONArray();

    public static void main(String[] args) {
        if (!login()) {
            return;
        }

        while (!exit) {
            String[] options = {"Send Message", "Show Recently Sent Messages", "Quit"};
            int choice = JOptionPane.showOptionDialog(
                    null,
                    "Choose an option:",
                    "QuickChat Menu",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.INFORMATION_MESSAGE,
                    null,
                    options,
                    options[0]
            );

            switch (choice) {
                case 0:
                    sendMessage();
                    break;
                case 1:
                    showRecentlySentMessages();
                    break;
                case 2:
                    exit = true;
                    break;
                default:
                    JOptionPane.showMessageDialog(null, "Invalid Option.");
                    break;
            }
        }

        JOptionPane.showMessageDialog(null, "Total Messages Sent: " + totalMessages);
        saveMessagesToJSON();
    }

    static boolean login() {
        String username = JOptionPane.showInputDialog("Enter Username:");
        String password = JOptionPane.showInputDialog("Enter Password:");

        if ("administrator".equals(username) && "5678".equals(password)) {
            return true;
        } else {
            JOptionPane.showMessageDialog(null, "Login sucessful.");
            return false;
        }
    }

    static void sendMessage() {
        long messageId = 10000000000L + new Random().nextInt(900000000); // Random message ID
        messageCount++;

        String recipient = JOptionPane.showInputDialog("Enter recipient number (+CCXXXXXXXX):");
        recipient = checkRecipient(recipient);
        if (recipient == null) return;

        String message = JOptionPane.showInputDialog(null, "Enter your message (max 250 characters):");
        if (message == null || message.length() > 250) {
            JOptionPane.showMessageDialog(null, "Please enter a message of less than 250 characters.");
            return;
        }

        String[] words = message.trim().split("\\s+");
        String hash = String.format(
                "%02d:%d:%s%s",
                Long.valueOf(Long.toString(messageId).substring(0, 2)),
                messageCount,
                words[0].toUpperCase(),
                words.length > 1 ? words[words.length - 1].toUpperCase() : ""
        );

        String[] actions = {"Send", "Disregard", "Store"};
        int action = JOptionPane.showOptionDialog(
                null,
                "Choose what to do with this message:",
                "Message Options",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                actions,
                actions[0]
        );

        JSONObject jsonMessage = new JSONObject();
        jsonMessage.put("MessageID", messageId);
        jsonMessage.put("MessageHash", hash);
        jsonMessage.put("Recipient", recipient);
        jsonMessage.put("Message", message);

        if (action == 1) {
            JOptionPane.showMessageDialog(null, "Message disregarded.");
            return;
        } else if (action == 2) {
            messageStorage.add(jsonMessage);
            JOptionPane.showMessageDialog(null, "Message stored.");
            return;
        }

        
        totalMessages++;
        JOptionPane.showMessageDialog(null,
                "Message sent!\n" +
                        "Message ID: " + messageId + "\n" +
                        "Message Hash: " + hash + "\n" +
                        "Recipient: " + recipient + "\n" +
                        "Message: " + message
        );
    }

    static void saveMessagesToJSON() {
        try (FileWriter file = new FileWriter("storedMessages.json")) {
            file.write(messageStorage.toJSONString());
            file.flush();
            System.out.println("Stored messages saved to storedMessages.json");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static String checkRecipient(String recipient) {
        if (recipient == null || !recipient.matches("\\+\\d{11,12}")) {
            JOptionPane.showMessageDialog(null, "Invalid number. Must include international code and be <= 12 digits.");
            return null;
        }
        return recipient;
    }

    static void showRecentlySentMessages() {
        if (messageStorage.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No stored messages found.");
            return;
        }

        StringBuilder output = new StringBuilder("Stored Messages:\n");

        for (Object obj : messageStorage) {
            JSONObject msg = (JSONObject) obj;
            output.append("ID: ").append(msg.get("MessageID"))
                    .append("\nRecipient: ").append(msg.get("Recipient"))
                    .append("\nMessage: ").append(msg.get("Message"))
                    .append("\n\n");
        }

        JOptionPane.showMessageDialog(null, output.toString());
    }
}
