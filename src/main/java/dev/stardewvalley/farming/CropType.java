package dev.stardewvalley.farming;
import java.util.Locale;
public enum CropType {
 PARSNIP("Parsnip",4,35,false),GREEN_BEAN("Green Bean",10,40,true),CAULIFLOWER("Cauliflower",12,175,false),POTATO("Potato",6,80,false),KALE("Kale",6,110,false),GARLIC("Garlic",4,60,false),RHUBARB("Rhubarb",13,220,false),STRAWBERRY("Strawberry",8,120,true),TULIP("Tulip",6,30,false),BLUE_JAZZ("Blue Jazz",7,50,false),COFFEE_BEAN("Coffee Bean",10,15,true),RICE_SHOOT("Rice Shoot",8,20,false),CARROT("Carrot",3,35,false);
 private final String displayName;private final int growthDays,sellPrice;private final boolean regrows;
 CropType(String n,int d,int p,boolean r){displayName=n;growthDays=d;sellPrice=p;regrows=r;}
 public String displayName(){return displayName;}public int growthDays(){return growthDays;}public int sellPrice(){return sellPrice;}public boolean regrows(){return regrows;}
 public static CropType fromName(String name){return valueOf(name.toUpperCase(Locale.ROOT));}
}