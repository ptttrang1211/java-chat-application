CREATE TABLE users (
                       userId VARCHAR(50) PRIMARY KEY,
                       passwordHash VARCHAR(255) NOT NULL,
                       salt VARCHAR(255) NOT NULL,
                       name NVARCHAR(100),
                       email NVARCHAR(100),
                       loggedIn BIT DEFAULT 0,
                       lastLogin DATETIME
);

USE ChatJdbc
SELECT * FROM users WHERE userId='trang4';
