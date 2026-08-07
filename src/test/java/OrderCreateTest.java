import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import model.OrderModel;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.util.Arrays;
import java.util.List;

import static org.apache.http.HttpStatus.SC_CREATED;
import static org.hamcrest.Matchers.notNullValue;
import static steps.OrderSteps.createOrder;

@RunWith(Parameterized.class)
public class OrderCreateTest extends  BaseApiTest {
    private List<String> color;

    public OrderCreateTest(List<String> color) {
        this.color = color;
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

        createOrder(order)
                .then()
                .statusCode(SC_CREATED)
                .body("track", notNullValue());

    }

}
