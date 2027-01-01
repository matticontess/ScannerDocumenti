package it.marcopolo.scannerdocumenti;

import static java.lang.Math.*;

import androidx.appcompat.app.AppCompatActivity;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.media.ExifInterface;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import java.io.IOException;

public class EditorActivity extends AppCompatActivity {
    private ImageView imgEditor;
    private String path;
    private Bitmap originalBitmap;
    private Button btnGrigi, btnOriginale, btnContrasto, btnBN;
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

        btnGrigi = findViewById(R.id.btnGrigi);
        btnGrigi.setOnClickListener(v-> {
            ColorMatrix cm = new ColorMatrix();
            cm.setSaturation(0);
            imgEditor.setImageBitmap(applyFilter(cm));
        });

        btnOriginale = findViewById(R.id.btnOriginale);
        btnOriginale.setOnClickListener(v->{
            imgEditor.setImageBitmap(originalBitmap);
        });

        btnContrasto = findViewById(R.id.btnContrasto);
        btnContrasto.setOnClickListener(v->{
            imgEditor.setImageBitmap(applyFilter(contrastMatrix(1.5F)));
        });

        btnBN = findViewById(R.id.btnBN);
        btnBN.setOnClickListener(v ->{
            ColorMatrix cm = new ColorMatrix();
            cm.setSaturation(0);
            cm.postConcat(contrastMatrix(10));
            imgEditor.setImageBitmap(applyFilter(cm));
        });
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

    private Bitmap applyFilter(ColorMatrix matrix){
        Bitmap bm = Bitmap.createBitmap(originalBitmap.getWidth(), originalBitmap.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canva = new Canvas(bm);
        Paint paint = new Paint();
        paint.setColorFilter(new ColorMatrixColorFilter(matrix));
        canva.drawBitmap(originalBitmap,0,0,paint);
        return bm;
    }

    private ColorMatrix contrastMatrix(float c){
        float t=128*(1-c);
        return new ColorMatrix(new float[]{
                c, 0, 0, 0, t,
                0, c, 0, 0, t,
                0, 0, c, 0, t,
                0, 0, 0, 1, 0,
        });
    }
}