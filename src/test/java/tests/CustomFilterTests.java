package tests;

import helpers.api.ApiClient;
import helpers.api.Endpoints;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

// Задача показать работу фильтра - AllureErrorLoggingFilter написанного 01/12/25
@DisplayName("Pet")
public class CustomFilterTests {
  private final ApiClient API = new ApiClient();
  private final Map<String, Object> QUERY = Map.of("status", "sold");
  private final String successEndpoint = Endpoints.PET_FIND_BY_STATUS.getValue();
  private final String failEndpoint = Endpoints.PET_FIND_BY_STATUS.getValue() + "1-=--/.";

  @Test
  @DisplayName("Find By Status Positive with param code")
  void getPetPositive() {
    API.get(200, successEndpoint, QUERY);
  }

  @Test
  @DisplayName("Find By Status Negative with param code")
  void getPetNegative() {
    API.get(404, failEndpoint, QUERY);
  }

  @Test
  @DisplayName("Find By Status Positive without param code")
  void getPetPositiveWithoutCode() {
    API.get(successEndpoint, QUERY);
  }

  @Test
  @DisplayName("Find By Status Negative without param code")
  void getPetNegativeWithoutCode() {
    API.get(failEndpoint, QUERY);
  }

  @Test
  @DisplayName("Find By Status - Fail with param code")
  void getPetFailedTest() {
    API.get(200, failEndpoint, QUERY);
  }
}
