package org.example;

import java.util.*;

public class LruCache<K,V>    {
   private Map<K,Node<K,V>>map;
   private Node<K,V> head;
   private Node<K,V> tail;
   private int capacity;
   public LruCache(int capacity) {
        if(capacity<=0){
            throw new IllegalArgumentException("capacity must be a integer");
        }
        this.capacity=capacity;
        this.map=new HashMap<>();

    }

    public void put(K key,V value){
       Node<K,V> node;
       if(map.containsKey(key)){
           node=map.get(key);
           afterNodeAcess(node);
           node.value=value;
       }else {
           node=new Node<>(key,value);
           if(head==null){
               head=node;
               tail=node;
           }else {
            insertAtEnd(node);
           }
           map.put(key,node);
       }
       afterNodeInsertion();
    }
    public Optional<V> get(K key){
       Node<K,V>node=map.get(key);
       if(node==null){
           return Optional.empty();
       }
       afterNodeAcess(node);
       return Optional.of(node.value);
    }
    private void afterNodeAcess(Node<K,V> node){
       if(head==node && tail!=head){
           head=node.next;
           if(head!=null){
               head.prev=null;
           }
           insertAtEnd(node);
       }else if(node!=tail){
           node.prev.next=node.next;
           node.next.prev=node.prev;
           insertAtEnd(node);
       }
    }

    private void insertAtEnd(Node<K,V> node){
       tail.next=node;
       node.prev=tail;
       tail=node;
    }
    private boolean removeEldestEntry(){
       if(map.size()>capacity){
           return true;
       }
       return false;
    }
    private void afterNodeInsertion(){
       if(removeEldestEntry()){
           if(head==null){
               return;
           }
           if(head==tail){
               map.remove(head.key);
               head=null;
               tail=null;
               return;
           }
           map.remove(head.key);
           Node<K,V> temp=head;
           head=head.next;
           head.prev=null;
           temp.next=null;
       }
    }
}