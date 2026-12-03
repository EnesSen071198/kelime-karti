# Glance, ActionCallback sınıflarını adıyla (reflection) oluşturur.
-keep class * implements androidx.glance.appwidget.action.ActionCallback { <init>(); }
# WorkManager işçileri adıyla oluşturulur.
-keep class * extends androidx.work.ListenableWorker { <init>(android.content.Context, androidx.work.WorkerParameters); }
