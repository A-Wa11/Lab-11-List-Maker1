import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

class FileListMaker {

    private static ArrayList<String> list = new ArrayList<>();
    private static Scanner in = new Scanner(System.in);

    private static boolean needsToBeSaved = false;
    private static String currentFileName = ""; // empty = no file yet

    public static void main(String[] args) {

        boolean done = false;

        while (!done) {

            displayList();
            String choice = getMenuChoice();

            try {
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
                    case "M":
                        moveItem();
                        break;
                    case "C":
                        clearList();
                        break;
                    case "V":
                        viewList();
                        break;
                    case "O":
                        openFile();
                        break;
                    case "S":
                        saveFile();
                        break;
                    case "Q":
                        if (handleQuit()) {
                            done = true;
                        }
                        break;
                }
            }
            catch (IOException e) {
                System.out.println("FILE ERROR: " + e.getMessage());
            }

        }

        System.out.println("Goodbye!");
    }

    private static void addItem() {
        System.out.print("Enter item to add: ");
        list.add(in.nextLine());
        needsToBeSaved = true;
    }

    private static void deleteItem() {
        if (list.isEmpty()) {
            System.out.println("List is empty.");
            return;
        }
        viewNumbered();
        int index = getInt("Delete which item #: ", 1, list.size());
        list.remove(index - 1);
        needsToBeSaved = true;
    }

    private static void insertItem() {
        System.out.print("Enter item to insert: ");
        String item = in.nextLine();
        int index = getInt("Insert at position (1 to " + (list.size() + 1) + "): ",
                1, list.size() + 1);
        list.add(index - 1, item);
        needsToBeSaved = true;
    }

    private static void moveItem() {
        if (list.size() < 2) {
            System.out.println("You need at least two items to move anything.");
            return;
        }
        viewNumbered();
        int from = getInt("Move which item #: ", 1, list.size());
        int to = getInt("Move it to position #: ", 1, list.size());

        String item = list.remove(from - 1);
        list.add(to - 1, item);
        needsToBeSaved = true;
        System.out.println("Item moved.");
    }

    private static void clearList() {
        list.clear();
        needsToBeSaved = true;
        System.out.println("List cleared.");
    }

    private static void viewList() {
        if (list.isEmpty()) {
            System.out.println("List is empty.\n");
            return;
        }
        System.out.println("\n--- LIST CONTENTS ---");
        for (String s : list) {
            System.out.println(s);
        }
        System.out.println("---------------------\n");
    }

    private static void openFile() throws IOException {

        if (needsToBeSaved && !list.isEmpty()) {
            System.out.print("You have unsaved changes. Save first? (Y/N): ");
            if (in.nextLine().equalsIgnoreCase("Y")) {
                saveFile();
            }
        }

        System.out.print("Enter filename to open (no extension): ");
        String base = in.nextLine();
        String filename = base + ".txt";

        Path filePath = Path.of(filename);

        if (!Files.exists(filePath)) {
            System.out.println("File not found.");
            return;
        }

        List<String> fileLines = Files.readAllLines(filePath);
        list.clear();
        list.addAll(fileLines);

        currentFileName = filename;
        needsToBeSaved = false;

        System.out.println("File loaded successfully.");
    }

    private static void saveFile() throws IOException {
        if (currentFileName.equals("")) {
            System.out.print("Enter a filename to save as (no extension): ");
            String base = in.nextLine();
            currentFileName = base + ".txt";
        }

        Path filePath = Path.of(currentFileName);
        Files.write(filePath, list);

        needsToBeSaved = false;
        System.out.println("List saved as " + currentFileName);
    }

    private static boolean handleQuit() throws IOException {
        if (needsToBeSaved && !list.isEmpty()) {
            System.out.print("You have unsaved changes. Save before quitting? (Y/N): ");
            if (in.nextLine().equalsIgnoreCase("Y")) {
                saveFile();
            }
        }
        return true;
    }


    private static String getMenuChoice() {
        String valid = "ADIMC VOSQadimc vosq"; // includes space after C to visually separate
        String choice = "";
        while (true) {
            System.out.print("Choose [A]dd [D]elete [I]nsert [M]ove [C]lear [V]iew [O]pen [S]ave [Q]uit: ");
            choice = in.nextLine().trim();
            if (choice.length() == 1 && valid.contains(choice)) {
                return choice;
            }
            System.out.println("Invalid command.");
        }
    }

    private static int getInt(String prompt, int min, int max) {
        int num;
        while (true) {
            System.out.print(prompt);
            if (in.hasNextInt()) {
                num = in.nextInt();
                in.nextLine();
                if (num >= min && num <= max) return num;
            } else {
                in.nextLine();
            }
            System.out.println("Enter a number from " + min + " to " + max);
        }
    }

    private static void viewNumbered() {
        for (int i = 0; i < list.size(); i++) {
            System.out.printf("%3d) %s\n", i + 1, list.get(i));
        }
    }

    private static void displayList() {
        System.out.println("\n===== FILE LIST MAKER =====");
        if (currentFileName.equals("")) {
            System.out.println("Current File: (New List)");
        } else {
            System.out.println("Current File: " + currentFileName);
        }
        if (needsToBeSaved) System.out.println("⚠ UNSAVED CHANGES");
        System.out.println("===========================\n");
    }
}