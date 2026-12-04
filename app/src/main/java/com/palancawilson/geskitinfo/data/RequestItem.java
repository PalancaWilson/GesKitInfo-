package com.palancawilson.geskitinfo.data;

import java.util.ArrayList;
import java.util.List;

public class RequestItem {
    public final Equipment equipment;
    public String problemType; // null if none
    public String problemDesc;

    public RequestItem(Equipment equipment) {
        this.equipment = equipment;
        this.problemType = null;
        this.problemDesc = null;
    }
}
