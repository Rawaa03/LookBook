package com.example.lookbook;

import android.graphics.Color;
import android.view.Gravity;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;

/** The Me page and editable local profile. Email and password are intentionally not editable here. */
final class ProfileScreen {
    private ProfileScreen() { }

    static void show(BaseLookBookActivity host){
        host.base();
        LinearLayout b=host.body();
        b.setPadding(host.d(18),host.d(14),host.d(18),host.d(18));
        b.addView(host.overlayText("Me",24,true),host.p(-1,40));

        LinearLayout profile=host.card();
        profile.setGravity(Gravity.CENTER);
        profile.setPadding(host.d(14),host.d(16),host.d(14),host.d(14));
        profile.setBackground(host.shape(0xFDFEF3F1,26));
        b.addView(profile,host.p(-1,-2));
        android.widget.FrameLayout avatar=ProfileAvatar.create(host,92);
        profile.addView(avatar,host.p(92,92));
        avatar.setOnClickListener(v->host.chooseProfilePhoto());
        TextView name=host.text(host.currentUser.name,19,host.ink,true);
        name.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams np=host.p(-1,30);
        np.topMargin=host.d(4);
        profile.addView(name,np);
        TextView style=host.text(host.currentUser.bio,12,host.muted,false);
        style.setGravity(Gravity.CENTER);
        profile.addView(style,host.p(-1,22));
        String email=host.currentUser.email;
        if(!email.isEmpty()){
            TextView readOnlyEmail=host.text(email,11,host.muted,false);
            readOnlyEmail.setGravity(Gravity.CENTER);
            profile.addView(readOnlyEmail,host.p(-1,20));
        }
        TextView edit=host.text("Edit Profile",14,Color.WHITE,true);
        edit.setGravity(Gravity.CENTER);
        edit.setBackground(host.shape(0xFFF5A9CC,22));
        LinearLayout.LayoutParams ep=host.p(150,38);
        ep.topMargin=host.d(5);
        profile.addView(edit,ep);
        edit.setOnClickListener(v->host.editProfile());

        LinearLayout stats=host.row();
        LinearLayout.LayoutParams stp=host.p(-1,66);
        stp.topMargin=host.d(10);
        b.addView(stats,stp);
        stat(host,stats,String.valueOf(host.items.size()),"Items",R.drawable.ic_category_top);
        stat(host,stats,String.valueOf(host.outfits.size()),"Outfits",R.drawable.ic_nav_outfits);
        stat(host,stats,String.valueOf(host.wardrobeRepository.countFavorites(host.outfits)),"Favorites",R.drawable.ic_favorite);

        LinearLayout settings=host.card();
        settings.setPadding(host.d(12),host.d(7),host.d(12),host.d(8));
        LinearLayout.LayoutParams setp=host.p(-1,-2);
        setp.topMargin=host.d(10);
        b.addView(settings,setp);
        TextView header=host.text("Preferences / Settings",16,host.rose,true);
        settings.addView(header,host.p(-1,38));
        LinearLayout notify=row(host);
        settings.addView(notify,host.p(-1,44));
        addIcon(host,notify,R.drawable.ic_settings_notifications);
        notify.addView(host.text("Notifications",14,host.ink,true),new LinearLayout.LayoutParams(0,-1,1));
        Switch toggle=new Switch(host);
        toggle.setChecked(host.currentUser.notificationsEnabled);
        notify.addView(toggle);
        toggle.setOnCheckedChangeListener((button,checked)->host.userAccountRepository.updateNotifications(host.currentUserId,checked));
        addSetting(host,settings,R.drawable.ic_settings_weather,"Weather location","Sfax, TN  ›",()->
                new AlertDialog.Builder(host).setTitle("Weather location").setItems(new String[]{"Sfax, TN","Tunis, TN","Use current location"},(d,w)->host.toast("Location preference saved for this demo.")).show());
        addSetting(host,settings,R.drawable.ic_settings_goal,"Weekly outfit goal","7 outfits  ›",()->
                new AlertDialog.Builder(host).setTitle("Weekly outfit goal").setItems(new String[]{"3 outfits","5 outfits","7 outfits"},(d,w)->host.toast("Weekly goal updated.")).show());

        Button logout=host.button("Log out");
        LinearLayout.LayoutParams lp=host.p(150,44);
        lp.gravity=Gravity.CENTER_HORIZONTAL;
        lp.topMargin=host.d(12);
        b.addView(logout,lp);
        logout.setOnClickListener(v->host.logout());
        host.nav("Me");
    }

    private static void stat(BaseLookBookActivity host,LinearLayout parent,String value,String label,int iconResource){
        LinearLayout card=host.card();
        card.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,-1,1);
        cp.setMargins(host.d(3),0,host.d(3),0);
        parent.addView(card,cp);
        LinearLayout valueRow=row(host);
        valueRow.setGravity(Gravity.CENTER);
        card.addView(valueRow,host.p(-1,27));
        ImageView icon=new ImageView(host);
        icon.setImageResource(iconResource);
        icon.setImageTintList(android.content.res.ColorStateList.valueOf(host.rose));
        LinearLayout.LayoutParams iconLp=host.p(15,15);
        iconLp.rightMargin=host.d(3);
        valueRow.addView(icon,iconLp);
        TextView count=host.text(value,16,host.ink,true);
        count.setGravity(Gravity.CENTER);
        valueRow.addView(count);
        TextView caption=host.text(label,10,host.muted,false);
        caption.setGravity(Gravity.CENTER);
        card.addView(caption);
    }

    private static LinearLayout row(BaseLookBookActivity host){
        LinearLayout row=new LinearLayout(host);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        return row;
    }

    private static void addIcon(BaseLookBookActivity host,LinearLayout parent,int iconResource){
        ImageView icon=new ImageView(host);
        icon.setImageResource(iconResource);
        icon.setImageTintList(android.content.res.ColorStateList.valueOf(host.rose));
        LinearLayout.LayoutParams ip=host.p(20,20);
        ip.rightMargin=host.d(9);
        parent.addView(icon,ip);
    }

    private static void addSetting(BaseLookBookActivity host,LinearLayout parent,int iconResource,String left,String right,Runnable action){
        LinearLayout row=row(host);
        row.setPadding(host.d(2),0,host.d(2),0);
        parent.addView(row,host.p(-1,46));
        addIcon(host,row,iconResource);
        row.addView(host.text(left,13,host.ink,true),new LinearLayout.LayoutParams(0,-1,1));
        TextView detail=host.text(right,11,host.muted,false);
        row.addView(detail);
        row.setOnClickListener(v->action.run());
    }

}
