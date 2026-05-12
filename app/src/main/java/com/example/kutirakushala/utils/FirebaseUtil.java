package com.example.kutirakushala.utils;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

public class FirebaseUtil {

    public static FirebaseAuth auth() {
        return FirebaseAuth.getInstance();
    }

    public static FirebaseUser currentUser() {
        return FirebaseAuth.getInstance().getCurrentUser();
    }

    public static String currentUid() {
        FirebaseUser u = currentUser();
        return u != null ? u.getUid() : null;
    }

    public static FirebaseFirestore db() {
        return FirebaseFirestore.getInstance();
    }

    public static CollectionReference businessesRef() {
        return db().collection(Constants.COLLECTION_BUSINESSES);
    }

    public static CollectionReference productsRef() {
        return db().collection(Constants.COLLECTION_PRODUCTS);
    }

    public static StorageReference storageRef() {
        return FirebaseStorage.getInstance().getReference();
    }
}
