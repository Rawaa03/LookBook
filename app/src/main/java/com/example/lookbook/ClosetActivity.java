package com.example.lookbook;
public class ClosetActivity extends BaseLookBookActivity {
 @Override protected int pageLayout(){return R.layout.activity_closet;}
 @Override protected void renderScreen(){ClosetScreen.show(this);}
}