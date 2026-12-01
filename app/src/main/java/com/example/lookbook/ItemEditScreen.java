package com.example.lookbook;

import android.graphics.Color;
import android.view.Gravity;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

/** Item editor laid out as the same soft card used by Add item. */
final class ItemEditScreen {
    private ItemEditScreen() { }

    static void show(BaseLookBookActivity host,WardrobeItem item){
        host.base();
        host.top("‹","Modify item",()->host.itemDetail(item));
        LinearLayout b=host.body();
        LinearLayout card=host.col();
        card.setPadding(host.d(12),host.d(12),host.d(12),host.d(14));
        card.setBackground(host.shape(0xFDFEF3F1,23));
        b.addView(card,host.p(-1,-2));
        TextView title=host.text("Edit closet piece",20,host.ink,true);
        title.setGravity(Gravity.CENTER);
        card.addView(title,host.p(-1,35));
        card.addView(host.itemCell(item,false),host.p(-1,170));
        EditText name=field(host,card,"Name",item.name);
        TextView categoryLabel=host.text("Category",14,host.rose,true);
        LinearLayout.LayoutParams cl=host.p(-1,25);
        cl.topMargin=host.d(7);
        card.addView(categoryLabel,cl);
        Spinner category=new Spinner(host);
        category.setBackground(host.stroke(0xFFFCE8E8,0xFFF0B5C1,12));
        category.setPadding(host.d(8),0,host.d(8),0);
        category.setAdapter(new ArrayAdapter<>(host,android.R.layout.simple_spinner_dropdown_item,host.cats));
        for(int index=0;index<host.cats.length;index++)if(host.cats[index].equals(item.category))category.setSelection(index);
        card.addView(category,host.p(-1,43));
        EditText color=field(host,card,"Color",item.color);
        EditText brand=field(host,card,"Brand",item.brand);

        LinearLayout actions=host.row();
        LinearLayout.LayoutParams actionsP=host.p(-1,48);
        actionsP.topMargin=host.d(12);
        b.addView(actions,actionsP);
        android.widget.Button cancel=host.outline("Cancel");
        android.widget.Button save=host.button("Save");
        LinearLayout.LayoutParams a=new LinearLayout.LayoutParams(0,-1,1);
        a.rightMargin=host.d(5);
        actions.addView(cancel,a);
        LinearLayout.LayoutParams s=new LinearLayout.LayoutParams(0,-1,1);
        s.leftMargin=host.d(5);
        actions.addView(save,s);
        cancel.setOnClickListener(v->host.itemDetail(item));
        save.setOnClickListener(v->{
            String updated=name.getText().toString().trim();
            if(!updated.isEmpty())item.name=updated;
            item.category=String.valueOf(category.getSelectedItem());
            item.color=color.getText().toString().trim();
            item.brand=brand.getText().toString().trim();
            host.save();
            host.itemDetail(item);
            host.toast("Item updated");
        });
        host.nav("Closet");
    }

    private static EditText field(BaseLookBookActivity host,LinearLayout parent,String label,String value){
        TextView title=host.text(label,14,host.rose,true);
        LinearLayout.LayoutParams titleP=host.p(-1,25);
        titleP.topMargin=host.d(7);
        parent.addView(title,titleP);
        EditText input=new EditText(host);
        input.setSingleLine(true);
        input.setText(value);
        input.setTextSize(14);
        input.setTextColor(host.ink);
        input.setHint(label);
        input.setPadding(host.d(11),0,host.d(11),0);
        input.setBackground(host.stroke(Color.WHITE,0xFFF0B5C1,12));
        parent.addView(input,host.p(-1,42));
        return input;
    }
}
