package com.mhabel.routing;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mhabel.exception.InvalidCountryException;
import com.mhabel.exception.RouteNotFoundException;
import com.mhabel.model.Country;
import com.mhabel.routing.client.CountryDataClient;

@Service
public class RoutingService {

	private final Map<String, Set<String>> graph;
	private final Set<String> countryCodes;

	@Autowired
	public RoutingService(CountryDataClient countryDataClient) {
		this(buildGraph(countryDataClient.fetchCountries()));
	}

	RoutingService(GraphData graphData) {
		this.graph = graphData.adjacency();
		this.countryCodes = graphData.countryCodes();
	}

	public List<String> findRoute(String origin, String destination) {
		String from = origin.toUpperCase();
		String to = destination.toUpperCase();

		validateCountry(from);
		validateCountry(to);

		if (from.equals(to)) {
			return List.of(from);
		}

		Queue<String> queue = new ArrayDeque<>();
		Map<String, String> parent = new HashMap<>();
		Set<String> visited = new HashSet<>();

		queue.add(from);
		visited.add(from);

		while (!queue.isEmpty()) {
			String current = queue.remove();

			for (String neighbor : graph.getOrDefault(current, Set.of())) {
				if (visited.add(neighbor)) {
					parent.put(neighbor, current);

					if (neighbor.equals(to)) {
						return buildPath(from, to, parent);
					}

					queue.add(neighbor);
				}
			}
		}

		throw new RouteNotFoundException(from, to);
	}

	private void validateCountry(String countryCode) {
		if (!countryCodes.contains(countryCode)) {
			throw new InvalidCountryException(countryCode);
		}
	}

	private static List<String> buildPath(String origin, String destination, Map<String, String> parent) {
		List<String> path = new ArrayList<>();
		String current = destination;

		while (current != null) {
			path.add(current);
			current = parent.get(current);
		}

		Collections.reverse(path);
		return List.copyOf(path);
	}

	private static GraphData buildGraph(List<Country> countries) {
		Map<String, Set<String>> adjacency = new HashMap<>();
		Set<String> codes = new HashSet<>();

		for (Country country : countries) {
			String code = country.cca3();
			codes.add(code);
			adjacency.computeIfAbsent(code, ignored -> new HashSet<>());

			if (country.borders() != null) {
				for (String border : country.borders()) {
					adjacency.get(code).add(border);
					adjacency.computeIfAbsent(border, ignored -> new HashSet<>()).add(code);
				}
			}
		}

		return new GraphData(Map.copyOf(adjacency), Set.copyOf(codes));
	}

	record GraphData(Map<String, Set<String>> adjacency, Set<String> countryCodes) {
	}
}
