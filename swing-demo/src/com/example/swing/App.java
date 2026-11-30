package com.example.swing;

import java.awt.CardLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * ログイン画面 → ホーム画面 を CardLayout で切り替える小さな Swing アプリ。
 * 起動引数に --auto を付けると、自動でログイン操作を行い、数秒後に終了する（動作確認用）。
 */
public class App {

    static final String LOGIN = "login";
    static final String HOME = "home";

    private final JFrame frame = new JFrame("SELogger Swing デモ");
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private final LoginPanel loginPanel;
    private final HomePanel homePanel;

    public App() {
        loginPanel = new LoginPanel(this);
        homePanel = new HomePanel(this);
        root.add(loginPanel, LOGIN);
        root.add(homePanel, HOME);

        frame.setContentPane(root);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(360, 200);
        frame.setLocationRelativeTo(null);
    }

    /** ログインに成功したらホーム画面へ遷移する */
    public void showHome(String userName) {
        homePanel.setUser(userName);
        cards.show(root, HOME);
    }

    /** ログアウトしたらログイン画面へ戻る */
    public void showLogin() {
        loginPanel.reset();
        cards.show(root, LOGIN);
    }

    void show() {
        frame.setVisible(true);
    }

    /** 動作確認用: 空のまま送信 → 名前を入力して送信 → ログアウト → 終了 */
    void runAutoDemo() {
        Timer t = new Timer(800, null);
        int[] step = {0};
        t.addActionListener(e -> {
            switch (step[0]++) {
                case 0 -> loginPanel.clickLogin();             // 未入力 → エラー表示
                case 1 -> loginPanel.typeName("alice");
                case 2 -> loginPanel.clickLogin();             // ホーム画面へ遷移
                case 3 -> homePanel.clickLogout();             // ログイン画面へ戻る
                default -> { t.stop(); frame.dispose(); System.exit(0); }
            }
        });
        t.start();
    }

    public static void main(String[] args) {
        boolean auto = args.length > 0 && args[0].equals("--auto");
        // Swing の画面操作は EDT（Event Dispatch Thread）で行う
        SwingUtilities.invokeLater(() -> {
            App app = new App();
            if (auto) {
                // 自動操作中にフォーカスを奪って、ほかのアプリへのキー入力が混ざらないようにする
                app.frame.setFocusableWindowState(false);
            }
            app.show();
            if (auto) {
                app.runAutoDemo();
            }
        });
    }
}
