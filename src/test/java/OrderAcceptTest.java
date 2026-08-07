import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import model.CourierModel;
import model.OrderModel;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;

import static data.CourierData.*;
import static data.OrderData.ACCEPT_ORDER_PATH;
import static io.restassured.RestAssured.given;
import static org.apache.http.HttpStatus.*;

import static org.hamcrest.Matchers.equalTo;
import static steps.CourierSteps.*;
import static steps.OrderSteps.*;

public class OrderAcceptTest extends BaseApiTest {
    private Integer courierId;
    private Integer track;

    @Before
    public void init() {
        courierId = null;
        track = null;
    }

    @After
    public void cleanUp(){
        if (courierId != null && courierId > 0) {
            deleteCourier(courierId);
        }
    }

    private void createCourierAndOrderForTest() {
        CourierModel courier = new CourierModel(LOGIN, PASSWORD, FIRSTNAME);
        createCourier(courier);
        courierId = getCourierId(courier);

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
    @DisplayName("Принятие заказа - успешный запрос возвращает ok: true")
    @Description("Проверка успешного принятия заказа курьером")
    public void acceptOrderSuccessTest() {
        createCourierAndOrderForTest();

        acceptOrderWithCourierId(track, courierId)
                .then()
                .statusCode(SC_OK)
                .body("ok", equalTo(true));
    }

    @Test
    @DisplayName("Принятие заказа - не передан ID курьера")
    @Description("Проверка ошибки при принятии заказа без ID курьера")
    public void acceptOrderWithoutCourierIdTest() {
        createCourierAndOrderForTest();

        acceptOrderWithoutCourierId(track)
                .then()
                .statusCode(SC_BAD_REQUEST)
                .body("message", equalTo("Недостаточно данных для поиска"));
    }

    @Test
    @DisplayName("Принятие заказа - неверный ID курьера")
    @Description("Проверка ошибки при принятии заказа с неверным ID курьера")
    public void acceptOrderWithInvalidCourierIdTest() {
        createCourierAndOrderForTest();
        int invalidCourierId = 999999999;

        acceptOrderWithCourierId(track, invalidCourierId)
                .then()
                .statusCode(SC_NOT_FOUND)
                .body("message", equalTo("Курьера с таким id не существует"));
    }

    @Test
    @DisplayName("Принятие заказа - не передан номер заказа")
    @Description("Проверка ошибки при принятии заказа без номера заказа")
    public void acceptOrderWithoutOrderIdTest() {
        createCourierAndOrderForTest();

        given()
                .log().all()
                .queryParam("courierId", courierId)
                .when()
                .put(ACCEPT_ORDER_PATH + "/")
                .then()
                .log().all()
                .statusCode(SC_BAD_REQUEST)
                .body("message", equalTo("Недостаточно данных для поиска"));
    }

    @Test
    @DisplayName("Принятие заказа - неверный номер заказа")
    @Description("Проверка ошибки при принятии заказа с неверным номером заказа")
    public void acceptOrderWithInvalidOrderTest() {
        createCourierAndOrderForTest();

        int invalidOrderId = 99999999;

        acceptOrderWithCourierId(invalidOrderId, courierId)
                .then()
                .statusCode(SC_NOT_FOUND)
                .body("message", equalTo("Заказа с таким id не существует"));
    }
}
