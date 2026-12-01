package com.example.lookbook;

import android.content.Intent;
import java.util.ArrayList;

public class CreateOutfitActivity extends BaseLookBookActivity {
    private boolean draftLoaded;

    @Override protected int pageLayout(){ return R.layout.activity_create_outfit; }

    @Override protected void renderScreen(){
        if(!draftLoaded){
            draftLoaded=true;
            if(getIntent().getBooleanExtra(EXTRA_RESET_BUILDER,false)){
                chosen.clear();
                editingOutfit=null;
                outfitDraftName="";
                outfitBuilderStyle="Casual";
            }else{
                String outfitId=getIntent().getStringExtra(EXTRA_OUTFIT_ID);
                if(outfitId!=null){
                    for(Outfit outfit:outfits){
                        if(outfit.id.equals(outfitId)){
                            editingOutfit=outfit;
                            chosen.clear();
                            chosen.addAll(outfit.itemIds);
                            outfitDraftName=outfit.name;
                            outfitBuilderStyle=outfit.style;
                            break;
                        }
                    }
                }else{
                    ArrayList<String> ids=getIntent().getStringArrayListExtra(EXTRA_ITEM_IDS);
                    if(ids!=null)chosen.addAll(ids);
                }
            }
        }
        OutfitBuilderScreen.show(this);
    }

    @Override protected void onNewIntent(Intent intent){
        draftLoaded=false;
        super.onNewIntent(intent);
    }
}