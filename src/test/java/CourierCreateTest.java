import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.matcher.ResponseAwareMatcher;
import io.restassured.response.Response;
import model.CourierModel;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static data.CourierData.*;
import static org.apache.http.HttpStatus.*;
import static org.hamcrest.Matchers.equalTo;
import static steps.CourierSteps.*;

public class CourierCreateTest extends BaseApiTest {
    private CourierModel courier;
    private Integer courierId;

    @Before
    public void init() {
        courier = new  CourierModel(LOGIN, PASSWORD, FIRSTNAME);
        courierId = null;
    }

    @After
    public void cleanUp() {
        if (courierId != null && courierId > 0) {
            deleteCourier(courierId);
        }
    }

    @Test
    @DisplayName("Создание курьера - успешный запрос")
    @Description("Проверка успешного создания курьера с валидными данными")
    public void createCourierSuccessTest() {
        createCourier(courier)
                .then()
                .statusCode(SC_CREATED)
                .body("ok", equalTo(true));
    }

    @Test
    @DisplayName("Создание курьера - дублирование")
    @Description("Проверка невозможности создать двух одинаковых курьеров")
    public void createDuplicateCourierTest() {
        createCourier(courier);
        courierId = getCourierId(courier);

        createCourier(courier)
                .then()
                .statusCode(SC_CONFLICT)
                .body("message", equalTo("Этот логин уже используется. Попробуйте другой."));
    }

    @Test
    @DisplayName("Создание курьера - отсутствует логин")
    @Description("Проверка ошибки при создании курьера без логина")
    public void createCourierWithoutLoginTest() {
        CourierModel courierWithoutLogin = new CourierModel(null, PASSWORD, FIRSTNAME);

        createCourier(courierWithoutLogin)
                .then()
                .statusCode(SC_BAD_REQUEST)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @DisplayName("Создание курьера - отсутствует пароль")
    @Description("Проверка ошибки при создании курьера без пароля")
    public void createCourierWithoutPasswordTest() {
        CourierModel courierWithoutPassword = new CourierModel(LOGIN, null, FIRSTNAME);

        createCourier(courierWithoutPassword)
                .then()
                .statusCode(SC_BAD_REQUEST)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));

    }

    @Test
    @DisplayName("Создание курьера - существующий логин")
    @Description("Проверка ошибки при создании курьера с уже существующим логином ")
    public void createCourierWithExistingLoginTest() {
        createCourier(courier);
        courierId = getCourierId(courier);

        CourierModel existingLoginCourier = new CourierModel(LOGIN, "anotherpassword", "Another");

        createCourier(existingLoginCourier)
                .then()
                .statusCode(SC_CONFLICT)
                .body("message", equalTo("Этот логин уже используется. Попробуйте другой."));
    }
}
