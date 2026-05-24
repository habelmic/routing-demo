package com.mhabel.routing.client;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.mhabel.model.Country;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
public class CountryDataClient {

	private final RestClient restClient;
	private final ObjectMapper objectMapper;
	private final String countriesUrl;

	public CountryDataClient(ObjectMapper objectMapper, @Value("${countries.data.url}") String countriesUrl) {
		this(RestClient.create(), objectMapper, countriesUrl);
	}

	CountryDataClient(RestClient restClient, ObjectMapper objectMapper, String countriesUrl) {
		this.restClient = restClient;
		this.objectMapper = objectMapper;
		this.countriesUrl = countriesUrl;
	}

	public List<Country> fetchCountries() {
		String json = restClient.get()
				.uri(countriesUrl)
				.retrieve()
				.body(String.class);

		if (json == null || json.isBlank()) {
			throw new IllegalStateException("Failed to load country data from " + countriesUrl);
		}

		try {
			Country[] countries = objectMapper.readValue(json, Country[].class);
			return List.copyOf(Arrays.asList(countries));
		}
		catch (JacksonException exception) {
			throw new IllegalStateException("Failed to parse country data from " + countriesUrl, exception);
		}
	}
}
