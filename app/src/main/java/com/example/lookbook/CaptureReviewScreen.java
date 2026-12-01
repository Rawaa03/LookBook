package com.example.lookbook;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import java.io.*;
import java.util.*;

/** Screen renderer for the LookBook CaptureReview flow. */
final class CaptureReviewScreen {
    private CaptureReviewScreen() { }
    static void show(BaseLookBookActivity host) {

        host.base();
        host.top("‹","Add to closet",host::closet);
        LinearLayout b=host.body();
        LinearLayout card=host.col();
        card.setPadding(host.d(12),host.d(12),host.d(12),host.d(14));
        card.setBackground(host.shape(0xFDFEF3F1,23));
        b.addView(card,host.p(-1,-2));
        TextView heading=host.text("Add item",21,host.ink,true);
        heading.setGravity(Gravity.CENTER);
        card.addView(heading,host.p(-1,38));
        card.addView(host.text("Background removed on your device",13,host.muted,false),host.p(-1,27));
        ImageView preview=new ImageView(host);
        preview.setImageBitmap(host.cutout);
        preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        preview.setBackground(host.shape(0xFFFFF2F5,20));
        card.addView(preview,host.p(-1,185));
        host.itemName=host.field(card,"Name...","Name");
        card.addView(host.text("Category",15,host.rose,true),host.p(-1,32));
        HorizontalScrollView hs=new HorizontalScrollView(host);
        hs.setHorizontalScrollBarEnabled(false);
        card.addView(hs,host.p(-1,43));
        LinearLayout cs=host.row();
        hs.addView(cs);
        for(String cat:host.cats){
            TextView ch=host.chip(cat,cat.equals(host.pendingCat));
            LinearLayout.LayoutParams x=host.p(-2,33);
            x.rightMargin=host.d(6);
            cs.addView(ch,x);
            ch.setOnClickListener(v->{
                host.pendingCat=cat;
                for(int j=0;j<cs.getChildCount();j++){
                    TextView option=(TextView)cs.getChildAt(j);
                    boolean active=option.getText().toString().equals(cat);
                    option.setTextColor(active?-1:host.ink);
                    option.setBackground(active?host.shape(host.rose,18):host.stroke(-1,host.line,18));
                }
                }
            );
            }
        host.itemColor=host.field(card,"Color","Color");
        host.itemBrand=host.field(card,"Brand","Brand");
        LinearLayout actions=host.row();
        LinearLayout.LayoutParams actionsP=host.p(-1,48);
        actionsP.topMargin=host.d(12);
        b.addView(actions,actionsP);
        Button cancel=host.outline("Cancel");
        LinearLayout.LayoutParams cancelP=new LinearLayout.LayoutParams(0,-1,1);
        cancelP.rightMargin=host.d(5);
        actions.addView(cancel,cancelP);
        Button save=host.button("Save");
        LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(0,-1,1);
        sp.leftMargin=host.d(5);
        actions.addView(save,sp);
        cancel.setOnClickListener(v->{host.cutout=null;host.closet();});
        save.setOnClickListener(v->{
            try{
                File dir=new File(host.getFilesDir(),"closet");
                dir.mkdirs();
                File out=new File(dir,UUID.randomUUID()+".png");
                try(FileOutputStream f=new FileOutputStream(out)){
                    host.cutout.compress(Bitmap.CompressFormat.PNG,100,f);
                    }
                String name=host.itemName.getText().toString().trim();
                if(name.isEmpty())name=host.pendingCat+" piece";
                String color=host.itemColor.getText().toString().trim();
                String brand=host.itemBrand.getText().toString().trim();
                host.items.add(new WardrobeItem(UUID.randomUUID().toString(),host.pendingCat,name,out.getAbsolutePath(),null,color,brand));
                host.save();
                host.cutout=null;
                host.itemColor=null;
                host.itemBrand=null;
                host.filter="All";
                host.closet();
                host.toast("Added to your closet");
                }
            catch(Exception e){
                host.toast("Couldn’t save the cutout.");
                }
            }
        );
        
    }
}
