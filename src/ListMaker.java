import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;

public class ListMaker {
    private static ArrayList<String> list = new ArrayList<>();
    private static boolean needsToBeSaved = false;
    private static Scanner in = new Scanner(System.in);
    private static String currentFile = null; // Track the file we're working with

    public static void main(String[] args) {
        boolean quit = false;
        do {
            displayMenu();
            String choice = SafeInput.getRegExString(in, "Enter a choice", "[AaDdIiPpQqMmOoSsCcVv]"); // Updated regex for menu options
            switch (choice.toUpperCase()) {
                case "A":
                    addItem();
                    break;
                case "D":
                    deleteItem();
                    break;
                case "I":
                    insertItem();
                    break;
                case "P":
                    viewList(); // Changed from printList to viewList for V option
                    break;
                case "M":
                    moveItem();
                    break;
                case "O":
                    openList();
                    break;
                case "S":
                    saveList();
                    break;
                case "C":
                    clearList();
                    break;
                case "V":
                    viewList(); // View list option
                    break;
                case "Q":
                    quit = quitProgram();
                    break;
            }
        } while (!quit);
    }

    private static void displayMenu() {
        System.out.println("\nMenu:");
        System.out.println("A - Add an item to the list");
        System.out.println("D - Delete an item from the list");
        System.out.println("I - Insert an item into the list");
        System.out.println("M - Move an item within the list");
        System.out.println("O - Open a list from disk");
        System.out.println("S - Save the current list to disk");
        System.out.println("C - Clear the list");
        System.out.println("V - View the list");
        System.out.println("Q - Quit");
    }

    private static void addItem() {
        String item = SafeInput.getNonZeroLengthString(in, "Enter an item to add");
        list.add(item);
        needsToBeSaved = true;
    }

    private static void deleteItem() {
        int itemNumber = SafeInput.getRangedInt(in, "Enter the item number to delete", 1, list.size());
        list.remove(itemNumber - 1);
        needsToBeSaved = true;
    }

    private static void insertItem() {
        int itemNumber = SafeInput.getRangedInt(in, "Enter the position to insert the item", 1, list.size() + 1);
        String item = SafeInput.getNonZeroLengthString(in, "Enter an item to insert");
        list.add(itemNumber - 1, item);
        needsToBeSaved = true;
    }

    private static void moveItem() {
        int fromIndex = SafeInput.getRangedInt(in, "Enter the item number to move", 1, list.size()) - 1;
        int toIndex = SafeInput.getRangedInt(in, "Enter the new position for the item", 1, list.size());
        String item = list.remove(fromIndex);
        list.add(toIndex - 1, item);
        needsToBeSaved = true;
    }

    private static void viewList() {
        if (list.isEmpty()) {
            System.out.println("The list is empty.");
        } else {
            for (int i = 0; i < list.size(); i++) {
                System.out.println((i + 1) + ": " + list.get(i));
            }
        }
    }

    private static void openList() {
        if (needsToBeSaved) {
            boolean saveFirst = SafeInput.getYNConfirm(in, "You have unsaved changes. Do you want to save before opening a new list?");
            if (saveFirst) {
                saveList();
            }
        }

        String filename = SafeInput.getNonZeroLengthString(in, "Enter the file name to open (with .txt extension)");
        File file = new File(filename);
        if (file.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                list.clear();
                String line;
                while ((line = reader.readLine()) != null) {
                    list.add(line);
                }
                currentFile = filename;
                needsToBeSaved = false;
                System.out.println("List loaded from " + filename);
            } catch (IOException e) {
                System.out.println("Error opening file: " + e.getMessage());
            }
        } else {
            System.out.println("File not found!");
        }
    }

    private static void saveList() {
        if (currentFile == null) {
            currentFile = SafeInput.getNonZeroLengthString(in, "Enter a filename to save the list (with .txt extension)");
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(currentFile))) {
            for (String item : list) {
                writer.write(item);
                writer.newLine();
            }
            needsToBeSaved = false;
            System.out.println("List saved to " + currentFile);
        } catch (IOException e) {
            System.out.println("Error saving file: " + e.getMessage());
        }
    }

    private static void clearList() {
        list.clear();
        needsToBeSaved = true;
    }

    private static boolean quitProgram() {
        if (needsToBeSaved) {
            boolean saveFirst = SafeInput.getYNConfirm(in, "You have unsaved changes. Do you want to save before quitting?");
            if (saveFirst) {
                saveList();
            }
        }
        return true;
    }
}