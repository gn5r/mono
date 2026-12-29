package jp.co.monocrea.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;

import io.quarkus.test.junit.QuarkusIntegrationTest;
import io.restassured.http.ContentType;
import jp.co.monocrea.entity.User;
import org.junit.jupiter.api.Test;

@QuarkusIntegrationTest
public class UserResourceIT {

  @Test
  public void testGetOne() {
    given().when().get("/users/1").then().statusCode(200).body("id", equalTo(1));
  }

  @Test
  public void testGetOneNotFound() {
    given().when().get("/users/0").then().statusCode(404).body("error", equalTo("Not Found"));
  }

  @Test
  public void testSearchAll() {
    given()
        .when()
        .get("/users")
        .then()
        .statusCode(200)
        .body("$", hasSize(20))
        .body("[0].id", equalTo(1))
        .body("[0].name", equalTo("Alice"))
        .body("[19].id", equalTo(20));
  }

  @Test
  public void testSearchByName() {
    given()
        .queryParam("name", "ali")
        .when()
        .get("/users")
        .then()
        .statusCode(200)
        .body("$", hasSize(1))
        .body("[0].id", equalTo(1))
        .body("[0].name", equalTo("Alice"));
  }

  @Test
  public void testSearchEmpty() {
    given()
        .queryParam("_page", 1)
        .queryParam("name", "notexist")
        .when()
        .get("/users")
        .then()
        .statusCode(200)
        .body("$", hasSize(0));
  }

  @Test
  public void testSearchSortDesc() {
    given()
        .queryParam("_sort", "-id")
        .when()
        .get("/users")
        .then()
        .statusCode(200)
        .body("[0].id", equalTo(20))
        .body("[19].id", equalTo(1));
  }

  @Test
  public void testSearchWithPagination() {
    given()
        .queryParam("_page", 2)
        .queryParam("_per_page", 5)
        .when()
        .get("/users")
        .then()
        .statusCode(200)
        .body("first", equalTo(1))
        .body("prev", equalTo(1))
        .body("next", equalTo(3))
        .body("last", equalTo(4))
        .body("pages", equalTo(4))
        .body("items", equalTo(20))
        .body("data", hasSize(5))
        .body("data[0].id", equalTo(6));
  }

  @Test
  public void testCreate() {
    try {
      given()
          .contentType(ContentType.JSON)
          .body(new User(21, "Uma"))
          .when()
          .post("/users")
          .then()
          .statusCode(201)
          .body("id", equalTo(21))
          .body("name", equalTo("Uma"));
    } finally {
      given().when().delete("/users/21");
    }
  }

  @Test
  public void testCreateIdIsNull() {
    given()
        .contentType(ContentType.JSON)
        .body(new User(null, "Uma"))
        .when()
        .post("/users")
        .then()
        .statusCode(400)
        .body("error", equalTo("ID is null"));
  }

  @Test
  public void testCreateAlreadyExists() {
    given()
        .contentType(ContentType.JSON)
        .body(new User(1, "Duplicate"))
        .when()
        .post("/users")
        .then()
        .statusCode(400)
        .body("error", equalTo("Already exists"));
  }

  @Test
  public void testUpdate() {
    try {
      given()
          .contentType(ContentType.JSON)
          .body(new User(1, "Alice in WonderLand"))
          .when()
          .put("/users/1")
          .then()
          .statusCode(200)
          .body("id", equalTo(1))
          .body("name", equalTo("Alice in WonderLand"));
    } finally {
      given().contentType(ContentType.JSON).body(new User(1, "Alice")).when().put("/users/1");
    }
  }

  @Test
  public void testUpdateNotFound() {
    given()
        .contentType(ContentType.JSON)
        .body(new User(0, "notexist"))
        .when()
        .put("/users/0")
        .then()
        .statusCode(404)
        .body("error", equalTo("Not Found"));
  }

  @Test
  public void testDelete() {
    try {
      given()
          .when()
          .delete("/users/1")
          .then()
          .statusCode(200)
          .body("id", equalTo(1))
          .body("name", equalTo("Alice"));
    } finally {
      given().contentType(ContentType.JSON).body(new User(1, "Alice")).when().post("/users");
    }
  }

  @Test
  public void testDeleteNotFound() {
    given().when().delete("/users/0").then().statusCode(404).body("error", equalTo("Not Found"));
  }
}
