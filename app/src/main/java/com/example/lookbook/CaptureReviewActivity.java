package com.example.lookbook;
import android.graphics.BitmapFactory;
public class CaptureReviewActivity extends BaseLookBookActivity {
 @Override protected int pageLayout(){return R.layout.activity_capture_review;}
 @Override protected void renderScreen(){String path=getIntent().getStringExtra(EXTRA_CUTOUT_PATH);if(path!=null)cutout=BitmapFactory.decodeFile(path);if(cutout==null){closet();toast("The cutout could not be loaded.");return;}CaptureReviewScreen.show(this);}
}