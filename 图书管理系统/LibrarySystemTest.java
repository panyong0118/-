import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 图书管理系统测试类
 */
public class LibrarySystemTest {
    public static void main(String[] args) {
        BookService bookService = new BookService();
        
        try {
            // 初始化数据库
            System.out.println("初始化数据库...");
            bookService.initDatabase();
            
            // 添加测试图书
            System.out.println("\n添加测试图书...");
            Book book1 = new Book(100, "Java编程思想", "Bruce Eckel", "机械工业出版社", new Date(), 108.0, 50, "编程");
            Book book2 = new Book(101, "深入理解Java虚拟机", "周志明", "机械工业出版社", new Date(), 89.0, 30, "编程");
            Book book3 = new Book(102, "算法导论", "Thomas H. Cormen", "机械工业出版社", new Date(), 128.0, 20, "算法");
            
            bookService.addBook(book1);
            bookService.addBook(book2);
            bookService.addBook(book3);
            
            // 等待异步操作完成
            Thread.sleep(1000);
            
            // 查询所有图书
            System.out.println("\n查询所有图书:");
            List<Book> allBooks = bookService.getAllBooks();
            for (Book book : allBooks) {
                System.out.println(book);
            }
            
            // 根据ID查询图书
            if (!allBooks.isEmpty()) {
                int bookId = allBooks.get(0).getId();
                System.out.println("\n根据ID查询图书 (ID: " + bookId + "):");
                Book book = bookService.getBookById(bookId);
                System.out.println(book);
                
                // 使用反射更新图书信息
                System.out.println("\n使用反射更新图书信息:");
                Map<String, Object> updates = new HashMap<>();
                updates.put("price", 99.0);
                updates.put("stock", 60);
                bookService.updateBook(bookId, updates);
                
                // 查询更新后的图书
                System.out.println("更新后的图书信息:");
                Book updatedBook = bookService.getBookById(bookId);
                System.out.println(updatedBook);
                
                // 图书入库
                System.out.println("\n图书入库 20本:");
                bookService.addStock(bookId, 20);
                System.out.println("入库后的库存: " + bookService.getBookById(bookId).getStock());
                
                // 图书出库
                System.out.println("\n图书出库 10本:");
                bookService.reduceStock(bookId, 10);
                System.out.println("出库后的库存: " + bookService.getBookById(bookId).getStock());
            }
            
            // 按书名搜索
            System.out.println("\n按书名搜索 'Java':");
            List<Book> javaBooks = bookService.searchBooksByTitle("Java");
            for (Book book : javaBooks) {
                System.out.println(book);
            }
            
            // 按作者搜索
            System.out.println("\n按作者搜索 '周志明':");
            List<Book> authorBooks = bookService.searchBooksByAuthor("周志明");
            for (Book book : authorBooks) {
                System.out.println(book);
            }
            
            // 清理资源
            bookService.shutdown();
            System.out.println("\n测试完成！");
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}