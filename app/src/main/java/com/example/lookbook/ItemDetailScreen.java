package com.example.lookbook;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import java.io.*;
import java.util.*;

/** Screen renderer for the LookBook ItemDetail flow. */
final class ItemDetailScreen {
    private ItemDetailScreen() { }
    static void show(BaseLookBookActivity host, WardrobeItem i) {

        host.base();
        host.top("‹","Closet piece",host::closet);
        LinearLayout b=host.body();
        b.addView(host.itemCell(i,false),host.p(-1,340));
        TextView note=host.overlayText("Background cutout saved on this device",13,false);
        note.setGravity(17);
        b.addView(note,host.p(-1,44));
        String metadata=(i.color.isEmpty()?"":i.color)+(i.color.isEmpty()||i.brand.isEmpty()?"":"  ·  ")+(i.brand.isEmpty()?"":i.brand);
        if(!metadata.isEmpty()){
            TextView details=host.text(metadata,13,host.ink,false);
            details.setGravity(17);
            LinearLayout info=host.card();
            info.setGravity(17);
            b.addView(info,host.p(-1,38));
            info.addView(details);
        }
        Button edit=host.outline("Modify item");
        b.addView(edit,host.p(-1,48));
        edit.setOnClickListener(v->host.itemEdit(i));
        Button rm=host.outline("Remove from closet");
        LinearLayout.LayoutParams removeParams=host.p(-1,48);
        removeParams.topMargin=host.d(8);
        b.addView(rm,removeParams);
        rm.setOnClickListener(v->new androidx.appcompat.app.AlertDialog.Builder(host).setMessage("Remove this piece from your closet?").setNegativeButton("Keep",null).setPositiveButton("Remove",(d,w)->{
            host.items.remove(i);
            host.save();
            host.closet();
            }
        ).show());
        host.nav("Closet");
        
    }
}
