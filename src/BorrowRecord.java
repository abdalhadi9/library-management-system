import java.time.LocalDate;

public class BorrowRecord {
    private Book book;
    private LocalDate borrowDate;

    public BorrowRecord(Book book) {
        this.book = book;
        this.borrowDate = LocalDate.now();
    }
    public BorrowRecord(Book book, java.time.LocalDate date) {
        this.book = book;
        this.borrowDate = date;
    }
    public Book getBook() {
        return book; }
    public LocalDate getBorrowDate(){
        return borrowDate; }

    public String getTitle(){
        return book.getTitle(); }

    public String getAuthor() {
        return book.getAuthor(); }

    public int getId(){
        return book.getId(); }

    public String getDate(){
        return borrowDate.toString(); }
}