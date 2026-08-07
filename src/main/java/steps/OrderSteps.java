package steps;

import io.qameta.allure.Step;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import model.OrderModel;

import static data.OrderData.*;
import static io.restassured.RestAssured.given;

public class OrderSteps {

    @Step("Создание заказа для {order.firstName} {order.lastName}")
    public static Response createOrder(OrderModel order) {
        return given()
                .log().all()
                .contentType(ContentType.JSON)
                .body(order)
                .when()
                .post(ORDER_PATH)
                .then()
                .log().all()
                .extract().response();
    }

    @Step("Получение списка всех закакзов")
    public static Response getOrders() {
        return given()
                .log().all()
                .when()
                .get(ORDER_PATH)
                .then()
                .log().all()
                .extract().response();
    }

    @Step("Принятие заказа с ID: {orderId} курьером с ID: {courierId}")
    public static Response acceptOrderWithCourierId(int orderId, int courierId) {
        return given()
                .log().all()
                .queryParam("courierId", courierId)
                .when()
                .put(ACCEPT_ORDER_PATH + "/" + orderId)
                .then()
                .log().all()
                .extract().response();
    }

    @Step("Принятие заказа без ID курьера (orderId: {orderId})")
    public static Response acceptOrderWithoutCourierId(int orderId) {
        return given()
                .log().all()
                .when()
                .put(ACCEPT_ORDER_PATH + "/" + orderId)
                .then()
                .log().all()
                .extract().response();
    }

    @Step("Получение заказа по track-номеру: {track}")
    public static Response getOrderByTrack(int track) {
        return given()
                .log().all()
                .queryParam("t", track)
                .when()
                .get(GET_ORDER_BY_TRACK_PATH)
                .then()
                .log().all()
                .extract().response();
    }

    @Step("Получение заказа без track-номера")
    public static Response getOrderWithoutTrack() {
        return given()
                .log().all()
                .when()
                .get(GET_ORDER_BY_TRACK_PATH)
                .then()
                .log().all()
                .extract().response();
    }

    @Step("Получение track-номера из ответа при создании заказа")
    public static int getTrackFromOrder(Response response) {
        return response.jsonPath().getInt("track");
    }

    @Step("Отмена заказа с ID: {orderId}")
    public static Response cancelOrder (int orderId) {
        return given()
                .log().all()
                .when()
                .put(CANCEL_ORDER_PATH + "/" + orderId)
                .then()
                .log().all()
                .extract().response();
    }

    @Step("Получение ID заказа по track-номеру: {track}")
    public static int getOrderIdByTrack(int track) {
        Response response = getOrderByTrack(track);
        if (response.statusCode() == 200) {
            return response.jsonPath().getInt("order.id");
        }
        return -1;
    }
}
