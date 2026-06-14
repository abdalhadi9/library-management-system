import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.util.ArrayList;

public class LibraryUI extends Application {

    private Library lib = new Library();
    private ObservableList<Book> bookList = FXCollections.observableArrayList();
    private TableView<Book> bookTable = new TableView<>();
    private ObservableList<Member> memberList = FXCollections.observableArrayList();
    @Override
    public void start(Stage stage) {
        DatabaseManager.createTables();
        ArrayList<Book> savedBooks = DatabaseManager.loadBooks();
        ArrayList<Member> savedMembers = DatabaseManager.loadMembers(savedBooks);

        if (savedBooks.isEmpty()) {
            lib.addBook(new Book("Clean Code", "Robert Martin", 1, true));
            lib.addBook(new Book("The Pragmatic Programmer", "Andy Hunt", 2, true));
            lib.addBook(new Book("Effective Java", "Joshua Bloch", 3, true));
            lib.addMember(new StudentMember("Ahmad", 101));
            lib.addMember(new PremiumMember("Sara", 102));
            lib.addMember(new Member("Khalid", 103));
            memberList.setAll(lib.getMembers());
        } else {
            for (Book b : savedBooks)
                lib.addBook(b);
            for (Member m : savedMembers)
                lib.addMember(m);
            memberList.setAll(lib.getMembers());
        }
        refreshBooks();
        Label title = new Label("📚 Library Management System");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        title.setPadding(new Insets(10, 0, 10, 0));

        TextField searchField = new TextField();
        searchField.setPromptText("🔍 Search by title or author...");
        searchField.setPrefHeight(36);
        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            String keyword = newVal.toLowerCase().trim();
            if (keyword.isEmpty()) {
                bookTable.setItems(bookList);
            } else {
                ObservableList<Book> filtered = FXCollections.observableArrayList();
                for (Book b : bookList) {
                    if (b.getTitle().toLowerCase().contains(keyword) ||
                            b.getAuthor().toLowerCase().contains(keyword)) {
                        filtered.add(b);
                    }
                }
                bookTable.setItems(filtered);
            }
        });
        TableColumn<Book, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(60);

        TableColumn<Book, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        titleCol.setPrefWidth(200);

        TableColumn<Book, String> authorCol = new TableColumn<>("Author");
        authorCol.setCellValueFactory(new PropertyValueFactory<>("author"));
        authorCol.setPrefWidth(160);

        TableColumn<Book, String> statusCol = new TableColumn<>("Status");
        statusCol.setPrefWidth(100);
        statusCol.setCellValueFactory(cellData -> {
            boolean available = cellData.getValue().isAvailable();
            return new javafx.beans.property.SimpleStringProperty(
                    available ? "✅ Available" : "❌ Borrowed"
            );
        });

        bookTable.getColumns().addAll(idCol, titleCol, authorCol, statusCol);
        bookTable.setItems(bookList);
        bookTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        refreshBooks();

        Button addBookBtn    = new Button("➕ Add Book");
        Button addMemberBtn  = new Button("👤 Add Member");
        Button borrowBtn     = new Button("📖 Borrow Book");
        Button returnBtn     = new Button("↩ Return Book");

        for (Button btn : new Button[]{addBookBtn, addMemberBtn, borrowBtn, returnBtn}) {
            btn.setPrefWidth(140);
            btn.setPrefHeight(36);
            btn.setStyle("-fx-font-size: 13px; -fx-cursor: hand;");
        }

        addBookBtn.setOnAction(e -> showAddBookDialog());
        addMemberBtn.setOnAction(e -> showAddMemberDialog());
        borrowBtn.setOnAction(e -> showBorrowDialog());
        returnBtn.setOnAction(e -> showReturnDialog());

        HBox buttons = new HBox(10, addBookBtn, addMemberBtn, borrowBtn, returnBtn);
        buttons.setAlignment(Pos.CENTER_LEFT);
        buttons.setPadding(new Insets(10, 0, 0, 0));

        TableView<Member> memberTable = new TableView<>();
        memberList.setAll(lib.getMembers());
        memberTable.setItems(memberList);
        TableColumn<Member, Integer> mIdCol = new TableColumn<>("ID");
        mIdCol.setCellValueFactory(new PropertyValueFactory<>("memberId"));
        mIdCol.setPrefWidth(80);

        TableColumn<Member, String> mNameCol = new TableColumn<>("Name");
        mNameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        mNameCol.setPrefWidth(160);

        TableColumn<Member, String> mTypeCol = new TableColumn<>("Type");
        mTypeCol.setPrefWidth(100);
        mTypeCol.setCellValueFactory(cellData -> {
            Member m = cellData.getValue();
            String type = m instanceof PremiumMember ? "⭐ Premium" :
                    m instanceof StudentMember ? "🎓 Student" : "👤 Regular";
            return new javafx.beans.property.SimpleStringProperty(type);
        });

        TableColumn<Member, String> mBooksCol = new TableColumn<>("Borrowed");
        mBooksCol.setPrefWidth(100);
        mBooksCol.setCellValueFactory(cellData -> {
            Member m = cellData.getValue();
            String val = m.getBooksBorrowed().size() + "/" + m.getMaxBooks();
            return new javafx.beans.property.SimpleStringProperty(val);
        });

        TableColumn<Member, String> mDateCol = new TableColumn<>("Last Borrow");
        mDateCol.setPrefWidth(120);
        mDateCol.setCellValueFactory(cellData -> {
            Member m = cellData.getValue();
            ArrayList<BorrowRecord> records = m.getBorrowRecords();
            String date = records.isEmpty() ? "—" : records.get(records.size() - 1).getDate();
            return new javafx.beans.property.SimpleStringProperty(date);
        });

        memberTable.getColumns().addAll(mIdCol, mNameCol, mTypeCol, mBooksCol, mDateCol);
        memberTable.setItems(memberList);
        memberTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        VBox membersPane = new VBox(10, memberTable);
        membersPane.setPadding(new Insets(10, 0, 0, 0));
        VBox.setVgrow(memberTable, Priority.ALWAYS);

        Tab booksTab = new Tab("📚 Books");
        booksTab.setClosable(false);
        VBox booksPane = new VBox(10, searchField, bookTable, buttons);
        VBox.setVgrow(bookTable, Priority.ALWAYS);
        booksTab.setContent(booksPane);

        Tab membersTab = new Tab("👥 Members");
        membersTab.setClosable(false);
        membersTab.setContent(membersPane);

        TabPane tabPane = new TabPane(booksTab, membersTab);

        VBox root = new VBox(10, title, tabPane);
        root.setPadding(new Insets(20));
        VBox.setVgrow(tabPane, Priority.ALWAYS);
        root.setPadding(new Insets(20));
        VBox.setVgrow(bookTable, Priority.ALWAYS);

        Scene scene = new Scene(root, 620, 480);
        stage.setTitle("Library App");
        stage.setScene(scene);
        stage.show();
    }

    private void refreshBooks() {
        bookList.setAll(lib.getBooks());
    }

    private void showAddBookDialog() {
        Stage dialog = new Stage();
        dialog.setTitle("Add Book");

        TextField titleField  = new TextField(); titleField.setPromptText("Title");
        TextField authorField = new TextField(); authorField.setPromptText("Author");
        TextField idField     = new TextField(); idField.setPromptText("ID (number)");

        Button save = new Button("Save");
        save.setStyle("-fx-font-size: 13px;");
        save.setOnAction(e -> {
            try {
                String t  = titleField.getText().trim();
                String a  = authorField.getText().trim();
                int    id = Integer.parseInt(idField.getText().trim());
                lib.addBook(new Book(t, a, id, true));
                refreshBooks();
                dialog.close();
            } catch (Exception ex) {
                showAlert("Error", "Please fill all fields correctly.");
            }
        });

        VBox layout = new VBox(10, new Label("Title:"), titleField,
                new Label("Author:"), authorField,
                new Label("ID:"), idField, save);
        layout.setPadding(new Insets(20));
        dialog.setScene(new Scene(layout, 280, 260));
        dialog.show();
    }

    private void showAddMemberDialog() {
        Stage dialog = new Stage();
        dialog.setTitle("Add Member");

        TextField nameField = new TextField();
        nameField.setPromptText("Name");
        TextField idField   = new TextField();
        idField.setPromptText("ID (number)");
        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().addAll("Regular", "Student", "Premium");
        typeBox.setValue("Regular");

        Button save = new Button("Save");
        save.setStyle("-fx-font-size: 13px;");
        save.setOnAction(e -> {
            try {
                String name = nameField.getText().trim();
                int    id   = Integer.parseInt(idField.getText().trim());
                Member m = switch (typeBox.getValue()) {
                    case "Student" -> new StudentMember(name, id);
                    case "Premium" -> new PremiumMember(name, id);
                    default        -> new Member(name, id);
                };
                lib.addMember(m);
                memberList.setAll(lib.getMembers());
                showAlert("Success", "Member added: " + name);
                dialog.close();
            } catch (Exception ex) {
                showAlert("Error", "Please fill all fields correctly.");
            }
        });

        VBox layout = new VBox(10, new Label("Name:"), nameField,
                new Label("ID:"), idField,
                new Label("Type:"), typeBox, save);
        layout.setPadding(new Insets(20));
        dialog.setScene(new Scene(layout, 280, 280));
        dialog.show();
    }

    private void showBorrowDialog() {
        Stage dialog = new Stage();
        dialog.setTitle("Borrow Book");

        TextField memberIdField = new TextField();
        memberIdField.setPromptText("Member ID");
        TextField bookIdField   = new TextField();
        bookIdField.setPromptText("Book ID");

        Button confirm = new Button("Borrow");
        confirm.setStyle("-fx-font-size: 13px;");
        confirm.setOnAction(e -> {
            try {
                int memberId = Integer.parseInt(memberIdField.getText().trim());
                int bookId   = Integer.parseInt(bookIdField.getText().trim());
                lib.borrowBook(memberId, bookId);
                refreshBooks();
                memberList.setAll(lib.getMembers());
                dialog.close();
            } catch (Exception ex) {
                showAlert("Error", "Please enter valid IDs.");
            }
        });

        VBox layout = new VBox(10, new Label("Member ID:"), memberIdField,
                new Label("Book ID:"), bookIdField, confirm);
        layout.setPadding(new Insets(20));
        dialog.setScene(new Scene(layout, 260, 200));
        dialog.show();
    }

    private void showReturnDialog() {
        Stage dialog = new Stage();
        dialog.setTitle("Return Book");

        TextField memberIdField = new TextField(); memberIdField.setPromptText("Member ID");
        TextField bookIdField   = new TextField(); bookIdField.setPromptText("Book ID");

        Button confirm = new Button("Return");
        confirm.setStyle("-fx-font-size: 13px;");
        confirm.setOnAction(e -> {
            try {
                int memberId = Integer.parseInt(memberIdField.getText().trim());
                int bookId   = Integer.parseInt(bookIdField.getText().trim());
                lib.returnBook(memberId, bookId);
                refreshBooks();
                memberList.setAll(lib.getMembers());
                dialog.close();
            } catch (Exception ex) {
                showAlert("Error", "Please enter valid IDs.");
            }
        });

        VBox layout = new VBox(10, new Label("Member ID:"), memberIdField,
                new Label("Book ID:"), bookIdField, confirm);
        layout.setPadding(new Insets(20));
        dialog.setScene(new Scene(layout, 260, 200));
        dialog.show();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    @Override
    public void stop() {
        DatabaseManager.saveBooks(lib.getBooks());
        DatabaseManager.saveMembers(lib.getMembers());
        DatabaseManager.saveBorrowRecords(lib.getMembers());
        System.out.println("Data saved!");
    }
    public static void main(String[] args) {
        launch(args);
    }
}