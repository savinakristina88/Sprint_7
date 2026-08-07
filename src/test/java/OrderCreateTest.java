import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import model.OrderModel;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.util.Arrays;
import java.util.List;

import static org.apache.http.HttpStatus.SC_CREATED;
import static org.hamcrest.Matchers.notNullValue;
import static steps.OrderSteps.*;

@RunWith(Parameterized.class)
public class OrderCreateTest extends  BaseApiTest {
    private List<String> color;
    private Integer orderId;

    public OrderCreateTest(List<String> color) {

        this.color = color;
    }

    @Before
    public void init() {
        orderId = null;
    }

    @After
    public void cleanUp() {
        if (orderId != null && orderId > 0) {
            cancelOrder(orderId);
        }
    }


    @Parameterized.Parameters(name = "Цвета: {0}")
    public static Object[][] getTestData() {
        return new Object[][] {
                {Arrays.asList("BLACK")},
                {Arrays.asList("GREY")},
                {Arrays.asList("BLACK", "GREY")},
                {null},
                {Arrays.asList()}
        };
    }

    @Test
    @DisplayName("Создание заказа с разными цветами")
    @Description("Проверка создания заказа с разными вариантами цветов")
    public void  createOrderWithColorTest() {
        OrderModel order = new OrderModel(
                "Иван",
                "Иванов",
                "Москва, ул. Тверская, 1",
                "Тверская",
                "+79121234567",
                5,
                "2026-08-24",
                "Позвонить за час",
                color
        );

        Response response = createOrder(order);
        response.then()
                .statusCode(SC_CREATED)
                .body("track", notNullValue());

        int track = getTrackFromOrder(response);
        orderId = getOrderIdByTrack(track);

    }

}
