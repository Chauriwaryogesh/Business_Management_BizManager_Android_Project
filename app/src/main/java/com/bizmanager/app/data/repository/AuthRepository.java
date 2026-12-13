package com.bizmanager.app.data.repository;

import android.app.Activity;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.bizmanager.app.data.local.dao.BusinessDao;
import com.bizmanager.app.data.local.dao.MemberDao;
import com.bizmanager.app.data.local.dao.UserDao;
import com.bizmanager.app.data.local.entity.UserEntity;
import com.bizmanager.app.data.remote.dto.UserDto;
import com.bizmanager.app.data.remote.firebase.AuthDataSource;
import com.bizmanager.app.utils.AppError;
import com.bizmanager.app.utils.AppExecutors;
import com.bizmanager.app.utils.Resource;
import com.bizmanager.app.utils.constants.AppConstants;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import javax.inject.Inject;
import javax.inject.Singleton;

/**
 * Repository managing Firebase Auth session, Firestore users/{uid}, and local Room UserEntity.
 */
@Singleton
public class AuthRepository {

    private final AuthDataSource authDataSource;
    private final FirebaseFirestore firestore;
    private final UserDao userDao;
    private final BusinessDao businessDao;
    private final MemberDao memberDao;
    private final SharedPreferences uiPrefs;
    private final AppExecutors executors;

    @Inject
    public AuthRepository(
            @NonNull AuthDataSource authDataSource,
            @NonNull FirebaseFirestore firestore,
            @NonNull UserDao userDao,
            @NonNull BusinessDao businessDao,
            @NonNull MemberDao memberDao,
            @NonNull SharedPreferences uiPrefs,
            @NonNull AppExecutors executors) {
        this.authDataSource = authDataSource;
        this.firestore = firestore;
        this.userDao = userDao;
        this.businessDao = businessDao;
        this.memberDao = memberDao;
        this.uiPrefs = uiPrefs;
        this.executors = executors;
    }

    @Nullable
    public FirebaseUser getCurrentFirebaseUser() {
        return authDataSource.getCurrentUser();
    }

    public boolean isAuthenticated() {
        return authDataSource.getCurrentUser() != null;
    }

    @NonNull
    public LiveData<UserEntity> observeLocalUser(@NonNull String uid) {
        return userDao.observeUser(uid);
    }

    @NonNull
    public LiveData<Resource<UserEntity>> signInWithGoogle(@NonNull Activity activity) {
        MutableLiveData<Resource<UserEntity>> result = new MutableLiveData<>();
        result.setValue(Resource.loading(null));

        authDataSource.signInWithGoogle(activity, new AuthDataSource.AuthCallback() {
            @Override
            public void onSuccess(@NonNull FirebaseUser firebaseUser) {
                syncUserProfile(firebaseUser, result);
            }

            @Override
            public void onError(@NonNull AppError error) {
                result.postValue(Resource.error(error, null));
            }
        });
        return result;
    }

    private void syncUserProfile(
            @NonNull FirebaseUser firebaseUser,
            @NonNull MutableLiveData<Resource<UserEntity>> result) {
        long now = System.currentTimeMillis();
        String uid = firebaseUser.getUid();
        String displayName = firebaseUser.getDisplayName();
        String email = firebaseUser.getEmail();
        String photoUrl = firebaseUser.getPhotoUrl() != null ? firebaseUser.getPhotoUrl().toString() : null;
        String phone = firebaseUser.getPhoneNumber();

        UserDto dto = new UserDto(
                uid,
                displayName,
                email,
                photoUrl,
                phone,
                AppConstants.ACCOUNT_ACTIVE,
                now,
                now
        );

        UserEntity entity = new UserEntity(
                uid,
                displayName,
                email,
                photoUrl,
                phone,
                AppConstants.ACCOUNT_ACTIVE,
                now,
                now
        );

        executors.diskIO().execute(() -> userDao.upsert(entity));

        firestore.collection(AppConstants.COL_USERS)
                .document(uid)
                .set(dto, SetOptions.merge())
                .addOnSuccessListener(unused -> result.postValue(Resource.success(entity)))
                .addOnFailureListener(e -> {
                    // User is authenticated locally; surface cached entity if Firestore write is queued offline
                    result.postValue(Resource.offlineCached(entity));
                });
    }

    @NonNull
    public LiveData<Resource<Void>> signOut(@NonNull Activity activity) {
        MutableLiveData<Resource<Void>> result = new MutableLiveData<>();
        result.setValue(Resource.loading(null));

        authDataSource.signOut(activity, new AuthDataSource.ActionCallback() {
            @Override
            public void onSuccess() {
                clearLocalSessionData(() -> result.postValue(Resource.success(null)));
            }

            @Override
            public void onError(@NonNull AppError error) {
                result.postValue(Resource.error(error, null));
            }
        });
        return result;
    }

    @NonNull
    public LiveData<Resource<Void>> reauthenticateAndDeleteAccount(@NonNull Activity activity) {
        MutableLiveData<Resource<Void>> result = new MutableLiveData<>();
        result.setValue(Resource.loading(null));

        FirebaseUser current = authDataSource.getCurrentUser();
        if (current == null) {
            result.setValue(Resource.error(AppError.auth("No active user session.", null), null));
            return result;
        }

        String uid = current.getUid();
        authDataSource.reauthenticateWithGoogle(activity, new AuthDataSource.AuthCallback() {
            @Override
            public void onSuccess(@NonNull FirebaseUser user) {
                firestore.collection(AppConstants.COL_USERS)
                        .document(uid)
                        .delete()
                        .addOnSuccessListener(unused -> authDataSource.deleteCurrentUserAccount(new AuthDataSource.ActionCallback() {
                            @Override
                            public void onSuccess() {
                                clearLocalSessionData(() -> result.postValue(Resource.success(null)));
                            }

                            @Override
                            public void onError(@NonNull AppError error) {
                                result.postValue(Resource.error(error, null));
                            }
                        }))
                        .addOnFailureListener(e -> result.postValue(
                                Resource.error(AppError.unknown("Failed to remove user profile.", e), null)
                        ));
            }

            @Override
            public void onError(@NonNull AppError error) {
                result.postValue(Resource.error(error, null));
            }
        });
        return result;
    }

    private void clearLocalSessionData(@NonNull Runnable onDone) {
        uiPrefs.edit().remove(AppConstants.PREF_ACTIVE_BUSINESS_ID).apply();
        executors.diskIO().execute(() -> {
            userDao.clearAll();
            businessDao.clearAll();
            memberDao.clearAll();
            onDone.run();
        });
    }
}
