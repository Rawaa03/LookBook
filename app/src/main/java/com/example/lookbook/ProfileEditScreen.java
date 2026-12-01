package com.example.lookbook;

import android.graphics.Color;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Full-page profile editor with a read-only email and no password field. */
final class ProfileEditScreen {
    private ProfileEditScreen() { }

    static void show(BaseLookBookActivity host){
        host.base();
        host.top("‹","Edit Profile",host::profile);
        LinearLayout b=host.body();
        LinearLayout card=host.col();
        card.setPadding(host.d(14),host.d(14),host.d(14),host.d(15));
        card.setBackground(host.shape(0xFDFEF3F1,24));
        b.addView(card,host.p(-1,-2));

        android.widget.FrameLayout avatar=ProfileAvatar.create(host,86);
        LinearLayout.LayoutParams avatarLp=host.p(86,86);
        avatarLp.gravity=Gravity.CENTER_HORIZONTAL;
        card.addView(avatar,avatarLp);
        TextView change=host.text("Change profile photo",13,host.rose,true);
        change.setGravity(Gravity.CENTER);
        card.addView(change,host.p(-1,32));

        EditText name=field(host,card,"Name",host.profileRepository.name());
        EditText age=field(host,card,"Age",host.profileRepository.age());
        age.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        EditText bio=multiLineField(host,card,"Bio",host.profileRepository.bio());
        TextView emailLabel=host.text("Email (read-only)",14,host.rose,true);
        LinearLayout.LayoutParams emailLabelLp=host.p(-1,25);
        emailLabelLp.topMargin=host.d(7);
        card.addView(emailLabel,emailLabelLp);
        EditText email=new EditText(host);
        email.setSingleLine(true);
        String savedEmail=host.profileRepository.email();
        email.setText(savedEmail.isEmpty()?"Not set":savedEmail);
        email.setTextSize(14);
        email.setTextColor(host.muted);
        email.setEnabled(false);
        email.setPadding(host.d(11),0,host.d(11),0);
        email.setBackground(host.stroke(0xFFF5E8EA,host.line,12));
        card.addView(email,host.p(-1,42));
        TextView passwordNote=host.text("To reset your password, use Forgot password on the Login page.",11,host.muted,false);
        LinearLayout.LayoutParams noteLp=host.p(-1,-2);
        noteLp.topMargin=host.d(8);
        card.addView(passwordNote,noteLp);

        avatar.setOnClickListener(v->changeProfilePhoto(host,name,age,bio));
        change.setOnClickListener(v->changeProfilePhoto(host,name,age,bio));

        LinearLayout actions=host.row();
        LinearLayout.LayoutParams actionsLp=host.p(-1,48);
        actionsLp.topMargin=host.d(14);
        b.addView(actions,actionsLp);
        android.widget.Button cancel=host.outline("Cancel");
        android.widget.Button save=host.button("Save");
        LinearLayout.LayoutParams actionWidth=new LinearLayout.LayoutParams(0,-1,1);
        actionWidth.rightMargin=host.d(5);
        actions.addView(cancel,actionWidth);
        LinearLayout.LayoutParams saveWidth=new LinearLayout.LayoutParams(0,-1,1);
        saveWidth.leftMargin=host.d(5);
        actions.addView(save,saveWidth);
        cancel.setOnClickListener(v->host.profile());
        save.setOnClickListener(v->{
            String value=name.getText().toString().trim();
            if(value.isEmpty())value=host.profileRepository.name();
            host.profileRepository.saveProfile(value,age.getText().toString().trim(),bio.getText().toString().trim());
            host.profile();
            host.toast("Profile saved");
        });
        host.nav("Me");
    }

    private static EditText field(BaseLookBookActivity host,LinearLayout parent,String label,String value){
        TextView title=host.text(label,14,host.rose,true);
        LinearLayout.LayoutParams labelLp=host.p(-1,25);
        labelLp.topMargin=host.d(7);
        parent.addView(title,labelLp);
        EditText edit=new EditText(host);
        edit.setSingleLine(true);
        edit.setText(value);
        edit.setTextSize(14);
        edit.setTextColor(host.ink);
        edit.setPadding(host.d(11),0,host.d(11),0);
        edit.setBackground(host.stroke(Color.WHITE,0xFFF0B5C1,12));
        parent.addView(edit,host.p(-1,42));
        return edit;
    }

    private static EditText multiLineField(BaseLookBookActivity host,LinearLayout parent,String label,String value){
        TextView title=host.text(label,14,host.rose,true);
        LinearLayout.LayoutParams labelLp=host.p(-1,25);
        labelLp.topMargin=host.d(7);
        parent.addView(title,labelLp);
        EditText edit=new EditText(host);
        edit.setText(value);
        edit.setTextSize(14);
        edit.setTextColor(host.ink);
        edit.setGravity(Gravity.TOP|Gravity.START);
        edit.setMinLines(2);
        edit.setMaxLines(3);
        edit.setPadding(host.d(11),host.d(8),host.d(11),host.d(8));
        edit.setBackground(host.stroke(Color.WHITE,0xFFF0B5C1,12));
        parent.addView(edit,host.p(-1,64));
        return edit;
    }

    private static void changeProfilePhoto(BaseLookBookActivity host,EditText name,EditText age,EditText bio){
        String current=name.getText().toString().trim();
        if(!current.isEmpty())host.profileRepository.saveProfile(current,age.getText().toString().trim(),bio.getText().toString().trim());
        host.chooseProfilePhotoFromEdit();
    }
}
