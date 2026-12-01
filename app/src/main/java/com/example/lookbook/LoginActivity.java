package com.example.lookbook;
public class LoginActivity extends BaseLookBookActivity {
 @Override protected int pageLayout(){return R.layout.activity_login;}
 @Override protected void renderScreen(){AccountScreen.show(this,true);}
}