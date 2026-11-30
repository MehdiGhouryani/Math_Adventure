# R8 rules for Math Adventure.
-keepattributes RuntimeVisibleAnnotations,RuntimeInvisibleAnnotations,AnnotationDefault,Signature,InnerClasses,EnclosingMethod

# Room instantiates its generated database implementation by convention.
-keep class * extends androidx.room.RoomDatabase { <init>(...); }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }

# No reflection-based JSON serializer is currently present in app dependencies.
# Add serializer-specific rules only alongside an actual serializer/model contract.
