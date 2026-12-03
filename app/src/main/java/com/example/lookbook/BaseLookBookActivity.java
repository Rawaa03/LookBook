package com.example.lookbook;

import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import java.io.*;
import java.util.*;

public abstract class BaseLookBookActivity extends AppCompatActivity {

 int ink,muted,rose,pink,paper,line;

 String[] cats={
        "Tops","Bottoms","Dresses","Shoes","Bags","Accessories"}
    ;
    ArrayList<WardrobeItem> items=new ArrayList<>();
    ArrayList<Outfit> outfits=new ArrayList<>();
    ArrayList<WardrobeItem> dailyLook;
    Outfit editingOutfit;
    UserAccountRepository userAccountRepository;
    UserAccountRepository.Account currentUser;
    long currentUserId=-1L;
    HashSet<String> chosen=new HashSet<>();
    Random random=new Random();
    LinearLayout root;
    String filter="All",outfitFilter="Tops",pendingCat="Tops",closetQuery="",outfitStyleFilter="All",outfitSearchQuery="",outfitBuilderStyle="Casual",outfitDraftName="";
    EditText itemName;
    EditText itemColor,itemBrand;
    Bitmap cutout;
    Uri photoUri;
    File photoFile;
    BackgroundRemovalProcessor backgroundRemoval;
     WardrobeRepository wardrobeRepository;
    ActivityResultLauncher<Uri> camera;
    ActivityResultLauncher<String> itemGallery;
    ActivityResultLauncher<String> avatarGallery;
    boolean returnToProfileEdit;

 @Override public void onCreate(Bundle b){
        super.onCreate(b);
        getWindow().setStatusBarColor(-1);
        getWindow().setNavigationBarColor(-1);
        getWindow().getDecorView().setSystemUiVisibility(8192|16);
        ink=LookBookStyle.ink(this);
        muted=LookBookStyle.muted(this);
        rose=LookBookStyle.rose(this);
        pink=LookBookStyle.pink(this);
        paper=LookBookStyle.paper(this);
        line=LookBookStyle.line(this);
        userAccountRepository=new UserAccountRepository(this);
        wardrobeRepository=new WardrobeRepository(this);
        wardrobeRepository.removeLegacySampleFiles();
        loadActiveUser();
        if(currentUser==null && !(this instanceof MainActivity)
                && !(this instanceof LoginActivity) && !(this instanceof SignUpActivity)){
            account(false);
            finish();
            return;
        }
        backgroundRemoval=new BackgroundRemovalProcessor();
        camera=registerForActivityResult(new ActivityResultContracts.TakePicture(),ok->{
            if(ok)removeBackground();
            else{toast("Photo not captured.");if(this instanceof AddItemActivity)finish();}
            }
        );
        itemGallery=registerForActivityResult(new ActivityResultContracts.GetContent(),uri->{
            if(uri!=null){photoUri=uri;removeBackground();}else if(this instanceof AddItemActivity)finish();
        });
        avatarGallery=registerForActivityResult(new ActivityResultContracts.GetContent(),uri->{
            if(uri==null)return;
            try{
                File folder=new File(getFilesDir(),"profile/user_"+currentUserId);
                if(!folder.exists())folder.mkdirs();
                File avatar=new File(folder,"avatar.png");
                try(InputStream in=getContentResolver().openInputStream(uri);FileOutputStream out=new FileOutputStream(avatar)){
                    if(in==null)throw new IOException("Image could not be opened");
                    byte[] buffer=new byte[8192];int count;
                    while((count=in.read(buffer))!=-1)out.write(buffer,0,count);
                }
                userAccountRepository.updateAvatar(currentUserId,avatar.getAbsolutePath());
                if(returnToProfileEdit){
                    returnToProfileEdit=false;
                    editProfile();
                }else profile();
            }catch(Exception error){toast("Couldn’t save that profile photo.");}
        });
        renderScreen();
        }

 @Override protected void onDestroy(){
        if(backgroundRemoval!=null)backgroundRemoval.close();
        if(wardrobeRepository!=null)wardrobeRepository.close();
        if(userAccountRepository!=null)userAccountRepository.close();
        super.onDestroy();
        }

 protected int pageLayout(){return 0;}
 protected void renderScreen(){welcome();}

 void welcome(){
        setContentView(R.layout.activity_main);
        View welcomeContent=findViewById(R.id.welcomeContent);
        if(welcomeContent!=null)applySafeInsets(welcomeContent);
        Button start=findViewById(R.id.btnGetStarted);
        TextView signIn=findViewById(R.id.tvSignIn);
        TextView create=findViewById(R.id.tvCreateAccount);
        start.setOnClickListener(v->{if(currentUser==null)account(false);else home();});
        signIn.setOnClickListener(v->account(true));
        create.setOnClickListener(v->account(false));
        }
     void account(boolean sign) { open(sign?LoginActivity.class:SignUpActivity.class,null,false); }
     void home() { open(HomeActivity.class,null,true); }
     void closet() {
        android.content.Intent intent=new android.content.Intent(this,ClosetActivity.class);
        intent.putExtra(EXTRA_CLOSET_CATEGORY,filter);
        open(ClosetActivity.class,intent,true);
     }
     void closet(String category) {
        filter=category;
        closet();
     }
     void profile(){open(ProfileActivity.class,null,true);}
     void editProfile(){if(this instanceof EditProfileActivity)renderScreen();else open(EditProfileActivity.class,null,false);}
     void saved() { open(OutfitsActivity.class,null,true); }
     void itemDetail(WardrobeItem item){android.content.Intent i=new android.content.Intent(this,ItemDetailActivity.class);i.putExtra(EXTRA_ITEM_ID,item.id);startActivity(i);}
     void itemEdit(WardrobeItem item){android.content.Intent i=new android.content.Intent(this,ItemEditActivity.class);i.putExtra(EXTRA_ITEM_ID,item.id);startActivity(i);}
     static final String EXTRA_ITEM_ID="lookbook.item_id",EXTRA_ITEM_IDS="lookbook.item_ids",EXTRA_OUTFIT_ID="lookbook.outfit_id",EXTRA_CUTOUT_PATH="lookbook.cutout_path",EXTRA_RESET_BUILDER="lookbook.reset_builder",EXTRA_CLOSET_CATEGORY="lookbook.closet_category";
     private void open(Class<?> target,android.content.Intent data,boolean tab){android.content.Intent i=data==null?new android.content.Intent(this,target):data;i.setClass(this,target);if(tab)i.addFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP|android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP);startActivity(i);}
     void navigateBuilder(boolean reset){android.content.Intent i=new android.content.Intent(this,CreateOutfitActivity.class);if(reset)i.putExtra(EXTRA_RESET_BUILDER,true);else if(editingOutfit!=null)i.putExtra(EXTRA_OUTFIT_ID,editingOutfit.id);if(!chosen.isEmpty())i.putStringArrayListExtra(EXTRA_ITEM_IDS,new ArrayList<>(chosen));open(CreateOutfitActivity.class,i,false);}
     void startNewOutfit(){editingOutfit=null;chosen.clear();outfitDraftName="";navigateBuilder(true);}
     @Override protected void onNewIntent(android.content.Intent intent){super.onNewIntent(intent);setIntent(intent);loadActiveUser();renderScreen();}

    private void loadActiveUser(){
        currentUserId=userAccountRepository.activeUserId();
        currentUser=currentUserId>0?userAccountRepository.loadAccount(currentUserId):null;
        if(currentUser==null){
            currentUserId=-1L;
            userAccountRepository.clearActiveUser();
            items.clear();
            outfits.clear();
            return;
        }
        items.clear();
        items.addAll(wardrobeRepository.loadItems(currentUserId));
        outfits.clear();
        outfits.addAll(wardrobeRepository.loadOutfits(currentUserId));
    }

    void startSession(long userId){
        userAccountRepository.setActiveUserId(userId);
        currentUserId=userId;
        currentUser=userAccountRepository.loadAccount(userId);
        wardrobeRepository.claimLegacyRows(userId);
        wardrobeRepository.migrateLegacyPreferences(userId);
        items.clear();
        items.addAll(wardrobeRepository.loadItems(userId));
        outfits.clear();
        outfits.addAll(wardrobeRepository.loadOutfits(userId));
    }

    void logout(){
        userAccountRepository.clearActiveUser();
        currentUser=null;
        currentUserId=-1L;
        android.content.Intent intent=new android.content.Intent(this,MainActivity.class);
        intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK|android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

 List<WardrobeItem> randomLook(){
        ArrayList<WardrobeItem> a=new ArrayList<>();
        if(items.isEmpty())return a;
        WardrobeItem dress=random("Dresses");
        WardrobeItem top=random("Tops");
        WardrobeItem bottom=random("Bottoms");
        if(dress!=null&&(random.nextBoolean()||(top==null&&bottom==null)))a.add(dress);
        else{
            if(top!=null)a.add(top);
            if(bottom!=null)a.add(bottom);
            }
        if(a.isEmpty())a.add(items.get(random.nextInt(items.size())));
        WardrobeItem shoe=random("Shoes");
        if(shoe!=null&&!a.contains(shoe))a.add(shoe);
        WardrobeItem accessory=random("Accessories");
        if(accessory!=null&&!a.contains(accessory))a.add(accessory);
        WardrobeItem bag=random("Bags");
        if(bag!=null&&!a.contains(bag))a.add(bag);
        return a;
        }
    List<WardrobeItem> currentDailyLook(){
        if(items.isEmpty()){
            dailyLook=new ArrayList<>();
            getSharedPreferences("lookbook_session",MODE_PRIVATE).edit().remove(dailyLookKey()).apply();
            return new ArrayList<>();
        }
        if(dailyLook==null||dailyLook.isEmpty()){
            java.util.Set<String> ids=getSharedPreferences("lookbook_session",MODE_PRIVATE).getStringSet(dailyLookKey(),null);
            if(ids!=null){dailyLook=new ArrayList<>();for(String id:ids){WardrobeItem item=find(id);if(item!=null)dailyLook.add(item);}}
            if(dailyLook==null||dailyLook.isEmpty())dailyLook=new ArrayList<>(randomLook());
            persistDailyLook();
        }
        return new ArrayList<>(dailyLook);
        }
    void shuffleDailyLook(){dailyLook=new ArrayList<>(randomLook());persistDailyLook();}
    private String dailyLookKey(){return "daily_look_ids_"+currentUserId;}
    private void persistDailyLook(){java.util.HashSet<String> ids=new java.util.HashSet<>();if(dailyLook!=null)for(WardrobeItem item:dailyLook)ids.add(item.id);getSharedPreferences("lookbook_session",MODE_PRIVATE).edit().putStringSet(dailyLookKey(),ids).apply();}
    private String dailyOutfitId(List<WardrobeItem> look){
        ArrayList<String> ids=new ArrayList<>();
        for(WardrobeItem item:look)ids.add(item.id);
        Collections.sort(ids);
        return "daily_"+String.join("_",ids);
        }
    boolean isDailyLookSaved(List<WardrobeItem> look){
        String id=dailyOutfitId(look);
        for(Outfit outfit:outfits)if(outfit.id.equals(id))return true;
        return false;
        }
    void toggleDailyLookSaved(List<WardrobeItem> look){
        if(look.isEmpty())return;
        String id=dailyOutfitId(look);
        for(Outfit outfit:new ArrayList<>(outfits))if(outfit.id.equals(id)){
            outfits.remove(outfit);
            save();
            return;
        }
        ArrayList<String> ids=new ArrayList<>();
        for(WardrobeItem item:look)ids.add(item.id);
        outfits.add(new Outfit(id,"Todays look","Casual",ids));
        save();
        }
     View itemCell(WardrobeItem i,boolean selectable){
        LinearLayout c=card();
        c.setPadding(d(7),d(7),d(7),d(7));
        FrameLayout frame=new FrameLayout(this);
        frame.setBackground(shape(0xFFFFF2F5,16));
        c.addView(frame,new LinearLayout.LayoutParams(-1,0,1));
        if(i.imagePath!=null){
            ImageView im=new ImageView(this);
            im.setScaleType(ImageView.ScaleType.FIT_CENTER);
            Bitmap bm=decodeItemBitmap(i.imagePath);
            if(bm!=null)im.setImageBitmap(bm);
            frame.addView(im,new FrameLayout.LayoutParams(-1,-1));
            }
        else{
            TextView icon=text(i.placeholderIcon==null?"✿":i.placeholderIcon,48,rose,true);
            icon.setGravity(17);
            frame.addView(icon,new FrameLayout.LayoutParams(-1,-1));
            }
        TextView name=text(i.name,14,ink,true);
        name.setSingleLine(true);
        name.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams np=p(-1,26);
        np.topMargin=d(4);
        c.addView(name,np);
        TextView category=text(i.category,12,muted,false);
        category.setSingleLine(true);
        category.setEllipsize(android.text.TextUtils.TruncateAt.END);
        c.addView(category,p(-1,18));
        String metadata=(i.color.isEmpty()?"":"Color: "+i.color)
                +(i.color.isEmpty()||i.brand.isEmpty()?"":"  ·  ")
                +(i.brand.isEmpty()?"":"Brand: "+i.brand);
        if(!metadata.isEmpty()){
            TextView details=text(metadata,10,muted,false);
            details.setSingleLine(true);
            details.setEllipsize(android.text.TextUtils.TruncateAt.END);
            c.addView(details,p(-1,17));
        }
        if(selectable){
            TextView check=text(chosen.contains(i.id)?"✓":"+ ",16,rose,true);
            check.setGravity(17);
            FrameLayout.LayoutParams x=new FrameLayout.LayoutParams(d(30),d(30),Gravity.RIGHT|Gravity.TOP);
            frame.addView(check,x);
            }
        return c;
        }

 void takePhoto(){
        try{
            pendingCat="Tops";
            File dir=new File(getFilesDir(),"captures");
            dir.mkdirs();
            photoFile=new File(dir,UUID.randomUUID()+".jpg");
            photoUri=FileProvider.getUriForFile(this,getPackageName()+".fileprovider",photoFile);
            camera.launch(photoUri);
            }
        catch(Exception e){
            toast("Couldn’t open the camera.");
            }
        }
  void addItemSource(){
        startActivity(new android.content.Intent(this,AddItemActivity.class));
        }
  void showAddItemSourceDialog(){
        pendingCat="Tops";
        LinearLayout card=col();
        card.setPadding(d(18),d(15),d(18),d(17));
        card.setBackground(shape(0xFDFEF3F1,24));
        TextView title=text("Add item",22,ink,true);
        title.setGravity(Gravity.CENTER);
        card.addView(title,p(-1,38));
        TextView hint=text("Choose a photo source",13,muted,false);
        hint.setGravity(Gravity.CENTER);
        card.addView(hint,p(-1,26));
        androidx.appcompat.app.AlertDialog dialog=new androidx.appcompat.app.AlertDialog.Builder(this).setView(card).create();
        addSourceOption(card,R.drawable.ic_camera,"Take a photo",()->{dialog.dismiss();takePhoto();});
        addSourceOption(card,R.drawable.ic_gallery,"Upload from gallery",()->{dialog.dismiss();itemGallery.launch("image/*");});
        dialog.setCanceledOnTouchOutside(true);
        dialog.setOnCancelListener(d->finish());
        dialog.show();
        if(dialog.getWindow()!=null){
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
            int width=getResources().getDisplayMetrics().widthPixels-d(40);
            dialog.getWindow().setLayout(width,ViewGroup.LayoutParams.WRAP_CONTENT);
            dialog.getWindow().setGravity(Gravity.CENTER);
        }
        }

    private void addSourceOption(LinearLayout parent,int iconResource,String label,Runnable action){
        LinearLayout option=row();
        option.setGravity(Gravity.CENTER_VERTICAL);
        option.setPadding(d(12),0,d(12),0);
        option.setBackground(stroke(-1,line,15));
        LinearLayout.LayoutParams op=p(-1,58);
        op.topMargin=d(7);
        parent.addView(option,op);
        ImageView icon=new ImageView(this);
        icon.setImageResource(iconResource);
        icon.setImageTintList(android.content.res.ColorStateList.valueOf(rose));
        option.addView(icon,p(23,23));
        TextView text=text(label,14,ink,true);
        text.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);
        LinearLayout.LayoutParams tp=p(-1,-1);
        tp.leftMargin=d(10);
        option.addView(text,tp);
        option.setOnClickListener(v->action.run());
    }

 void chooseProfilePhoto(){returnToProfileEdit=false;avatarGallery.launch("image/*");}
 void chooseProfilePhotoFromEdit(){returnToProfileEdit=true;avatarGallery.launch("image/*");}

 void removeBackground(){
        base();
        root.setGravity(17);
        root.addView(new ProgressBar(this),p(50,50));
        root.addView(overlayText("Removing background…",16,true));
        root.addView(overlayText("On-device ML Kit subject segmentation",12,false));
        backgroundRemoval.process(this,photoUri,bitmap->{
            cutout=bitmap;
            if(cutout==null){
                closet();
                toast("No clear item found. Try a plain background.");
                }
            else savePhotoScreen();
            }
        ,error->{
            closet();
            toast("Couldn’t remove the background. Try a clearer photo.");
            }
        );
        }
      void savePhotoScreen() {
        try{
            File f=new File(getFilesDir(),"captures/review_"+UUID.randomUUID()+".png");
            try(FileOutputStream out=new FileOutputStream(f)){cutout.compress(Bitmap.CompressFormat.PNG,100,out);}
            android.content.Intent i=new android.content.Intent(this,CaptureReviewActivity.class);
            i.putExtra(EXTRA_CUTOUT_PATH,f.getAbsolutePath());startActivity(i);
            if(this instanceof AddItemActivity)finish();
        }catch(Exception e){closet();toast("Couldn’t prepare the cutout.");}
      }
      void builder() { if(this instanceof CreateOutfitActivity){renderScreen();return;} navigateBuilder(false); }
      void detail(List<WardrobeItem> list) {
        android.content.Intent i=new android.content.Intent(this,OutfitDetailActivity.class);
        ArrayList<String> ids=new ArrayList<>();for(WardrobeItem item:list)ids.add(item.id);
        i.putStringArrayListExtra(EXTRA_ITEM_IDS,ids);startActivity(i);
      }

 void piece(LinearLayout parent,WardrobeItem i,int width){
        piece(parent,i,width,true);
        }
    void piece(LinearLayout parent,WardrobeItem i,int width,boolean showCategory){
        piece(parent,i,width,showCategory,false);
        }
    void piece(LinearLayout parent,WardrobeItem i,int width,boolean showCategory,boolean trimTransparentMargins){
        LinearLayout box=col();
        box.setGravity(17);
        LinearLayout.LayoutParams x=width==0
                ?new LinearLayout.LayoutParams(0,-1,1f)
                :new LinearLayout.LayoutParams(d(width),-1);
        x.setMargins(d(3),d(2),d(3),d(2));
        parent.addView(box,x);
        if(i.imagePath!=null){
            ImageView im=new ImageView(this);
            im.setScaleType(ImageView.ScaleType.FIT_CENTER);
            Bitmap bm=decodeItemBitmap(i.imagePath);
            if(bm!=null&&trimTransparentMargins)bm=trimTransparentMargins(bm);
            if(bm!=null)im.setImageBitmap(bm);
            box.addView(im,new LinearLayout.LayoutParams(-1,0,1));
            }
        else{
            TextView icon=text(i.placeholderIcon==null?"✿":i.placeholderIcon,width==0||width>58?38:30,rose,true);
            icon.setGravity(17);
            box.addView(icon,new LinearLayout.LayoutParams(-1,0,1));
            }
        if(showCategory){
            TextView cat=text(i.category,10,muted,false);
            cat.setGravity(17);
            box.addView(cat,p(-1,17));
        }
        }
    private Bitmap trimTransparentMargins(Bitmap bitmap){
        int width=bitmap.getWidth(),height=bitmap.getHeight();
        if(!bitmap.hasAlpha())return bitmap;
        int step=Math.max(1,Math.max(width,height)/500);
        int[] row=new int[width];
        int left=width,top=height,right=-1,bottom=-1;
        for(int y=0;y<height;y+=step){
            bitmap.getPixels(row,0,width,0,y,width,1);
            for(int x=0;x<width;x+=step){
                if((row[x]>>>24)>24){
                    if(x<left)left=x;
                    if(x>right)right=x;
                    if(y<top)top=y;
                    if(y>bottom)bottom=y;
                }
            }
        }
        if(right<left||bottom<top)return bitmap;
        int padding=Math.max(2,Math.max(width,height)/35);
        left=Math.max(0,left-padding);
        top=Math.max(0,top-padding);
        right=Math.min(width-1,right+padding);
        bottom=Math.min(height-1,bottom+padding);
        if(left==0&&top==0&&right==width-1&&bottom==height-1)return bitmap;
        return Bitmap.createBitmap(bitmap,left,top,right-left+1,bottom-top+1);
    }
    Bitmap decodeItemBitmap(String path){
        BitmapFactory.Options bounds=new BitmapFactory.Options();
        bounds.inJustDecodeBounds=true;
        BitmapFactory.decodeFile(path,bounds);
        int sample=1;
        while(Math.max(bounds.outWidth/sample,bounds.outHeight/sample)>900)sample*=2;
        BitmapFactory.Options options=new BitmapFactory.Options();
        options.inSampleSize=sample;
        options.inPreferredConfig=Bitmap.Config.ARGB_8888;
        return BitmapFactory.decodeFile(path,options);
        }
    LinearLayout tile(String cat){
        LinearLayout t=card();
        t.setGravity(17);
        ImageView a=new ImageView(this);
        a.setImageResource(categoryIcon(cat));
        a.setImageTintList(android.content.res.ColorStateList.valueOf(rose));
        a.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams icon=p(25,27);
        icon.gravity=Gravity.CENTER_HORIZONTAL;
        t.addView(a,icon);
        TextView b=text(cat,12,ink,true);
        b.setGravity(17);
        t.addView(b);
        TextView c=text(count(cat)+" pieces",10,muted,false);
        c.setGravity(17);
        t.addView(c);
        return t;
        }
    int categoryIcon(String cat){
        switch(cat){
            case "Tops":return R.drawable.ic_category_top;
            case "Bottoms":return R.drawable.ic_category_bottom;
            case "Shoes":return R.drawable.ic_category_shoe;
            default:return R.drawable.ic_category_bag;
        }
        }

 WardrobeItem random(String c){
        ArrayList<WardrobeItem>a=new ArrayList<>();
        for(WardrobeItem i:items)if(i.category.equals(c))a.add(i);
        return a.isEmpty()?null:a.get(random.nextInt(a.size()));
        }
    WardrobeItem find(String id){
        for(WardrobeItem i:items)if(i.id.equals(id))return i;
        return null;
        }
    int count(String c){
        int n=0;
        for(WardrobeItem i:items)if(i.category.equals(c))n++;
        return n;
        }

 void nav(String active){
        LinearLayout bar=row();
        bar.setGravity(17);
        bar.setBackgroundColor(-1);
        bar.setElevation(d(8));
        root.addView(bar,p(-1,62));
        int[] icons={R.drawable.ic_nav_home,R.drawable.ic_nav_closet,R.drawable.ic_nav_create,R.drawable.ic_nav_outfits,R.drawable.ic_nav_me};
        String[] pages={"Home","Closet","Create","Outfits","Me"};
        for(int index=0;index<pages.length;index++){
            String page=pages[index];
            LinearLayout col=col();
            col.setGravity(17);
            bar.addView(col,new LinearLayout.LayoutParams(0,-1,1));
            int color=active.equals(page)?rose:muted;
            ImageView icon=new ImageView(this);
            icon.setImageResource(icons[index]);
            icon.setImageTintList(android.content.res.ColorStateList.valueOf(color));
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            LinearLayout.LayoutParams ip=p(22,24);
            ip.gravity=Gravity.CENTER_HORIZONTAL;
            col.addView(icon,ip);
            TextView label=text(page,10,color,active.equals(page));
            label.setGravity(17);
            col.addView(label);
            col.setOnClickListener(v->{
                switch(page){
                    case"Home":home();
                    break;
                    case"Closet":closet();
                    break;
                    case"Create":startNewOutfit();
                    break;
                    case"Me":profile();
                    break;
                    default:saved();
                    }
                }
            );
            }
        }

 void top(String back,String title,Runnable action){
        LinearLayout bar=row();
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(d(16),d(5),d(16),d(5));
        root.addView(bar,p(-1,52));
        TextView bt=overlayText(back,30,false);
        bar.addView(bt,p(44,-1));
        bt.setOnClickListener(v->action.run());
        bar.addView(overlayText(title,21,true));
        }

 LinearLayout body(){
        ScrollView sc=new ScrollView(this);
        root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout b=col();
        b.setPadding(d(19),d(11),d(19),d(16));
        sc.addView(b);
        return b;
        }

 void base(){
        setContentView(pageLayout());
        root=findViewById(R.id.screenRoot);
        if(root==null)throw new IllegalStateException("Screen layout must define @id/screenRoot");
        applySafeInsets(root);
        }
    private void applySafeInsets(View content){
        ViewCompat.setOnApplyWindowInsetsListener(content,(view,insets)->{
            Insets safe=insets.getInsets(WindowInsetsCompat.Type.systemBars()|WindowInsetsCompat.Type.displayCutout());
            view.setPadding(safe.left,safe.top,safe.right,safe.bottom);
            return insets;
        });
        ViewCompat.requestApplyInsets(content);
        }
    LinearLayout col(){
        LinearLayout v=new LinearLayout(this);
        v.setOrientation(1);
        return v;
        }
    LinearLayout row(){
        LinearLayout v=new LinearLayout(this);
        v.setOrientation(0);
        return v;
        }
    LinearLayout card(){
        LinearLayout v=col();
        v.setBackground(shape(-1,19));
        v.setElevation(d(2));
        return v;
        }
     TextView text(String s,int size,int color,boolean bold){
        return LookBookStyle.text(this,s,size,color,bold);
        }
    TextView overlayText(String s,int size,boolean bold){
        TextView view=text(s,size,0xFFFFF7FA,bold);
        view.setShadowLayer(d(3),0,d(1),0xAA33202A);
        return view;
        }
    EditText field(LinearLayout b,String hint,String cap){
        TextView c=text(cap,13,ink,true);
        LinearLayout.LayoutParams cp=p(-1,27);
        cp.topMargin=d(8);
        b.addView(c,cp);
        EditText e=new EditText(this);
        e.setSingleLine(true);
        e.setTextSize(15);
        e.setHint(hint);
        e.setPadding(d(13),0,d(13),0);
        e.setBackground(stroke(-1,line,13));
        b.addView(e,p(-1,49));
        return e;
        }

 TextView chip(String s,boolean active){
        TextView t=text(s,13,active?-1:ink,true);
        t.setGravity(17);
        t.setPadding(d(12),0,d(12),0);
        t.setBackground(active?shape(rose,18):stroke(-1,line,18));
        return t;
        }
    Button button(String s){
        return LookBookStyle.primaryButton(this,s,rose);
        }
    Button outline(String s){
        Button b=new Button(this);
        b.setText(s);
        b.setTextSize(14);
        b.setAllCaps(false);
        b.setTextColor(rose);
        b.setBackground(stroke(-1,line,15));
        return b;
        }

 GradientDrawable shape(int c,int r){
        return LookBookStyle.rounded(this,c,r);
        }
    GradientDrawable stroke(int c,int sc,int r){
        return LookBookStyle.outlined(this,c,sc,r);
        }
    int d(float n){
        return LookBookStyle.dp(this,n);
        }
    LinearLayout.LayoutParams p(int w,int h){
        return new LinearLayout.LayoutParams(w<0?w:d(w),h<0?h:d(h));
        }
    void toast(String s){
        Toast.makeText(this,s,Toast.LENGTH_SHORT).show();
        }

     void save(){
        if(currentUserId>0)wardrobeRepository.save(currentUserId,items,outfits);
        }

}
