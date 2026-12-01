package com.example.lookbook;

import android.view.*;
import android.widget.*;
import java.util.List;

/** Screen renderer for the LookBook Home flow. */
final class HomeScreen {
    private HomeScreen() { }
    static void show(BaseLookBookActivity host) {

        host.base();
        LinearLayout b=host.body(),h=host.row();
        b.addView(h,host.p(-1,46));
        h.addView(host.overlayText("LookBook",25,true),new LinearLayout.LayoutParams(0,-1,1));
        b.addView(host.overlayText("Hello, "+host.currentUser.name+" !",14,false),host.p(-1,28));
        b.addView(host.overlayText("TODAY’S LOOK",27,true));
        String subtitle=host.items.isEmpty()?"Add your first pieces to start creating looks":"A fresh combination from your closet";
        b.addView(host.overlayText(subtitle,14,false),host.p(-1,30));
        List<WardrobeItem> look=host.currentDailyLook();
        LinearLayout c=host.card();
        c.setPadding(host.d(14),host.d(12),host.d(14),host.d(10));
        b.addView(c,host.p(-1,288));
        LinearLayout r=host.row();
        c.addView(r,host.p(-1,34));
        TextView tag=host.text(look.isEmpty()?"START YOUR CLOSET":"TODAY’S PICK",11,host.rose,true);
        tag.setGravity(17);
        tag.setBackground(host.shape(host.pink,18));
        r.addView(tag,host.p(112,28));
        r.addView(new View(host),new LinearLayout.LayoutParams(0,1,1));
        if(look.isEmpty()){
            LinearLayout empty=host.col();
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(host.d(16),host.d(12),host.d(16),host.d(12));
            empty.setBackground(host.shape(0xFFFFF3F5,20));
            LinearLayout.LayoutParams emptyLp=host.p(-1,0);
            emptyLp.weight=1;
            emptyLp.topMargin=host.d(6);
            c.addView(empty,emptyLp);
            TextView message=host.text("Your closet is empty",18,host.ink,true);
            message.setGravity(Gravity.CENTER);
            empty.addView(message,host.p(-1,38));
            TextView hint=host.text("Add clothing photos and your daily looks will appear here.",13,host.muted,false);
            hint.setGravity(Gravity.CENTER);
            empty.addView(hint,host.p(-1,46));
            Button add=host.button("Add your first item");
            empty.addView(add,host.p(-1,44));
            add.setOnClickListener(v->host.addItemSource());
        }else{
            boolean saved=host.isDailyLookSaved(look);
            ImageView like=new ImageView(host);
            like.setImageResource(saved?R.drawable.ic_favorite:R.drawable.ic_favorite_outline);
            like.setImageTintList(android.content.res.ColorStateList.valueOf(host.rose));
            like.setContentDescription(saved?"Remove saved outfit":"Save outfit");
            LinearLayout.LayoutParams likeP=host.p(23,23);
            likeP.rightMargin=host.d(8);
            r.addView(like,likeP);
            like.setOnClickListener(v->{
                host.toggleDailyLookSaved(look);
                boolean nowSaved=host.isDailyLookSaved(look);
                like.setImageResource(nowSaved?R.drawable.ic_favorite:R.drawable.ic_favorite_outline);
                like.setContentDescription(nowSaved?"Remove saved outfit":"Save outfit");
                host.toast(nowSaved?"Outfit saved":"Outfit removed from saved outfits");
            });
            TextView shuffle=host.text("↻ Shuffle",13,host.rose,true);
            r.addView(shuffle);
            shuffle.setOnClickListener(v->{host.shuffleDailyLook();host.home();});
            LinearLayout show=host.col();
            show.setGravity(Gravity.CENTER);
            show.setPadding(host.d(3),host.d(3),host.d(3),host.d(3));
            show.setBackground(host.shape(0xFFFFF3F5,20));
            LinearLayout.LayoutParams sp=host.p(-1,0);
            sp.weight=1;
            sp.topMargin=host.d(6);
            c.addView(show,sp);
            int columns=look.size()<=4?look.size():3;
            for(int start=0;start<look.size();start+=columns){
                LinearLayout row=host.row();
                row.setGravity(Gravity.CENTER);
                show.addView(row,new LinearLayout.LayoutParams(-1,0,1f));
                int end=Math.min(start+columns,look.size());
                int pieceCount=end-start;
                float sideSpace=(columns-pieceCount)/2f;
                if(sideSpace>0)row.addView(new View(host),new LinearLayout.LayoutParams(0,1,sideSpace));
                for(int index=start;index<end;index++)host.piece(row,look.get(index),0,false,true);
                if(sideSpace>0)row.addView(new View(host),new LinearLayout.LayoutParams(0,1,sideSpace));
            }
            TextView open=host.text("View outfit  ›",14,host.rose,true);
            c.addView(open,host.p(-1,36));
            open.setOnClickListener(v->host.detail(look));
        }
        b.addView(host.overlayText("Your wardrobe",20,true),host.p(-1,42));
        LinearLayout tiles=host.row();
        b.addView(tiles,host.p(-1,82));
        String[] names={"Tops","Bottoms","Shoes","Bags"};
        for(int i=0;
        i<4;
        i++){
            String cat=names[i];
            LinearLayout t=host.tile(cat);
            LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(0,-1,1);
            tp.setMargins(host.d(3),0,host.d(3),0);
            tiles.addView(t,tp);
            t.setOnClickListener(v->{
                host.closet(cat);
                }
            );
            }
        Button plan=host.button("Plan an outfit ");
        LinearLayout.LayoutParams pp=host.p(-1,48);
        pp.topMargin=host.d(12);
        b.addView(plan,pp);
        plan.setOnClickListener(v->{
            host.chosen.clear();
            host.editingOutfit=null;
            host.outfitDraftName="";
            host.builder();
            }
        );
        host.nav("Home");
        
    }
}
