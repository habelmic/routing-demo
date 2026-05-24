package com.mhabel.routing;

import static org.mockito.Mockito.when;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import com.mhabel.model.Country;
import com.mhabel.routing.client.CountryDataClient;

@SpringBootTest
class RoutingApplicationTests {

	@Autowired
	private RoutingService routingService;

	@Test
	void findRoute_resolvesRouteWithStubbedCountryData() {
		assertThat(routingService.findRoute("CZE", "ITA")).containsExactly("CZE", "AUT", "ITA");
	}

	@TestConfiguration
	static class StubCountryDataClient {

		@Bean
		@Primary
		CountryDataClient countryDataClient() {
			CountryDataClient client = org.mockito.Mockito.mock(CountryDataClient.class);
			when(client.fetchCountries()).thenReturn(List.of(
					new Country("CZE", List.of("AUT")),
					new Country("AUT", List.of("CZE", "ITA")),
					new Country("ITA", List.of("AUT"))));
			return client;
		}
	}
}
