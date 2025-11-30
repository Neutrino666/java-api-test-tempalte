package helpers.api;

import io.restassured.builder.ResponseBuilder;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.internal.RestAssuredResponseImpl;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

/**
 * Фильтр rest assured отображающий детальную информацию о запросе только если код ответа:<br/>
 * 1. statusCode != ожидаемому
 * 2. ожидаемый statusCode отсутствует и он >= 400
 */
public class AllureErrorLoggingFilter implements Filter {

  private final Integer status;

  public AllureErrorLoggingFilter(Integer statusCode) {
    this.status = statusCode;
  }

  @Override
  public Response filter(FilterableRequestSpecification requestSpec,
      FilterableResponseSpecification responseSpec, FilterContext ctx) {
    Response response = ctx.next(requestSpec, responseSpec);
    final int statusCode = response.statusCode();
    boolean isNeedCustomFilter = status != null
        ? statusCode != status
        : statusCode >= 400;
    return isNeedCustomFilter ? new AllureRestAssuredFilter().filter(requestSpec, response)
        : cloneResponseIfNeeded(response, response.asByteArray());
  }

  private Response cloneResponseIfNeeded(Response response, byte[] responseAsString) {
    if (responseAsString != null && response instanceof RestAssuredResponseImpl
        && !((RestAssuredResponseImpl) response).getHasExpectations()) {
      final Response build = new ResponseBuilder().clone(response).setBody(responseAsString)
          .build();
      ((RestAssuredResponseImpl) build).setHasExpectations(true);
      return build;
    }
    return response;
  }
}