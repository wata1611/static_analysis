package com.example;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class UserServiceTest {

    // DB を使わないメソッドだけテストするので、接続は null でよい
    private final UserService svc = new UserService(null);

    @Test
    void 数字の文字列は数値に変換される() {
        assertEquals(42, svc.parse("42"));
    }

    @Test
    void 数字でない文字列は0になる() {
        assertEquals(0, svc.parse("abc"));
    }

    @Test
    void adminならtrue() {
        assertTrue(svc.isAdmin("admin"));
    }

    @Test
    void 外部から来たadminでもtrue() {
        // new String で「中身は同じだが別オブジェクト」を作る
        // （ファイルやネットワークから読んだ文字列はこうなる）
        String fromInput = new String("admin");
        assertTrue(svc.isAdmin(fromInput));
    }
}
