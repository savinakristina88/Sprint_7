import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import model.OrderModel;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;

import static data.OrderData.GET_ORDER_BY_TRACK_PATH;
import static io.restassured.RestAssured.given;
import static org.apache.http.HttpStatus.*;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static steps.OrderSteps.*;

public class OrderGetByTrackTest extends  BaseApiTest {
    private Integer track;

    @Before
    public void init() {
        OrderModel order = new OrderModel(
                "Иван",
                "Иванов",
                "Москва, ул. Тверская, 1",
                "Тверская",
                "+79121234567",
                5,
                "2026-08-24",
                "Позвонить за час",
                Arrays.asList("BLACK")
        );

        track = getTrackFromOrder(createOrder(order));
    }

    @Test
    @DisplayName("Получение заказа по track-номеру - успешный запрос возвращает объект с заказом")
    @Description("Проверка успешного получения заказа по track-номеру")
    public void getOrderByTrackSuccessTest() {

        getOrderByTrack(track)
                .then()
                .statusCode(SC_OK)
                .body("order", notNullValue())
                .body("order.track", equalTo(track));
    }

    @Test
    @DisplayName("Получение заказа по track-номеру - без номера возвращает ошибку")
    @Description("Проверка ошибки при получении заказа без track-номера")
    public void getOrderWithoutTrackTest() {
        given()
                .log().all()
                .when()
                .get(GET_ORDER_BY_TRACK_PATH)
                .then()
                .log().all()
                .statusCode(SC_BAD_REQUEST)
                .body("code", equalTo(400))
                .body("message", equalTo("Недостаточно данных для поиска"));
    }

    @Test
    @DisplayName("Получение заказа по track-номеру - несуществующий номер возвращает ошибку")
    @Description("Проверка ошибки при получении заказа с несуществующим track-номером")
    public void getOrderWithInvalidTrackTest() {
        int invalidTrack = 999999999;

        getOrderByTrack(invalidTrack)
                .then()
                .statusCode(SC_NOT_FOUND)
                .body("code", equalTo(404))
                .body("message", equalTo("Заказ не найден"));
    }
}
