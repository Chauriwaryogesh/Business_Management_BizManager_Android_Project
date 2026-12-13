const { onCall, HttpsError } = require("firebase-functions/v2/https");
const { onDocumentCreated } = require("firebase-functions/v2/firestore");
const admin = require("firebase-admin");

admin.initializeApp();
const db = admin.firestore();

/**
 * Callable function to generate an authoritative cloud backup JSON for a business.
 * Restricted to active business OWNERs.
 */
exports.createBusinessBackup = onCall(async (request) => {
  if (!request.auth) {
    throw new HttpsError("unauthenticated", "Authentication required.");
  }
  const businessId = request.data && request.data.businessId;
  if (!businessId) {
    throw new HttpsError("invalid-argument", "businessId is required.");
  }

  const uid = request.auth.uid;
  const memberSnap = await db
    .collection("businesses")
    .doc(businessId)
    .collection("members")
    .doc(uid)
    .get();

  if (!memberSnap.exists || !memberSnap.data().isActive || memberSnap.data().role !== "OWNER") {
    throw new HttpsError("permission-denied", "Only active business owners can trigger cloud backups.");
  }

  const subcollections = [
    "categories",
    "products",
    "customers",
    "suppliers",
    "invoices",
    "purchases",
    "payments",
    "expenses",
    "members"
  ];

  const backupData = {
    schemaVersion: 1,
    businessId,
    exportedAt: Date.now(),
    collections: {}
  };

  const businessDoc = await db.collection("businesses").doc(businessId).get();
  backupData.business = businessDoc.exists ? businessDoc.data() : null;

  for (const sub of subcollections) {
    const snap = await db.collection("businesses").doc(businessId).collection(sub).get();
    backupData.collections[sub] = snap.docs.map((d) => d.data());
  }

  const timestamp = Date.now();
  const filePath = `businesses/${businessId}/backups/cloud_backup_${timestamp}.json`;
  const bucket = admin.storage().bucket();
  await bucket.file(filePath).save(JSON.stringify(backupData, null, 2), {
    contentType: "application/json"
  });

  const jobRef = db.collection("businesses").doc(businessId).collection("backupJobs").doc();
  await jobRef.set({
    jobId: jobRef.id,
    businessId,
    filePath,
    createdBy: uid,
    createdAt: timestamp,
    status: "COMPLETED"
  });

  return { jobId: jobRef.id, filePath, exportedAt: timestamp };
});

/**
 * Callable function to atomically accept a staff invitation by invite code.
 */
exports.acceptStaffInvitation = onCall(async (request) => {
  if (!request.auth) {
    throw new HttpsError("unauthenticated", "Authentication required.");
  }
  const inviteCode = String((request.data && request.data.inviteCode) || "").trim().toUpperCase();
  if (inviteCode.length < 6) {
    throw new HttpsError("invalid-argument", "Valid 6-character inviteCode is required.");
  }

  const uid = request.auth.uid;
  const inviteQuery = await db
    .collectionGroup("invitations")
    .where("inviteCode", "==", inviteCode)
    .where("status", "==", "PENDING")
    .limit(1)
    .get();

  if (inviteQuery.empty) {
    throw new HttpsError("not-found", "Invitation not found or already used.");
  }

  const inviteDoc = inviteQuery.docs[0];
  const invite = inviteDoc.data();
  const now = Date.now();
  if (invite.expiresAt && now > invite.expiresAt) {
    await inviteDoc.ref.update({ status: "EXPIRED", updatedAt: now });
    throw new HttpsError("failed-precondition", "Invitation has expired.");
  }

  const businessRef = db.collection("businesses").doc(invite.businessId);
  const memberRef = businessRef.collection("members").doc(uid);
  const auditRef = businessRef.collection("auditLogs").doc();

  await db.runTransaction(async (tx) => {
    tx.set(memberRef, {
      businessId: invite.businessId,
      uid,
      role: invite.role,
      permissions: [],
      displayName: request.auth.token.name || invite.inviteeName,
      email: request.auth.token.email || invite.email,
      isActive: true,
      joinedAt: now,
      updatedAt: now
    });
    tx.update(inviteDoc.ref, { status: "ACCEPTED", updatedAt: now });
    tx.set(auditRef, {
      logId: auditRef.id,
      businessId: invite.businessId,
      actorUid: uid,
      actorName: request.auth.token.name || invite.inviteeName,
      action: "INVITE_ACCEPTED",
      targetType: "MEMBER",
      targetId: uid,
      summary: `${invite.inviteeName} joined as ${invite.role}`,
      createdAt: now
    });
  });

  return { businessId: invite.businessId, role: invite.role };
});

/**
 * Firestore trigger updating dailySummaries whenever a new invoice is created.
 */
exports.onInvoiceCreated = onDocumentCreated(
  "businesses/{businessId}/invoices/{invoiceId}",
  async (event) => {
    const data = event.data && event.data.data();
    if (!data || data.paymentStatus === "CANCELLED") {
      return;
    }
    const businessId = event.params.businessId;
    const invoiceDate = new Date(data.invoiceDate || Date.now());
    const dateKey = invoiceDate.toISOString().slice(0, 10);

    const summaryRef = db
      .collection("businesses")
      .doc(businessId)
      .collection("dailySummaries")
      .doc(dateKey);

    await summaryRef.set(
      {
        dateKey,
        invoiceCount: admin.firestore.FieldValue.increment(1),
        totalSalesMinor: admin.firestore.FieldValue.increment(data.grandTotalMinor || 0),
        totalTaxMinor: admin.firestore.FieldValue.increment(data.totalTaxMinor || 0),
        updatedAt: Date.now()
      },
      { merge: true }
    );
  }
);
