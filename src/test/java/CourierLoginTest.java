import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import model.CourierModel;
import model.LoginCredentialsModel;
import org.junit.After;

import org.junit.Test;

import static data.CourierData.*;
import static org.apache.http.HttpStatus.*;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static steps.CourierSteps.*;

public class CourierLoginTest extends BaseApiTest {
    private CourierModel courier;
    private Integer courierId;


    @After
    public void cleanUp() {
        if (courierId != null && courierId > 0) {
            deleteCourier(courierId);
        }
    }

    @Test
    @DisplayName("Логин курьера - успешный")
    @Description("Проверка успешной авторизации курьера")
    public void loginCourierSuccessTest() {
        courier = new CourierModel(LOGIN, PASSWORD, FIRSTNAME);
        createCourier(courier);
        courierId = getCourierId(courier);

        loginCourier(courier)
                .then()
                .statusCode(SC_OK)
                .body("id", notNullValue());
    }

    @Test
    @DisplayName("Логин курьера - неверный логин")
    @Description("Проверка ошибки при авторизации с неверным логином")
    public void loginCourierWrongLoginTest() {
        LoginCredentialsModel wrongLogin = new LoginCredentialsModel("wrongLogin", PASSWORD);

        loginCourier(wrongLogin)
                .then()
                .statusCode(SC_NOT_FOUND)
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @DisplayName("Логин курьера - неверный пароль")
    @Description("Проверка ошибки при авторизации с неверным паролем")
    public void loginCourierWrongPasswordTest() {
        courier = new CourierModel(LOGIN, PASSWORD, FIRSTNAME);
        createCourier(courier);
        courierId = getCourierId(courier);

        LoginCredentialsModel wrongPassword = new LoginCredentialsModel(LOGIN, "wrongPassword");

        loginCourier(wrongPassword)
                .then()
                .statusCode(SC_NOT_FOUND)
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @DisplayName("Логин курьера - отсутствует логин")
    @Description("Проверка ошибки при авторизации без логина")
    public void loginCourierWithoutLoginTest() {
        LoginCredentialsModel withoutLogin = new LoginCredentialsModel(null, PASSWORD);

        loginCourier(withoutLogin)
                .then()
                .statusCode(SC_BAD_REQUEST)
                .body("message", equalTo("Недостаточно данных для входа"));
    }

    @Test
    @DisplayName("логин курьера - отсутствует пароль")
    @Description("Проверка ошибки при авторизации без пароля")
    public void loginCourierWithoutPasswordTest() {
        LoginCredentialsModel withoutPassword = new LoginCredentialsModel(LOGIN, null);

        loginCourier(withoutPassword)
                .then()
                .statusCode(SC_BAD_REQUEST)
                .body("message", equalTo("Недостаточно данных для входа"));
    }

    @Test
    @DisplayName("Логин курьера - несуществующий пользователь")
    @Description("Проверка ошибки при авторизации несуществующего пользователя")
    public void loginCourierNonExistentTest() {
        LoginCredentialsModel nonExistent = new LoginCredentialsModel("nonexistent_" + System.currentTimeMillis(), PASSWORD);

        loginCourier(nonExistent)
                .then()
                .statusCode(SC_NOT_FOUND)
                .body("message", equalTo("Учетная запись не найдена"));
    }

}
