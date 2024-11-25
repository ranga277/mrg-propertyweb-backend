package com.mrg.propertyweb.base;

import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.exceptions.PersistanceApiFailedException;
import com.mrg.propertyweb.util.DataUtil;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import java.util.concurrent.TimeUnit;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 *
 * @author Yohan
 */
public class GoogleApiManager {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());

    public JsonArray getNearbyLocation(double latitude, double longitude, String type) throws CustomException {
        if (type == null || type.isEmpty()) {
            type = "locality";
        }

        String url = DataUtil.GOOGLE_API_URL + "place/nearbysearch/json?location=" + latitude + "," + longitude
                + "&rankby=distance&type=" + type + "&key=" + DataUtil.GOOGLE_API_KEY;

        JsonArray result = new JsonArray();
        int statusCode;

        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(5, TimeUnit.MINUTES)
                .readTimeout(5, TimeUnit.MINUTES)
                .build();

        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();

        try (Response response = client.newCall(request).execute()) {
            statusCode = response.code();

            if (response.body() == null) {
                logger.error("Response body is null for URL: " + url);
                throw new CustomException(statusCode, "Google API Exception", "Empty Response", "Response body is null.");
            }

            String resultData = response.body().string();

            if (!response.isSuccessful()) {
                logger.error("Google API call failed: " + resultData);
                throw new CustomException(statusCode, "Google API Exception", "API Failed", "Google Service API Exception.");
            }

            if (statusCode == 200) {
                JsonObject res = new JsonObject(resultData);

                if (!res.containsKey("results")) {
                    logger.error("Response does not contain 'results': " + resultData);
                    throw new CustomException(statusCode, "Google API Exception", "Invalid Response", "Missing 'results' key.");
                }

                JsonArray resultsArray = res.getJsonArray("results");

                if (resultsArray.isEmpty()) {
                    logger.warn("No nearby locations found.");
                    throw new CustomException(statusCode, "Google API Exception", "No Results Found", "No nearby locations found.");
                }

                for (Object item : resultsArray) {
                    if (!(item instanceof JsonObject)) {
                        logger.warn("Unexpected item type in results array.");
                        continue;
                    }

                    JsonObject jsonObject = (JsonObject) item;
                    JsonObject location = new JsonObject();

                    location.put("name", jsonObject.getString("name", ""));
                    JsonObject geometry = jsonObject.getJsonObject("geometry", new JsonObject());
                    JsonObject locationData = geometry.getJsonObject("location", new JsonObject());

                    location.put("longitude", locationData.getDouble("lng", 0.0));
                    location.put("latitude", locationData.getDouble("lat", 0.0));

                    result.add(location);
                }
            } else {
                logger.error("Unexpected status code: " + statusCode + " with response: " + resultData);
                throw new CustomException(statusCode, "Google API Exception", "Unexpected Status Code", "API returned an unexpected status code.");
            }

            logger.debug("Google API response processed successfully.");
        } catch (CustomException ex) {
            logger.error("Custom exception occurred: " + ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error("Unhandled exception: " + ex.getMessage());
            throw new PersistanceApiFailedException("Google API request failed: " + ex.getMessage());
        }

        return result;
    }

}
