package com.bizmanager.app.data.remote.firebase;

import android.app.Activity;
import android.os.CancellationSignal;

import androidx.annotation.NonNull;
import androidx.credentials.ClearCredentialStateRequest;
import androidx.credentials.Credential;
import androidx.credentials.CredentialManager;
import androidx.credentials.CredentialManagerCallback;
import androidx.credentials.CustomCredential;
import androidx.credentials.GetCredentialRequest;
import androidx.credentials.GetCredentialResponse;
import androidx.credentials.exceptions.GetCredentialCancellationException;
import androidx.credentials.exceptions.GetCredentialException;
import androidx.credentials.exceptions.NoCredentialException;

import com.bizmanager.app.R;
import com.bizmanager.app.utils.AppError;
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption;
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential;
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;

import java.util.concurrent.Executors;

import javax.inject.Inject;
import javax.inject.Singleton;

/**
 * Handles Google Sign-In via Android Credential Manager and Firebase Authentication.
 * Never persists passwords or OAuth access tokens.
 */
@Singleton
public class AuthDataSource {

    public interface AuthCallback {
        void onSuccess(@NonNull FirebaseUser user);
        void onError(@NonNull AppError error);
    }

    public interface ActionCallback {
        void onSuccess();
        void onError(@NonNull AppError error);
    }

    private final FirebaseAuth firebaseAuth;

    @Inject
    public AuthDataSource(@NonNull FirebaseAuth firebaseAuth) {
        this.firebaseAuth = firebaseAuth;
    }

    public FirebaseUser getCurrentUser() {
        return firebaseAuth.getCurrentUser();
    }

    public void signInWithGoogle(@NonNull Activity activity, @NonNull AuthCallback callback) {
        String webClientId = activity.getString(R.string.default_web_client_id);
        if (webClientId.startsWith("REPLACE_")) {
            callback.onError(AppError.auth("Google Sign-In is not configured. Add google-services.json with your Web Client ID.", null));
            return;
        }

        CredentialManager credentialManager = CredentialManager.create(activity);
        GetSignInWithGoogleOption googleIdOption = new GetSignInWithGoogleOption.Builder(webClientId)
                .build();

        GetCredentialRequest request = new GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build();

        credentialManager.getCredentialAsync(
                activity,
                request,
                new CancellationSignal(),
                Executors.newSingleThreadExecutor(),
                new CredentialManagerCallback<GetCredentialResponse, GetCredentialException>() {
                    @Override
                    public void onResult(GetCredentialResponse result) {
                        handleCredentialResult(result.getCredential(), false, callback);
                    }

                    @Override
                    public void onError(@NonNull GetCredentialException e) {
                        if (e instanceof GetCredentialCancellationException) {
                            callback.onError(AppError.auth("Sign-in cancelled by user.", e));
                        } else if (e instanceof NoCredentialException) {
                            callback.onError(AppError.auth("No Google account found on this device.", e));
                        } else {
                            callback.onError(AppError.auth("Google Sign-In failed: " + e.getMessage(), e));
                        }
                    }
                }
        );
    }

    public void reauthenticateWithGoogle(@NonNull Activity activity, @NonNull AuthCallback callback) {
        String webClientId = activity.getString(R.string.default_web_client_id);
        CredentialManager credentialManager = CredentialManager.create(activity);
        GetSignInWithGoogleOption googleIdOption = new GetSignInWithGoogleOption.Builder(webClientId)
                .build();

        GetCredentialRequest request = new GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build();

        credentialManager.getCredentialAsync(
                activity,
                request,
                new CancellationSignal(),
                Executors.newSingleThreadExecutor(),
                new CredentialManagerCallback<GetCredentialResponse, GetCredentialException>() {
                    @Override
                    public void onResult(GetCredentialResponse result) {
                        handleCredentialResult(result.getCredential(), true, callback);
                    }

                    @Override
                    public void onError(@NonNull GetCredentialException e) {
                        callback.onError(AppError.auth("Re-authentication failed: " + e.getMessage(), e));
                    }
                }
        );
    }

    private void handleCredentialResult(
            @NonNull Credential credential,
            boolean isReauth,
            @NonNull AuthCallback callback) {
        if (!(credential instanceof CustomCredential)
                || !GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL.equals(credential.getType())) {
            callback.onError(AppError.auth("Unsupported credential type returned.", null));
            return;
        }

        try {
            GoogleIdTokenCredential googleCred = GoogleIdTokenCredential.createFrom(credential.getData());
            AuthCredential firebaseCred = GoogleAuthProvider.getCredential(googleCred.getIdToken(), null);

            if (isReauth) {
                FirebaseUser currentUser = firebaseAuth.getCurrentUser();
                if (currentUser == null) {
                    callback.onError(AppError.auth("No active user session to re-authenticate.", null));
                    return;
                }
                currentUser.reauthenticate(firebaseCred)
                        .addOnSuccessListener(unused -> callback.onSuccess(currentUser))
                        .addOnFailureListener(e -> callback.onError(mapFirebaseException(e)));
            } else {
                firebaseAuth.signInWithCredential(firebaseCred)
                        .addOnSuccessListener(authResult -> {
                            FirebaseUser user = authResult.getUser();
                            if (user != null) {
                                callback.onSuccess(user);
                            } else {
                                callback.onError(AppError.auth("Firebase user was null after sign-in.", null));
                            }
                        })
                        .addOnFailureListener(e -> callback.onError(mapFirebaseException(e)));
            }
        } catch (GoogleIdTokenParsingException e) {
            callback.onError(AppError.auth("Invalid Google ID token.", e));
        }
    }

    public void signOut(@NonNull Activity activity, @NonNull ActionCallback callback) {
        firebaseAuth.signOut();
        CredentialManager credentialManager = CredentialManager.create(activity);
        credentialManager.clearCredentialStateAsync(
                new ClearCredentialStateRequest(),
                new CancellationSignal(),
                Executors.newSingleThreadExecutor(),
                new CredentialManagerCallback<Void, androidx.credentials.exceptions.ClearCredentialException>() {
                    @Override
                    public void onResult(Void unused) {
                        callback.onSuccess();
                    }

                    @Override
                    public void onError(@NonNull androidx.credentials.exceptions.ClearCredentialException e) {
                        // Firebase signOut already succeeded; proceed cleanly
                        callback.onSuccess();
                    }
                }
        );
    }

    public void deleteCurrentUserAccount(@NonNull ActionCallback callback) {
        FirebaseUser user = firebaseAuth.getCurrentUser();
        if (user == null) {
            callback.onError(AppError.auth("No authenticated user.", null));
            return;
        }
        user.delete()
                .addOnSuccessListener(unused -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onError(mapFirebaseException(e)));
    }

    @NonNull
    private AppError mapFirebaseException(@NonNull Exception e) {
        if (e instanceof FirebaseNetworkException) {
            return AppError.network("Network error during authentication. Please check your connection.", e);
        }
        if (e instanceof FirebaseAuthRecentLoginRequiredException) {
            return new AppError(AppError.ErrorType.AUTHENTICATION, "REAUTH_REQUIRED", e);
        }
        if (e instanceof FirebaseAuthInvalidCredentialsException) {
            return AppError.auth("Invalid credentials. Please sign in again.", e);
        }
        return AppError.auth(e.getMessage() != null ? e.getMessage() : "Authentication failed.", e);
    }
}
