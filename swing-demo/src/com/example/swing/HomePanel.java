package com.example.swing;

import java.awt.BorderLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** ホーム画面: ようこそメッセージと「ログアウト」ボタン */
public class HomePanel extends JPanel {

    private final App app;
    private final JLabel welcome = new JLabel("", SwingConstants.CENTER);
    private final JButton logoutButton = new JButton("ログアウト");

    public HomePanel(App app) {
        this.app = app;
        setLayout(new BorderLayout());
        add(welcome, BorderLayout.CENTER);
        add(logoutButton, BorderLayout.SOUTH);

        logoutButton.addActionListener(e -> onLogout());
    }

    void setUser(String userName) {
        welcome.setText("ようこそ、" + userName + " さん");
    }

    private void onLogout() {
        app.showLogin();
    }

    // ---- 自動デモ用 ----
    void clickLogout() {
        logoutButton.doClick();
    }
}
