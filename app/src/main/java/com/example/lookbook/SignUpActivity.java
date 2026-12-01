package com.example.lookbook;
public class SignUpActivity extends BaseLookBookActivity {
 @Override protected int pageLayout(){return R.layout.activity_signup;}
 @Override protected void renderScreen(){AccountScreen.show(this,false);}
}