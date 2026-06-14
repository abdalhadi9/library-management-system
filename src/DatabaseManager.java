import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class DatabaseManager {

    private static final String URL = "jdbc:sqlite:library.db";

    private static Connection connect() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver not found");
        }

        return DriverManager.getConnection(URL);
    }

    public static void createTables() {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.out.println("SQLite driver not found: " + e.getMessage());
            return;
        }
        String books = """
                CREATE TABLE IF NOT EXISTS books (
                    id INTEGER PRIMARY KEY,
                    title TEXT NOT NULL,
                    author TEXT NOT NULL,
                    isAvailable INTEGER NOT NULL DEFAULT 1
                );""";

        String members = """
                CREATE TABLE IF NOT EXISTS members (
                    id INTEGER PRIMARY KEY,
                    name TEXT NOT NULL,
                    type TEXT NOT NULL
                );""";

        String records = """
                CREATE TABLE IF NOT EXISTS borrow_records (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    memberId INTEGER NOT NULL,
                    bookId INTEGER NOT NULL,
                    borrowDate TEXT NOT NULL,
                    FOREIGN KEY (memberId) REFERENCES members(id),
                    FOREIGN KEY (bookId) REFERENCES books(id)
                );""";

        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
            stmt.execute(books);
            stmt.execute(members);
            stmt.execute(records);
            System.out.println("Tables created.");
        } catch (SQLException e) {
            System.out.println("Error creating tables: " + e.getMessage());
        }

    }

    public static void saveBooks(ArrayList<Book> books) {
        String sql = "INSERT OR REPLACE INTO books (id, title, author, isAvailable) VALUES (?, ?, ?, ?)";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Book b : books) {
                ps.setInt(1, b.getId());
                ps.setString(2, b.getTitle());
                ps.setString(3, b.getAuthor());
                ps.setInt(4, b.isAvailable() ? 1 : 0);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            System.out.println("Error saving books: " + e.getMessage());
        }
    }

    public static ArrayList<Book> loadBooks() {
        ArrayList<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM books";
        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                books.add(new Book(
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getInt("id"),
                        rs.getInt("isAvailable") == 1
                ));
            }
        } catch (SQLException e) {
            System.out.println("Error loading books: " + e.getMessage());
        }
        return books;
    }

    public static void saveMembers(ArrayList<Member> members) {
        String sql = "INSERT OR REPLACE INTO members (id, name, type) VALUES (?, ?, ?)";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Member m : members) {
                ps.setInt(1, m.getMemberId());
                ps.setString(2, m.getName());
                String type = m instanceof PremiumMember ? "Premium" :
                        m instanceof StudentMember ? "Student" : "Regular";
                ps.setString(3, type);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            System.out.println("Error saving members: " + e.getMessage());
        }
    }

    public static ArrayList<Member> loadMembers(ArrayList<Book> books) {
        ArrayList<Member> members = new ArrayList<>();
        String sql = "SELECT * FROM members";
        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String name = rs.getString("name");
                int    id   = rs.getInt("id");
                String type = rs.getString("type");
                Member m = switch (type) {
                    case "Premium" -> new PremiumMember(name, id);
                    case "Student" -> new StudentMember(name, id);
                    default        -> new Member(name, id);
                };
                members.add(m);
            }
        } catch (SQLException e) {
            System.out.println("Error loading members: " + e.getMessage());
        }

        loadBorrowRecords(members, books);
        return members;
    }

    public static void saveBorrowRecords(ArrayList<Member> members) {
        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM borrow_records");
        } catch (SQLException e) {
            System.out.println("Error clearing records: " + e.getMessage());
        }

        String sql = "INSERT INTO borrow_records (memberId, bookId, borrowDate) VALUES (?, ?, ?)";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Member m : members) {
                for (BorrowRecord r : m.getBorrowRecords()) {
                    ps.setInt(1, m.getMemberId());
                    ps.setInt(2, r.getId());
                    ps.setString(3, r.getDate());
                    ps.executeUpdate();
                }
            }
        } catch (SQLException e) {
            System.out.println("Error saving borrow records: " + e.getMessage());
        }
    }

    private static void loadBorrowRecords(ArrayList<Member> members, ArrayList<Book> books) {
        String sql = "SELECT * FROM borrow_records";
        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                int memberId = rs.getInt("memberId");
                int bookId   = rs.getInt("bookId");
                String date  = rs.getString("borrowDate");

                Member member = members.stream()
                        .filter(m -> m.getMemberId() == memberId)
                        .findFirst().orElse(null);
                Book book = books.stream()
                        .filter(b -> b.getId() == bookId)
                        .findFirst().orElse(null);

                if (member != null && book != null) {
                    member.getBorrowRecords().add(
                            new BorrowRecord(book, LocalDate.parse(date))
                    );
                    member.getBooksBorrowedInternal().add(book);
                    book.setAvailable(false);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error loading borrow records: " + e.getMessage());
        }
    }
}