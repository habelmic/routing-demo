package com.mhabel.routing.client;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import com.mhabel.model.Country;

import tools.jackson.databind.json.JsonMapper;

class CountryDataClientTest {

	private static final String COUNTRIES_PATH = "/countries.json";

	@RegisterExtension
	static WireMockExtension wireMock = WireMockExtension.newInstance().build();

	@Test
	void fetchCountries_parsesJsonServedAsTextPlain() {
		wireMock.stubFor(get(urlEqualTo(COUNTRIES_PATH))
				.willReturn(aResponse()
						.withStatus(200)
						.withHeader("Content-Type", "text/plain; charset=utf-8")
						.withBody("""
								[
								  {"cca3":"CZE","borders":["AUT"]},
								  {"cca3":"AUT","borders":["CZE","ITA"]},
								  {"cca3":"ITA","borders":["AUT"]}
								]
								""")));

		CountryDataClient client = new CountryDataClient(
				JsonMapper.builder().build(),
				wireMock.baseUrl() + COUNTRIES_PATH);

		assertThat(client.fetchCountries()).containsExactly(
				new Country("CZE", List.of("AUT")),
				new Country("AUT", List.of("CZE", "ITA")),
				new Country("ITA", List.of("AUT")));
	}

	@Test
	void fetchCountries_throwsWhenResponseBodyIsEmpty() {
		wireMock.stubFor(get(urlEqualTo(COUNTRIES_PATH))
				.willReturn(aResponse()
						.withStatus(200)
						.withHeader("Content-Type", "text/plain; charset=utf-8")
						.withBody("")));

		CountryDataClient client = new CountryDataClient(
				JsonMapper.builder().build(),
				wireMock.baseUrl() + COUNTRIES_PATH);

		assertThatThrownBy(client::fetchCountries)
				.isInstanceOf(IllegalStateException.class)
				.hasMessageContaining("Failed to load country data");
	}

	@Test
	void fetchCountries_throwsWhenJsonIsMalformed() {
		wireMock.stubFor(get(urlEqualTo(COUNTRIES_PATH))
				.willReturn(aResponse()
						.withStatus(200)
						.withHeader("Content-Type", "text/plain; charset=utf-8")
						.withBody("not json")));

		CountryDataClient client = new CountryDataClient(
				JsonMapper.builder().build(),
				wireMock.baseUrl() + COUNTRIES_PATH);

		assertThatThrownBy(client::fetchCountries)
				.isInstanceOf(IllegalStateException.class)
				.hasMessageContaining("Failed to parse country data");
	}
}
