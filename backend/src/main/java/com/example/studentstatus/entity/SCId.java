package com.example.studentstatus.entity;

import java.io.Serializable;
import java.util.Objects;

public class SCId implements Serializable {
    private String sId;
    private String cId;

    public SCId() {}

    public String getSId() { return sId; }
    public void setSId(String sId) { this.sId = sId; }
    public String getCId() { return cId; }
    public void setCId(String cId) { this.cId = cId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SCId scId = (SCId) o;
        return Objects.equals(sId, scId.sId) && Objects.equals(cId, scId.cId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sId, cId);
    }
}