package com.akdndhrc.outreach_app.CustomClass;

public class ServiceProvided {


    String uid,name,rate;

    public ServiceProvided(String uid, String name, String rate) {
        this.uid = uid;
        this.name = name;
        this.rate = rate;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRate() {
        return rate;
    }

    public void setRate(String rate) {
        this.rate = rate;
    }
}
