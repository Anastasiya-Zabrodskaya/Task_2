import client.OrderClient;
import client.UserClient;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.ValidatableResponse;
import model.OrderRequest;
import model.User;
import model.UserGenerator;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class OrderCreationTest {

    private OrderClient orderClient;
    private UserClient userClient;
    private User user;
    private String accessToken;
    private List<String> validIngredients;

    @Before
    public void setUp() {
        orderClient = new OrderClient();
        userClient = new UserClient();

        user = UserGenerator.getRandomUser();
        ValidatableResponse createResponse = userClient.create(user);
        accessToken = createResponse.extract().path("accessToken");

        ValidatableResponse ingredientsResponse = orderClient.getIngredients();
        validIngredients = ingredientsResponse.extract().path("data._id");
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.delete(accessToken);
        }
    }

    @Test
    @DisplayName("Создание заказа с авторизацией и ингредиентами")
    public void createOrderWithAuthAndIngredientsSuccess() {
        List<String> ingredientsToOrder = validIngredients.subList(0, 2);
        OrderRequest orderRequest = new OrderRequest(ingredientsToOrder);

        ValidatableResponse response = orderClient.createOrder(orderRequest, accessToken);

        response.statusCode(200)
                .assertThat()
                .body("success", equalTo(true))
                .body("order.number", notNullValue());
    }

    @Test
    @DisplayName("Создание заказа без авторизации")
    public void createOrderWithoutAuthSuccess() {
        List<String> ingredientsToOrder = validIngredients.subList(0, 2);
        OrderRequest orderRequest = new OrderRequest(ingredientsToOrder);

        ValidatableResponse response = orderClient.createOrderWithoutAuth(orderRequest);

        response.statusCode(200)
                .assertThat()
                .body("success", equalTo(true))
                .body("order.number", notNullValue());
    }

    @Test
    @DisplayName("Создание заказа без ингредиентов")
    public void createOrderWithoutIngredientsError() {
        OrderRequest orderRequest = new OrderRequest(Collections.emptyList());

        ValidatableResponse response = orderClient.createOrder(orderRequest, accessToken);

        response.statusCode(400)
                .assertThat()
                .body("success", equalTo(false))
                .body("message", equalTo("Ingredient ids must be provided"));
    }

    @Test
    @DisplayName("Создание заказа с неверным хешем ингредиентов")
    public void createOrderWithInvalidIngredientHashError() {
        OrderRequest orderRequest = new OrderRequest(List.of("invalid_hash_12345"));

        ValidatableResponse response = orderClient.createOrder(orderRequest, accessToken);

        response.statusCode(500);
    }
}
