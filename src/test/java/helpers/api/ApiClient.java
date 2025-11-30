package helpers.api;

import static config.AppConfigProvider.props;
import static io.restassured.RestAssured.given;

import io.qameta.allure.Step;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.Map;

public class ApiClient {

  @Step
  public Response get(int statusCode, String endpoint, Map<String, Object> queryParams,
      Object... pathParams) {
    return getSpec(statusCode)
        .queryParams(queryParams)
        .expect()
        .statusCode(statusCode)
        .when()
        .get(endpoint, pathParams);
  }

  @Step
  public Response get(String endpoint, Map<String, Object> queryParams, Object... pathParams) {
    return getSpec()
        .queryParams(queryParams)
        .expect()
        .when()
        .get(endpoint, pathParams);
  }

  private RequestSpecification getSpec(Integer statusCode) {
    return given()
        .accept(ContentType.JSON)
        .baseUri(props().stand())
        .filter(new AllureErrorLoggingFilter(statusCode))
        .then()
        .request();
  }

  private RequestSpecification getSpec() {
    return getSpec(null);
  }
}
