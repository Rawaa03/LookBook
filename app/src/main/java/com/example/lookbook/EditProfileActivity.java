package com.example.lookbook;
public class EditProfileActivity extends BaseLookBookActivity {
 @Override protected int pageLayout(){return R.layout.activity_edit_profile;}
 @Override protected void renderScreen(){ProfileEditScreen.show(this);}
}