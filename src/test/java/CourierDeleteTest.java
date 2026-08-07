import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import model.CourierModel;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static data.CourierData.*;
import static io.restassured.RestAssured.given;
import static org.apache.http.HttpStatus.*;
import static org.hamcrest.Matchers.equalTo;
import static steps.CourierSteps.*;

public class CourierDeleteTest extends BaseApiTest {
    private Integer courierId;

    @Before
    public void init() {
        courierId = null;
    }

    @After
    public void cleanUp() {
        if (courierId != null && courierId > 0) {
            deleteCourier(courierId);
        }
    }

    @Test
    @DisplayName("Удаление курьера - успешный запрос возвращает ok: true")
    @Description("Проверка, что успешный запрос на удаление возвращает ok: true")
    public  void deleteCourierSuccessTest() {
        CourierModel courier = new CourierModel(LOGIN, PASSWORD, FIRSTNAME);
        createCourier(courier);
        courierId = getCourierId(courier);

        deleteCourier(courierId)
                .then()
                .statusCode(SC_OK)
                .body("ok", equalTo(true));

        courierId = null;
    }

    @Test
    @DisplayName("Удаление курьера - запрос без ID возвращает ошибку")
    @Description("Проверка ошибки при удалении курьера без ID")
    public void deleteCourierWithoutIdTest() {
        given()
                .log().all()
                .when()
                .delete(COURIER_CREATE_PATH)
                .then()
                .log().all()
                .statusCode(SC_BAD_REQUEST)
                .body("message", equalTo("Недостаточно данных для удаления курьера"));
    }

    @Test
    @DisplayName("Удаление курьера - несуществующий ID возвращает ошибку")
    @Description("Проверка ошибки при удалении курьера с несуществующим ID")
    public void deleteCourierWithInvalidIdTest() {
        int invalidId = 999999999;

        deleteCourier(invalidId)
                .then()
                .statusCode(SC_NOT_FOUND)
                .body("message", equalTo("Курьера с таким id нет."));
    }
}
