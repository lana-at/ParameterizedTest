package ru.dev;

public enum TestData {
    STANDARD("standard_user", "secret_sauce"),
    LOCKED("locked_out_user", "secret_sauce");

    public final String login;
    public final String password;

    TestData(String login, String password) {
        this.login = login;
        this.password = password;
    }
}
