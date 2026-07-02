package me.pann.tearrow.dearrow;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Optional;

public class DeArrowClient {
	private final HttpClient client;
	private static final Logger logger = LoggerFactory.getLogger(DeArrowClient.class);

	public DeArrowClient() {
		client = HttpClient.newHttpClient();
	}

	public Optional<String> findTitle(String videoId) {
		Optional<URI> queryUri = buildUri(videoId);
		if (queryUri.isEmpty()) {
			return Optional.empty();
		}

		return queryTitle(queryUri.get());
	}

	private Optional<URI> buildUri(String videoId) {
		try {
			return Optional.of(new URI("https://sponsor.ajay.app/api/branding?videoID=" + videoId));
		} catch (java.net.URISyntaxException _) {
			// Ignore invalid URIs (likely due to invalid video IDs)
			return Optional.empty();
		}
	}

	private Optional<String> queryTitle(URI uri) {
		HttpRequest request = HttpRequest.newBuilder().uri(uri).timeout(Duration.ofSeconds(10)).build();
		HttpResponse<String> response;

		try {
			response = client.send(request, HttpResponse.BodyHandlers.ofString());
		} catch (IOException e) {
			logger.warn("IOException occurred while sending request to DeArrow API", e);
			return Optional.empty();
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			logger.warn("Request to DeArrow API was interrupted", e);
			return Optional.empty();
		}

		if (response.statusCode() != 200) {
			return Optional.empty();
		}

		String responseBody = response.body();

		try {
			return parseTitle(new JSONObject(responseBody));
		} catch (JSONException e) {
			logger.error("DeArrow API response body is not valid JSON. {}", responseBody, e);
			System.exit(1);
			return Optional.empty();
		}
	}

	private Optional<String> parseTitle(JSONObject responseJson) {
		try {
			if (!responseJson.has("titles")) {
				return Optional.empty();
			}
			JSONArray titles = responseJson.getJSONArray("titles");
			if (titles.isEmpty()) {
				return Optional.empty();
			}
			JSONObject firstTitle = titles.getJSONObject(0);

			String title = firstTitle.getString("title");
			boolean original = firstTitle.getBoolean("original");
			int votes = firstTitle.getInt("votes");
			boolean locked = firstTitle.getBoolean("locked");

			if (!original && (locked || votes >= 0)) {
				return Optional.of(title);
			} else {
				return Optional.empty();
			}
		} catch (JSONException e) {
			logger.error("Error parsing JSON from DeArrow API response, DeArrow API response may have changed. {}", responseJson, e);
			System.exit(1);
			return Optional.empty();
		}
	}
}