-- 创建数据库
CREATE DATABASE IF NOT EXISTS library_system;
USE library_system;

-- 创建图书表
CREATE TABLE IF NOT EXISTS books (
    id INT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(255) NOT NULL,
    publisher VARCHAR(255),
    publish_date DATE,
    price DOUBLE,
    stock INT DEFAULT 0,
    category VARCHAR(100)
);

-- 插入测试数据
INSERT INTO books (title, author, publisher, publish_date, price, stock, category) VALUES
('Java编程思想', 'Bruce Eckel', '机械工业出版社', '2020-01-01', 108.0, 50, '编程'),
('深入理解Java虚拟机', '周志明', '机械工业出版社', '2019-05-15', 89.0, 30, '编程'),
('算法导论', 'Thomas H. Cormen', '机械工业出版社', '2018-10-20', 128.0, 20, '算法'),
('设计模式', 'Erich Gamma', '机械工业出版社', '2017-08-10', 95.0, 25, '编程'),
('计算机网络', '谢希仁', '电子工业出版社', '2019-03-01', 65.0, 35, '网络');

-- 查询数据
SELECT * FROM books;

-- 创建索引以提高查询性能
CREATE INDEX idx_books_title ON books(title);
CREATE INDEX idx_books_author ON books(author);
CREATE INDEX idx_books_category ON books(category);

-- 查看表结构
DESCRIBE books;