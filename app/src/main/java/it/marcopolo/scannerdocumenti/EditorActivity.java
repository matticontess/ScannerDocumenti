package it.marcopolo.scannerdocumenti;

import static java.lang.Math.*;

import androidx.appcompat.app.AppCompatActivity;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;

import java.io.IOException;

public class EditorActivity extends AppCompatActivity {
    private ImageView imgEditor;
    private String path;
    private Bitmap originalBitmap;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editor);
        imgEditor = findViewById(R.id.imgEditor);
        path=getIntent().getStringExtra("path");
        if(path==null){
            Toast.makeText(this, R.string.photo_fault, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        originalBitmap=loadBitmap(path);
        originalBitmap=fixOrientation(originalBitmap, path);
        imgEditor.setImageBitmap(originalBitmap);
    }

    private Bitmap loadBitmap(String path){
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(path, options);
        options.inSampleSize = 1;
        while((Math.max(options.outWidth, options.outHeight)/options.inSampleSize)>2048){
            options.inSampleSize*=2;
        }
        options.inJustDecodeBounds = false;
        return BitmapFactory.decodeFile(path, options);
    }

    private Bitmap fixOrientation(Bitmap toFix, String path){
        try {
            ExifInterface exif = new ExifInterface(path);
            int orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            int rotation;
            switch(orientation){
                case ExifInterface.ORIENTATION_ROTATE_90:
                    rotation=90;
                    break;
                case ExifInterface.ORIENTATION_ROTATE_180:
                    rotation=180;
                    break;
                case ExifInterface.ORIENTATION_ROTATE_270:
                    rotation=270;
                    break;
                default:
                    return toFix;
            }
            Matrix imgFixed = new Matrix();
            imgFixed.postRotate(rotation);
            return Bitmap.createBitmap(toFix, 0,0, toFix.getWidth(), toFix.getHeight(), imgFixed,true);
        } catch (IOException e) {
            return toFix;
        }

    }
}