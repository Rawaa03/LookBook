package com.example.lookbook;
public class ClosetActivity extends BaseLookBookActivity {
 @Override protected int pageLayout(){return R.layout.activity_closet;}
 @Override protected void renderScreen(){
  if(getIntent().hasExtra(EXTRA_CLOSET_CATEGORY)){
   filter=getIntent().getStringExtra(EXTRA_CLOSET_CATEGORY);
   getIntent().removeExtra(EXTRA_CLOSET_CATEGORY);
  }
  ClosetScreen.show(this);
 }
}
