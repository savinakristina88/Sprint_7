import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import org.junit.Test;

import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.Matchers.notNullValue;
import static steps.OrderSteps.getOrders;

public class OrderListTest extends BaseApiTest {

    @Test
    @DisplayName("Получение списка заказов")
    @Description("Проверка, что тело ответа содержит список заказов")
    public void getOrdersListTest() {
        getOrders()
                .then()
                .statusCode(SC_OK)
                .body("orders", notNullValue());
    }
}
