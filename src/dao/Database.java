package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {
    private static final String URL = "jdbc:h2:./data/library";
    private static final String USER = "sa";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void init() {
        String books = "CREATE TABLE IF NOT EXISTS books ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "title VARCHAR(200) NOT NULL, "
                + "author VARCHAR(100) NOT NULL, "
                + "isbn VARCHAR(30) NOT NULL, "
                + "genre VARCHAR(50) NOT NULL, "
                + "available BOOLEAN DEFAULT TRUE, "
                + "borrow_count INT DEFAULT 0)";

        String members = "CREATE TABLE IF NOT EXISTS members ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "name VARCHAR(100) NOT NULL, "
                + "email VARCHAR(100) NOT NULL UNIQUE, "
                + "password VARCHAR(100) NOT NULL, "
                + "due_alert BOOLEAN DEFAULT TRUE, "
                + "new_alert BOOLEAN DEFAULT TRUE)";

        String transactions = "CREATE TABLE IF NOT EXISTS transactions ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "book_id INT NOT NULL, "
                + "member_id INT NOT NULL, "
                + "borrow_date DATE NOT NULL, "
                + "due_date DATE NOT NULL, "
                + "return_date DATE, "
                + "fine INT DEFAULT 0, "
                + "FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE CASCADE, "
                + "FOREIGN KEY (member_id) REFERENCES members(id) ON DELETE CASCADE)";

        String notifications = "CREATE TABLE IF NOT EXISTS notifications ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "member_id INT NOT NULL, "
                + "message VARCHAR(500) NOT NULL, "
                + "FOREIGN KEY (member_id) REFERENCES members(id) ON DELETE CASCADE)";

        String searches = "CREATE TABLE IF NOT EXISTS search_history ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "member_id INT NOT NULL, "
                + "search_text VARCHAR(200) NOT NULL, "
                + "FOREIGN KEY (member_id) REFERENCES members(id) ON DELETE CASCADE)";

        try (Connection con = getConnection(); Statement st = con.createStatement()) {
            st.execute(books);
            st.execute(members);
            st.execute(transactions);
            st.execute(notifications);
            st.execute(searches);
        } catch (SQLException e) {
            throw new DataException("Could not create tables", e);
        }
    }
}
