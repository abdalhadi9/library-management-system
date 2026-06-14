import java.util.ArrayList;

public class Library {
    private ArrayList<Book> books;
    private ArrayList<Member> members;

    public Library() {
        books   = new ArrayList<>();
        members = new ArrayList<>();
    }

    public void addBook(Book book) {
        if (book == null)
            return;
        if (findBook(book.getId()) != null) {
            System.out.println("A book with ID " + book.getId() + " already exists.");
            return;
        }
        books.add(book);
        System.out.println("Book \"" + book.getTitle() + "\" added successfully.");
    }

    public void addMember(Member member) {
        if (member == null)
            return;
        if (findMember(member.getMemberId()) != null) {
            System.out.println("A member with ID " + member.getMemberId() + " already exists.");
            return;
        }
        members.add(member);
        System.out.println("Member \"" + member.getName() + "\" added successfully.");
    }

    public Book findBook(int id) {
        for (Book b : books) {
            if (b.getId() == id) return b;
        }
        return null;
    }

    public Member findMember(int memberId) {
        for (Member m : members) {
            if (m.getMemberId() == memberId) return m;
        }
        return null;
    }

    public void borrowBook(int memberId, int bookId) {
        Member member = findMember(memberId);
        Book book     = findBook(bookId);

        if (member == null) {
            System.out.println("Member not found.");
            return;
        }
        if (book == null) {
            System.out.println("Book not found.");
            return; }

        member.borrowBook(book);
    }

    public void returnBook(int memberId, int bookId) {
        Member member = findMember(memberId);
        Book book     = findBook(bookId);

        if (member == null) {
            System.out.println("Member not found.");
            return;
        }
        if (book == null){
            System.out.println("Book not found.");
            return;
        }

        member.returnBook(book);
    }

    public ArrayList<Book> getBooks() {
        return new ArrayList<>(books);
    }

    public ArrayList<Member> getMembers() {
        return new ArrayList<>(members);
    }

}