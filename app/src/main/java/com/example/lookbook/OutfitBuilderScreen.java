package com.example.lookbook;

import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Locale;
import java.util.UUID;

/** Outfit builder with a single soft card, compact item grid, and a fixed save action. */
final class OutfitBuilderScreen {
    private OutfitBuilderScreen() { }

    static void show(BaseLookBookActivity host) {
        host.base();
        boolean editing=host.editingOutfit!=null;
        host.top("‹",editing?"Modify outfit":"Create an outfit",editing?host::saved:host::home);
        LinearLayout b=host.body();
        b.addView(host.overlayText("Build a look from your closet",14,false),host.p(-1,30));

        LinearLayout panel=host.col();
        panel.setPadding(host.d(12),host.d(12),host.d(12),host.d(13));
        panel.setBackground(host.shape(0xFDFEF3F1,22));
        b.addView(panel,host.p(-1,-2));

        LinearLayout preview=host.row();
        preview.setGravity(Gravity.CENTER);
        preview.setBackground(host.shape(0xFFFFF2F5,17));
        panel.addView(preview,host.p(-1,78));
        int selectedCount=0;
        for(String id:host.chosen){
            WardrobeItem item=host.find(id);
            if(item!=null){host.piece(preview,item,52,false);selectedCount++;}
        }
        if(selectedCount==0){
            TextView hint=host.text("Choose pieces below  ↓",14,host.muted,false);
            hint.setGravity(Gravity.CENTER);
            preview.addView(hint);
        }

        HorizontalScrollView categoryScroll=new HorizontalScrollView(host);
        categoryScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout.LayoutParams categoryScrollLp=host.p(-1,41);
        categoryScrollLp.topMargin=host.d(9);
        panel.addView(categoryScroll,categoryScrollLp);
        LinearLayout categories=host.row();
        categoryScroll.addView(categories);
        for(String category:host.cats){
            TextView chip=host.chip(category,category.equals(host.outfitFilter));
            LinearLayout.LayoutParams chipLp=host.p(-2,32);
            chipLp.rightMargin=host.d(6);
            categories.addView(chip,chipLp);
            chip.setOnClickListener(v->{
                host.outfitFilter=category;
                host.builder();
            });
        }

        TextView chooseTitle=host.text("Choose "+host.outfitFilter.toLowerCase(Locale.ROOT),16,host.ink,true);
        LinearLayout.LayoutParams chooseLp=host.p(-1,30);
        chooseLp.topMargin=host.d(5);
        panel.addView(chooseTitle,chooseLp);
        ArrayList<WardrobeItem> matching=new ArrayList<>();
        for(WardrobeItem item:host.items)if(item.category.equals(host.outfitFilter))matching.add(item);
        if(matching.isEmpty()){
            TextView empty=host.text("No pieces in this category yet.",13,host.muted,false);
            panel.addView(empty,host.p(-1,42));
            Button add=host.outline("＋ Add a piece");
            panel.addView(add,host.p(-1,42));
            add.setOnClickListener(v->host.addItemSource());
        }else{
            GridLayout grid=new GridLayout(host);
            grid.setColumnCount(2);
            panel.addView(grid,host.p(-1,-2));
            int screenDp=(int)(host.getResources().getDisplayMetrics().widthPixels/host.getResources().getDisplayMetrics().density);
            int cellWidth=Math.max(host.d(118),(screenDp-host.d(74))/2);
            for(WardrobeItem item:matching){
                View cell=host.itemCell(item,true);
                GridLayout.LayoutParams cellLp=new GridLayout.LayoutParams();
                cellLp.width=cellWidth;
                cellLp.height=host.d(160);
                cellLp.setMargins(host.d(3),host.d(3),host.d(3),host.d(5));
                grid.addView(cell,cellLp);
                cell.setOnClickListener(v->{
                    if(!host.chosen.add(item.id))host.chosen.remove(item.id);
                    host.builder();
                });
            }
        }

        EditText name=host.field(panel,"Name your look","Outfit name");
        String existingName=editing?host.editingOutfit.name:host.outfitDraftName;
        if(existingName!=null&&!existingName.isEmpty())name.setText(existingName);
        name.addTextChangedListener(new android.text.TextWatcher(){
            public void beforeTextChanged(CharSequence s,int start,int count,int after){}
            public void onTextChanged(CharSequence s,int start,int before,int count){if(editing)host.editingOutfit.name=s.toString();else host.outfitDraftName=s.toString();}
            public void afterTextChanged(android.text.Editable e){}
        });

        TextView styleLabel=host.text("Style",13,host.ink,true);
        LinearLayout.LayoutParams styleLabelLp=host.p(-1,25);
        styleLabelLp.topMargin=host.d(5);
        panel.addView(styleLabel,styleLabelLp);
        Spinner style=new Spinner(host);
        style.setBackground(host.stroke(Color.WHITE,host.line,12));
        style.setPadding(host.d(8),0,host.d(8),0);
        String[] styles={"Casual","Fancy","Summer","Sporty"};
        style.setAdapter(new ArrayAdapter<>(host,android.R.layout.simple_spinner_dropdown_item,styles));
        String selectedStyle=editing?host.editingOutfit.style:host.outfitBuilderStyle;
        for(int index=0;index<styles.length;index++)if(styles[index].equals(selectedStyle))style.setSelection(index);
        host.outfitBuilderStyle=selectedStyle;
        style.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){
            public void onItemSelected(android.widget.AdapterView<?> parent,View view,int position,long id){if(editing)host.editingOutfit.style=styles[position];else host.outfitBuilderStyle=styles[position];}
            public void onNothingSelected(android.widget.AdapterView<?> parent){}
        });
        panel.addView(style,host.p(-1,42));

        Button save=host.button(editing?"Save changes":"Save outfit");
        LinearLayout.LayoutParams saveLp=host.p(-1,50);
        saveLp.setMargins(host.d(19),host.d(8),host.d(19),host.d(8));
        host.root.addView(save,saveLp);
        save.setOnClickListener(v->{
            if(host.chosen.size()<2){host.toast("Choose at least two pieces.");return;}
            String title=name.getText().toString().trim();
            if(title.isEmpty())title="My new look";
            String chosenStyle=String.valueOf(style.getSelectedItem());
            if(host.editingOutfit!=null){
                host.editingOutfit.name=title;
                host.editingOutfit.style=chosenStyle;
                host.editingOutfit.itemIds.clear();
                host.editingOutfit.itemIds.addAll(host.chosen);
                host.editingOutfit=null;
            }else host.outfits.add(new Outfit(UUID.randomUUID().toString(),title,chosenStyle,new ArrayList<>(host.chosen)));
            host.save();
            host.chosen.clear();
            host.outfitDraftName="";
            host.saved();
            host.toast("Outfit saved");
        });
        host.nav("Create");
    }
}
