package com.akdndhrc.outreach_app.CustomClass;

import java.io.Serializable;

public class Custom
{

    private static final long serialVersionUID = 1L;

    private String name;
    private boolean isSelected;


    /*public Custom(String name, boolean isSelected) {
        this.name = name;
        this.isSelected = isSelected;
    }*/

    public String getName() {
        return name;
    }



    public boolean getSelected() {
        return isSelected;
    }

    public void setSelected(boolean selected) {
        isSelected = selected;
    }

    public void setName(String name) {
        this.name = name;


    }
}