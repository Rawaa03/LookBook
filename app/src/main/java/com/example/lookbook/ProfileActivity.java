package com.example.lookbook;
public class ProfileActivity extends BaseLookBookActivity {
 @Override protected int pageLayout(){return R.layout.activity_profile;}
 @Override protected void renderScreen(){ProfileScreen.show(this);}
}