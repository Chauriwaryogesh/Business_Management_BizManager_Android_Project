package com.bizmanager.app.data.repository;

import android.content.SharedPreferences;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.bizmanager.app.data.local.dao.BusinessDao;
import com.bizmanager.app.data.local.dao.MemberDao;
import com.bizmanager.app.data.local.entity.BusinessEntity;
import com.bizmanager.app.data.local.entity.MemberEntity;
import com.bizmanager.app.data.remote.dto.BusinessDto;
import com.bizmanager.app.data.remote.dto.MemberDto;
import com.bizmanager.app.domain.model.BusinessRegistrationRequest;
import com.bizmanager.app.utils.AppError;
import com.bizmanager.app.utils.AppExecutors;
import com.bizmanager.app.utils.Resource;
import com.bizmanager.app.utils.constants.AppConstants;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.inject.Inject;
import javax.inject.Singleton;

/**
 * Repository for multi-business registration, switching, and isolated tenant data access.
 */
@Singleton
public class BusinessRepository {

    private final FirebaseAuth firebaseAuth;
    private final FirebaseFirestore firestore;
    private final FirebaseStorage storage;
    private final BusinessDao businessDao;
    private final MemberDao memberDao;
    private final SharedPreferences uiPrefs;
    private final AppExecutors executors;

    @Inject
    public BusinessRepository(
            @NonNull FirebaseAuth firebaseAuth,
            @NonNull FirebaseFirestore firestore,
            @NonNull FirebaseStorage storage,
            @NonNull BusinessDao businessDao,
            @NonNull MemberDao memberDao,
            @NonNull SharedPreferences uiPrefs,
            @NonNull AppExecutors executors) {
        this.firebaseAuth = firebaseAuth;
        this.firestore = firestore;
        this.storage = storage;
        this.businessDao = businessDao;
        this.memberDao = memberDao;
        this.uiPrefs = uiPrefs;
        this.executors = executors;
    }

    @NonNull
    public String getActiveBusinessId() {
        return uiPrefs.getString(AppConstants.PREF_ACTIVE_BUSINESS_ID, "");
    }

    public void setActiveBusinessId(@NonNull String businessId) {
        uiPrefs.edit().putString(AppConstants.PREF_ACTIVE_BUSINESS_ID, businessId).apply();
    }

    @NonNull
    public LiveData<List<BusinessEntity>> observeLocalBusinesses() {
        return businessDao.observeActiveBusinesses();
    }

    @NonNull
    public LiveData<BusinessEntity> observeActiveBusiness() {
        return businessDao.observeBusinessById(getActiveBusinessId());
    }

    @NonNull
    public LiveData<Resource<List<BusinessEntity>>> refreshUserBusinesses() {
        MutableLiveData<Resource<List<BusinessEntity>>> result = new MutableLiveData<>();
        FirebaseUser user = firebaseAuth.getCurrentUser();
        if (user == null) {
            result.setValue(Resource.error(AppError.auth("User not authenticated.", null), null));
            return result;
        }
        result.setValue(Resource.loading(null));
        String uid = user.getUid();

        firestore.collection(AppConstants.COL_BUSINESSES)
                .whereEqualTo("ownerUid", uid)
                .whereEqualTo("isActive", true)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<BusinessEntity> entities = new ArrayList<>();
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        BusinessDto dto = doc.toObject(BusinessDto.class);
                        if (dto != null) {
                            entities.add(toEntity(dto));
                        }
                    }
                    executors.diskIO().execute(() -> {
                        businessDao.upsertAll(entities);
                        result.postValue(Resource.success(entities));
                    });
                })
                .addOnFailureListener(e -> executors.diskIO().execute(() -> {
                    List<BusinessEntity> cached = new ArrayList<>();
                    List<MemberEntity> memberships = memberDao.getMembershipsForUserSync(uid);
                    for (MemberEntity m : memberships) {
                        BusinessEntity b = businessDao.getBusinessByIdSync(m.getBusinessId());
                        if (b != null) {
                            cached.add(b);
                        }
                    }
                    result.postValue(Resource.offlineCached(cached));
                }));
        return result;
    }

    @NonNull
    public LiveData<Resource<BusinessEntity>> registerBusiness(@NonNull BusinessRegistrationRequest request) {
        MutableLiveData<Resource<BusinessEntity>> result = new MutableLiveData<>();
        FirebaseUser user = firebaseAuth.getCurrentUser();
        if (user == null) {
            result.setValue(Resource.error(AppError.auth("Please sign in to register a business.", null), null));
            return result;
        }
        result.setValue(Resource.loading(null));

        String businessId = UUID.randomUUID().toString();
        if (request.logoUri != null) {
            uploadLogoAndCreateBusiness(businessId, user, request, result);
        } else {
            createBusinessDocuments(businessId, user, request, null, result);
        }
        return result;
    }

    private void uploadLogoAndCreateBusiness(
            @NonNull String businessId,
            @NonNull FirebaseUser user,
            @NonNull BusinessRegistrationRequest request,
            @NonNull MutableLiveData<Resource<BusinessEntity>> result) {
        StorageReference logoRef = storage.getReference()
                .child(AppConstants.COL_BUSINESSES)
                .child(businessId)
                .child("logo.jpg");

        Uri logoUri = request.logoUri;
        if (logoUri == null) {
            createBusinessDocuments(businessId, user, request, null, result);
            return;
        }

        logoRef.putFile(logoUri)
                .continueWithTask(task -> {
                    if (!task.isSuccessful() && task.getException() != null) {
                        throw task.getException();
                    }
                    return logoRef.getDownloadUrl();
                })
                .addOnSuccessListener(downloadUri ->
                        createBusinessDocuments(businessId, user, request, downloadUri.toString(), result))
                .addOnFailureListener(e ->
                        result.postValue(Resource.error(AppError.network("Logo upload failed: " + e.getMessage(), e), null)));
    }

    private void createBusinessDocuments(
            @NonNull String businessId,
            @NonNull FirebaseUser user,
            @NonNull BusinessRegistrationRequest request,
            @Nullable String logoUrl,
            @NonNull MutableLiveData<Resource<BusinessEntity>> result) {
        long now = System.currentTimeMillis();
        String uid = user.getUid();

        BusinessDto businessDto = new BusinessDto();
        businessDto.setBusinessId(businessId);
        businessDto.setOwnerUid(uid);
        businessDto.setBusinessName(request.businessName.trim());
        businessDto.setBusinessType(request.businessType);
        businessDto.setEmail(request.email != null ? request.email.trim() : null);
        businessDto.setPhone(request.phone.trim());
        businessDto.setAddress(request.address.trim());
        businessDto.setCity(request.city.trim());
        businessDto.setState(request.state.trim());
        businessDto.setCountry(request.country.trim());
        businessDto.setPostalCode(request.postalCode.trim());
        businessDto.setGstin(request.gstin != null && !request.gstin.trim().isEmpty()
                ? request.gstin.trim().toUpperCase() : null);
        businessDto.setCurrencyCode(request.currencyCode);
        businessDto.setBaseCurrency(request.currencyCode);
        businessDto.setTimeZone(request.timeZone);
        businessDto.setFinancialYearStart(request.financialYearStart);
        businessDto.setInvoicePrefix(request.invoicePrefix.trim().toUpperCase());
        businessDto.setNextInvoiceNumber(request.startingInvoiceNumber);
        businessDto.setLogoUrl(logoUrl);
        businessDto.setActive(true);
        businessDto.setCreatedAt(now);
        businessDto.setUpdatedAt(now);

        MemberDto ownerMember = new MemberDto();
        ownerMember.setBusinessId(businessId);
        ownerMember.setUid(uid);
        ownerMember.setRole(AppConstants.ROLE_OWNER);
        ownerMember.setPermissions(Collections.emptyList());
        ownerMember.setDisplayName(request.ownerName.trim());
        ownerMember.setEmail(user.getEmail());
        ownerMember.setActive(true);
        ownerMember.setJoinedAt(now);
        ownerMember.setUpdatedAt(now);

        Map<String, Object> taxConfig = new HashMap<>();
        taxConfig.put("gstRegistered", request.gstRegistered);
        taxConfig.put("defaultTaxRate", request.defaultTaxRate.toPlainString());
        taxConfig.put("taxInclusivePricing", request.taxInclusivePricing);
        taxConfig.put("updatedAt", now);

        DocumentReference businessRef = firestore.collection(AppConstants.COL_BUSINESSES).document(businessId);
        DocumentReference memberRef = businessRef.collection(AppConstants.SUB_MEMBERS).document(uid);
        DocumentReference taxRef = businessRef.collection(AppConstants.SUB_SETTINGS).document(AppConstants.SETTING_TAX);

        WriteBatch batch = firestore.batch();
        batch.set(businessRef, businessDto);
        batch.set(memberRef, ownerMember);
        batch.set(taxRef, taxConfig);

        BusinessEntity entity = toEntity(businessDto);
        MemberEntity memberEntity = new MemberEntity(
                businessId,
                uid,
                AppConstants.ROLE_OWNER,
                "[]",
                request.ownerName.trim(),
                user.getEmail(),
                true,
                now,
                now
        );

        batch.commit()
                .addOnSuccessListener(unused -> executors.diskIO().execute(() -> {
                    businessDao.upsert(entity);
                    memberDao.upsert(memberEntity);
                    setActiveBusinessId(businessId);
                    result.postValue(Resource.success(entity));
                }))
                .addOnFailureListener(e -> result.postValue(
                        Resource.error(AppError.network("Failed to register business: " + e.getMessage(), e), null)
                ));
    }

    @NonNull
    private BusinessEntity toEntity(@NonNull BusinessDto dto) {
        return new BusinessEntity(
                dto.getBusinessId(),
                dto.getOwnerUid(),
                dto.getBusinessName(),
                dto.getBusinessType(),
                dto.getEmail(),
                dto.getPhone(),
                dto.getAddress(),
                dto.getCity(),
                dto.getState(),
                dto.getCountry(),
                dto.getPostalCode(),
                dto.getGstin(),
                dto.getCurrencyCode(),
                dto.getBaseCurrency(),
                dto.getTimeZone(),
                dto.getFinancialYearStart(),
                dto.getInvoicePrefix(),
                dto.getNextInvoiceNumber(),
                dto.getLogoUrl(),
                dto.isActive(),
                dto.getCreatedAt(),
                dto.getUpdatedAt()
        );
    }
}
