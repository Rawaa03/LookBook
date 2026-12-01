package com.example.lookbook;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import java.io.*;
import java.util.*;

/** Screen renderer for the LookBook OutfitDetail flow. */
final class OutfitDetailScreen {
    private OutfitDetailScreen() { }
    static void show(BaseLookBookActivity host, List<WardrobeItem> list) {

        host.base();
        host.top("‹","Outfit idea",host::home);
        LinearLayout b=host.body();
        b.addView(host.overlayText("A look from your closet",24,true));
        b.addView(host.overlayText("Mix, match, and make it your own.",14,false),host.p(-1,34));
        LinearLayout show=host.row();
        show.setGravity(17);
        show.setBackground(host.shape(0xFFFFF2F5,22));
        LinearLayout.LayoutParams s=host.p(-1,0);
        s.weight=1;
        s.topMargin=host.d(8);
        s.bottomMargin=host.d(12);
        b.addView(show,s);
        int screenDp=(int)(host.getResources().getDisplayMetrics().widthPixels/host.getResources().getDisplayMetrics().density);
        int pieceWidth=Math.max(36,Math.min(72,(screenDp-54)/Math.max(1,list.size())-6));
        for(WardrobeItem i:list)host.piece(show,i,pieceWidth,false);
        Button remix=host.button("Create another outfit  ↻");
        b.addView(remix,host.p(-1,50));
        remix.setOnClickListener(v->{
            host.chosen.clear();
            host.outfitDraftName="";
            host.builder();
            }
        );
        host.nav("Home");
        
    }
}
