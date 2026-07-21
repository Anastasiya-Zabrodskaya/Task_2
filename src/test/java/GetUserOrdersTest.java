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

import java.util.List;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class GetUserOrdersTest {

    private OrderClient orderClient;
    private UserClient userClient;
    private User user;
    private String accessToken;

    @Before
    public void setUp() {
        orderClient = new OrderClient();
        userClient = new UserClient();

        user = UserGenerator.getRandomUser();
        ValidatableResponse createResponse = userClient.create(user);
        accessToken = createResponse.extract().path("accessToken");

        List<String> validIngredients = orderClient.getIngredients().extract().path("data._id");
        if (validIngredients != null && !validIngredients.isEmpty()) {
            OrderRequest orderRequest = new OrderRequest(validIngredients.subList(0, 1));
            orderClient.createOrder(orderRequest, accessToken);
        }
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.delete(accessToken);
        }
    }

    @Test
    @DisplayName("Получение заказов авторизованным пользователем")
    public void getUserOrdersWithAuthSuccess() {
        ValidatableResponse response = orderClient.getUserOrders(accessToken);

        response.statusCode(200)
                .assertThat()
                .body("success", equalTo(true))
                .body("orders", notNullValue());
    }

    @Test
    @DisplayName("Получение заказов неавторизованным пользователем")
    public void getUserOrdersWithoutAuthError() {
        ValidatableResponse response = orderClient.getUserOrdersWithoutAuth();

        response.statusCode(401)
                .assertThat()
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));
    }
}
