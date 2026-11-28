package com.example;

import java.io.*;
import java.sql.*;

public class UserService {

    private Connection conn;

    public UserService(Connection conn) {
        this.conn = conn;
    }

    // バグ1: SQLインジェクション（ユーザー入力を文字列連結でSQLに埋め込んでいる）
    public ResultSet findUser(String name) throws SQLException {
        Statement st = conn.createStatement();
        String sql = "SELECT * FROM users WHERE name = '" + name + "'";
        return st.executeQuery(sql);
    }

    // バグ2: コマンドインジェクション（外部入力をそのままOSコマンドに渡す）
    public void ping(String host) throws IOException {
        Runtime.getRuntime().exec("ping -c 1 " + host);
    }

    // バグ3（修正済み）: 文字列は == ではなく equals で比較する
    public boolean isAdmin(String role) {
        return "admin".equals(role);
    }

    // バグ4: リソースリーク（例外時に close されない）
    public String readFirstLine(String path) throws IOException {
        BufferedReader br = new BufferedReader(new FileReader(path));
        String line = br.readLine();
        br.close();
        return line;
    }

    // バグ5: 例外を握りつぶしている
    public int parse(String s) {
        try {
            return Integer.parseInt(s);
        } catch (Exception e) {
        }
        return 0;
    }

    // 外部入力の入口（main の引数 = 攻撃者が制御できる値）
    public static void main(String[] args) throws Exception {
        Connection c = DriverManager.getConnection("jdbc:h2:mem:test");
        UserService svc = new UserService(c);
        svc.findUser(args[0]);
        svc.ping(args[1]);
    }
}
