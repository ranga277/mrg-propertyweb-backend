
import com.mrg.propertyweb.base.PropertyManager;
import com.mrg.propertyweb.dataobject.DOPromotionPlan;
import com.mrg.propertyweb.dbmanager.DBManager;
import com.mrg.propertyweb.dbmanager.DatabaseConfig;
import com.mrg.propertyweb.exceptions.CustomException;
import org.junit.Assert;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 *
 * @author Suranga
 */
//@ExtendWith(VertxExtension.class)
public class PromotionTest {

    @DisplayName("promotion Get test")
    @Test
    public void promotionGet() {

        String dbName = "propertyweb";
        String dbUrl = "bolt://localhost:7687";
        String dbAccountname = "neo4j";
        String dbPassword = "password";
        String id = "98512322-772b-4648-b613-51751561135b";
        try {
            DatabaseConfig dbConfig = new DatabaseConfig();
            dbConfig.setDb(dbName);
            dbConfig.setPass(dbPassword);
            dbConfig.setUrl(dbUrl);
            dbConfig.setAccount(dbAccountname);
            DBManager.getInstance().configure(dbConfig);
            PropertyManager propertyManager = new PropertyManager(DBManager.getInstance().getFactory());

            DOPromotionPlan v = propertyManager.getPromotionPlan(id);
            Assert.assertNotNull(v);
            

            //Assert.assertEquals(v.getPid(), id);
            Assert.assertEquals(v.getPromotionPlanId(), id);

           // testContex.completeNow();

        } catch (CustomException ex) {
            System.out.println("error");
        }
    }
}
