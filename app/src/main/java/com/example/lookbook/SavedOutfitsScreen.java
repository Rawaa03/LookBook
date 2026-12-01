package com.example.lookbook;

import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** Prototype-style outfit gallery with style filters, search, and edit/delete controls. */
final class SavedOutfitsScreen {
    private SavedOutfitsScreen() { }

    static void show(BaseLookBookActivity host) {
        host.base();
        LinearLayout header=host.row();
        header.setPadding(host.d(18),host.d(5),host.d(18),0);
        host.root.addView(header,host.p(-1,55));
        header.addView(host.overlayText("Outfits",25,true),new LinearLayout.LayoutParams(0,-1,1));
        LinearLayout create=host.row();
        create.setGravity(Gravity.CENTER);
        create.setPadding(host.d(6),0,host.d(6),0);
        create.setBackground(host.shape(0xFFFCE8E8,20));
        ImageView addIcon=new ImageView(host);
        addIcon.setImageResource(R.drawable.ic_nav_create);
        addIcon.setImageTintList(android.content.res.ColorStateList.valueOf(host.rose));
        create.addView(addIcon,host.p(15,15));
        TextView addLabel=host.text("Add Outfit",11,host.rose,true);
        addLabel.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams addLabelP=host.p(-2,-1);
        addLabelP.leftMargin=host.d(3);
        create.addView(addLabel,addLabelP);
        header.addView(create,host.p(116,36));
        create.setOnClickListener(v->{host.chosen.clear();host.editingOutfit=null;host.outfitDraftName="";host.builder();});

        LinearLayout b=host.body();
        b.addView(host.overlayText("Hello, "+host.profileRepository.name()+" !",13,true),host.p(-1,24));
        LinearLayout search=host.row();
        search.setGravity(Gravity.CENTER_VERTICAL);
        search.setPadding(host.d(10),0,host.d(10),0);
        search.setBackground(host.shape(0xFFFCE8E8,18));
        LinearLayout.LayoutParams searchP=host.p(-1,42);
        searchP.bottomMargin=host.d(6);
        b.addView(search,searchP);
        ImageView searchIcon=new ImageView(host);
        searchIcon.setImageResource(R.drawable.ic_search);
        searchIcon.setImageTintList(android.content.res.ColorStateList.valueOf(host.muted));
        LinearLayout.LayoutParams searchIconLp=host.p(20,20);
        searchIconLp.rightMargin=host.d(7);
        search.addView(searchIcon,searchIconLp);
        EditText query=new EditText(host);
        query.setSingleLine(true);
        query.setTextSize(13);
        query.setGravity(Gravity.CENTER_VERTICAL);
        query.setPadding(0,0,host.d(4),0);
        query.setTextColor(host.ink);
        query.setHintTextColor(host.muted);
        query.setHint("Search outfits...");
        query.setText(host.outfitSearchQuery);
        query.setBackgroundColor(Color.TRANSPARENT);
        search.addView(query,new LinearLayout.LayoutParams(0,-1,1));

        HorizontalScrollView stylesScroll=new HorizontalScrollView(host);
        stylesScroll.setHorizontalScrollBarEnabled(false);
        b.addView(stylesScroll,host.p(-1,39));
        LinearLayout stylesRow=host.row();
        stylesScroll.addView(stylesRow);
        List<String> styles=Arrays.asList("All","Casual","Fancy","Summer","Sporty");
        for(String value:styles){
            TextView chip=host.chip(value,value.equals(host.outfitStyleFilter));
            LinearLayout.LayoutParams cp=host.p(-2,31);
            cp.rightMargin=host.d(6);
            stylesRow.addView(chip,cp);
            chip.setOnClickListener(v->{
                host.outfitSearchQuery=query.getText().toString();
                host.outfitStyleFilter=value;
                show(host);
            });
        }

        if(host.outfits.isEmpty()){
            LinearLayout empty=host.card();
            empty.setGravity(Gravity.CENTER);
            b.addView(empty,host.p(-1,190));
            empty.addView(host.text("Your outfit book is waiting",18,host.ink,true));
        }else{
            GridLayout grid=new GridLayout(host);
            grid.setColumnCount(2);
            b.addView(grid,host.p(-1,-2));
            ArrayList<View> cards=new ArrayList<>();
            for(Outfit outfit:host.outfits){
                LinearLayout card=host.card();
                card.setPadding(host.d(8),host.d(8),host.d(8),host.d(8));
                GridLayout.LayoutParams gp=new GridLayout.LayoutParams();
                gp.width=host.getResources().getDisplayMetrics().widthPixels/2-host.d(28);
                gp.height=host.d(230);
                gp.setMargins(host.d(3),host.d(4),host.d(3),host.d(6));
                grid.addView(card,gp);
                cards.add(card);

                LinearLayout preview=host.row();
                preview.setGravity(Gravity.CENTER);
                preview.setBackground(host.shape(0xFFFFF2F5,15));
                card.addView(preview,new LinearLayout.LayoutParams(-1,0,1));
                int visible=0;
                for(String itemId:outfit.itemIds){
                    WardrobeItem item=host.find(itemId);
                    if(item!=null&&visible<4){host.piece(preview,item,28,false);visible++;}
                }
                TextView title=host.text(outfit.name,14,host.ink,true);
                title.setMaxLines(1);
                title.setEllipsize(android.text.TextUtils.TruncateAt.END);
                LinearLayout.LayoutParams titleP=host.p(-1,25);
                titleP.topMargin=host.d(3);
                card.addView(title,titleP);
                TextView style=host.text(outfit.style,11,host.muted,false);
                card.addView(style,host.p(-1,19));

                LinearLayout actions=host.row();
                LinearLayout.LayoutParams actionsP=host.p(-1,34);
                actionsP.topMargin=host.d(4);
                card.addView(actions,actionsP);
                TextView modify=host.text("Modify",11,host.rose,true);
                modify.setGravity(Gravity.CENTER);
                modify.setBackground(host.stroke(Color.WHITE,host.line,14));
                actions.addView(modify,new LinearLayout.LayoutParams(0,-1,1));
                TextView delete=host.text("Delete",11,host.rose,true);
                delete.setGravity(Gravity.CENTER);
                delete.setBackground(host.stroke(Color.WHITE,host.line,14));
                LinearLayout.LayoutParams deleteP=new LinearLayout.LayoutParams(0,-1,1);
                deleteP.leftMargin=host.d(5);
                actions.addView(delete,deleteP);

                ArrayList<WardrobeItem> group=itemsFor(host,outfit);
                card.setOnClickListener(v->host.detail(group));
                modify.setOnClickListener(v->{
                    host.chosen.clear();
                    host.chosen.addAll(outfit.itemIds);
                    host.editingOutfit=outfit;
                    host.builder();
                });
                delete.setOnClickListener(v->new AlertDialog.Builder(host)
                        .setMessage("Delete this outfit?")
                        .setNegativeButton("Cancel",null)
                        .setPositiveButton("Delete",(dialog,which)->{
                            host.outfits.remove(outfit);
                            host.save();
                            show(host);
                        }).show());
            }
            query.addTextChangedListener(new android.text.TextWatcher(){
                public void beforeTextChanged(CharSequence s,int start,int count,int after){}
                public void onTextChanged(CharSequence s,int start,int before,int count){
                    host.outfitSearchQuery=s.toString();
                    for(int index=0;index<host.outfits.size();index++){
                        Outfit outfit=host.outfits.get(index);
                        boolean styleMatches=host.outfitStyleFilter.equals("All")||host.outfitStyleFilter.equalsIgnoreCase(outfit.style);
                        boolean nameMatches=outfit.name.toLowerCase(Locale.ROOT).contains(host.outfitSearchQuery.toLowerCase(Locale.ROOT));
                        cards.get(index).setVisibility(styleMatches&&nameMatches?View.VISIBLE:View.GONE);
                    }
                }
                public void afterTextChanged(android.text.Editable e){}
            });
            // Apply the selected style when rendering after changing a filter.
            for(int index=0;index<host.outfits.size();index++){
                Outfit outfit=host.outfits.get(index);
                boolean styleMatches=host.outfitStyleFilter.equals("All")||host.outfitStyleFilter.equalsIgnoreCase(outfit.style);
                boolean nameMatches=outfit.name.toLowerCase(Locale.ROOT).contains(host.outfitSearchQuery.toLowerCase(Locale.ROOT));
                cards.get(index).setVisibility(styleMatches&&nameMatches?View.VISIBLE:View.GONE);
            }
        }
        host.nav("Outfits");
    }

    private static ArrayList<WardrobeItem> itemsFor(BaseLookBookActivity host,Outfit outfit){
        ArrayList<WardrobeItem> result=new ArrayList<>();
        for(String id:outfit.itemIds){WardrobeItem item=host.find(id);if(item!=null)result.add(item);}
        return result;
    }
}
