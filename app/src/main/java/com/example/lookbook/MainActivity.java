package com.example.lookbook;

/** Launcher activity. The welcome XML is the app entry screen. */
public class MainActivity extends BaseLookBookActivity {
    @Override protected int pageLayout(){ return R.layout.activity_main; }
    @Override protected void renderScreen(){ welcome(); }
}