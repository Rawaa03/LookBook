package com.example.lookbook;

import android.graphics.Color;
import android.text.InputType;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;

/** Login and signup screens styled to match the provided LookBook prototype. */
final class AccountScreen {
    private AccountScreen() { }

    static void show(BaseLookBookActivity host, boolean sign) {
        host.base();
        LinearLayout body=host.body();
        body.setPadding(host.d(20),host.d(sign?55:32),host.d(20),host.d(20));
        TextView title=host.text(sign?"Login":"Sign up",34,Color.WHITE,true);
        title.setGravity(Gravity.CENTER);
        title.setShadowLayer(host.d(2),host.d(1),host.d(2),0x99000000);
        body.addView(title,host.p(-1,sign?95:70));

        LinearLayout card=host.col();
        card.setPadding(host.d(14),host.d(14),host.d(14),host.d(14));
        card.setBackground(host.shape(0xFDFDE9EA,24));
        body.addView(card,host.p(-1,-2));

        final EditText name=!sign?field(host,card,"Name","Your name",InputType.TYPE_CLASS_TEXT):null;
        final EditText age=!sign?field(host,card,"Age","Your age",InputType.TYPE_CLASS_NUMBER):null;
        EditText email=field(host,card,"Email","Email address",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        EditText password=field(host,card,"Password","Password",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);

        if(sign){
            TextView forgot=host.text("Forgot password",12,0xFF704B59,false);
            forgot.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
            forgot.setPaintFlags(forgot.getPaintFlags()|8);
            LinearLayout.LayoutParams fp=host.p(-1,30);
            card.addView(forgot,fp);
            forgot.setOnClickListener(v->forgotPassword(host,email.getText().toString().trim()));
        }

        TextView button=host.text(sign?"Login":"Sign up",16,Color.WHITE,true);
        button.setGravity(Gravity.CENTER);
        button.setBackground(host.shape(0xFFE3A7AA,15));
        LinearLayout.LayoutParams bp=host.p(-1,52);
        bp.setMargins(host.d(10),host.d(14),host.d(10),host.d(2));
        body.addView(button,bp);
        button.setOnClickListener(v->{
            if(email.length()==0||password.length()==0||(!sign&&(name.length()==0||age.length()==0))){
                host.toast("Please fill in the required fields.");
                return;
            }
            if(!sign){
                host.profileRepository.saveIdentity(name.getText().toString().trim(),age.getText().toString().trim(),email.getText().toString().trim());
            }
            host.home();
        });

        TextView switchPage=host.text(sign?"No account?  Sign up":"Already have an account?  Login",13,0xFF704B59,false);
        switchPage.setGravity(Gravity.CENTER);
        switchPage.setPaintFlags(switchPage.getPaintFlags()|8);
        LinearLayout.LayoutParams sw=host.p(-1,42);
        sw.topMargin=host.d(4);
        body.addView(switchPage,sw);
        switchPage.setOnClickListener(v->host.account(!sign));
    }

    private static EditText field(BaseLookBookActivity host,LinearLayout parent,String label,String hint,int inputType){
        TextView title=host.text(label,15,0xFFD88591,true);
        LinearLayout.LayoutParams tp=host.p(-1,27);
        tp.topMargin=host.d(4);
        parent.addView(title,tp);
        EditText input=new EditText(host);
        input.setSingleLine(true);
        input.setTextSize(14);
        input.setTextColor(0xFF9A6876);
        input.setHint(hint);
        input.setHintTextColor(0xFFBF9AA2);
        input.setInputType(inputType);
        input.setPadding(host.d(11),0,host.d(11),0);
        input.setBackground(host.stroke(Color.WHITE,0xFFF0B5C1,12));
        parent.addView(input,host.p(-1,42));
        return input;
    }

    private static void forgotPassword(BaseLookBookActivity host,String currentEmail){
        EditText email=new EditText(host);
        email.setSingleLine(true);
        email.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        email.setHint("Email address");
        if(!currentEmail.isEmpty())email.setText(currentEmail);
        LinearLayout wrap=host.col();
        wrap.setPadding(host.d(22),host.d(8),host.d(22),0);
        wrap.addView(email,host.p(-1,50));
        new AlertDialog.Builder(host)
                .setTitle("Reset password")
                .setMessage("Enter the email connected to your account.")
                .setView(wrap)
                .setNegativeButton("Cancel",null)
                .setPositiveButton("Continue",(dialog,which)->host.toast("Password reset needs an email sign-in service to be connected."))
                .show();
    }
}
