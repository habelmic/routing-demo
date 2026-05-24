package com.mhabel.routing;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.mhabel.exception.InvalidCountryException;
import com.mhabel.exception.RestExceptionHandler;
import com.mhabel.exception.RouteNotFoundException;

@WebMvcTest(RoutingController.class)
@Import(RestExceptionHandler.class)
class RoutingControllerTest {

	@Autowired
	private org.springframework.test.web.servlet.MockMvc mockMvc;

	@MockitoBean
	private RoutingService routingService;

	@Test
	void route_returns200WithRouteWhenLandRouteExists() throws Exception {
		when(routingService.findRoute("CZE", "ITA")).thenReturn(List.of("CZE", "AUT", "ITA"));

		mockMvc.perform(get("/routing/CZE/ITA"))
				.andExpect(status().isOk())
				.andExpect(content().json("""
						{"route":["CZE","AUT","ITA"]}
						"""));
	}

	@Test
	void route_returns200WhenOriginEqualsDestination() throws Exception {
		when(routingService.findRoute("CZE", "CZE")).thenReturn(List.of("CZE"));

		mockMvc.perform(get("/routing/CZE/CZE"))
				.andExpect(status().isOk())
				.andExpect(content().json("""
						{"route":["CZE"]}
						"""));
	}

	@Test
	void route_returns400WhenNoLandRouteExists() throws Exception {
		when(routingService.findRoute("CUB", "USA"))
				.thenThrow(new RouteNotFoundException("CUB", "USA"));

		mockMvc.perform(get("/routing/CUB/USA"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("No land route found from CUB to USA"));
	}

	@Test
	void route_returns400WhenCountryCodeFormatIsInvalid() throws Exception {
		mockMvc.perform(get("/routing/AB/ITA"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value(RoutingController.COUNTRY_CODE_MESSAGE));
	}

	@Test
	void route_returns400WhenCountryCodeIsUnknown() throws Exception {
		when(routingService.findRoute("XXX", "ITA"))
				.thenThrow(new InvalidCountryException("XXX"));

		mockMvc.perform(get("/routing/XXX/ITA"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Unknown country code: XXX"));
	}
}
