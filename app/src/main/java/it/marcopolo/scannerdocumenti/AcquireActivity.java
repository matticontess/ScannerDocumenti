package it.marcopolo.scannerdocumenti;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContract;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityOptionsCompat;
import androidx.core.content.FileProvider;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import android.view.MenuItem;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class AcquireActivity extends AppCompatActivity {
    private final ActivityResultLauncher<String> galleryLauncher = registerForActivityResult(new ActivityResultContracts.GetContent(), uri ->
    { if(uri==null) return;
        File img = createImageFile();
        if(copyToFile(uri, img)){
            Toast.makeText(this, img.getAbsolutePath(), Toast.LENGTH_SHORT ).show();
            openEditor(img);
        }
        else{
            Toast.makeText(this, R.string.error_copy, Toast.LENGTH_SHORT).show();
        }
    });

    private File photoFile;
    private ActivityResultLauncher<Uri> cameraLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.TakePicture(), success -> {
                        if(success){
                            Toast.makeText(this, photoFile.getAbsolutePath(), Toast.LENGTH_SHORT).show();
                            openEditor(photoFile);
                        }else{
                            photoFile.delete();
                        }
                    }
            );
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_acquire);
        if(savedInstanceState != null){
            String path = savedInstanceState.getString("photoPath");
            if(path!=null){
                photoFile=new File(path);
            }
        }
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        findViewById(R.id.btnGallery).setOnClickListener(v -> {
            galleryLauncher.launch("image/*");
        });
        findViewById(R.id.btnCamera).setOnClickListener(v -> {
            photoFile=createImageFile();
            Uri photoUri = FileProvider.getUriForFile(this, getPackageName()+".fileprovider", photoFile);
            cameraLauncher.launch(photoUri);
        });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();   // chiude questa Activity e torna alla home
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @NonNull
    private File createImageFile(){
        File dir =  new File( getFilesDir(),"scans");
        dir.mkdirs();
        File f= new File(dir, "scan_"+System.currentTimeMillis()+".jpg");
        return f;
    }

    private boolean copyToFile(Uri pic, File dest){
        try {
            InputStream sorg = getContentResolver().openInputStream(pic);
            FileOutputStream fOUT = new FileOutputStream(dest);
            byte[] buffer = new byte[8192];
            int byteLetti=0;
            while((byteLetti=sorg.read(buffer))!=-1){
                fOUT.write(buffer, 0,byteLetti);
            }
            sorg.close();
            fOUT.close();
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (photoFile != null){
            outState.putString("photoPath",photoFile.getAbsolutePath());
        }
    }

    private void openEditor(File fToEdit){
        Intent intent = new Intent(this, EditorActivity.class);
        intent.putExtra("path", fToEdit.getAbsolutePath());
        startActivity(intent);
    }
}