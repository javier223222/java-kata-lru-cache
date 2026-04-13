package org.example;


import java.util.Arrays;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        LruCache<String,Integer>lruCache=new LruCache<>(2);
        System.out.println(lruCache.get("A"));
        System.out.println();
        lruCache.put("A",1);
        System.out.println(lruCache.get("A"));
        Object[][] objects={
                {"A"},
                {"A",1}
        };
        System.out.println(Arrays.toString(objects[1]));


    }
}