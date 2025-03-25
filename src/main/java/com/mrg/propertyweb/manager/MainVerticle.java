package com.mrg.propertyweb.manager;

import com.mrg.propertyweb.dbmanager.DBManager;
import com.mrg.propertyweb.dbmanager.DatabaseConfig;
import com.mrg.propertyweb.util.DataUtil;
import com.mrg.propertyweb.vertx.util.VerticleDeployHelper;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.AsyncResult;
import io.vertx.core.CompositeFuture;
import io.vertx.core.DeploymentOptions;
import io.vertx.core.Future;
import io.vertx.core.Handler;
import io.vertx.core.Promise;
import io.vertx.core.Vertx;
import io.vertx.core.VertxOptions;
import io.vertx.core.json.JsonObject;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class MainVerticle extends AbstractVerticle {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());

    /**
     *
     * @param promise
     */
    @Override
    public void start(Promise<Void> promise) {
        logger.debug("Starting MainVerticle.....");

        logger.debug("Starting MainVerticle.....");
        configureDb(config(), res -> {

            if (res.succeeded()) {
                deployVerticles(promise);
                logger.debug("Deploy verticles succeeded.....");
            } else {
                logger.debug(res.cause().getMessage());
            }

        });

    }

    private void deployVerticles(Promise<Void> promise) {

        VertxOptions vertxOptions = new VertxOptions();
        vertxOptions.setBlockedThreadCheckIntervalUnit(TimeUnit.MINUTES);
        vertxOptions.setBlockedThreadCheckInterval(20);
        vertx = Vertx.vertx(vertxOptions);

        DeploymentOptions options = new DeploymentOptions().setConfig(config());
        DeploymentOptions options2 = new DeploymentOptions().setConfig(config()).setWorker(true).setInstances(10);
        DeploymentOptions options3 = new DeploymentOptions().setConfig(config()).setWorker(true).setInstances(1);
        List<Future> list = new ArrayList<>();

        list.add(VerticleDeployHelper.deployHelper(
                vertx,
                options,
                RestVerticle.class.getName()
        ));
        list.add(VerticleDeployHelper.deployHelper(
                vertx,
                options2,
                AccountVerticle.class.getName()
        ));
        list.add(VerticleDeployHelper.deployHelper(
                vertx,
                options2,
                DocumentVerticle.class.getName()
        ));
        list.add(VerticleDeployHelper.deployHelper(
                vertx,
                options2,
                HouseVerticle.class.getName()
        ));
        list.add(VerticleDeployHelper.deployHelper(
                vertx,
                options2,
                LandVerticle.class.getName()
        ));
        list.add(VerticleDeployHelper.deployHelper(
                vertx,
                options2,
                ApartmentUnitVerticle.class.getName()
        ));
        list.add(VerticleDeployHelper.deployHelper(
                vertx,
                options2,
                BuyerVerticle.class.getName()
        ));
        list.add(VerticleDeployHelper.deployHelper(
                vertx,
                options2,
                SellerVerticle.class.getName()
        ));
        list.add(VerticleDeployHelper.deployHelper(
                vertx,
                options2,
                AgentVerticle.class.getName()
        ));
        list.add(VerticleDeployHelper.deployHelper(
                vertx,
                options2,
                StaffVerticle.class.getName()
        ));
        list.add(VerticleDeployHelper.deployHelper(
                vertx,
                options2,
                CommunicationTrailVerticle.class.getName()
        ));

        list.add(VerticleDeployHelper.deployHelper(
                vertx,
                options2,
                ApartmentProjectVerticle.class.getName()
        ));
        list.add(VerticleDeployHelper.deployHelper(
                vertx,
                options2,
                PropertyVerticle.class.getName()
        ));
        list.add(VerticleDeployHelper.deployHelper(
                vertx,
                options2,
                CommonVerticle.class.getName()
        ));
        list.add(VerticleDeployHelper.deployHelper(
                vertx,
                options2,
                ExternalVerticle.class.getName()
        ));
        CompositeFuture.all(list)
                .onComplete(
                        result -> {
                            if (result.succeeded()) {
                                logger.info("Verticle deployment successfull.");
                                promise.complete();
                            } else {
                                logger.error("Verticle deployment failed.");
                                promise.fail(result.cause());

                            }
                        }
                );
    }

    @Override
    public void stop() {
        logger.debug("Stop succeeded ");
    }

    private void configureDb(
            JsonObject config,
            Handler<AsyncResult<Void>> future
    ) {

        vertx.executeBlocking(
                executeBlockingFuture -> {
                    try {

                        String dbName = config.getString("db_name", "propertyweb");//vsperdev,vsperqaranga,neo4j 
                        String dbUrl = config.getString("db_url", "bolt://localhost:7690");//dev
                        //String dbUrl = config.getString("db_url", "neo4j://localhost:7687");//dev
                        String dbAccountname = config.getString("db_accountname", "neo4j");
                        String dbPassword = config.getString("db_password", "password");//dev

//                        String dbName = config.getString("db_name", "neo4j");//vsperdev,vsperqaranga,neo4j 
//                        String dbUrl = config.getString("db_url", "bolt://13.64.227.156:7687");//dev
//                        String dbAccountname = config.getString("db_accountname", "neo4j");
//                        String dbPassword = config.getString("db_password", "Mrg2024@#");//dev
                        DataUtil.ALLOWED_TYPES_STR = config.getString("allowed_types_str", "jpg,jpeg,png,webp,pdf,wav,mp3,mp4,mkv,avi");
                        DataUtil.MEDIA_BASE_PATH = config.getString("media_base_path", "D:\\spk\\propertyweb");
                        DataUtil.GOOGLE_API_URL = config.getString("google_api_url", "https://maps.googleapis.com/maps/api/");
                        DataUtil.GOOGLE_API_KEY = config.getString("google_api_key", "");
                        DataUtil.BACKEND_TOKEN = config.getString("backend_token", "");

                        DatabaseConfig dbConfig = new DatabaseConfig();
                        dbConfig.setDb(dbName);
                        dbConfig.setPass(dbPassword);
                        dbConfig.setUrl(dbUrl);
                        dbConfig.setAccount(dbAccountname);

                        DBManager.getInstance().configure(dbConfig);
                        executeBlockingFuture.complete();
                        //db config end

                    } catch (Exception ex) {
                        logger.error("Database configuring exceptions.");
                        executeBlockingFuture.fail(ex);
                    }
                },
                res -> {
                    if (res.failed()) {
                        future.handle(Future.failedFuture(res.cause()));
                    } else {
                        future.handle(Future.succeededFuture());
                    }
                }
        );
    }

}
