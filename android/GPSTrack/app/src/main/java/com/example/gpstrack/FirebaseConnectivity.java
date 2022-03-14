package com.example.gpstrack;

import static android.content.ContentValues.TAG;

import android.util.Log;

import androidx.annotation.NonNull;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class FirebaseConnectivity {
    static FirebaseFirestore db = FirebaseFirestore.getInstance();

    public static void writeData(List<LightLocation> data, String id){

        DocumentReference docRef = db.collection(Utils.DATABASE_NAME).document(id);

        docRef
                .update(Utils.DATABSE_FIELD, data)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {

                        Log.d(TAG, "DocumentSnapshot successfully updated!");
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.w(TAG, "Error updating document", e);
                    }
                });
    }
}
