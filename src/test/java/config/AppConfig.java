package config;

import org.aeonbits.owner.Config;
import org.aeonbits.owner.Config.Sources;


@Sources({
    "classpath:${STAND}.properties",
    "classpath:stand.properties"
})
public interface AppConfig extends Config {

  @Key("stand")
  String stand();
}
