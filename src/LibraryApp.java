import java.util.Scanner;

public class LibraryApp {
    private final Library lib = new Library();
    private final Scanner input = new Scanner(System.in);

    public void start() {
        while (true) {
            printMenu();
            int choice = readInt();
            switch (choice) {
                case 1 -> addBook();
                case 2 -> addMember();
                case 3 -> borrowBook();
                case 4 -> returnBook();
                case 5 -> showAllBooks();
                case 6 -> showMemberBooks();
                case 7 -> { System.out.println("Goodbye!"); input.close(); return; }
                default -> System.out.println("Invalid choice. Please enter 1-7.");
            }
            System.out.println();
        }
    }

    private void printMenu() {
        System.out.println("========== Library Menu ==========");
        System.out.println("1 - Add Book");
        System.out.println("2 - Add Member");
        System.out.println("3 - Borrow Book");
        System.out.println("4 - Return Book");
        System.out.println("5 - Show All Books");
        System.out.println("6 - Show Books of Specific Member");
        System.out.println("7 - Exit");
        System.out.print("Your choice: ");
    }

    private void addBook() {
        System.out.print("Enter book title: ");
        String title = input.nextLine().trim();
        System.out.print("Enter author: ");
        String author = input.nextLine().trim();
        System.out.print("Enter book ID: ");
        int id = readInt();
        try {
            lib.addBook(new Book(title, author, id, true));
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void addMember() {
        System.out.print("Enter member name: ");
        String name = input.nextLine().trim();
        System.out.print("Enter member ID: ");
        int id = readInt();
        System.out.println("Member type: 1-Regular  2-Student  3-Premium");
        System.out.print("Your choice: ");
        int type = readInt();
        try {
            Member m = switch (type) {
                case 2 -> new StudentMember(name, id);
                case 3 -> new PremiumMember(name, id);
                default -> new Member(name, id);
            };
            lib.addMember(m);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void borrowBook() {
        System.out.print("Enter member ID: ");
        int memberId = readInt();
        System.out.print("Enter book ID: ");
        int bookId = readInt();
        lib.borrowBook(memberId, bookId);
    }

    private void returnBook() {
        System.out.print("Enter member ID: ");
        int memberId = readInt();
        System.out.print("Enter book ID: ");
        int bookId = readInt();
        lib.returnBook(memberId, bookId);
    }

    private void showAllBooks() {
        var books = lib.getBooks();
        if (books.isEmpty()) { System.out.println("No books in library.");
            return; }
        System.out.println("---------- All Books ----------");
        for (Book b : books) {
            System.out.printf("ID: %-4d | Title: %-25s | Author: %-20s | %s%n",
                    b.getId(), b.getTitle(), b.getAuthor(),
                    b.isAvailable() ? " Available" : " Borrowed");
        }
    }

    private void showMemberBooks() {
        System.out.print("Enter member ID: ");
        int memberId = readInt();
        Member m = lib.findMember(memberId);
        if (m == null) {
            System.out.println("Member not found.");
            return; }

        System.out.println("Books borrowed by " + m.getName() +
                " (" + m.getBooksBorrowed().size() + "/" + m.getMaxBooks() + "):");
        System.out.println("--------------------------------");
        if (m.getBooksBorrowed().isEmpty()) {
            System.out.println("No books borrowed.");
        } else {
            for (Book b : m.getBooksBorrowed()) {
                System.out.printf("ID: %-4d | Title: %-25s | Author: %s%n",
                        b.getId(), b.getTitle(), b.getAuthor());
            }
        }
    }

    private int readInt() {
        while (true) {
            try {
                int val = Integer.parseInt(input.nextLine().trim());
                return val;
            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid number: ");
            }
        }
    }

    private void loadSampleData() {
        lib.addBook(new Book("Clean Code", "Robert Martin", 1, true));
        lib.addBook(new Book("The Pragmatic Programmer", "Andy Hunt", 2, true));
        lib.addBook(new Book("Effective Java", "Joshua Bloch", 3, true));

        lib.addMember(new StudentMember("Ahmad", 101));
        lib.addMember(new PremiumMember("Sara", 102));
        lib.addMember(new Member("Khalid", 103));
    }

    public static void main(String[] args) {
        LibraryApp app = new LibraryApp();
        app.loadSampleData();
        app.start();
    }
}