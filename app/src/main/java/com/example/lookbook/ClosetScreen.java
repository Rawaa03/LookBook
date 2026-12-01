package com.example.lookbook;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import java.io.*;
import java.util.*;

/** Screen renderer for the LookBook Closet flow. */
final class ClosetScreen {
    private ClosetScreen() { }
    static void show(BaseLookBookActivity host) {

        host.base();
        LinearLayout h=host.row();
        h.setPadding(host.d(18),host.d(6),host.d(18),0);
        host.root.addView(h,host.p(-1,56));
        h.addView(host.overlayText("My Closet",25,true),new LinearLayout.LayoutParams(0,-1,1));
        LinearLayout add=host.row();
        add.setGravity(Gravity.CENTER);
        add.setPadding(host.d(7),0,host.d(7),0);
        add.setBackground(host.shape(host.pink,18));
        ImageView addIcon=new ImageView(host);
        addIcon.setImageResource(R.drawable.ic_nav_create);
        addIcon.setImageTintList(android.content.res.ColorStateList.valueOf(host.rose));
        add.addView(addIcon,host.p(16,16));
        TextView addLabel=host.text("Add item",12,host.rose,true);
        addLabel.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams addLabelP=host.p(-2,-1);
        addLabelP.leftMargin=host.d(3);
        add.addView(addLabel,addLabelP);
        h.addView(add,host.p(110,38));
        add.setOnClickListener(v->host.addItemSource());
        LinearLayout b=host.body();
        b.addView(host.overlayText("Hello, "+host.profileRepository.name()+" !",13,true),host.p(-1,25));
        LinearLayout search=host.row();
        search.setGravity(Gravity.CENTER_VERTICAL);
        search.setPadding(host.d(10),0,host.d(10),0);
        search.setBackground(host.shape(0xFFFCE8E8,18));
        LinearLayout.LayoutParams searchP=host.p(-1,42);
        searchP.bottomMargin=host.d(7);
        b.addView(search,searchP);
        ImageView searchIcon=new ImageView(host);
        searchIcon.setImageResource(R.drawable.ic_search);
        searchIcon.setImageTintList(android.content.res.ColorStateList.valueOf(host.muted));
        LinearLayout.LayoutParams searchIconLp=host.p(20,20);
        searchIconLp.rightMargin=host.d(7);
        search.addView(searchIcon,searchIconLp);
        EditText searchText=new EditText(host);
        searchText.setSingleLine(true);
        searchText.setTextSize(13);
        searchText.setGravity(Gravity.CENTER_VERTICAL);
        searchText.setPadding(0,0,host.d(4),0);
        searchText.setTextColor(host.ink);
        searchText.setHintTextColor(host.muted);
        searchText.setHint("Search your closet...");
        searchText.setText(host.closetQuery);
        searchText.setBackgroundColor(Color.TRANSPARENT);
        search.addView(searchText,new LinearLayout.LayoutParams(0,-1,1));
        HorizontalScrollView hs=new HorizontalScrollView(host);
        hs.setHorizontalScrollBarEnabled(false);
        b.addView(hs,host.p(-1,39));
        LinearLayout cs=host.row();
        hs.addView(cs);
        ArrayList<String> fs=new ArrayList<>();
        fs.add("All");
        Collections.addAll(fs,host.cats);
        for(String f:fs){
            TextView x=host.chip(f,f.equals(host.filter));
            LinearLayout.LayoutParams xp=host.p(-2,33);
            xp.rightMargin=host.d(6);
            cs.addView(x,xp);
            x.setOnClickListener(v->{
                host.filter=f;
                host.closet();
                }
            );
            }
        ArrayList<WardrobeItem> shown=new ArrayList<>();
        for(WardrobeItem i:host.items)if((host.filter.equals("All")||host.filter.equals(i.category))&&matches(i,host.closetQuery))shown.add(i);
        if(shown.isEmpty()){
            LinearLayout e=host.card();
            e.setGravity(17);
            e.setPadding(host.d(18),host.d(16),host.d(18),host.d(16));
            LinearLayout.LayoutParams ep=host.p(-1,244);
            ep.topMargin=host.d(12);
            b.addView(e,ep);
            ImageView emptyHeart=new ImageView(host);
            emptyHeart.setImageResource(R.drawable.ic_favorite);
            emptyHeart.setImageTintList(android.content.res.ColorStateList.valueOf(host.rose));
            e.addView(emptyHeart,host.p(34,34));
            e.addView(host.text("Your closet starts here",19,host.ink,true));
            TextView hint=host.text("Take a photo of a piece. We’ll remove the background and keep it ready for outfit planning.",14,host.muted,false);
            hint.setGravity(17);
            e.addView(hint,host.p(-1,66));
            Button take=host.button("Take a photo  ＋");
            e.addView(take,host.p(-1,48));
            take.setOnClickListener(v->host.addItemSource());
            }
        else{
            b.addView(host.overlayText(shown.size()+" pieces",14,true),host.p(-1,34));
            GridLayout grid=new GridLayout(host);
            grid.setColumnCount(2);
            b.addView(grid,host.p(-1,-2));
            for(WardrobeItem i:shown){
                View cell=host.itemCell(i,false);
                GridLayout.LayoutParams g=new GridLayout.LayoutParams();
                g.width=host.getResources().getDisplayMetrics().widthPixels/2-host.d(26);
                g.height=host.d(190);
                g.setMargins(host.d(3),host.d(4),host.d(3),host.d(8));
                grid.addView(cell,g);
                cell.setOnClickListener(v->host.itemDetail(i));
                }
            searchText.addTextChangedListener(new android.text.TextWatcher(){
                public void beforeTextChanged(CharSequence s,int st,int count,int after){}
                public void onTextChanged(CharSequence s,int start,int before,int count){
                    host.closetQuery=s.toString();
                    for(int index=0;index<shown.size();index++)grid.getChildAt(index).setVisibility(matches(shown.get(index),host.closetQuery)?View.VISIBLE:View.GONE);
                }
                public void afterTextChanged(android.text.Editable e){}
            });
            }
        if(!shown.isEmpty())searchText.addTextChangedListener(new android.text.TextWatcher(){
            public void beforeTextChanged(CharSequence s,int st,int count,int after){}
            public void onTextChanged(CharSequence s,int start,int before,int count){host.closetQuery=s.toString();}
            public void afterTextChanged(android.text.Editable e){}
        });
        host.nav("Closet");
        
    }

    private static boolean matches(WardrobeItem item,String query){
        if(query==null||query.trim().isEmpty())return true;
        String q=query.toLowerCase(java.util.Locale.ROOT);
        return item.name.toLowerCase(java.util.Locale.ROOT).contains(q)||item.category.toLowerCase(java.util.Locale.ROOT).contains(q)||item.color.toLowerCase(java.util.Locale.ROOT).contains(q)||item.brand.toLowerCase(java.util.Locale.ROOT).contains(q);
    }
}
