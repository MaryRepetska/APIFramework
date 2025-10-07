package user;

import base.BaseTest;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import requestDTO.ReqUserDTO;
import responseDTO.RespCreateUserDTO;

import static io.restassured.RestAssured.given;
import static java.lang.Thread.sleep;
import static utils.UserDataGenerator.generateRandomUser;

public class PetStoreUserTest extends BaseTest {

    private ReqUserDTO USER;
    private final ReqUserDTO UPDATE_USER_DATA = generateRandomUser();

    @BeforeClass
    public void createUserData() {
        USER = generateRandomUser();
    }

    @Test(priority = 1)
    public void createUserTest() throws InterruptedException {
        Response response = given()
                .log().all()
                .contentType(ContentType.JSON)
                .body(USER)
                .when()
                .post("/user")
                .then()
                .statusCode(200)
                .extract().response();
        response.prettyPrint();
        RespCreateUserDTO respCreateUserDTO = response.as(RespCreateUserDTO.class);

        Assert.assertEquals(respCreateUserDTO.getCode(), 200);
        Assert.assertEquals(respCreateUserDTO.getType(), "unknown");
        Assert.assertNotNull(respCreateUserDTO.getMessage());

        sleep(5000);

    }

    @Test(priority = 2)
    public void testLoginUser() throws InterruptedException {

        Response response = given()
                .log().all()
                .contentType(ContentType.JSON)
                .queryParam("username", USER.getUsername())
                .queryParam("password", USER.getPassword())
                .when()
                .get("/user/login")
                .then()
                .statusCode(200)
                .extract().response();
        response.prettyPrint();

        String message = response.jsonPath().getString("message");

        Assert.assertTrue(message.contains("logged in user session"));
        Assert.assertEquals(response.jsonPath().getInt("code"), 200);
        Assert.assertEquals(response.jsonPath().getString("type"), "unknown");

        sleep(5000);
    }

    @Test(priority = 3)
    public void getUserByUsernameTest() throws InterruptedException {
        Response response = given()
                .log().all()
                .contentType(ContentType.JSON)
                .when()
                .get("/user/" + USER.getUsername())
                .then()
                .statusCode(200)
                .extract().response();
        response.prettyPrint();

        Assert.assertEquals(response.jsonPath().getString("username"), USER.getUsername());
        Assert.assertEquals(response.jsonPath().getString("email"), USER.getEmail());

        sleep(5000);

    }

    @Test(priority = 4)
    public void getUpdateUser() throws InterruptedException {

        UPDATE_USER_DATA.setId(USER.getId());
        UPDATE_USER_DATA.setUsername(USER.getUsername());
        UPDATE_USER_DATA.setFirstName("UpdatedName");
        UPDATE_USER_DATA.setLastName("UpdatedLast");
        UPDATE_USER_DATA.setEmail("updated_" + USER.getEmail());
        UPDATE_USER_DATA.setPassword(USER.getPassword());
        UPDATE_USER_DATA.setPhone(USER.getPhone());
        UPDATE_USER_DATA.setUserStatus(USER.getUserStatus());

        Response response = given()
                .log().all()
                .contentType(ContentType.JSON)
                .body(UPDATE_USER_DATA)
                .when()
                .put("/user/" + UPDATE_USER_DATA.getUsername())
                .then()
                .statusCode(200)
                .extract().response();
        response.prettyPrint();

        Assert.assertEquals(response.jsonPath().getString("message"), String.valueOf(USER.getId()));

        sleep(10000);
    }

    @Test(priority = 5)
    public void verifyUpdateUser() throws InterruptedException {

        Response response = given()
                .log().all()
                .contentType(ContentType.JSON)
                .get("/user/" + USER.getUsername())
                .then()
                .statusCode(200)
                .extract().response();
        response.prettyPrint();

        Assert.assertEquals(response.jsonPath().getString("firstName"), UPDATE_USER_DATA.getFirstName(), "firstName не оновився");
        Assert.assertEquals(response.jsonPath().getString("lastName"), UPDATE_USER_DATA.getLastName());
        Assert.assertEquals(response.jsonPath().getString("email"), UPDATE_USER_DATA.getEmail());

        sleep(15000);
    }

    @Test(priority = 6)
    public void deleteUser() throws InterruptedException {

        Response response = given()
                .log().all()
                .contentType(ContentType.JSON)
                .when()
                .delete("/user/" + USER.getUsername())
                .then()
                .statusCode(200)
                .extract().response();
        response.prettyPrint();

        String message = (response.jsonPath().getString("message"));

        Assert.assertEquals(message, USER.getUsername());

        sleep(15000);

    }

    @Test(priority = 7)
    public void verifyUserDelete() throws InterruptedException {

        Response response = given()
                .log().all()
                .contentType(ContentType.JSON)
                .when()
                .get("/user/" + USER.getUsername())
                .then()
                .statusCode(404)
                .extract().response();
        response.prettyPrint();

        String message = (response.jsonPath().getString("message"));

        Assert.assertEquals(message, "User not found");

        sleep(15000);

    }

    @Test(priority = 8)
    public void logoutUser() {

        Response response = given()
                .log().all()
                .contentType(ContentType.JSON)
                .when()
                .get("/user/logout")
                .then()
                .statusCode(200)
                .extract().response();
        response.prettyPrint();

        String message = response.jsonPath().getString("message");

        Assert.assertNotNull(message);

    }

}