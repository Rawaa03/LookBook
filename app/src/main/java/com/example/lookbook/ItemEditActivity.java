package com.example.lookbook;
public class ItemEditActivity extends BaseLookBookActivity {
 @Override protected int pageLayout(){return R.layout.activity_item_edit;}
 @Override protected void renderScreen(){WardrobeItem item=find(getIntent().getStringExtra(EXTRA_ITEM_ID));if(item==null){closet();return;}ItemEditScreen.show(this,item);}
}