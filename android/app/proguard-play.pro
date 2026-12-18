# Google Play build only (the play build type). review-ktx references an annotation that only exists at compile time
# in Play services; it is never used at run time.
-dontwarn com.google.android.gms.common.annotation.NoNullnessRewrite
