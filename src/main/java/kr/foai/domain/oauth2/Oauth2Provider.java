package kr.foai.domain.oauth2;

import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.Locale;

public enum Oauth2Provider {
    GOOGLE;

    @JsonCreator
    public static Oauth2Provider from(String value) {
        return Oauth2Provider.valueOf(value.toUpperCase(Locale.ROOT));
    }
}