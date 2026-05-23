package chatapp;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // REGISTRATION
        System.out.println("===========================================");
        System.out.println("   Welcome to QuickChat");
        System.out.println("===========================================");
        System.out.println("\n--- REGISTRATION ---");

        System.out.print("Enter first name: ");
        String firstName = scanner.nextLine();
        System.out.print("Enter last name: ");
        String lastName = scanner.nextLine();
        System.out.print("Enter username (must contain '_' and be max 5 chars): ");
        String username = scanner.nextLine();
        System.out.print("Enter password (min 8 chars, 1 capital, 1 number, 1 special char): ");
        String password = scanner.nextLine();
        System.out.print("Enter cell phone number (e.g. +27838968976): ");
        String cellPhone = scanner.nextLine();

        Login registration = new Login(username, password, cellPhone, firstName, lastName);
        String regResult = registration.registerUser();
        System.out.println("\n" + regResult);

        if (!regResult.contains("Registration successful")) {
            System.out.println("Please restart and try again.");
            scanner.close();
            return;
        }

        // LOGIN
        System.out.println("\n--- LOGIN ---");
        System.out.print("Enter username: ");
        String loginUser = scanner.nextLine();
        System.out.print("Enter password: ");
        String loginPass = scanner.nextLine();

        Login loginAttempt = new Login(loginUser, loginPass, cellPhone, firstName, lastName);
        System.out.println("\n" + loginAttempt.returnLoginStatus());

        if (!loginAttempt.loginUser()) {
            System.out.println("Login failed. Exiting.");
            scanner.close();
            return;
        }

        System.out.println("\nWelcome to QuickChat.");

        // Load stored messages from previous sessions
        String loadResult = Message.loadStoredMessagesFromJSON();
        System.out.println(loadResult);

        System.out.print("\nHow many messages would you like to send? ");
        int maxMessages;
        try {
            maxMessages = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid number. Exiting.");
            scanner.close();
            return;
        }

        int messagesSentThisSession = 0;

        // MAIN MENU LOOP
        boolean running = true;
        while (running) {
            System.out.println("\n--- MENU ---");
            System.out.println("1) Send Messages");
            System.out.println("2) Show recently sent messages");
            System.out.println("3) Stored Messages");
            System.out.println("4) Quit");
            System.out.print("Select an option: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    handleSendMessage(scanner, messagesSentThisSession, maxMessages, firstName + " " + lastName);
                    // refresh count
                    messagesSentThisSession = Message.returnTotalMessages();
                    break;
                case "2":
                    System.out.println("Coming Soon.");
                    break;
                case "3":
                    handleStoredMessagesMenu(scanner);
                    break;
                case "4":
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option. Please select 1, 2, 3, or 4.");
            }
        }

        System.out.println("\n" + Message.printMessages());
        System.out.println("Total messages sent: " + Message.returnTotalMessages());
        System.out.println("\nGoodbye!");
        scanner.close();
    }

    // Send Message handler
    private static void handleSendMessage(Scanner scanner, int sentCount, int maxMessages, String senderName) {
        if (sentCount >= maxMessages) {
            System.out.println("You have reached your message limit of " + maxMessages + ".");
            return;
        }

        System.out.print("Enter recipient cell number (e.g. +27718693002): ");
        String recipient = scanner.nextLine().trim();
        System.out.print("Enter your message: ");
        String text = scanner.nextLine();

        Message msg = new Message(recipient, text, senderName);

        String recipientCheck = msg.checkRecipientCell();
        System.out.println(recipientCheck);
        if (!recipientCheck.contains("successfully")) {
            System.out.println("Message cancelled due to invalid recipient.");
            return;
        }

        String lengthCheck = msg.checkMessageLength();
        System.out.println(lengthCheck);
        if (!lengthCheck.equals("Message ready to send.")) {
            System.out.println("Please re-enter your message.");
            return;
        }

        System.out.println("\nMessage ID generated: " + msg.getMessageID());
        System.out.println("Message Hash:         " + msg.getMessageHash());

        System.out.println("\nWhat would you like to do?");
        System.out.println("1) Send Message");
        System.out.println("2) Disregard Message");
        System.out.println("3) Store Message to send later");
        System.out.print("Select: ");

        int actionChoice;
        try {
            actionChoice = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid selection.");
            return;
        }

        System.out.println(msg.sentMessage(actionChoice));

        if (actionChoice == 1) {
            System.out.println("\n--- Message Details ---");
            System.out.println("Message ID:   " + msg.getMessageID());
            System.out.println("Message Hash: " + msg.getMessageHash());
            System.out.println("Recipient:    " + msg.getRecipientCell());
            System.out.println("Message:      " + msg.getMessageText());
        }
    }

    // Stored Messages submenu
    private static void handleStoredMessagesMenu(Scanner scanner) {
        boolean inSubmenu = true;
        while (inSubmenu) {
            System.out.println("\n--- STORED MESSAGES MENU ---");
            System.out.println("a) Display sender and recipient of all messages");
            System.out.println("b) Display the longest message");
            System.out.println("c) Search for a message by ID");
            System.out.println("d) Search for messages by recipient");
            System.out.println("e) Delete a message by hash");
            System.out.println("f) Display full report");
            System.out.println("x) Back to main menu");
            System.out.print("Select an option: ");

            String choice = scanner.nextLine().trim().toLowerCase();

            switch (choice) {
                case "a":
                    System.out.println("\n" + Message.displaySendersAndRecipients());
                    break;
                case "b":
                    System.out.println("\nLongest message: " + Message.displayLongestMessage());
                    break;
                case "c":
                    System.out.print("Enter message ID to search: ");
                    String id = scanner.nextLine().trim();
                    System.out.println("\n" + Message.searchByMessageID(id));
                    break;
                case "d":
                    System.out.print("Enter recipient cell to search: ");
                    String recipient = scanner.nextLine().trim();
                    System.out.println("\n" + Message.searchByRecipient(recipient));
                    break;
                case "e":
                    System.out.print("Enter message hash to delete: ");
                    String hash = scanner.nextLine().trim();
                    System.out.println("\n" + Message.deleteByHash(hash));
                    break;
                case "f":
                    System.out.println("\n" + Message.displayReport());
                    break;
                case "x":
                    inSubmenu = false;
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }
}
