import java.util.ArrayList;

public class Member {
    private String name;
    private int memberId;
    private ArrayList<Book> booksBorrowed;
    private ArrayList<BorrowRecord> borrowRecords = new ArrayList<>();

    public Member(String name, int memberId) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name cannot be empty");
        if (memberId <= 0) throw new IllegalArgumentException("Member ID must be positive");
        this.name = name;
        this.memberId = memberId;
        this.booksBorrowed = new ArrayList<>();
    }
    public ArrayList<BorrowRecord> getBorrowRecords() {
        return borrowRecords;
    }
    public String getName(){
        return name;
    }
    public int getMemberId(){
        return memberId;
    }
    public ArrayList<Book> getBooksBorrowed() {
        return new ArrayList<>(booksBorrowed);
    }

    public void borrowBook(Book book) {
        if (book.isAvailable() && booksBorrowed.size() < getMaxBooks()) {
            book.borrowBook();
            booksBorrowed.add(book);
            borrowRecords.add(new BorrowRecord(book));
            System.out.println("\"" + book.getTitle() + "\" borrowed successfully by " + name);
        } else if (!book.isAvailable()) {
            System.out.println("Book is not available.");
        } else {
            System.out.println(getLimitMessage());
        }
    }

    public void returnBook(Book book) {
        if (booksBorrowed.contains(book)) {
            book.returnBook();
            booksBorrowed.remove(book);
            System.out.println("\"" + book.getTitle() + "\" returned successfully by " + name);
        } else {
            System.out.println("This member didn't borrow this book.");
        }
    }

    public int getMaxBooks(){
        return 3;
    }
    public String getLimitMessage(){
        return "You reached the maximum borrow limit (3 books).";
    }
    ArrayList<Book> getBooksBorrowedInternal() {
        return booksBorrowed;
    }
    @Override
    public String toString() {
        return "Member{name='" + name + "', id=" + memberId + ", borrowed=" + booksBorrowed.size() + "/" + getMaxBooks() + "}";
    }
}