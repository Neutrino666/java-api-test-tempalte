package helpers.api;

import lombok.Getter;

@Getter
public enum Endpoints {
  // Pet
  PET_FIND_BY_STATUS("/pet/findByStatus"),
  ;

  private final String value;

  Endpoints(String value) {
    this.value = "/v2" + value;
  }
}
