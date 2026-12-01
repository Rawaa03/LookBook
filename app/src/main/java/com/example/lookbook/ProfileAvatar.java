package com.example.lookbook;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

/** Circular profile photo with an initials fallback and a small edit glyph. */
final class ProfileAvatar {
    private ProfileAvatar() { }

    static FrameLayout create(BaseLookBookActivity host,int size){
        FrameLayout wrapper=new FrameLayout(host);
        FrameLayout circle=new FrameLayout(host);
        circle.setBackground(host.shape(0xFFFFD8E7,size/2));
        circle.setClipToOutline(true);
        FrameLayout.LayoutParams circleLp=new FrameLayout.LayoutParams(-1,-1,Gravity.CENTER);
        wrapper.addView(circle,circleLp);
        String path=host.profileRepository.avatarPath();
        Bitmap bitmap=path==null?null:BitmapFactory.decodeFile(path);
        if(bitmap!=null){
            ImageView photo=new ImageView(host);
            photo.setScaleType(ImageView.ScaleType.CENTER_CROP);
            photo.setImageBitmap(bitmap);
            circle.addView(photo,new FrameLayout.LayoutParams(-1,-1));
        }else{
            String name=host.profileRepository.name();
            String initial=name==null||name.trim().isEmpty()?"Y":name.trim().substring(0,1).toUpperCase(java.util.Locale.ROOT);
            TextView letter=host.text(initial,36,host.rose,true);
            letter.setGravity(Gravity.CENTER);
            circle.addView(letter,new FrameLayout.LayoutParams(-1,-1));
        }
        FrameLayout badge=new FrameLayout(host);
        badge.setBackground(host.shape(Color.WHITE,12));
        badge.setElevation(host.d(2));
        ImageView edit=new ImageView(host);
        edit.setImageResource(R.drawable.ic_edit);
        edit.setImageTintList(android.content.res.ColorStateList.valueOf(host.rose));
        FrameLayout.LayoutParams editLp=new FrameLayout.LayoutParams(host.d(15),host.d(15),Gravity.CENTER);
        badge.addView(edit,editLp);
        FrameLayout.LayoutParams badgeLp=new FrameLayout.LayoutParams(host.d(25),host.d(25),Gravity.BOTTOM|Gravity.RIGHT);
        wrapper.addView(badge,badgeLp);
        return wrapper;
    }
}
