/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mrg.propertyweb.base;

import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.exceptions.PersistanceApiFailedException;
import com.mrg.propertyweb.util.DataUtil;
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

    public JsonObject getNearbyLocation(double latitude, double longitude) throws CustomException {
        String url = DataUtil.GOOGLE_API_URL + "place/nearbysearch/json?location=" + latitude + "," + longitude + "&rankby=distance&type=locality&key=" + DataUtil.GOOGLE_API_KEY;
        String resultData = "";
        JsonObject result = null;
        int statusCode;
        try {
            // Create the HTTP client and request
            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(5, TimeUnit.MINUTES)
                    .readTimeout(5, TimeUnit.MINUTES)
                    .build();

            Request request = new Request.Builder()
                    .url(url)
                    .get()
                    .build();

            // Make the HTTP request and handle the response
            try (Response response = client.newCall(request).execute()) {
                statusCode = response.code();
                if (response.body() != null) {
                    resultData = response.body().string();
                }
                if (response.isSuccessful()) {
                    if (statusCode == 200) {
                        JsonObject res = new JsonObject(resultData);
                        if (res.containsKey("results")) {
                            System.out.println("success");
                            result = new JsonObject(resultData);
                        } else {
                            throw new CustomException(result.getInteger("resultCode"), "Google API Exception", "API Failed", result.getString("resultDesc"));
                        }
                    }
                } else {
                    logger.error("Google api API : " + resultData);
                    throw new CustomException(statusCode, "Google API Exception", "API Failed", "Google Service API Exception.");
                }

                logger.debug("Google api statusCode : " + statusCode);
                logger.debug("Google API : " + resultData);
            }

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new PersistanceApiFailedException("Google api failed: " + ex.getMessage());
        }
        return result;
    }

}
