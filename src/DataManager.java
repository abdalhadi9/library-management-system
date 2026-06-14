import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.lang.reflect.Type;
import java.util.ArrayList;

public class DataManager {

    private static final String BOOKS_FILE   = "books.json";
    private static final String MEMBERS_FILE = "members.json";
    private static final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .registerTypeAdapter(Member.class, new MemberDeserializer())
            .registerTypeAdapter(java.time.LocalDate.class, new com.google.gson.JsonSerializer<java.time.LocalDate>() {
                @Override
                public com.google.gson.JsonElement serialize(java.time.LocalDate src, java.lang.reflect.Type typeOfSrc, com.google.gson.JsonSerializationContext context) {
                    return new com.google.gson.JsonPrimitive(src.toString());
                }
            })
            .registerTypeAdapter(java.time.LocalDate.class, new com.google.gson.JsonDeserializer<java.time.LocalDate>() {
                @Override
                public java.time.LocalDate deserialize(com.google.gson.JsonElement json, java.lang.reflect.Type typeOfT, com.google.gson.JsonDeserializationContext context) {
                    return java.time.LocalDate.parse(json.getAsString());
                }
            })
            .create();
    public static void saveBooks(ArrayList<Book> books) {
        try (Writer writer = new FileWriter(BOOKS_FILE)) {
            gson.toJson(books, writer);
        } catch (IOException e) {
            System.out.println("Error saving books: " + e.getMessage());
        }
    }

    public static ArrayList<Book> loadBooks() {
        File file = new File(BOOKS_FILE);
        if (!file.exists()) return new ArrayList<>();
        try (Reader reader = new FileReader(file)) {
            Type type = new TypeToken<ArrayList<Book>>(){}.getType();
            ArrayList<Book> books = gson.fromJson(reader, type);
            return books != null ? books : new ArrayList<>();
        } catch (IOException e) {
            System.out.println("Error loading books: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public static void saveMembers(ArrayList<Member> members) {
        try (Writer writer = new FileWriter(MEMBERS_FILE)) {
            JsonArray array = new JsonArray();
            for (Member m : members) {
                JsonObject obj = gson.toJsonTree(m).getAsJsonObject();
                if (m instanceof PremiumMember) {
                    obj.addProperty("type", "Premium");
                } else if (m instanceof StudentMember) {
                    obj.addProperty("type", "Student");
                } else {
                    obj.addProperty("type", "Regular");
                }
                JsonArray records = new JsonArray();
                for (BorrowRecord r : m.getBorrowRecords()) {
                    JsonObject rec = new JsonObject();
                    rec.addProperty("bookId", r.getId());
                    rec.addProperty("date", r.getDate());
                    records.add(rec);
                }
                obj.add("borrowRecords", records);

                JsonArray borrowedIds = new JsonArray();
                for (Book b : m.getBooksBorrowed()) {
                    borrowedIds.add(b.getId());
                }
                obj.add("borrowedIds", borrowedIds);
                array.add(obj);
            }
            gson.toJson(array, writer);
        } catch (IOException e) {
            System.out.println("Error saving members: " + e.getMessage());
        }
    }

    public static ArrayList<Member> loadMembers(ArrayList<Book> books) {
        File file = new File(MEMBERS_FILE);
        if (!file.exists()) return new ArrayList<>();
        try (Reader reader = new FileReader(file)) {
            JsonArray array = gson.fromJson(reader, JsonArray.class);
            ArrayList<Member> members = new ArrayList<>();
            if (array == null) return members;
            for (JsonElement el : array) {
                JsonObject obj = el.getAsJsonObject();
                String name   = obj.get("name").getAsString();
                int    id     = obj.get("memberId").getAsInt();
                String type   = obj.get("type").getAsString();

                Member m = switch (type) {
                    case "Premium" -> new PremiumMember(name, id);
                    case "Student" -> new StudentMember(name, id);
                    default        -> new Member(name, id);
                };

                if (obj.has("borrowedIds")) {
                    for (JsonElement idEl : obj.getAsJsonArray("borrowedIds")) {
                        int bookId = idEl.getAsInt();
                        for (Book b : books) {
                            if (b.getId() == bookId) {
                                m.getBooksBorrowedInternal().add(b);                                b.setAvailable(false);
                                break;
                            }
                        }
                    }
                }
                if (obj.has("borrowRecords")) {
                    for (JsonElement recEl : obj.getAsJsonArray("borrowRecords")) {
                        JsonObject rec = recEl.getAsJsonObject();
                        int bookId = rec.get("bookId").getAsInt();
                        String date = rec.get("date").getAsString();
                        for (Book b : books) {
                            if (b.getId() == bookId) {
                                m.getBorrowRecords().add(
                                        new BorrowRecord(b, java.time.LocalDate.parse(date))
                                );
                                break;
                            }
                        }
                    }
                }
                members.add(m);
            }
            return members;
        } catch (IOException e) {
            System.out.println("Error loading members: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    static class MemberDeserializer implements JsonDeserializer<Member> {
        @Override
        public Member deserialize(JsonElement json, Type type, JsonDeserializationContext ctx)
                throws JsonParseException {
            return ctx.deserialize(json, Member.class);
        }
    }
}