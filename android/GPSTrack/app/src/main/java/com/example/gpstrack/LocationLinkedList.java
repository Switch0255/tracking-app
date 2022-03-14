package com.example.gpstrack;

import java.util.LinkedList;

public class LocationLinkedList {

    LinkedList <LightLocation> list;

    public LocationLinkedList(){
        list = new LinkedList<LightLocation>();
    }

    public void push(LightLocation lightLocation){
        list.push(lightLocation);
    }

    public int getSize(){
        return list.size();
    }


}
