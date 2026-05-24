package com.mhabel.routing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.mhabel.exception.InvalidCountryException;
import com.mhabel.exception.RouteNotFoundException;
import com.mhabel.routing.RoutingService.GraphData;

class RoutingServiceTest {

	private RoutingService routingService;

	@BeforeEach
	void setUp() {
		Map<String, Set<String>> adjacency = new HashMap<>();
		putEdge(adjacency, "CZE", "AUT");
		putEdge(adjacency, "AUT", "ITA");
		putEdge(adjacency, "CUB", "HTI");
		putEdge(adjacency, "USA", "CAN");

		routingService = new RoutingService(new GraphData(
				Map.copyOf(adjacency),
				Set.of("CZE", "AUT", "ITA", "CUB", "HTI", "USA", "CAN")));
	}

	@Test
	void findRoute_returnsShortestLandRoute() {
		assertThat(routingService.findRoute("CZE", "ITA")).containsExactly("CZE", "AUT", "ITA");
	}

	@Test
	void findRoute_isCaseInsensitive() {
		assertThat(routingService.findRoute("cze", "ita")).containsExactly("CZE", "AUT", "ITA");
	}

	@Test
	void findRoute_returnsSingleCountryWhenOriginEqualsDestination() {
		assertThat(routingService.findRoute("CZE", "CZE")).containsExactly("CZE");
	}

	@Test
	void findRoute_throwsWhenNoLandRouteExists() {
		assertThatThrownBy(() -> routingService.findRoute("CUB", "USA"))
				.isInstanceOf(RouteNotFoundException.class)
				.hasMessageContaining("CUB")
				.hasMessageContaining("USA");
	}

	@Test
	void findRoute_throwsWhenOriginCountryIsUnknown() {
		assertThatThrownBy(() -> routingService.findRoute("XXX", "ITA"))
				.isInstanceOf(InvalidCountryException.class)
				.hasMessageContaining("XXX");
	}

	@Test
	void findRoute_throwsWhenDestinationCountryIsUnknown() {
		assertThatThrownBy(() -> routingService.findRoute("CZE", "ZZZ"))
				.isInstanceOf(InvalidCountryException.class)
				.hasMessageContaining("ZZZ");
	}

	private static void putEdge(Map<String, Set<String>> adjacency, String left, String right) {
		adjacency.computeIfAbsent(left, ignored -> new HashSet<>()).add(right);
		adjacency.computeIfAbsent(right, ignored -> new HashSet<>()).add(left);
	}
}
