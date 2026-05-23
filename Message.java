package chatapp;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Message class for the QuickChat application.
 * Part 3: extended with arrays for Sent, Disregarded, and Stored messages,
 * plus operations to search, display, and delete messages.
 */
public class Message {

    private String messageID;
    private int messageNumber;
    private String recipientCell;
    private String messageText;
    private String messageHash;
    private String sender;

    // Required Arrays
    private static final List<Message> sentMessages        = new ArrayList<>();
    private static final List<Message> disregardedMessages = new ArrayList<>();
    private static final List<Message> storedMessages      = new ArrayList<>();
    private static final List<String>  messageHashes       = new ArrayList<>();
    private static final List<String>  messageIDs          = new ArrayList<>();

    private static int totalMessagesSent = 0;
    private static int messageCounter    = 0;

    // Constructors

    public Message(String recipientCell, String messageText) {
        this.recipientCell = recipientCell;
        this.messageText   = messageText;
        this.sender        = "Developer";
        this.messageID     = generateMessageID();
        this.messageNumber = ++messageCounter;
        this.messageHash   = createMessageHash();
    }

    public Message(String recipientCell, String messageText, String sender) {
        this(recipientCell, messageText);
        this.sender = sender;
    }

    private String generateMessageID() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }

    // Required Methods

    public boolean checkMessageID() {
        return messageID != null && messageID.length() <= 10;
    }

    public String checkRecipientCell() {
        if (recipientCell == null || !recipientCell.matches("^\\+\\d{1,12}$")) {
            return "Cell phone number is incorrectly formatted or does not contain " +
                    "an international code. Please correct the number and try again.";
        }
        return "Cell phone number successfully captured.";
    }

    public String createMessageHash() {
        String idPrefix  = messageID.substring(0, 2);
        String firstWord = "";
        String lastWord  = "";

        if (messageText != null && !messageText.trim().isEmpty()) {
            String[] words = messageText.trim().split("\\s+");
            firstWord = words[0].replaceAll("[^a-zA-Z0-9]", "");
            lastWord  = words[words.length - 1].replaceAll("[^a-zA-Z0-9]", "");
        }

        this.messageHash = (idPrefix + ":" + (messageNumber - 1) + ":" + firstWord + lastWord)
                .toUpperCase();
        return this.messageHash;
    }

    public String checkMessageLength() {
        if (messageText == null || messageText.length() <= 250) {
            return "Message ready to send.";
        }
        int excess = messageText.length() - 250;
        return "Message exceeds 250 characters by " + excess + "; please reduce the size.";
    }

    public String sentMessage(int choice) {
        switch (choice) {
            case 1:
                sentMessages.add(this);
                messageHashes.add(this.messageHash);
                messageIDs.add(this.messageID);
                totalMessagesSent++;
                return "Message successfully sent.";
            case 2:
                disregardedMessages.add(this);
                return "Press 0 to delete the message.";
            case 3:
                storedMessages.add(this);
                messageHashes.add(this.messageHash);
                messageIDs.add(this.messageID);
                storeMessage();
                return "Message successfully stored.";
            default:
                return "Invalid option selected.";
        }
    }

    public static String printMessages() {
        if (sentMessages.isEmpty()) {
            return "No messages sent yet.";
        }
        StringBuilder sb = new StringBuilder("=== Sent Messages ===\n");
        for (Message m : sentMessages) {
            sb.append("Message ID:   ").append(m.messageID).append("\n");
            sb.append("Message Hash: ").append(m.messageHash).append("\n");
            sb.append("Recipient:    ").append(m.recipientCell).append("\n");
            sb.append("Message:      ").append(m.messageText).append("\n");
            sb.append("---------------------\n");
        }
        return sb.toString();
    }

    public static int returnTotalMessages() {
        return totalMessagesSent;
    }

    public void storeMessage() {
        String json = "{"
                + "\"messageID\":\"" + messageID + "\","
                + "\"messageNumber\":" + messageNumber + ","
                + "\"sender\":\"" + sender + "\","
                + "\"recipient\":\"" + recipientCell + "\","
                + "\"message\":\"" + messageText.replace("\"", "\\\"") + "\","
                + "\"messageHash\":\"" + messageHash + "\""
                + "}";

        try (FileWriter file = new FileWriter("messages.json", true)) {
            file.write(json);
            file.write(System.lineSeparator());
        } catch (IOException e) {
            System.out.println("Error storing message: " + e.getMessage());
        }
    }

    // Display sender and recipient of all sent and stored messages.
    public static String displaySendersAndRecipients() {
        StringBuilder sb = new StringBuilder("=== Senders and Recipients ===\n");
        List<Message> all = new ArrayList<>();
        all.addAll(sentMessages);
        all.addAll(storedMessages);

        if (all.isEmpty()) return "No messages available.";

        for (Message m : all) {
            sb.append("Sender: ").append(m.sender)
                    .append(" | Recipient: ").append(m.recipientCell).append("\n");
        }
        return sb.toString();
    }

    // Display the longest message from sent and stored messages.
    public static String displayLongestMessage() {
        List<Message> all = new ArrayList<>();
        all.addAll(sentMessages);
        all.addAll(storedMessages);

        if (all.isEmpty()) return "No messages available.";

        Message longest = all.get(0);
        for (Message m : all) {
            if (m.messageText.length() > longest.messageText.length()) {
                longest = m;
            }
        }
        return longest.messageText;
    }

    // Search for a message by message ID and return recipient + message.
    public static String searchByMessageID(String searchID) {
        List<Message> all = new ArrayList<>();
        all.addAll(sentMessages);
        all.addAll(storedMessages);

        for (Message m : all) {
            if (m.messageID.equals(searchID)) {
                return "Recipient: " + m.recipientCell + "\nMessage: " + m.messageText;
            }
        }
        return "Message ID not found.";
    }

    // Search for all messages stored for a particular recipient.
    public static String searchByRecipient(String recipient) {
        List<Message> all = new ArrayList<>();
        all.addAll(sentMessages);
        all.addAll(storedMessages);

        StringBuilder sb = new StringBuilder();
        boolean found = false;
        for (Message m : all) {
            if (m.recipientCell.equals(recipient)) {
                sb.append(m.messageText).append("\n");
                found = true;
            }
        }
        return found ? sb.toString().trim() : "No messages found for recipient: " + recipient;
    }

    // Delete a message using its message hash.
    public static String deleteByHash(String hash) {
        List<Message> all = new ArrayList<>();
        all.addAll(sentMessages);
        all.addAll(storedMessages);

        for (Message m : all) {
            if (m.messageHash.equals(hash)) {
                String msgText = m.messageText;
                sentMessages.remove(m);
                storedMessages.remove(m);
                messageHashes.remove(hash);
                messageIDs.remove(m.messageID);
                return "Message: \"" + msgText + "\" successfully deleted.";
            }
        }
        return "Message hash not found.";
    }

    // Display a full report of all sent messages.
    public static String displayReport() {
        if (sentMessages.isEmpty()) return "No sent messages to report.";

        StringBuilder sb = new StringBuilder("=== Full Report - Sent Messages ===\n");
        int index = 1;
        for (Message m : sentMessages) {
            sb.append("Message ").append(index++).append(":\n");
            sb.append("  Message Hash: ").append(m.messageHash).append("\n");
            sb.append("  Recipient:    ").append(m.recipientCell).append("\n");
            sb.append("  Message:      ").append(m.messageText).append("\n");
            sb.append("-----------------------------------\n");
        }
        return sb.toString();
    }

    // Loads stored messages from messages.json into the storedMessages array.
    public static String loadStoredMessagesFromJSON() {
        File f = new File("messages.json");
        if (!f.exists()) return "No stored messages file found.";

        int count = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String id        = extractField(line, "messageID");
                String recipient = extractField(line, "recipient");
                String message   = extractField(line, "message");
                String hash      = extractField(line, "messageHash");

                if (id != null && recipient != null && message != null) {
                    Message m = new Message(recipient, message);
                    m.messageID = id;
                    if (hash != null) m.messageHash = hash;
                    storedMessages.add(m);
                    count++;
                }
            }
        } catch (IOException e) {
            return "Error reading stored messages: " + e.getMessage();
        }
        return count + " stored message(s) loaded from JSON.";
    }

    private static String extractField(String json, String field) {
        String key = "\"" + field + "\":\"";
        int start = json.indexOf(key);
        if (start == -1) return null;
        start += key.length();
        int end = json.indexOf("\"", start);
        if (end == -1) return null;
        return json.substring(start, end);
    }

    // State / Getters

    public static void resetState() {
        sentMessages.clear();
        disregardedMessages.clear();
        storedMessages.clear();
        messageHashes.clear();
        messageIDs.clear();
        totalMessagesSent = 0;
        messageCounter    = 0;
    }

    public String getMessageID()     { return messageID; }
    public int    getMessageNumber() { return messageNumber; }
    public String getRecipientCell() { return recipientCell; }
    public String getMessageText()   { return messageText; }
    public String getMessageHash()   { return messageHash; }
    public String getSender()        { return sender; }

    public void setSender(String sender) { this.sender = sender; }

    public static List<Message> getSentMessages()        { return sentMessages; }
    public static List<Message> getDisregardedMessages() { return disregardedMessages; }
    public static List<Message> getStoredMessages()      { return storedMessages; }
    public static List<String>  getMessageHashes()       { return messageHashes; }
    public static List<String>  getMessageIDs()          { return messageIDs; }
}
