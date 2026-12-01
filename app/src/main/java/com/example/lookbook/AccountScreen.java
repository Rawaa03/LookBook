package com.example.lookbook;

import android.graphics.Color;
import android.text.InputType;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ImageButton;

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
        EditText password=passwordField(host,card);

        TextView button=host.text(sign?"Login":"Sign up",16,Color.WHITE,true);
        button.setGravity(Gravity.CENTER);
        button.setBackground(host.shape(0xFFE3A7AA,15));
        LinearLayout.LayoutParams bp=host.p(-1,52);
        bp.setMargins(host.d(10),host.d(14),host.d(10),host.d(2));
        body.addView(button,bp);
        button.setOnClickListener(v->{
            if(email.getText().toString().trim().isEmpty()||password.length()==0
                    ||(!sign&&(name.getText().toString().trim().isEmpty()||age.getText().toString().trim().isEmpty()))){
                host.toast("Please fill in the required fields.");
                return;
            }
            String address=email.getText().toString().trim();
            String secret=password.getText().toString();
            if(!android.util.Patterns.EMAIL_ADDRESS.matcher(address).matches()){
                host.toast("Enter a valid email address.");
                return;
            }
            long userId;
            if(sign){
                userId=host.userAccountRepository.authenticate(address,secret);
                if(userId<0){host.toast("Email or password is incorrect.");return;}
            }else{
                if(secret.length()<8){host.toast("Password must have at least 8 characters.");return;}
                userId=host.userAccountRepository.createAccount(name.getText().toString().trim(),
                        age.getText().toString().trim(),address,secret);
                if(userId<0){host.toast("An account with this email already exists.");return;}
            }
            host.startSession(userId);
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

    private static EditText passwordField(BaseLookBookActivity host,LinearLayout parent){
        TextView title=host.text("Password",15,0xFFD88591,true);
        LinearLayout.LayoutParams titleParams=host.p(-1,27);
        titleParams.topMargin=host.d(4);
        parent.addView(title,titleParams);

        LinearLayout row=host.row();
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(host.d(11),0,host.d(7),0);
        row.setBackground(host.stroke(Color.WHITE,0xFFF0B5C1,12));
        parent.addView(row,host.p(-1,42));

        EditText input=new EditText(host);
        input.setSingleLine(true);
        input.setTextSize(14);
        input.setTextColor(0xFF9A6876);
        input.setHint("Password");
        input.setHintTextColor(0xFFBF9AA2);
        input.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
        input.setPadding(0,0,host.d(6),0);
        input.setBackgroundColor(Color.TRANSPARENT);
        row.addView(input,new LinearLayout.LayoutParams(0,-1,1f));

        ImageButton visibility=new ImageButton(host);
        visibility.setImageResource(R.drawable.ic_visibility);
        visibility.setContentDescription("Show password");
        visibility.setBackgroundColor(Color.TRANSPARENT);
        visibility.setPadding(host.d(7),host.d(7),host.d(7),host.d(7));
        row.addView(visibility,host.p(38,38));

        visibility.setOnClickListener(v->{
            boolean show=input.getInputType()==(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
            int cursor=input.getSelectionStart();
            input.setInputType(InputType.TYPE_CLASS_TEXT|(show
                    ?InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                    :InputType.TYPE_TEXT_VARIATION_PASSWORD));
            input.setSelection(Math.max(0,cursor));
            visibility.setImageResource(show?R.drawable.ic_visibility_off:R.drawable.ic_visibility);
            visibility.setContentDescription(show?"Hide password":"Show password");
        });
        return input;
    }

}
