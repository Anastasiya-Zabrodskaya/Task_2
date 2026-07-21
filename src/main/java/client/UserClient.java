package client;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import model.User;
import model.UserCredentials;

import static io.restassured.RestAssured.given;

public class UserClient extends RestClient {

    private static final String AUTH_REGISTER = "api/auth/register";
    private static final String AUTH_LOGIN = "api/auth/login";
    private static final String AUTH_USER = "api/auth/user";

    @Step("Создание пользователя")
    public ValidatableResponse create(User user) {
        return given()
                .spec(getBaseSpec())
                .body(user)
                .when()
                .post(AUTH_REGISTER)
                .then();
    }

    @Step("Логин пользователя")
    public ValidatableResponse login(UserCredentials credentials) {
        return given()
                .spec(getBaseSpec())
                .body(credentials)
                .when()
                .post(AUTH_LOGIN)
                .then();
    }

    @Step("Изменение данных пользователя с токеном")
    public ValidatableResponse update(User user, String accessToken) {
        return given()
                .spec(getBaseSpec())
                .header("Authorization", accessToken)
                .body(user)
                .when()
                .patch(AUTH_USER)
                .then();
    }

    @Step("Изменение данных пользователя без токена")
    public ValidatableResponse updateWithoutToken(User user) {
        return given()
                .spec(getBaseSpec())
                .body(user)
                .when()
                .patch(AUTH_USER)
                .then();
    }

    @Step("Удаление пользователя")
    public ValidatableResponse delete(String accessToken) {
        return given()
                .spec(getBaseSpec())
                .header("Authorization", accessToken)
                .when()
                .delete(AUTH_USER)
                .then();
    }
}
