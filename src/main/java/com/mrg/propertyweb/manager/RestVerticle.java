package com.mrg.propertyweb.manager;

import com.mrg.propertyweb.exceptions.InvalidInputException;
import com.mrg.propertyweb.exceptions.ServerFailedException;
import com.mrg.propertyweb.util.DataUtil;
import com.mrg.propertyweb.vertx.util.ResponseBuilderUtil;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.Promise;
import io.vertx.core.http.HttpMethod;
import io.vertx.core.http.HttpServerResponse;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.RoutingContext;
import io.vertx.ext.web.handler.BodyHandler;
import io.vertx.ext.web.handler.CorsHandler;
import io.vertx.ext.web.handler.StaticHandler;
import io.vertx.servicediscovery.Record;
import io.vertx.servicediscovery.ServiceDiscovery;
import io.vertx.servicediscovery.ServiceDiscoveryOptions;
import io.vertx.servicediscovery.types.HttpEndpoint;
import java.io.File;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

public class RestVerticle extends AbstractVerticle {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    ServiceDiscovery discovery;

    @Override
    public void start(Promise<Void> startPromise) throws Exception {

        Router router = Router.router(vertx);
        //cors handler start
        Set<String> allowedHeaders = new HashSet<>();
        allowedHeaders.add("x-requested-with");
        allowedHeaders.add("Access-Control-Allow-Origin");
        allowedHeaders.add("origin");
        allowedHeaders.add("Content-Type");
        allowedHeaders.add("accept");
        allowedHeaders.add("X-PINGARUNER");
        allowedHeaders.add("Authorization");

        Set<HttpMethod> allowedMethods = new HashSet<>();
        allowedMethods.add(HttpMethod.GET);
        allowedMethods.add(HttpMethod.POST);
        allowedMethods.add(HttpMethod.OPTIONS);
        allowedMethods.add(HttpMethod.DELETE);
        allowedMethods.add(HttpMethod.PATCH);
        allowedMethods.add(HttpMethod.PUT);
        router.route().handler(CorsHandler.create("*").allowedHeaders(allowedHeaders).allowedMethods(allowedMethods));
        //cors handler end

        router.route().handler(BodyHandler.create());

        router.route("/*").handler(StaticHandler.create());
        router.get("/health").handler(this::handleHealth);
        router.get("/media").handler(this::getMedia);
        router.get("/recording").handler(this::getRecording);

        AccountHandler accountHandler = new AccountHandler(vertx, router);
        router.route().subRouter(accountHandler.getSubRouter());

        DocumentHandler documentHandler = new DocumentHandler(vertx, router);
        router.route().subRouter(documentHandler.getSubRouter());

        HouseHandler houseHandler = new HouseHandler(vertx, router);
        router.route().subRouter(houseHandler.getSubRouter());

        LandHandler ladHandler = new LandHandler(vertx, router);
        router.route().subRouter(ladHandler.getSubRouter());

        ApartmentUnitHandler apartmentHandler = new ApartmentUnitHandler(vertx, router);
        router.route().subRouter(apartmentHandler.getSubRouter());

        BuyerHandler buyerHandler = new BuyerHandler(vertx, router);
        router.route().subRouter(buyerHandler.getSubRouter());

        SellerHandler sellerHandler = new SellerHandler(vertx, router);
        router.route().subRouter(sellerHandler.getSubRouter());

        AgentHandler agentHandler = new AgentHandler(vertx, router);
        router.route().subRouter(agentHandler.getSubRouter());

        StaffHandler staffHandler = new StaffHandler(vertx, router);
        router.route().subRouter(staffHandler.getSubRouter());

        CommunicationTrailHandler communicationTrailHandler = new CommunicationTrailHandler(vertx, router);
        router.route().subRouter(communicationTrailHandler.getSubRouter());

        ApartmentProjectHandler apartmentProjectHandler = new ApartmentProjectHandler(vertx, router);
        router.route().subRouter(apartmentProjectHandler.getSubRouter());

        PropertyHandler propertyHandler = new PropertyHandler(vertx, router);
        router.route().subRouter(propertyHandler.getSubRouter());

        PublicApiHandler publicApiHandler = new PublicApiHandler(vertx, router);
        router.route().subRouter(publicApiHandler.getSubRouter());

        CommonHandler commonHandler = new CommonHandler(vertx, router);
        router.route().subRouter(commonHandler.getSubRouter());

        AppointmentHandler appointmentHandler = new AppointmentHandler(vertx, router);
        router.route().subRouter(appointmentHandler.getSubRouter());

        String discoveryAnounceAddress = config().getString("discovery.address", "propertyweb-services");
        String discoveryName = config().getString("discovery.name", "base");
        //init service discovery instance
        discovery = ServiceDiscovery.create(vertx,
                new ServiceDiscoveryOptions()
                        .setAnnounceAddress(discoveryAnounceAddress)
                        .setName(discoveryName)
                        .setBackendConfiguration(config()));

        String serviceHost = config().getString("service.host", "localhost");
        int port = config().getInteger("http.port", 8288);

        vertx.createHttpServer().requestHandler(router).listen(port, http -> {
            if (http.succeeded()) {
                startPromise.complete();
                String serviceName = "propertyweb";
                String serviceRoot = "/";
                String apiName = "propertyweb";
                publishHttpEndpoint(serviceHost, port, serviceName, serviceRoot, apiName);
            } else {
                startPromise.fail(http.cause());
            }
        });

    }

    private void publishHttpEndpoint(String serviceHost, int servicePort, String serviceName, String serviceRoot, String apiName) {
        //discovery record
        Record record = HttpEndpoint.createRecord(serviceName, serviceHost, servicePort, serviceRoot, new JsonObject().put("api.name", apiName));
        //publish the service
        discovery.publish(record, ar -> {
            if (ar.succeeded()) {
                logger.info("\"" + record.getName() + "\" successfully published!");
                //Record publishedRecord = ar.result();
            } else {
                // publication failed
                logger.error("publishing micro service api failed. name: " + apiName);
            }
            discovery.close();
        });

    }

    private void handleHealth(RoutingContext ctx) {
        try {
            JsonObject o = new JsonObject();
            o.put("time_stamp", Instant.now().getEpochSecond());
            o.put("version", "1.0.0.0");
            HttpServerResponse response = ctx.response();
            response.putHeader("content-type", "application/json").end(o.encodePrettily());

        } catch (Exception e) {
            ServerFailedException ex = new ServerFailedException(e.getMessage());
            ctx.response().setStatusCode(400)
                    .putHeader("content-type", "application/json")
                    .end(ResponseBuilderUtil.getFaultResponseContent(ex).encode());
        }
    }

    private void getMedia(RoutingContext ctx) {
        try {
            String mediaId = ctx.request().getParam("mediaId");

            if (mediaId == null) {
                throw new InvalidInputException("Invalid media id");
            }
            String type = ctx.request().getParam("type");
            if (type == null) {
                type = DataUtil.MEDIA_TYPE_FILE;
            }
            String thumb = ctx.request().getParam("thumb");
            boolean thumbBool = false;
            if (thumb != null) {
                thumbBool = Boolean.parseBoolean(thumb);
            }
            if (!type.toLowerCase().equals(DataUtil.MEDIA_TYPE_URL) && !type.toLowerCase().equals(DataUtil.MEDIA_TYPE_FILE)) {
                throw new InvalidInputException("Invalid return type");
            }

            String mediaPath = DataUtil.MEDIA_BASE_PATH + "/" + mediaId;
            if (thumbBool) {
                mediaPath += "/thumb";
            }
            File filePath = new File(mediaPath);
            if (filePath.isDirectory()) {
                File[] files = filePath.listFiles();

                if (files != null && files.length > 0) {

                    int fileCount = 0;
                    int dirCount = 0;

                    for (File file : files) {
                        if (file.isFile()) {
                            fileCount++;
                        } else if (file.isDirectory()) {
                            dirCount++;
                        }
                    }
                    if (fileCount > 1) {
                        HttpServerResponse response = ctx.response();
                        JsonObject result = new JsonObject();
                        JsonArray urls = new JsonArray();
                        for (File file : files) {
                            urls.add(file.getAbsolutePath());
                        }
                        result.put("mediaUrls", urls);
                        response.putHeader("content-type", "application/json").end(result.encodePrettily());

                    } else {
                        File file = files[0];
                        if (file.isFile()) {
                            HttpServerResponse response = ctx.response();
                            if (type.equals(DataUtil.MEDIA_TYPE_URL)) {
                                JsonObject result = new JsonObject();
                                result.put("mediaUrl", file.getAbsolutePath());
                                response.putHeader("content-type", "application/json").end(result.encodePrettily());
                            } else {
                                response.sendFile(file.getAbsolutePath());
                            }

                        } else {
                            ServerFailedException ex = new ServerFailedException("file not found");
                            ctx.response().setStatusCode(400)
                                    .putHeader("content-type", "application/json")
                                    .end(ResponseBuilderUtil.getFaultResponseContent(ex).encode());
                        }
                    }
                } else {
                    ServerFailedException ex = new ServerFailedException("file not found");
                    ctx.response().setStatusCode(400)
                            .putHeader("content-type", "application/json")
                            .end(ResponseBuilderUtil.getFaultResponseContent(ex).encode());
                }
            } else {
                ServerFailedException ex = new ServerFailedException("file not found");
                ctx.response().setStatusCode(400)
                        .putHeader("content-type", "application/json")
                        .end(ResponseBuilderUtil.getFaultResponseContent(ex).encode());
            }

        } catch (Exception e) {
            ServerFailedException ex = new ServerFailedException(e.getMessage());
            ctx.response().setStatusCode(400)
                    .putHeader("content-type", "application/json")
                    .end(ResponseBuilderUtil.getFaultResponseContent(ex).encode());
        }
    }

    private void getRecording(RoutingContext ctx) {
        try {
            String recording = ctx.request().getParam("recording");

            if (recording == null) {
                throw new InvalidInputException("Invalid recording");
            }

            String mediaPath = DataUtil.MEDIA_BASE_PATH + "/" + recording;
            File file = new File(mediaPath);
            if (file.isFile()) {
                HttpServerResponse response = ctx.response();
                response.sendFile(file.getAbsolutePath());

            } else {
                ServerFailedException ex = new ServerFailedException("file not found");
                ctx.response().setStatusCode(400)
                        .putHeader("content-type", "application/json")
                        .end(ResponseBuilderUtil.getFaultResponseContent(ex).encode());
            }

        } catch (Exception e) {
            ServerFailedException ex = new ServerFailedException(e.getMessage());
            ctx.response().setStatusCode(400)
                    .putHeader("content-type", "application/json")
                    .end(ResponseBuilderUtil.getFaultResponseContent(ex).encode());
        }
    }

}
