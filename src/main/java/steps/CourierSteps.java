package steps;
import io.qameta.allure.Step;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import model.CourierModel;
import model.LoginCredentialsModel;

import static data.CourierData.COURIER_CREATE_PATH;
import static data.CourierData.COURIER_LOGIN_PATH;
import static io.restassured.RestAssured.given;

public class CourierSteps {

    @Step("Создание курьера с логином: {courier.login}")
    public static Response createCourier(CourierModel courier) {
        return given()
                .log().all()
                .contentType(ContentType.JSON)
                .body(courier)
                .when()
                .post(COURIER_CREATE_PATH)
                .then()
                .log().all()
                .extract().response();
    }


    @Step("Авторизация курьера с логином: {credentials.login}")
    public static Response loginCourier(LoginCredentialsModel credentials) {
        return given()
                .log().all()
                .contentType(ContentType.JSON)
                .body(credentials)
                .when()
                .post(COURIER_LOGIN_PATH)
                .then()
                .log().all()
                .extract().response();
    }

    @Step("Авторизация с данными курьера: {courier.login}")
    public static Response loginCourier(CourierModel courier) {
        LoginCredentialsModel credentials = new LoginCredentialsModel(courier.getLogin(), courier.getPassword());
        return loginCourier(credentials);
    }


    @Step("Получение ID курьера с логином: {courier.login}")
    public static int getCourierId(CourierModel courier) {
        Response response = loginCourier(courier);
        if (response.statusCode() == 200) {
            return response.jsonPath().getInt("id");
        }
        return -1;
    }

    @Step("Удаление курьера с ID: {courierId}")
    public static Response deleteCourier(int courierId) {
        return given()
                .log().all()
                .when()
                .delete(COURIER_CREATE_PATH + "/" + courierId)
                .then()
                .log().all()
                .extract().response();
    }
}
