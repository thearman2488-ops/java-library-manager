import java.io.*;
import java.nio.file.*;
import java.util.*;

/** A small console library catalog with persistent storage. */
public class LibraryManager {
    private static final Path DATA = Paths.get("books.tsv");
    private final Map<Integer, Book> books = new LinkedHashMap<>();
    private final Scanner input = new Scanner(System.in);

    private static class Book {
        int id;
        String title, author;
        boolean issued;
        Book(int id, String title, String author, boolean issued) {
            this.id = id; this.title = title; this.author = author; this.issued = issued;
        }
    }

    private String ask(String prompt) {
        System.out.print(prompt);
        if (!input.hasNextLine()) throw new NoSuchElementException();
        return input.nextLine().trim();
    }

    private int number(String prompt) {
        while (true) {
            try {
                int value = Integer.parseInt(ask(prompt));
                if (value > 0) return value;
            } catch (NumberFormatException ignored) { }
            System.out.println("Enter a positive whole number.");
        }
    }

    private String required(String prompt) {
        while (true) {
            String text = ask(prompt);
            if (!text.isEmpty() && !text.contains("\t")) return text;
            System.out.println("Enter non-empty text without tabs.");
        }
    }

    private void load() throws IOException {
        if (!Files.exists(DATA)) return;
        int lineNumber = 0;
        for (String line : Files.readAllLines(DATA)) {
            lineNumber++;
            String[] parts = line.split("\t", -1);
            try {
                if (parts.length != 4) throw new IllegalArgumentException();
                int id = Integer.parseInt(parts[0]);
                if (id <= 0 || books.containsKey(id) || parts[1].isBlank()
                        || parts[2].isBlank() || !(parts[3].equals("true")
                        || parts[3].equals("false"))) throw new IllegalArgumentException();
                books.put(id, new Book(id, parts[1], parts[2], Boolean.parseBoolean(parts[3])));
            } catch (IllegalArgumentException ex) {
                throw new IOException("Invalid catalog at line " + lineNumber + ". Fix books.tsv before restarting.");
            }
        }
    }

    private void save() throws IOException {
        List<String> lines = new ArrayList<>();
        for (Book b : books.values()) {
            lines.add(b.id + "\t" + b.title + "\t" + b.author + "\t" + b.issued);
        }
        Path temp = Files.createTempFile(Paths.get("."), "books-", ".tmp");
        try {
            Files.write(temp, lines);
            Files.move(temp, DATA, StandardCopyOption.REPLACE_EXISTING);
        } finally { Files.deleteIfExists(temp); }
    }

    private void display(Book b) {
        System.out.printf("%d | %s | %s | %s%n", b.id, b.title, b.author,
                b.issued ? "Issued" : "Available");
    }

    private void run() throws IOException {
        load();
        while (true) {
            System.out.println("\n1 Add book  2 List books  3 Search  4 Issue  5 Return  6 Exit");
            String choice = ask("Choice: ");
            switch (choice) {
                case "1": {
                    int id = number("Book ID: ");
                    if (books.containsKey(id)) { System.out.println("ID already exists."); break; }
                    Book b = new Book(id, required("Title: "), required("Author: "), false);
                    books.put(id, b);
                    save();
                    System.out.println("Book added.");
                    break;
                }
                case "2":
                    if (books.isEmpty()) System.out.println("No books yet.");
                    books.values().forEach(this::display);
                    break;
                case "3": {
                    String term = required("Search title or author: ").toLowerCase(Locale.ROOT);
                    boolean found = false;
                    for (Book b : books.values()) {
                        if ((b.title + " " + b.author).toLowerCase(Locale.ROOT).contains(term)) {
                            display(b); found = true;
                        }
                    }
                    if (!found) System.out.println("No matching books.");
                    break;
                }
                case "4": case "5": {
                    Book b = books.get(number("Book ID: "));
                    if (b == null) { System.out.println("Book not found."); break; }
                    boolean issue = choice.equals("4");
                    if (b.issued == issue) {
                        System.out.println(issue ? "Book is already issued." : "Book is already available.");
                        break;
                    }
                    b.issued = issue;
                    save();
                    System.out.println(issue ? "Book issued." : "Book returned.");
                    break;
                }
                case "6": return;
                default: System.out.println("Choose an option from 1 to 6.");
            }
        }
    }

    public static void main(String[] args) {
        try { new LibraryManager().run(); }
        catch (NoSuchElementException ex) { System.out.println("\nInput closed."); }
        catch (IOException ex) { System.err.println("Storage error: " + ex.getMessage()); System.exit(1); }
    }
}
