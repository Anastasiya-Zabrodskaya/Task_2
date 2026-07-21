package client;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import model.OrderRequest;

import static io.restassured.RestAssured.given;

public class OrderClient extends RestClient {

    private static final String ORDERS_PATH = "api/orders";
    private static final String INGREDIENTS_PATH = "api/ingredients";

    @Step("Получение списка ингредиентов")
    public ValidatableResponse getIngredients() {
        return given()
                .spec(getBaseSpec())
                .when()
                .get(INGREDIENTS_PATH)
                .then();
    }

    @Step("Создание заказа с авторизацией")
    public ValidatableResponse createOrder(OrderRequest orderRequest, String accessToken) {
        return given()
                .spec(getBaseSpec())
                .header("Authorization", accessToken)
                .body(orderRequest)
                .when()
                .post(ORDERS_PATH)
                .then();
    }

    @Step("Создание заказа без авторизации")
    public ValidatableResponse createOrderWithoutAuth(OrderRequest orderRequest) {
        return given()
                .spec(getBaseSpec())
                .body(orderRequest)
                .when()
                .post(ORDERS_PATH)
                .then();
    }

    @Step("Получение заказов пользователя с авторизацией")
    public ValidatableResponse getUserOrders(String accessToken) {
        return given()
                .spec(getBaseSpec())
                .header("Authorization", accessToken)
                .when()
                .get(ORDERS_PATH)
                .then();
    }

    @Step("Получение заказов пользователя без авторизации")
    public ValidatableResponse getUserOrdersWithoutAuth() {
        return given()
                .spec(getBaseSpec())
                .when()
                .get(ORDERS_PATH)
                .then();
    }
}
