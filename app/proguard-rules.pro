# Google sign-in: Credential Manager finds its Play services provider by name at runtime.
-if class androidx.credentials.CredentialManager
-keep class androidx.credentials.playservices.** { *; }

# Keep line numbers so Play's crash reports can be read.
-keepattributes SourceFile,LineNumberTable
