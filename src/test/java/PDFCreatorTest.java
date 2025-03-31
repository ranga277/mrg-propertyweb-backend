
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mrg.propertyweb.dataobject.DODocument;
import com.mrg.propertyweb.dataobject.DOHouse;
import com.mrg.propertyweb.dataobject.DOWorkflow;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.util.DataUtil;
import com.mrg.propertyweb.util.PDFCreator;
import java.util.ArrayList;

/**
 *
 * @author Suranga
 */
public class PDFCreatorTest {
    
    public static void main(String[] args) {
        try {
            DataUtil.MEDIA_BASE_PATH = "D:\\spk\\propertyweb";
            PDFCreatorTest test = new PDFCreatorTest();
            test.test1();
            //test.test2();

        } catch (CustomException e) {
            System.out.println("Error.." + e);
        }
    }
    
    private void test1() throws CustomException {
        String reportId = "9a7c5003-7559-41aa-b98f-feb130cd7106_8c2008f4-2750-4917-a8f2-34fc4178b368";
        DOHouse house = getH1();
        ArrayList<DOWorkflow> workflowList = getWorkflowList1();
        PDFCreator pdfCreator = new PDFCreator();
        pdfCreator.houseReport(reportId, house, workflowList);
    }
    
    private void test2() throws CustomException {
        String reportId = "9a7c5003-7559-41aa-b98f-feb130cd7106_8c2008f4-2750-4917-a8f2-34fc4178b368";
        DOHouse house = getH1();
        ArrayList<DOWorkflow> workflowList = getWorkflowList2();
        PDFCreator pdfCreator = new PDFCreator();
        pdfCreator.houseReport(reportId, house, workflowList);
    }
    
    private DOHouse getH1() {
        DOHouse house = new DOHouse();
        house.setPid("9a7c5003-7559-41aa-b98f-feb130cd7106");
        house.setPropertyId("LH03613");
        house.setRentOrSell("RENT");
        house.setAddressAssessmentNo("No 26");
        house.setAddressStreetName("Heenatiya");
        house.setAddressTown("Balapitiya");
        house.setPreviewImageUrl("/media?thumb=true&mediaId=b288cdbe-2cdb-4da8-b479-230690c6a306");
        return house;
    }
    
    private ArrayList<DOWorkflow> getWorkflowList1() {
        ArrayList<DOWorkflow> workflowList = new ArrayList<>();
        DOWorkflow wf = new DOWorkflow();
        wf.setName("INVENTORY");
        JsonObject data = new JsonObject();
        data.addProperty("checkInPerson", "Ranga Asela");
        data.addProperty("checkOutPerson", "Suranga Kumara");
        data.addProperty("checkInTime", 1742256000);
        data.addProperty("checkOutTime", 1742860800);
        
        com.google.gson.JsonArray inventoryItems = new JsonArray();
        
        for (int i = 1; i <= 2; i++) {
            com.google.gson.JsonObject inventoryItem = new JsonObject();
            com.google.gson.JsonObject image = new JsonObject();
            image.addProperty("documentId", "d" + i);
            inventoryItem.add("image", image);
            inventoryItems.add(inventoryItem);
        }
        data.add("inventoryItems", inventoryItems);
        
        wf.setData(data);
        
        workflowList.add(wf);
        return workflowList;
    }
    
    private ArrayList<DOWorkflow> getWorkflowList2() {
        ArrayList<DOWorkflow> workflowList = new ArrayList<>();
        DOWorkflow wf = new DOWorkflow();
        wf.setName("INVENTORY");
        JsonObject data = new JsonObject();
        data.addProperty("checkInPerson", "Ranga Asela");
        data.addProperty("checkOutPerson", "");
        data.addProperty("checkInTime", 1742256000);
        data.addProperty("checkOutTime", 0);
        wf.setData(data);
        workflowList.add(wf);
        return workflowList;
    }
}
