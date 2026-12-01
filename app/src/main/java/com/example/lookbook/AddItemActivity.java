package com.example.lookbook;
public class AddItemActivity extends BaseLookBookActivity {
 @Override protected int pageLayout(){return R.layout.activity_add_item;}
 @Override protected void renderScreen(){base();showAddItemSourceDialog();}
}