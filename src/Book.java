public class Book {
    private String title;
    private String author;
    private final int id;
    private boolean isAvailable;

    public Book(String title, String author, int id, boolean isAvailable) {
        if (title == null || title.isBlank())  throw new IllegalArgumentException("Title cannot be empty");
        if (author == null || author.isBlank()) throw new IllegalArgumentException("Author cannot be empty");
        if (id <= 0) throw new IllegalArgumentException("ID must be positive");
        this.title = title;
        this.author = author;
        this.id = id;
        this.isAvailable = isAvailable;
    }

    public String getTitle() {
        return title;
    }
    public String getAuthor(){
        return author;
    }
    public int getId() {
        return id;
    }
    public boolean isAvailable(){
        return isAvailable;
    }

    public void setTitle(String title) {
        if (title == null || title.isBlank()) throw new IllegalArgumentException("Title cannot be empty");
        this.title = title;
    }

    public void setAuthor(String author) {
        if (author == null || author.isBlank()) throw new IllegalArgumentException("Author cannot be empty");
        this.author = author;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }

    public boolean borrowBook() {
        if (isAvailable) {
            isAvailable = false;
            return true;
        }
        return false;
    }

    public void returnBook() {
        isAvailable = true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Book))
            return false;
        return id == ((Book) o).id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
    public boolean getAvailable() {
        return isAvailable;
    }
    @Override
    public String toString() {
        return "Book{" +
                "title='" + title + '\'' +
                ", author='" + author + '\'' +
                ", id=" + id +
                ", isAvailable=" + isAvailable +
                '}';
    }
}