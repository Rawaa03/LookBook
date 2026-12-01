package com.example.lookbook;
public class ItemDetailActivity extends BaseLookBookActivity {
 @Override protected int pageLayout(){return R.layout.activity_item_detail;}
 @Override protected void renderScreen(){WardrobeItem item=find(getIntent().getStringExtra(EXTRA_ITEM_ID));if(item==null){closet();return;}ItemDetailScreen.show(this,item);}
}