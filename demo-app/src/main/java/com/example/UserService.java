package com.example;

import java.io.*;
import java.sql.*;
import java.util.regex.Pattern;

public class UserService {

    private Connection conn;

    // ping してよいホスト名・IP アドレスの形（英数字・ドット・ハイフンのみ）
    private static final Pattern HOST_PATTERN = Pattern.compile("^[A-Za-z0-9.-]{1,253}$");

    public UserService(Connection conn) {
        this.conn = conn;
    }

    // バグ1（修正済み）: PreparedStatement のプレースホルダ(?)で値を渡す
    //   → 入力はただの「値」として扱われ、SQL の一部として解釈されない
    public ResultSet findUser(String name) throws SQLException {
        PreparedStatement st = conn.prepareStatement("SELECT * FROM users WHERE name = ?");
        st.setString(1, name);
        return st.executeQuery();
    }

    // バグ2（修正済み）:
    //   ・入力をホスト名として正しい形かチェックする（許可リスト方式）
    //   ・コマンドを文字列連結せず、引数を1つずつ分けて渡す（シェルを通さない）
    //   ・コマンドは絶対パスで指定する（PATH を書き換えられても安全）
    public void ping(String host) throws IOException {
        if (host == null || !HOST_PATTERN.matcher(host).matches()) {
            throw new IllegalArgumentException("不正なホスト名です: " + host);
        }
        new ProcessBuilder("/usr/bin/ping", "-c", "1", host).start();
    }

    // バグ3（修正済み）: 文字列は == ではなく equals で比較する
    public boolean isAdmin(String role) {
        return "admin".equals(role);
    }

    // バグ4（修正済み）: try-with-resources で、例外が起きても必ず close される
    public String readFirstLine(String path) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            return br.readLine();
        }
    }

    // バグ5（修正済み）: 想定している例外だけを捕まえ、何をするかを明示する
    public int parse(String s) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            // 数値でない入力は 0 として扱う仕様
            return 0;
        }
    }

    // 外部入力の入口（main の引数 = 攻撃者が制御できる値）
    public static void main(String[] args) throws Exception {
        Connection c = DriverManager.getConnection("jdbc:h2:mem:test");
        UserService svc = new UserService(c);
        svc.findUser(args[0]);
        svc.ping(args[1]);
    }
}
