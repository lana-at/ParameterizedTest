package ru.dev;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

import java.util.stream.Stream;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.*;
import static com.codeborne.selenide.Condition.text;

public class LoginTest {


    @BeforeEach
    void setUp() {
        open("https://www.saucedemo.com/");
    }

    @AfterEach
    void tearDown() {
        closeWebDriver();
    }

    @ParameterizedTest(name = "Авторизация пользователя {0}")
    @EnumSource(value = TestData.class, names = "LOCKED")
    @Tag("BLOCKER")
    void loginWithSpecialUserType(TestData user) {
        $("#user-name").setValue(user.login);
        $("#password").setValue(user.password);
        $("#login-button").click();
        $(".error-message-container").shouldHave(text("Sorry, this user has been locked out"));
    }


    @ParameterizedTest(name = "Пустое поле {0} должно дать ошибку '{1}'")
    @CsvSource({
            "username, '', 'Username is required'",
            "password, '', 'Password is required'"
    })
    @Tag("SMOKE")
    void loginValidationTest(String fieldType, String emptyValue, String expectedError) {
        if (fieldType.equals("username")) {
            $("#user-name").setValue(emptyValue);
            $("#password").setValue("any");
        } else {
            $("#user-name").setValue("standard_user");
            $("#password").setValue(emptyValue);
        }
        $("#login-button").click();

        $(".error-message-container").shouldHave(text(expectedError));
    }


    @ParameterizedTest(name = "Неверный логин '{0}'")
    @CsvFileSource(resources = "/loginTestData.csv")
    @Tag("REGRESSION")
    void loginWithInvalidCredentials(String username, String password) {
        $("#user-name").setValue(username);
        $("#password").setValue(password);
        $("#login-button").click();
        $(".error-message-container").shouldHave(text("Username and password do not match"));
    }

    static Stream<Arguments> validLoginData() {
        return Stream.of(
                Arguments.of("standard_user", "secret_sauce", "Products")
        );
    }

    @ParameterizedTest(name = "Успешный вход: {0}")
    @MethodSource("validLoginData")
    @Tag("PRIORITY")
    void loginSuccessTest(String username, String password, String expectedPageTitle) {
        $("#user-name").setValue(username);
        $("#password").setValue(password);
        $("#login-button").click();

        // Проверяем, что попали на главную страницу товаров
        $(".title").shouldHave(text(expectedPageTitle));
    }
}
