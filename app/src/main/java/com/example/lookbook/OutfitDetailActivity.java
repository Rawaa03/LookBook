package com.example.lookbook;
import java.util.ArrayList;
public class OutfitDetailActivity extends BaseLookBookActivity {
 @Override protected int pageLayout(){return R.layout.activity_outfit_detail;}
 @Override protected void renderScreen(){ArrayList<String> ids=getIntent().getStringArrayListExtra(EXTRA_ITEM_IDS);ArrayList<WardrobeItem> look=new ArrayList<>();if(ids!=null)for(String id:ids){WardrobeItem i=find(id);if(i!=null)look.add(i);}if(look.isEmpty()){home();return;}OutfitDetailScreen.show(this,look);}
}