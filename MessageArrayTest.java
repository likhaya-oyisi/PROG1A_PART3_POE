package chatapp;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

// JUnit unit tests for array operations.
public class MessageArrayTest {

    // Test Data Messages
    private Message msg1; // "Did you get the cake?" - SENT
    private Message msg2; // "Where are you? You are late! I have asked you to be on time." - STORED
    private Message msg3; // "Yohoooo, I am at your gate." - DISREGARD
    private Message msg4; // "It is dinner time !" - SENT
    private Message msg5; // "Ok, I am leaving without you." - STORED

    @BeforeEach
    public void setUp() {
        Message.resetState();

        // Populate the arrays with the test data
        msg1 = new Message("+27834557896", "Did you get the cake?");
        msg1.sentMessage(1); // Sent

        msg2 = new Message("+27838884567",
                "Where are you? You are late! I have asked you to be on time.");
        msg2.sentMessage(3); // Stored

        msg3 = new Message("+27834484567", "Yohoooo, I am at your gate.");
        msg3.sentMessage(2); // Disregarded

        msg4 = new Message("+27838884567", "It is dinner time !");
        msg4.sentMessage(1); // Sent

        msg5 = new Message("+27838884567", "Ok, I am leaving without you.");
        msg5.sentMessage(3); // Stored
    }

    // Test 1: Sent Messages array correctly populated
    @Test
    public void testSentMessagesArrayPopulated() {
        List<Message> sent = Message.getSentMessages();
        assertEquals(2, sent.size(), "There should be 2 sent messages");
        assertEquals("Did you get the cake?", sent.get(0).getMessageText());
        assertEquals("It is dinner time !", sent.get(1).getMessageText());
    }

    // Test 2: Display the longest message
    @Test
    public void testDisplayLongestMessage() {
        String longest = Message.displayLongestMessage();
        assertEquals(
                "Where are you? You are late! I have asked you to be on time.",
                longest
        );
    }

    // Test 3: Search for messageID
    @Test
    public void testSearchByMessageID() {
        String id = msg4.getMessageID();
        String result = Message.searchByMessageID(id);
        assertTrue(result.contains("It is dinner time !"),
                "Search by ID should return msg4 text");
        assertTrue(result.contains("+27838884567"),
                "Search by ID should return msg4 recipient");
    }

    // Test 4: Search all messages by recipient
    @Test
    public void testSearchByRecipient() {
        String result = Message.searchByRecipient("+27838884567");
        assertTrue(result.contains("Where are you? You are late! I have asked you to be on time."),
                "Should find msg2");
        assertTrue(result.contains("Ok, I am leaving without you."),
                "Should find msg5");
    }

    // Test 5: Delete a message using message hash
    @Test
    public void testDeleteByHash() {
        String hashToDelete = msg2.getMessageHash();
        String result = Message.deleteByHash(hashToDelete);
        assertTrue(result.contains("successfully deleted"),
                "Delete should report success");
        assertTrue(result.contains("Where are you? You are late! I have asked you to be on time."),
                "Delete confirmation should include message text");
    }

    // Test 6: Display Report
    @Test
    public void testDisplayReport() {
        String report = Message.displayReport();
        assertTrue(report.contains("Did you get the cake?"),
                "Report should include msg1");
        assertTrue(report.contains("It is dinner time !"),
                "Report should include msg4");
        assertTrue(report.contains(msg1.getMessageHash()),
                "Report should include msg1 hash");
        assertTrue(report.contains("+27834557896"),
                "Report should include msg1 recipient");
    }

    // Test 7: Disregarded messages array populated
    @Test
    public void testDisregardedMessagesArray() {
        List<Message> disregarded = Message.getDisregardedMessages();
        assertEquals(1, disregarded.size());
        assertEquals("Yohoooo, I am at your gate.", disregarded.get(0).getMessageText());
    }

    // Test 8: Stored messages array populated
    @Test
    public void testStoredMessagesArray() {
        List<Message> stored = Message.getStoredMessages();
        assertEquals(2, stored.size());
        assertEquals(
                "Where are you? You are late! I have asked you to be on time.",
                stored.get(0).getMessageText()
        );
        assertEquals(
                "Ok, I am leaving without you.",
                stored.get(1).getMessageText()
        );
    }

    // Test 9: Message hashes array populated
    @Test
    public void testMessageHashesArrayPopulated() {
        // Sent (msg1, msg4) + Stored (msg2, msg5) = 4 hashes
        List<String> hashes = Message.getMessageHashes();
        assertEquals(4, hashes.size(),
                "Hashes array should contain hashes for sent and stored messages");
    }

    // Test 10: Message IDs array populated
    @Test
    public void testMessageIDsArrayPopulated() {
        List<String> ids = Message.getMessageIDs();
        assertEquals(4, ids.size(),
                "IDs array should contain IDs for sent and stored messages");
    }

    // Test 11: Display senders and recipients
    @Test
    public void testDisplaySendersAndRecipients() {
        String result = Message.displaySendersAndRecipients();
        assertTrue(result.contains("+27834557896"));
        assertTrue(result.contains("+27838884567"));
    }
}
