/* 
 * Spring Security による認証用 
 * users : ユーザ名やパスワードを管理
 * authorities : ユーザのロールを管理
 */
CREATE TABLE users (
    id int(11) PRIMARY KEY AUTO_INCREMENT,
    username varchar(191) NOT NULL,
    password varchar(191) NOT NULL,
    enabled tinyint(1) NOT NULL,
    UNIQUE KEY (username)

);
CREATE TABLE authorities (
    id int(11) PRIMARY KEY AUTO_INCREMENT,
    username varchar(191) NOT NULL,
    authority text NOT NULL
);
