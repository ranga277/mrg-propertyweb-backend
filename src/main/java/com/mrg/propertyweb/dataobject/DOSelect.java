/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataobject;

/**
 *
 * @author suranga
 */
public class DOSelect {

    private String name;
    private boolean selected;
    private boolean checkBoxVisible;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    public boolean isCheckBoxVisible() {
        return checkBoxVisible;
    }

    public void setCheckBoxVisible(boolean checkBoxVisible) {
        this.checkBoxVisible = checkBoxVisible;
    }

}
