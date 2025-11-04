package com.example.api;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;

@QuarkusTest
public class GreetingResourceTest {

  @Test
  public void testPing() {
    given().when().get("/ping").then().statusCode(200).body(is("ok"));
  }
}
