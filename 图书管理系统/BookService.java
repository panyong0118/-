import java.lang.reflect.Field;
import java.sql.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 图书服务类，负责图书的业务逻辑处理
 */
public class BookService {
    // 使用ConcurrentHashMap存储图书信息，保证线程安全
    private final Map<Integer, Book> bookCache = new ConcurrentHashMap<>();
    private final ExecutorService executorService = Executors.newFixedThreadPool(5);

    /**
     * 初始化数据库连接并加载数据
     */
    public void initDatabase() {
        try {
            // 只进行数据库连接测试
            Connection connection = DatabaseConnection.getConnection();
            System.out.println("数据库连接成功");
            DatabaseConnection.closeConnection(connection);
            
            // 加载图书数据到缓存
            loadBooksToCache();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * 将数据库中的图书加载到缓存中
     */
    private void loadBooksToCache() {
        String querySQL = "SELECT * FROM books";
        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(querySQL)) {

            while (resultSet.next()) {
                Book book = new Book();
                book.setId(resultSet.getInt("id"));
                book.setTitle(resultSet.getString("title"));
                book.setAuthor(resultSet.getString("author"));
                book.setPublisher(resultSet.getString("publisher"));
                book.setPublishDate(resultSet.getDate("publish_date"));
                book.setPrice(resultSet.getDouble("price"));
                book.setStock(resultSet.getInt("stock"));
                book.setCategory(resultSet.getString("category"));
                bookCache.put(book.getId(), book);
            }
            System.out.println("已加载" + bookCache.size() + "本图书到缓存");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * 添加图书（使用多线程异步操作）
     */
    public void addBook(Book book) {
        executorService.submit(() -> {
            String insertSQL = "INSERT INTO books(title, author, publisher, publish_date, price, stock, category) VALUES(?, ?, ?, ?, ?, ?, ?)";
            try (Connection connection = DatabaseConnection.getConnection();
                 PreparedStatement preparedStatement = connection.prepareStatement(insertSQL, Statement.RETURN_GENERATED_KEYS)) {
                
                preparedStatement.setString(1, book.getTitle());
                preparedStatement.setString(2, book.getAuthor());
                preparedStatement.setString(3, book.getPublisher());
                preparedStatement.setDate(4, new java.sql.Date(book.getPublishDate().getTime()));
                preparedStatement.setDouble(5, book.getPrice());
                preparedStatement.setInt(6, book.getStock());
                preparedStatement.setString(7, book.getCategory());
                
                int affectedRows = preparedStatement.executeUpdate();
                if (affectedRows > 0) {
                    try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
                        if (generatedKeys.next()) {
                            book.setId(generatedKeys.getInt(1));
                            bookCache.put(book.getId(), book);
                            System.out.println("图书添加成功: " + book.getTitle());
                        }
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        });
    }

    /**
     * 根据ID删除图书
     */
    public boolean deleteBook(int id) {
        String deleteSQL = "DELETE FROM books WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(deleteSQL)) {
            preparedStatement.setInt(1, id);
            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows > 0) {
                bookCache.remove(id);
                System.out.println("图书删除成功，ID: " + id);
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 更新图书信息（使用反射技术）
     */
    public boolean updateBook(int id, Map<String, Object> updates) {
        Book book = getBookById(id);
        if (book == null) {
            System.out.println("未找到ID为" + id + "的图书");
            return false;
        }

        // 使用反射更新图书对象的属性
        try {
            for (Map.Entry<String, Object> entry : updates.entrySet()) {
                String fieldName = entry.getKey();
                Object value = entry.getValue();
                
                // 首字母大写，构建setter方法名
                String methodName = "set" + fieldName.substring(0, 1).toUpperCase() + fieldName.substring(1);
                Field field = Book.class.getDeclaredField(fieldName);
                field.setAccessible(true);
                field.set(book, value);
            }

            // 更新数据库
            updateBookToDatabase(book);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 将图书对象更新到数据库
     */
    private void updateBookToDatabase(Book book) {
        String updateSQL = "UPDATE books SET title=?, author=?, publisher=?, publish_date=?, price=?, stock=?, category=? WHERE id=?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(updateSQL)) {
            
            preparedStatement.setString(1, book.getTitle());
            preparedStatement.setString(2, book.getAuthor());
            preparedStatement.setString(3, book.getPublisher());
            preparedStatement.setDate(4, new java.sql.Date(book.getPublishDate().getTime()));
            preparedStatement.setDouble(5, book.getPrice());
            preparedStatement.setInt(6, book.getStock());
            preparedStatement.setString(7, book.getCategory());
            preparedStatement.setInt(8, book.getId());
            
            preparedStatement.executeUpdate();
            System.out.println("图书更新成功: " + book.getTitle());
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * 根据ID查询图书
     */
    public Book getBookById(int id) {
        return bookCache.get(id);
    }

    /**
     * 查询所有图书
     */
    public List<Book> getAllBooks() {
        return new ArrayList<>(bookCache.values());
    }

    /**
     * 根据书名模糊查询图书
     */
    public List<Book> searchBooksByTitle(String keyword) {
        List<Book> result = new ArrayList<>();
        for (Book book : bookCache.values()) {
            if (book.getTitle().contains(keyword)) {
                result.add(book);
            }
        }
        return result;
    }

    /**
     * 根据作者查询图书
     */
    public List<Book> searchBooksByAuthor(String author) {
        List<Book> result = new ArrayList<>();
        for (Book book : bookCache.values()) {
            if (book.getAuthor().equals(author)) {
                result.add(book);
            }
        }
        return result;
    }

    /**
     * 图书入库
     */
    public boolean addStock(int id, int quantity) {
        Book book = getBookById(id);
        if (book == null) {
            return false;
        }
        book.setStock(book.getStock() + quantity);
        updateBookToDatabase(book);
        return true;
    }

    /**
     * 图书出库
     */
    public boolean reduceStock(int id, int quantity) {
        Book book = getBookById(id);
        if (book == null || book.getStock() < quantity) {
            return false;
        }
        book.setStock(book.getStock() - quantity);
        updateBookToDatabase(book);
        return true;
    }

    /**
     * 关闭线程池
     */
    public void shutdown() {
        executorService.shutdown();
    }
}