package com.example.lookbook;
public class OutfitsActivity extends BaseLookBookActivity {
 @Override protected int pageLayout(){return R.layout.activity_outfits;}
 @Override protected void renderScreen(){SavedOutfitsScreen.show(this);}
}