package helpers.api;

import static io.qameta.allure.attachment.http.HttpRequestAttachment.Builder.create;
import static java.util.Optional.ofNullable;

import io.qameta.allure.attachment.DefaultAttachmentProcessor;
import io.qameta.allure.attachment.FreemarkerAttachmentRenderer;
import io.qameta.allure.attachment.http.HttpRequestAttachment;
import io.qameta.allure.attachment.http.HttpResponseAttachment;
import io.qameta.allure.attachment.http.HttpResponseAttachment.Builder;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.internal.NameAndValue;
import io.restassured.internal.support.Prettifier;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

// Фильтр rest assured
public class AllureRestAssuredFilter implements Filter {
  private static final String HIDDEN_PLACEHOLDER = "[ BLACKLISTED ]";

  private String requestTemplatePath = "http-request.ftl";
  private String responseTemplatePath = "http-response.ftl";
  private String requestAttachmentName = "Request";
  private String responseAttachmentName;


  public AllureRestAssuredFilter setRequestTemplate(final String templatePath) {
    this.requestTemplatePath = templatePath;
    return this;
  }

  public AllureRestAssuredFilter setResponseTemplate(final String templatePath) {
    this.responseTemplatePath = templatePath;
    return this;
  }

  public AllureRestAssuredFilter setRequestAttachmentName(final String requestAttachmentName) {
    this.requestAttachmentName = requestAttachmentName;
    return this;
  }

  public AllureRestAssuredFilter setResponseAttachmentName(final String responseAttachmentName) {
    this.responseAttachmentName = responseAttachmentName;
    return this;
  }

  public Response filter(final FilterableRequestSpecification requestSpec,
      final Response response) {
    final Prettifier prettifier = new Prettifier();
    final String url = requestSpec.getURI();

    final Set<String> hiddenHeaders = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
    hiddenHeaders.addAll(
        Objects.requireNonNull(requestSpec.getConfig().getLogConfig().blacklistedHeaders()));

    final HttpRequestAttachment.Builder requestAttachmentBuilder = create(requestAttachmentName,
        url)
        .setMethod(requestSpec.getMethod())
        .setHeaders(toMapConverter(requestSpec.getHeaders(), hiddenHeaders))
        .setCookies(toMapConverter(requestSpec.getCookies(), new HashSet<>()));

    if (Objects.nonNull(requestSpec.getBody())) {
      requestAttachmentBuilder.setBody(prettifier.getPrettifiedBodyIfPossible(requestSpec));
    }

    if (Objects.nonNull(requestSpec.getFormParams())) {
      requestAttachmentBuilder.setFormParams(requestSpec.getFormParams());
    }

    final HttpRequestAttachment requestAttachment = requestAttachmentBuilder.build();

    new DefaultAttachmentProcessor().addAttachment(
        requestAttachment,
        new FreemarkerAttachmentRenderer(requestTemplatePath)
    );

    final String attachmentName = ofNullable(responseAttachmentName)
        .orElse(response.getStatusLine());

    final HttpResponseAttachment responseAttachment = Builder.create(attachmentName)
        .setResponseCode(response.getStatusCode())
        .setHeaders(toMapConverter(response.getHeaders(), hiddenHeaders))
        .setBody(prettifier.getPrettifiedBodyIfPossible(response, response.getBody()))
        .build();

    new DefaultAttachmentProcessor().addAttachment(
        responseAttachment,
        new FreemarkerAttachmentRenderer(responseTemplatePath)
    );

    return response;
  }

  @Override
  public Response filter(FilterableRequestSpecification requestSpec,
      FilterableResponseSpecification responseSpec, FilterContext ctx) {
    Response response = ctx.next(requestSpec, responseSpec);
    return filter(requestSpec, response);
  }

  private static Map<String, String> toMapConverter(final Iterable<? extends NameAndValue> items,
      final Set<String> toHide) {
    final Map<String, String> result = new HashMap<>();
    items.forEach(h -> result.put(h.getName(),
        toHide.contains(h.getName()) ? HIDDEN_PLACEHOLDER : h.getValue()));
    return result;
  }
}
