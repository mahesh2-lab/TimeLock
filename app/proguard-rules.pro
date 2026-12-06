# Keep entity models and database
-keep class com.heymahesh.timelock.data.local.entity.** { *; }
-keep class com.heymahesh.timelock.data.local.TimeLockDatabase { *; }

# Keep network models for JSON parsing
-keep class com.heymahesh.timelock.data.network.** { *; }
-keep class com.heymahesh.timelock.data.security.ApprovalPayload { *; }
-keep class com.heymahesh.timelock.data.security.SignedApprovalData { *; }

# Keep BouncyCastle Ed25519 signer parameters
-keep class org.bouncycastle.crypto.params.Ed25519PublicKeyParameters { *; }
-keep class org.bouncycastle.crypto.signers.Ed25519Signer { *; }
