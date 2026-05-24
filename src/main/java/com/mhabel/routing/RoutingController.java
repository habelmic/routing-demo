package com.mhabel.routing;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.mhabel.model.RouteResponse;

import jakarta.validation.constraints.Pattern;

@RestController
@Validated
public class RoutingController {

	static final String COUNTRY_CODE_PATTERN = "[A-Za-z]{3}";
	static final String COUNTRY_CODE_MESSAGE = "Country code must be exactly 3 letters";

	private final RoutingService routingService;

	public RoutingController(RoutingService routingService) {
		this.routingService = routingService;
	}

	@GetMapping("/routing/{origin}/{destination}")
	public RouteResponse route(
			@PathVariable @Pattern(regexp = COUNTRY_CODE_PATTERN, message = COUNTRY_CODE_MESSAGE) String origin,
			@PathVariable @Pattern(regexp = COUNTRY_CODE_PATTERN, message = COUNTRY_CODE_MESSAGE) String destination) {
		return new RouteResponse(routingService.findRoute(origin, destination));
	}
}
