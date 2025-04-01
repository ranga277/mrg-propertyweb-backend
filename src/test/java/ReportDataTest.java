
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mrg.propertyweb.dataobject.DOInventoryItem;
import com.mrg.propertyweb.dataobject.DOWorkflow;
import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author Suranga
 */
public class ReportDataTest {

    Gson gson = new Gson();

    public static void main(String[] args) {
        ReportDataTest test = new ReportDataTest();
        test.test1();
    }

    private void test1() {
        DOWorkflow wf = getWorkflow();
        HashMap<String, DOInventoryItem> items = getInventoryItemList(wf);

        //print
        for (Map.Entry<String, DOInventoryItem> entry : items.entrySet()) {
            //String key = entry.getKey();
            DOInventoryItem value = entry.getValue();
            System.out.println(value.getLocation() + " | " + value.getName() + " | " + value.getQuantity() + " | " + value.getImageId());

        }

    }

    private HashMap<String, DOInventoryItem> getInventoryItemList(DOWorkflow wf) {
        HashMap<String, DOInventoryItem> items = new HashMap<>();
        com.google.gson.JsonObject data = wf.getData();
        if (data != null) {
            com.google.gson.JsonArray inventoryItems = data.getAsJsonArray("inventoryItems");
            if (inventoryItems != null) {
                for (JsonElement jsonElement : inventoryItems) {

                    com.google.gson.JsonObject inventoryItem = jsonElement.getAsJsonObject();
                    String location = inventoryItem.has("location") ? inventoryItem.get("location").getAsString() : "-";
                    String name = inventoryItem.has("name") ? inventoryItem.get("name").getAsString() : "-";
                    int quantity = 0;
                    try {
                        quantity = inventoryItem.has("quantity") ? inventoryItem.get("quantity").getAsInt() : 0;
                    } catch (Exception e) {
                    }
                    String imageId = "";
                    com.google.gson.JsonObject image = inventoryItem.getAsJsonObject("image");
                    if (image != null) {
                        imageId = image.has("imageId") ? image.get("imageId").getAsString() : "-";
                    }
                    String value = inventoryItem.has("value") ? inventoryItem.get("value").getAsString() : "-";
                    String key = location.trim() + "#" + name.trim();
                    //System.out.println("key : " + key);
                    if (items.containsKey(key)) {
                        DOInventoryItem item = items.get(key);
                        item.add(quantity, imageId);
                    } else {
                        DOInventoryItem item = new DOInventoryItem(location, name, quantity, imageId, value);
                        items.put(key, item);
                    }
                }
            }

        }

        return items;

    }

    private DOWorkflow getWorkflow() {

        String jsonData = "   {\n"
                + "        \"id\": \"d285c735-97fb-4022-962b-136f6fbd52e8\",\n"
                + "        \"pid\": \"00c03ae1-5312-4a3d-bf10-f375fa51bc4d\",\n"
                + "        \"buyerId\": \"f78cc925-f35d-4784-8375-a290dfa578cb\",\n"
                + "        \"sellerId\": \"69530dd6-1e4a-46b8-9c39-67cd6b3a167d\",\n"
                + "        \"name\": \"INVENTORY\",\n"
                + "        \"data\": {\n"
                + "            \"checkInPerson\": \"abc\",\n"
                + "            \"checkOutPerson\": \"\",\n"
                + "            \"checkInTime\": 1743465600,\n"
                + "            \"checkOutTime\": 0,\n"
                + "            \"inventoryItems\": [\n"
                + "                {\n"
                + "                    \"id\": \"1_L_A_D_A\",\n"
                + "                    \"image\": {\n"
                + "                        \"url\": \"\",\n"
                + "                        \"imageId\": \"1\",\n"
                + "                        \"documentId\": \"52f300fc-9571-4ef3-8211-8c6b5e0a716e\",\n"
                + "                        \"name\": \"TV\",\n"
                + "                        \"type\": \"INVENTORY\",\n"
                + "                        \"isUploaded\": true\n"
                + "                    },\n"
                + "                    \"name\": \"TV\",\n"
                + "                    \"location\": \"Living and dining area\",\n"
                + "                    \"description\": \"TV\",\n"
                + "                    \"quantity\": \"1\",\n"
                + "                    \"value\": \"1500\",\n"
                + "                    \"marketPrice\": false\n"
                + "                },\n"
                + "                {\n"
                + "                    \"id\": \"2_L_A_D_A\",\n"
                + "                    \"image\": {\n"
                + "                        \"url\": \"\",\n"
                + "                        \"imageId\": \"2\",\n"
                + "                        \"documentId\": \"3c033948-6cfd-4d71-bc13-a5a763ec3b8d\",\n"
                + "                        \"name\": \"TV\",\n"
                + "                        \"type\": \"INVENTORY\",\n"
                + "                        \"isUploaded\": true\n"
                + "                    },\n"
                + "                    \"name\": \"TV\",\n"
                + "                    \"location\": \"Living and dining area\",\n"
                + "                    \"description\": \"TV\",\n"
                + "                    \"quantity\": \"1\",\n"
                + "                    \"value\": \"2500\",\n"
                + "                    \"marketPrice\": false\n"
                + "                },\n"
                + "                {\n"
                + "                    \"id\": \"3_M_B\",\n"
                + "                    \"image\": {\n"
                + "                        \"url\": \"\",\n"
                + "                        \"imageId\": \"3\",\n"
                + "                        \"documentId\": \"9f6d6482-2305-450d-bdba-2da657e62b10\",\n"
                + "                        \"name\": \"RADIO\",\n"
                + "                        \"type\": \"INVENTORY\",\n"
                + "                        \"isUploaded\": true\n"
                + "                    },\n"
                + "                    \"name\": \"RADIO\",\n"
                + "                    \"location\": \"Master Bedroom\",\n"
                + "                    \"description\": \"RADIO\",\n"
                + "                    \"quantity\": \"1\",\n"
                + "                    \"value\": \"5000\",\n"
                + "                    \"marketPrice\": false\n"
                + "                },\n"
                + "                {\n"
                + "                    \"id\": \"4_M_B\",\n"
                + "                    \"image\": {\n"
                + "                        \"url\": \"\",\n"
                + "                        \"imageId\": \"4\",\n"
                + "                        \"documentId\": \"0506a0bc-ec2d-416f-8c56-ea89471fafb1\",\n"
                + "                        \"name\": \"TV\",\n"
                + "                        \"type\": \"INVENTORY\",\n"
                + "                        \"isUploaded\": true\n"
                + "                    },\n"
                + "                    \"name\": \"TV\",\n"
                + "                    \"location\": \"Master Bedroom\",\n"
                + "                    \"description\": \"TV\",\n"
                + "                    \"quantity\": \"1\",\n"
                + "                    \"value\": \"3500\",\n"
                + "                    \"marketPrice\": false\n"
                + "                }\n"
                + "            ]\n"
                + "        },\n"
                + "        \"createdAt\": 1743482935,\n"
                + "        \"createdBy\": \"9b9a1cc5-393a-4571-b231-844e08677041\",\n"
                + "        \"updatedAt\": 1743483086,\n"
                + "        \"updatedBy\": \"00000000-0000-0000-0000-000000000001\"\n"
                + "    }";
        DOWorkflow wf = gson.fromJson(jsonData, DOWorkflow.class);
        return wf;

    }

}
