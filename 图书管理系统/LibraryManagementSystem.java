import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * 图书管理系统主程序类
 */
public class LibraryManagementSystem {
    private static final BookService bookService = new BookService();
    private static final Scanner scanner = new Scanner(System.in);
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

    public static void main(String[] args) {
        try {
            // 初始化数据库
            bookService.initDatabase();
            
            // 主菜单循环
            boolean exit = false;
            while (!exit) {
                showMainMenu();
                int choice = scanner.nextInt();
                scanner.nextLine(); // 读取换行符
                
                switch (choice) {
                    case 1:
                        addBook();
                        break;
                    case 2:
                        deleteBook();
                        break;
                    case 3:
                        updateBook();
                        break;
                    case 4:
                        findBookById();
                        break;
                    case 5:
                        findAllBooks();
                        break;
                    case 6:
                        searchBooksByTitle();
                        break;
                    case 7:
                        searchBooksByAuthor();
                        break;
                    case 8:
                        addStock();
                        break;
                    case 9:
                        reduceStock();
                        break;
                    case 0:
                        exit = true;
                        bookService.shutdown();
                        System.out.println("谢谢使用图书管理系统！");
                        break;
                    default:
                        System.out.println("输入有误，请重新选择！");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            scanner.close();
        }
    }

    // 显示主菜单
    private static void showMainMenu() {
        System.out.println("\n===== 图书管理系统 =====");
        System.out.println("1. 添加图书");
        System.out.println("2. 删除图书");
        System.out.println("3. 更新图书");
        System.out.println("4. 根据ID查询图书");
        System.out.println("5. 查询所有图书");
        System.out.println("6. 根据书名搜索图书");
        System.out.println("7. 根据作者搜索图书");
        System.out.println("8. 图书入库");
        System.out.println("9. 图书出库");
        System.out.println("0. 退出系统");
        System.out.print("请选择操作 (0-9): ");
    }

    // 添加图书
    private static void addBook() {
        try {
            System.out.println("\n--- 添加图书 ---");
            System.out.print("请输入书名: ");
            String title = scanner.nextLine();

            System.out.print("请输入作者: ");
            String author = scanner.nextLine();
            
            System.out.print("请输入出版社: ");
            String publisher = scanner.nextLine();
            
            System.out.print("请输入出版日期 (yyyy-MM-dd): ");
            String dateStr = scanner.nextLine();
            Date publishDate = dateFormat.parse(dateStr);
            
            System.out.print("请输入价格: ");
            double price = scanner.nextDouble();
            
            System.out.print("请输入库存: ");
            int stock = scanner.nextInt();
            scanner.nextLine(); // 读取换行符
            
            System.out.print("请输入分类: ");
            String category = scanner.nextLine();
            
            Book book = new Book(0, title, author, publisher, publishDate, price, stock, category);
            bookService.addBook(book);
            // 延迟一下让异步操作有时间完成
            Thread.sleep(500);
        } catch (ParseException | InterruptedException e) {
            System.out.println("输入格式错误！");
            scanner.nextLine(); // 清除错误输入
        }
    }

    // 删除图书
    private static void deleteBook() {
        System.out.println("\n--- 删除图书 ---");
        System.out.print("请输入要删除的图书ID: ");
        int id = scanner.nextInt();
        scanner.nextLine(); // 读取换行符
        
        boolean success = bookService.deleteBook(id);
        if (!success) {
            System.out.println("删除失败，未找到该图书！");
        }
    }

    // 更新图书
    private static void updateBook() {
        System.out.println("\n--- 更新图书 ---");
        System.out.print("请输入要更新的图书ID: ");
        int id = scanner.nextInt();
        scanner.nextLine(); // 读取换行符
        
        Book book = bookService.getBookById(id);
        if (book == null) {
            System.out.println("未找到该图书！");
            return;
        }
        
        System.out.println("当前图书信息: " + book);
        System.out.println("请输入要更新的字段 (title/author/publisher/publishDate/price/stock/category), 输入done结束:");
        
        Map<String, Object> updates = new HashMap<>();
        
        while (true) {
            System.out.print("字段名: ");
            String fieldName = scanner.nextLine();
            
            if (fieldName.equalsIgnoreCase("done")) {
                break;
            }
            
            System.out.print("新值: ");
            String valueStr = scanner.nextLine();
            
            // 根据字段类型转换值
            try {
                Object value = convertValue(fieldName, valueStr);
                updates.put(fieldName, value);
            } catch (ParseException e) {
                System.out.println("日期格式错误，请使用yyyy-MM-dd格式！");
            }
        }
        
        boolean success = bookService.updateBook(id, updates);
        if (success) {
            System.out.println("图书更新成功！");
        } else {
            System.out.println("图书更新失败！");
        }
    }

    // 根据字段类型转换值
    private static Object convertValue(String fieldName, String valueStr) throws ParseException {
        switch (fieldName.toLowerCase()) {
            case "price":
                return Double.parseDouble(valueStr);
            case "stock":
                return Integer.parseInt(valueStr);
            case "publishdate":
                return dateFormat.parse(valueStr);
            default:
                return valueStr;
        }
    }

    // 根据ID查询图书
    private static void findBookById() {
        System.out.println("\n--- 根据ID查询图书 ---");
        System.out.print("请输入图书ID: ");
        int id = scanner.nextInt();
        scanner.nextLine(); // 读取换行符
        
        Book book = bookService.getBookById(id);
        if (book != null) {
            System.out.println("查询结果: " + book);
        } else {
            System.out.println("未找到该图书！");
        }
    }

    // 查询所有图书
    private static void findAllBooks() {
        System.out.println("\n--- 所有图书 ---");
        List<Book> books = bookService.getAllBooks();
        if (books.isEmpty()) {
            System.out.println("暂无图书信息！");
        } else {
            for (Book book : books) {
                System.out.println(book);
            }
        }
    }

    // 根据书名搜索图书
    private static void searchBooksByTitle() {
        System.out.println("\n--- 根据书名搜索图书 ---");
        System.out.print("请输入书名关键词: ");
        String keyword = scanner.nextLine();
        
        List<Book> books = bookService.searchBooksByTitle(keyword);
        if (books.isEmpty()) {
            System.out.println("未找到相关图书！");
        } else {
            for (Book book : books) {
                System.out.println(book);
            }
        }
    }

    // 根据作者搜索图书
    private static void searchBooksByAuthor() {
        System.out.println("\n--- 根据作者搜索图书 ---");
        System.out.print("请输入作者姓名: ");
        String author = scanner.nextLine();
        
        List<Book> books = bookService.searchBooksByAuthor(author);
        if (books.isEmpty()) {
            System.out.println("未找到该作者的图书！");
        } else {
            for (Book book : books) {
                System.out.println(book);
            }
        }
    }

    // 图书入库
    private static void addStock() {
        System.out.println("\n--- 图书入库 ---");
        System.out.print("请输入图书ID: ");
        int id = scanner.nextInt();
        
        System.out.print("请输入入库数量: ");
        int quantity = scanner.nextInt();
        scanner.nextLine(); // 读取换行符
        
        boolean success = bookService.addStock(id, quantity);
        if (success) {
            System.out.println("入库成功！");
        } else {
            System.out.println("入库失败，未找到该图书！");
        }
    }

    // 图书出库
    private static void reduceStock() {
        System.out.println("\n--- 图书出库 ---");
        System.out.print("请输入图书ID: ");
        int id = scanner.nextInt();
        
        System.out.print("请输入出库数量: ");
        int quantity = scanner.nextInt();
        scanner.nextLine(); // 读取换行符
        
        boolean success = bookService.reduceStock(id, quantity);
        if (success) {
            System.out.println("出库成功！");
        } else {
            System.out.println("出库失败，未找到该图书或库存不足！");
        }
    }
}