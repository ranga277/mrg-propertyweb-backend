package com.mrg.propertyweb.dataobject;

/**
 *
 * @author suranga
 */
public class DOInventoryItem {

    private String location;
    private String name;
    private int quantity;
    private String imageId;
    private String value;

    public DOInventoryItem(String location, String name, int quantity, String imageId, String value) {
        this.location = location;
        this.name = name;
        this.quantity = quantity;
        this.imageId = imageId;
        this.value = value;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getImageId() {
        return imageId;
    }

    public void setImageId(String imageId) {
        this.imageId = imageId;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public void add(int quantity, String imageId) {
        this.quantity = this.quantity + quantity;
        this.imageId = this.imageId + "," + imageId;
    }

}
