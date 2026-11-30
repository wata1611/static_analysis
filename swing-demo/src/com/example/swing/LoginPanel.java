package com.example.swing;

import java.awt.Color;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** ログイン画面: 名前を入力して「ログイン」を押すとホーム画面へ進む */
public class LoginPanel extends JPanel implements ActionListener {

    private final App app;
    private final JTextField nameField = new JTextField();
    private final JButton loginButton = new JButton("ログイン");
    private final JLabel message = new JLabel(" ");

    public LoginPanel(App app) {
        this.app = app;
        setLayout(new GridLayout(4, 1, 4, 4));
        add(new JLabel("名前を入力してください"));
        add(nameField);
        add(loginButton);
        add(message);
        message.setForeground(Color.RED);

        loginButton.addActionListener(this);
    }

    /** ボタンがクリックされると EDT 上で呼ばれる */
    @Override
    public void actionPerformed(ActionEvent e) {
        String name = nameField.getText().trim();
        if (isValidName(name)) {
            message.setText(" ");
            app.showHome(name);
        } else {
            message.setText("名前は1〜20文字で入力してください");
        }
    }

    static boolean isValidName(String name) {
        return !name.isEmpty() && name.length() <= 20;
    }

    void reset() {
        nameField.setText("");
        message.setText(" ");
    }

    // ---- 自動デモ用 ----
    void typeName(String name) {
        nameField.setText(name);
    }

    void clickLogin() {
        loginButton.doClick();   // 実際のクリックと同じく actionPerformed が呼ばれる
    }
}
