/*
 * 初期データ
 * テストユーザと管理ユーザの作成
 * パスワードは SecurityConfig の UserDetailsManager で作成した
 * 今後追加で必要になった場合は上記の方法で作成し、マイグレーションで管理する
 */
INSERT INTO users (id, username, password, enabled) VALUES
    (1, 'admin', '{bcrypt}$2a$10$xLHUjydqNa4akQV3pYQEE.cd11rN92ZmzM84KTzgYT21EY/ibJ2Nm', 1),
    (2, 'taro', '{bcrypt}$2a$10$AoahZ/HB..AhebDCFhmq1OHC.CgKhqX1T9Otnje.LH0dDZVUc.8qq', 1),
    (3, 'jiro', '{bcrypt}$2a$10$4mh.ktnLKqqdb.SpjOvxrerwCTLJ3OFHGfeJaNuFFqCfXwLSCrqBW', 1),
    (4, 'saburo', '{bcrypt}$2a$10$mLs6FO0hz.Pjc8eF7gW9Mu02qngdXFmM3oFW2ZKqVqqF5k.ln8HvC', 1),
    (5, 'siro', '{bcrypt}$2a$10$fwhkM8SHvhnDwpg.q7imPemY2PuSIt/NJz2op9JBSeg/w2M14ph32', 1),
    (6, 'goro', '{bcrypt}$2a$10$jIlzgP1ob9xfDi.gKIjhO.fZjUH0btvxdLJgSOUKExToqaPthklsK', 1);

INSERT INTO authorities (id, username, authority) VALUES
    (1, 'admin', 'ROLE_ADMIN'),
    (2, 'taro', 'ROLE_USER'),
    (3, 'jiro', 'ROLE_USER'),
    (4, 'saburo', 'ROLE_USER'),
    (5, 'siro', 'ROLE_USER'),
    (6, 'goro', 'ROLE_USER');
