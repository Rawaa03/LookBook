package com.example.lookbook;
public class HomeActivity extends BaseLookBookActivity {
 @Override protected int pageLayout(){return R.layout.activity_home;}
 @Override protected void renderScreen(){HomeScreen.show(this);}
}